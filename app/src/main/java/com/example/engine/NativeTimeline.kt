package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.text.TextPaint
import android.text.TextUtils
import android.view.Choreographer
import android.view.Surface
import com.example.model.LayerType
import com.example.model.TimelineClip
import com.example.model.TimelineTrack
import com.example.model.keyframeTimes
import com.example.ui.components.barColorFor
import com.example.ui.components.barGlyphFor
import com.example.ui.components.formatClock
import com.example.ui.components.laneHeightFor
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.locks.ReentrantReadWriteLock

/**
 * Build 224 — GRADUAL NATIVE MIGRATION, STEP 1: THE TIMELINE.
 *
 * The timeline's drawing lives in the C++ engine (cpp/engine/timeline_render.cpp)
 * on a SurfaceView; this file is the Kotlin side of the bridge. The Kotlin
 * model/ViewModel stays the single source of truth: on every data change the
 * composable hands the engine a plain snapshot (no strings cross JNI — labels
 * are indices into the glyph atlas below), and per frame the engine only
 * receives (playheadMs, scrollY, drag state). Gestures are hit-tested natively
 * against the same layout math that draws, and Kotlin performs the existing
 * ViewModel operations.
 *
 * TEXT: the engine's FreeType path needs Kotlin-computed bidi levels and
 * cannot shape Bengali/RTL UI labels, so labels are rasterized ONCE per
 * (text, style, width) by Android's own text stack into a shared atlas
 * bitmap (the same Roboto fonts Compose uses, so labels look identical);
 * native only blits. A reserved digit atlas serves the per-frame timecode.
 */
internal object TimelineNative {
    init {
        try {
            System.loadLibrary("am_engine")
        } catch (_: Throwable) {
            // DecoderPool loads the library too; a failure here surfaces on first use.
        }
    }

    @JvmStatic external fun nativeCreate(): Long
    @JvmStatic external fun nativeDestroy(h: Long)
    @JvmStatic external fun nativeSetWindow(h: Long, surface: Surface?)
    @JvmStatic external fun nativeClearWindow(h: Long)
    @JvmStatic external fun nativeSetAtlas(
        h: Long, bitmap: Bitmap, rects: IntArray, bases: FloatArray,
        digits: IntArray, digitAdv: FloatArray, digitBaseY: Float
    )
    /** Build 259: upload the filmstrip thumb atlas (bitmap + strip rects). */
    @JvmStatic external fun nativeSetThumbAtlas(
        h: Long, bitmap: Bitmap, rects: IntArray
    )
    @JvmStatic external fun nativeBeginSnapshot(
        h: Long, density: Float, pxPerMs: Float, rulerHPx: Float, railWPx: Float,
        topPadPx: Float, gapPx: Float, bottomPadPx: Float, totalMs: Long,
        totalLabel: Int,
        chainLabel: Int, comfort: Boolean, multiMode: Boolean,
        hasRange: Boolean, rangeInMs: Long, rangeOutMs: Long
    )
    @JvmStatic external fun nativeSetBeats(h: Long, beatMs: LongArray?, rulerKeysMs: LongArray?)
    /** Build 278: the selected-state strip flag + the selected clip's duration-pill atlas entry. */
    @JvmStatic external fun nativeSetSelectedStrip(h: Long, enabled: Boolean, durLabel: Int)
    @JvmStatic external fun nativeAddTrack(h: Long, heightPx: Float, chainClip: Int): Int
    @JvmStatic external fun nativeAddClip(
        h: Long, trackIdx: Int, startMs: Long, durMs: Long, kind: Int, color: Int,
        flags: Int, label: Int, chip: Int, badge: Int, trimStartMs: Long,
        speed: Float, volume: Float, fadeInMs: Long, fadeOutMs: Long,
        keysRelMs: LongArray?, peaks: FloatArray?,
        thumb: Int, srcDurMs: Long
    )
    @JvmStatic external fun nativeEndSnapshot(h: Long)
    @JvmStatic external fun nativeContentHeight(h: Long): Float
    // Build 233: the lane scroll and the long-press drag offset live in the native gesture machine,
    // so a frame only needs the playhead.
    @JvmStatic external fun nativeDraw(h: Long, playheadMs: Long): Boolean

    // Build 233: touch input. Each call returns the number of events written to [out]
    // (stride 3 doubles: type, a, b; see TL_EV_* below / timeline_gesture.h).
    @JvmStatic external fun nativeGestureConfig(h: Long, touchSlopPx: Float, longPressMs: Long)
    @JvmStatic external fun nativeTouch(
        h: Long, action: Int, x: Float, y: Float, pointerCount: Int, x1: Float, y1: Float,
        timeMs: Long, playheadMs: Long, viewW: Int, viewH: Int, out: DoubleArray
    ): Int
    @JvmStatic external fun nativeLongPress(h: Long, out: DoubleArray): Int
    @JvmStatic external fun nativeTick(h: Long, nowNanos: Long, out: DoubleArray): Int
    @JvmStatic external fun nativeHitTest(
        h: Long, x: Float, y: Float, viewW: Int, viewH: Int,
        playheadMs: Long, scrollYPx: Float, out: IntArray
    ): Int
}

// Zones (mirror am::timeline::Zone in timeline_render.h).
internal const val TL_ZONE_NONE = 0
internal const val TL_ZONE_RULER = 1
internal const val TL_ZONE_EMPTY = 2
internal const val TL_ZONE_BAR = 3
internal const val TL_ZONE_RAIL = 4
internal const val TL_ZONE_EYE = 5
internal const val TL_ZONE_TRIM_L = 6
internal const val TL_ZONE_TRIM_R = 7
internal const val TL_ZONE_FADE_L = 8
internal const val TL_ZONE_FADE_R = 9
internal const val TL_ZONE_CHAIN_X = 10
internal const val TL_ZONE_CHILD_X = 11
internal const val TL_ZONE_ADD = 12

// Gesture events (mirror am::timeline::EventType in timeline_gesture.h).
internal const val TL_EV_REDRAW = 0
internal const val TL_EV_BEGIN = 1
internal const val TL_EV_SCRUB_START = 2
internal const val TL_EV_SEEK = 3
internal const val TL_EV_SELECT = 4
internal const val TL_EV_BEGIN_ADJUST = 5
internal const val TL_EV_MOVE_TIME = 6
internal const val TL_EV_REORDER = 7
internal const val TL_EV_TRIM = 8
internal const val TL_EV_FADE = 9
internal const val TL_EV_ZOOM = 10
internal const val TL_EV_TOGGLE_VISIBILITY = 11
internal const val TL_EV_TOGGLE_MULTI = 12
internal const val TL_EV_ENTER_MULTI = 13
internal const val TL_EV_DELETE = 14
internal const val TL_EV_ARM_LONG_PRESS = 15
internal const val TL_EV_CANCEL_LONG_PRESS = 16
internal const val TL_EV_ANIMATE = 17
internal const val TL_EV_ADD_MEDIA = 18
/** Events one JNI touch call can return (the buffer holds 3 doubles per event). */
internal const val TL_EV_CAPACITY = 16

// Clip flags (mirror am::timeline::ClipFlag).
private const val TL_FLAG_SELECTED = 1 shl 0
private const val TL_FLAG_MULTI = 1 shl 1
private const val TL_FLAG_HIDDEN = 1 shl 2
private const val TL_FLAG_LOCKED = 1 shl 3
private const val TL_FLAG_FX = 1 shl 4
private const val TL_FLAG_CHAIN = 1 shl 5
private const val TL_FLAG_IN_CHAIN = 1 shl 6
private const val TL_FLAG_HAS_URI = 1 shl 7
private const val TL_FLAG_IMAGE = 1 shl 8
private const val TL_FLAG_MUTED = 1 shl 9
private const val TL_FLAG_GROUP_EDGE = 1 shl 10
private const val TL_FLAG_CONTROLLER = 1 shl 11
private const val TL_FLAG_VIDEO = 1 shl 12
private const val TL_FLAG_AUDIO = 1 shl 13

private fun glyphKindOf(clip: TimelineClip): Int = when (barGlyphFor(clip)) {
    "text" -> 1
    "shape" -> 2
    "fx" -> 3
    "group" -> 4
    "null" -> 5
    "sticker" -> 6
    "camera" -> 7
    "vector" -> 8
    "drawing" -> 9
    "video" -> 10
    "music" -> 11
    "chain" -> 12
    else -> 0
}

/** The label styles the native renderer blits (sizes/weights mirror the Compose bars). */
internal enum class TlLabelStyle(val sp: Float, val weight: Int, val italic: Boolean = false) {
    LABEL(11f, 600),
    LABEL_SM(10.5f, 600),
    CHIP(9f, 500),
    BADGE(9f, 700),
    TOTAL(9.5f, 500),
    DIGIT(10f, 700),
    FX(8f, 700, italic = true),
    CONTROLLER(10.5f, 700),
    EMPTY(10.5f, 500)
}

/**
 * The glyph atlas: every distinct label is rasterized once (white glyphs on
 * transparency; the native side tints at blit time) and referenced by index.
 * When the atlas fills up it is cleared and rebuilt — the engine detects the
 * reset and re-resolves every label of the current snapshot.
 */
internal class TlLabelAtlas(
    private val density: Float,
    private val fontScale: Float
) {
    val bitmap: Bitmap = Bitmap.createBitmap(ATLAS_W, ATLAS_H, Bitmap.Config.ARGB_8888)
    private val canvas = Canvas(bitmap)
    private val paints = HashMap<TlLabelStyle, TextPaint>()
    private val cache = HashMap<Triple<TlLabelStyle, String, Int>, Int>()
    private val rects = ArrayList<Int>()   // x, y, w, h per entry
    private val bases = ArrayList<Float>()
    private var shelfX = 0
    private var shelfY = 0
    private var shelfH = 0
    var overflowed = false
        private set

    val entryCount: Int get() = bases.size
    var digitIndices = IntArray(11) { -1 }
        private set
    var digitAdv = FloatArray(11)
        private set
    var digitBaseY = 0f
        private set

    private fun paint(style: TlLabelStyle): TextPaint = paints.getOrPut(style) {
        val p = TextPaint(Paint.ANTI_ALIAS_FLAG)
        p.color = Color.WHITE
        p.textSize = style.sp * density * fontScale
        p.typeface = typefaceFor(style.weight, style.italic)
        p
    }

    private fun typefaceFor(weight: Int, italic: Boolean): Typeface {
        // NOTE: Typeface.create(String, Int, Boolean) does not resolve against
        // this project's compile setup (build 224 first Actions run) — use the
        // classic create(String, style) + create(Typeface, style) overloads.
        val family = when {
            weight >= 700 -> "sans-serif"
            weight >= 500 -> "sans-serif-medium"
            else -> "sans-serif"
        }
        val baseStyle = if (weight >= 700) Typeface.BOLD else Typeface.NORMAL
        val base = Typeface.create(family, baseStyle)
        return if (italic) Typeface.create(base, Typeface.ITALIC) else base
    }

    fun measure(text: String, style: TlLabelStyle): Float = paint(style).measureText(text)

    /** Rasterize the timecode digits once: '0'..'9' then ':'. */
    fun ensureDigits(rulerTopPadPx: Float) {
        if (digitIndices[0] >= 0) return
        val p = paint(TlLabelStyle.DIGIT)
        val chars = listOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9', ':')
        for ((i, ch) in chars.withIndex()) {
            val s = ch.toString()
            digitIndices[i] = rasterize(s, TlLabelStyle.DIGIT)
            digitAdv[i] = p.measureText(s)
        }
        digitBaseY = rulerTopPadPx + (-p.fontMetrics.ascent)
    }

    /**
     * The atlas index of [text] in [style], ellipsized to [maxWidthPx] first
     * (the same end-ellipsis the Compose bars apply). -1 when the text is
     * empty or the atlas is full (the caller then triggers a reset pass).
     */
    fun resolve(text: String, style: TlLabelStyle, maxWidthPx: Float): Int {
        if (text.isEmpty() || overflowed) return -1
        val p = paint(style)
        val shown = if (maxWidthPx > 0f && p.measureText(text) > maxWidthPx) {
            TextUtils.ellipsize(text, p, maxWidthPx, TextUtils.TruncateAt.END).toString()
        } else text
        if (shown.isEmpty()) return -1
        val key = Triple(style, shown, 0)
        cache[key]?.let { return it }
        val idx = rasterize(shown, style)
        if (idx >= 0) cache[key] = idx
        return idx
    }

    private fun rasterize(text: String, style: TlLabelStyle): Int {
        val p = paint(style)
        val bounds = Rect()
        p.getTextBounds(text, 0, text.length, bounds)
        val w = bounds.width() + 2 * PAD
        val h = bounds.height() + 2 * PAD
        if (w <= 0 || h <= 0) return -1
        if (shelfX + w > ATLAS_W) {
            shelfX = 0
            shelfY += shelfH
            shelfH = 0
        }
        if (shelfY + h > ATLAS_H || w > ATLAS_W) {
            overflowed = true
            return -1
        }
        val x = shelfX
        val y = shelfY
        // Draw with the ink box's top-left at (x + PAD, y + PAD).
        canvas.drawText(text, (x + PAD - bounds.left).toFloat(), (y + PAD - bounds.top).toFloat(), p)
        rects.add(x); rects.add(y); rects.add(w); rects.add(h)
        bases.add((PAD - bounds.top).toFloat())
        shelfX += w
        shelfH = maxOf(shelfH, h)
        return bases.size - 1
    }

    fun reset() {
        bitmap.eraseColor(Color.TRANSPARENT)
        cache.clear()
        rects.clear()
        bases.clear()
        shelfX = 0
        shelfY = 0
        shelfH = 0
        overflowed = false
        digitIndices = IntArray(11) { -1 }
    }

    fun rectArray(): IntArray = rects.toIntArray()
    fun baseArray(): FloatArray = bases.toFloatArray()

    companion object {
        private const val ATLAS_W = 2048
        private const val ATLAS_H = 1024
        private const val PAD = 2
    }
}

/** One hit-test answer: a TL_ZONE_* plus the (track, clip) it belongs to. */
internal data class TlHit(val zone: Int, val track: Int, val clip: Int)

/** Everything the snapshot builder needs for one update (data only, no callbacks). */
internal class TlSnapshotInput(
    val tracks: List<TimelineTrack>,
    val selectedClipId: String?,
    val multiSelectIds: Set<String>,
    val waveforms: Map<String, FloatArray>,
    val totalMs: Long,
    val beatMs: List<Long>,
    val rulerKeysMs: List<Long>,
    val exportInMs: Long?,
    val exportOutMs: Long?,
    val pxPerMs: Float,
    val comfort: Boolean,
    val bottomPadPx: Float,
    /** Build 278: the selected-state strip treatment (selected && !multi). */
    val selStrip: Boolean = false
)

/**
 * Owns the native renderer handle, the render thread (a HandlerThread with
 * its own Choreographer, the NativePreviewEngine pattern) and the atlas.
 * Snapshot updates run on the caller's (main) thread; drawing runs on the
 * render thread at vsync while playing, or on request otherwise.
 *
 * Build 227 — lifecycle serialization. Build 224 let release() post the
 * native destroy to the render thread while the main thread could still be
 * inside JNI calls with the same handle (snapshot builds, hit tests), and
 * nativeDestroy freed the handle without its mutex: a use-after-free
 * (SIGSEGV) on editor teardown. Now EVERY JNI call goes through
 * [withHandle], which holds the read lock and refuses to run once
 * [destroyed]; [release] takes the write lock and destroys synchronously,
 * so destroy can never overlap an in-flight call, and no call can start
 * after destroy. (The native side additionally takes the handle mutex in
 * nativeDestroy itself — defence in depth.)
 */
internal class NativeTimelineEngine(context: Context) {
    private val appContext = context.applicationContext
    private val density: Float = appContext.resources.displayMetrics.density
    private val fontScale: Float = appContext.resources.configuration.fontScale
    private var handle: Long = if (DecoderPool.isAvailable) {
        try { TimelineNative.nativeCreate() } catch (_: Throwable) { 0L }
    } else 0L
    private val thread = HandlerThread("am-timeline").apply { start() }
    private val handler = Handler(thread.looper)
    private var choreographer: Choreographer? = null
    private val framePending = AtomicBoolean(false)
    private val atlas = TlLabelAtlas(density, fontScale)
    private var uploadedEntryCount = -1
    // Build 259: filmstrip thumbnails (async extraction + atlas, TimelineThumbs.kt).
    private val thumbs = TlThumbAtlas(appContext, density)
    private var uploadedThumbCount = -1
    private var lastInput: TlSnapshotInput? = null

    // Build 264: the change key of the last COMPLETED snapshot build. An
    // update whose key matches is skipped — the snapshot it would build is
    // the one already native. (The playhead is not part of the key: the
    // draw reads it live, so playback no longer rebuilds anything.)
    private var lastKey: Long = 0L
    private var hasKey: Boolean = false

    init {
        // A finished strip re-runs the last snapshot build so the clip picks
        // its entry up (the callback fires on the main thread, like update()).
        // Forced: the input itself is unchanged — the new strip entry is
        // exactly what the change key cannot see.
        thumbs.onStripReady = {
            if (!destroyed) lastInput?.let { update(it, force = true) }
        }
    }

    private val rwLock = ReentrantReadWriteLock()
    @Volatile private var destroyed = false

    /**
     * Runs [block] with the live native handle under the read lock, or
     * returns null when the engine has been released. All JNI entry points
     * except destroy go through here.
     */
    private fun <T> withHandle(block: (Long) -> T): T? {
        rwLock.readLock().lock()
        try {
            if (destroyed || handle == 0L) return null
            return block(handle)
        } finally {
            rwLock.readLock().unlock()
        }
    }

    @Volatile var playheadOf: () -> Long = { 0L }
    @Volatile private var playing = false

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            framePending.set(false)
            // Build 233: the lane scroll and the drag offset are native state now (the gesture
            // machine owns them), so the frame needs only the playhead.
            val ph = playheadOf()
            withHandle { h -> TimelineNative.nativeDraw(h, ph) }
            if (playing) requestFrame()
        }
    }

    fun requestFrame() {
        if (destroyed) return
        if (!framePending.compareAndSet(false, true)) return
        handler.post {
            val ch = choreographer ?: Choreographer.getInstance().also { choreographer = it }
            ch.postFrameCallback(frameCallback)
        }
    }

    fun setPlaying(value: Boolean) {
        playing = value
        if (value) requestFrame()
    }

    fun surfaceChanged(surface: Surface) {
        handler.post {
            withHandle { h -> TimelineNative.nativeSetWindow(h, surface) }
            requestFrame()
        }
    }

    fun surfaceDestroyed() {
        handler.post { withHandle { h -> TimelineNative.nativeClearWindow(h) } }
    }

    // ---- Build 233: touch input (the gesture machine is native; see timeline_gesture.h) ----

    fun configureGestures(touchSlopPx: Float, longPressMs: Long) {
        withHandle { h -> TimelineNative.nativeGestureConfig(h, touchSlopPx, longPressMs) }
    }

    /** One MotionEvent. Returns the number of events written to [out] (3 doubles each). */
    fun touch(
        action: Int, x: Float, y: Float, pointerCount: Int, x1: Float, y1: Float,
        timeMs: Long, playheadMs: Long, viewW: Int, viewH: Int, out: DoubleArray
    ): Int = withHandle { h ->
        TimelineNative.nativeTouch(h, action, x, y, pointerCount, x1, y1, timeMs, playheadMs, viewW, viewH, out)
    } ?: 0

    fun longPress(out: DoubleArray): Int =
        withHandle { h -> TimelineNative.nativeLongPress(h, out) } ?: 0

    fun tick(frameTimeNanos: Long, out: DoubleArray): Int =
        withHandle { h -> TimelineNative.nativeTick(h, frameTimeNanos, out) } ?: 0

    fun contentHeightPx(): Float =
        withHandle { h -> TimelineNative.nativeContentHeight(h) } ?: 0f

    fun hitTest(x: Float, y: Float, viewW: Int, viewH: Int, playheadMs: Long, scrollYPx: Float): TlHit {
        val out = IntArray(2)
        val zone = withHandle { h ->
            TimelineNative.nativeHitTest(h, x, y, viewW, viewH, playheadMs, scrollYPx, out)
        } ?: TL_ZONE_NONE
        return TlHit(zone, out[0], out[1])
    }

    /**
     * Push a fresh data snapshot (called from the composition on data change).
     *
     * Build 264: the composition re-runs this on every recomposition of the
     * timeline surface — during playback that is ~60 times a second (the
     * playhead state drives the screen), and the snapshot does not depend
     * on the playhead at all. The build is therefore gated on the input's
     * change key ([TimelineSnapshotKey]): an unchanged input costs one
     * fingerprint walk and no JNI, no label measurement, no peaks copies.
     * [force] bypasses the gate (a filmstrip strip landed: the native
     * snapshot must pick its thumb entry up).
     */
    fun update(input: TlSnapshotInput, force: Boolean = false) {
        lastInput = input
        val key = com.example.model.TimelineSnapshotKey.compute(
            input.tracks, input.selectedClipId, input.multiSelectIds, input.waveforms,
            input.totalMs, input.beatMs, input.rulerKeysMs,
            input.exportInMs, input.exportOutMs, input.pxPerMs, input.comfort, input.bottomPadPx
        )
        if (!force && hasKey && key == lastKey) {
            // Nothing the snapshot reads has changed: the native side
            // already holds this exact snapshot. A frame is still
            // requested, as before (coalesced; the draw is playhead-live).
            requestFrame()
            return
        }
        // The whole build runs under ONE read-lock acquisition (withHandle):
        // destroy can never free the handle mid-build, and the begin..end
        // sequence is atomic against every other entry point.
        var built = false
        withHandle { h ->
            // Two passes at most: if the atlas overflows mid-resolve it is reset
            // and every label is resolved again against the empty atlas.
            var pass = 0
            while (true) {
                val ok = buildSnapshot(h, input)
                if (ok) {
                    built = true
                    break
                }
                if (++pass > 1) break
                // The old snapshot's indices are invalid against a fresh atlas:
                // blank the surface snapshot first, then upload and rebuild.
                TimelineNative.nativeBeginSnapshot(
                    h, density, input.pxPerMs, 34f * density, 34f * density,
                    3f * density, 3f * density, input.bottomPadPx, input.totalMs,
                    -1, -1, input.comfort, false, false, 0L, 0L
                )
                TimelineNative.nativeEndSnapshot(h)
                atlas.reset()
                uploadAtlas(h)
            }
        } ?: return
        // Only a completed build earns the key: if the atlas overflowed on
        // both passes the next update must retry, not skip.
        if (built) {
            lastKey = key
            hasKey = true
        }
        requestFrame()
    }

    private fun uploadAtlas(h: Long) {
        TimelineNative.nativeSetAtlas(
            h, atlas.bitmap, atlas.rectArray(), atlas.baseArray(),
            atlas.digitIndices, atlas.digitAdv, atlas.digitBaseY
        )
        uploadedEntryCount = atlas.entryCount
    }

    /** The atlas bitmap is 8 MB — upload it only when entries were added or it was reset. */
    private fun uploadAtlasIfDirty(h: Long) {
        if (atlas.entryCount != uploadedEntryCount) uploadAtlas(h)
    }

    /** Build 259: same dirty-upload rule for the filmstrip thumb atlas. */
    private fun uploadThumbAtlasIfDirty(h: Long) {
        if (thumbs.entryCount != uploadedThumbCount) {
            TimelineNative.nativeSetThumbAtlas(h, thumbs.bitmap, thumbs.rectArray())
            uploadedThumbCount = thumbs.entryCount
        }
    }

    /** Returns false when the atlas overflowed and the pass must restart. */
    private fun buildSnapshot(h: Long, input: TlSnapshotInput): Boolean {
        val dpPx = density
        atlas.ensureDigits(15f * dpPx)
        val totalIdx = atlas.resolve(formatClock(input.totalMs), TlLabelStyle.TOTAL, 0f)
        val chainIdx = atlas.resolve("Chain", TlLabelStyle.EMPTY, 0f)
        val hasRange = input.exportInMs != null && input.exportOutMs != null &&
            input.exportOutMs > input.exportInMs

        // Resolve every clip's labels first (indices go stale if the atlas
        // resets, so resolution and upload happen before the JNI build).
        class ClipLabels(val label: Int, val chip: Int, val badge: Int)
        val perTrack = ArrayList<List<ClipLabels>>()
        var failed = atlas.overflowed
        // Build 278: the selected clip's duration pill ("1:08.3"), resolved
        // in the TOTAL style (the renderer tints it white on the pill).
        var selDurLabel = -1
        for (track in input.tracks) {
            val chainClip = track.clips.firstOrNull { it.type == LayerType.CHAIN }
            val list = ArrayList<ClipLabels>()
            for (clip in track.clips) {
                val inChain = chainClip != null && clip.chainId == chainClip.id
                val barWidthPx = maxOf(
                    (clip.durationMs * input.pxPerMs * dpPx).toFloat(),
                    30f * dpPx
                )
                var label = -1
                var chip = -1
                var badge = -1
                when {
                    clip.type == LayerType.CHAIN -> Unit
                    clip.type == LayerType.CONTROLLER -> {
                        label = atlas.resolve(
                            clip.name, TlLabelStyle.CONTROLLER,
                            barWidthPx - 34f * dpPx
                        )
                    }
                    clip.type == LayerType.VIDEO || clip.type == LayerType.AUDIO -> {
                        if (!inChain) {
                            chip = atlas.resolve(clip.name, TlLabelStyle.CHIP, barWidthPx - 34f * dpPx)
                            badge = if (clip.type == LayerType.AUDIO) {
                                atlas.resolve(
                                    String.format("%.1fs", clip.durationMs / 1000.0),
                                    TlLabelStyle.BADGE, 0f
                                )
                            } else if (clip.effects.isNotEmpty()) {
                                atlas.resolve("fx", TlLabelStyle.FX, 0f)
                            } else -1
                        } else {
                            label = atlas.resolve(
                                clip.name, TlLabelStyle.LABEL_SM,
                                barWidthPx - 8f * dpPx - 18f * dpPx - 20f * dpPx
                            )
                        }
                    }
                    else -> {
                        val text = if (clip.type == LayerType.TEXT) {
                            clip.text?.takeIf { it.isNotBlank() } ?: clip.name
                        } else clip.name
                        val glyph = glyphKindOf(clip) != 0
                        val endPad = if (inChain) 20f else 30f
                        label = atlas.resolve(
                            text,
                            if (inChain) TlLabelStyle.LABEL_SM else TlLabelStyle.LABEL,
                            barWidthPx - 8f * dpPx - (if (glyph) 18f else 0f) * dpPx - endPad * dpPx
                        )
                    }
                }
                if (clip.id == input.selectedClipId) {
                    selDurLabel = atlas.resolve(
                        com.example.model.DurationText.formatClipDuration(clip.durationMs),
                        TlLabelStyle.TOTAL, 0f
                    )
                }
                if (atlas.overflowed) failed = true
                list.add(ClipLabels(label, chip, badge))
            }
            perTrack.add(list)
        }
        if (failed) return false
        uploadAtlasIfDirty(h)
        uploadThumbAtlasIfDirty(h)

        TimelineNative.nativeBeginSnapshot(
            h, density, input.pxPerMs, 34f * dpPx, 34f * dpPx,
            3f * dpPx, 3f * dpPx, input.bottomPadPx, input.totalMs,
            totalIdx, chainIdx,
            input.comfort, input.multiSelectIds.isNotEmpty(),
            hasRange, input.exportInMs ?: 0L, input.exportOutMs ?: 0L
        )
        TimelineNative.nativeSetBeats(h, input.beatMs.toLongArray(), input.rulerKeysMs.toLongArray())
        TimelineNative.nativeSetSelectedStrip(h, input.selStrip, selDurLabel)
        input.tracks.forEachIndexed { ti, track ->
            val chainClipIdx = track.clips.indexOfFirst { it.type == LayerType.CHAIN }
            val chainClip = track.clips.getOrNull(chainClipIdx)
            val heightPx = (track.clips.maxOfOrNull { laneHeightFor(it.type, input.comfort) }?.value
                ?: 20f) * dpPx
            val nativeTrack = TimelineNative.nativeAddTrack(h, heightPx, chainClipIdx)
            track.clips.forEachIndexed { ci, clip ->
                val inChain = chainClip != null && clip.chainId == chainClip.id
                var flags = 0
                if (clip.id == input.selectedClipId) flags = flags or TL_FLAG_SELECTED
                if (clip.id in input.multiSelectIds) flags = flags or TL_FLAG_MULTI
                if (!clip.isVisible) flags = flags or TL_FLAG_HIDDEN
                if (clip.isLocked) flags = flags or TL_FLAG_LOCKED
                if (clip.effects.isNotEmpty()) flags = flags or TL_FLAG_FX
                if (clip.type == LayerType.CHAIN) flags = flags or TL_FLAG_CHAIN
                if (inChain) flags = flags or TL_FLAG_IN_CHAIN
                if (clip.uri != null) flags = flags or TL_FLAG_HAS_URI
                if (clip.isImage) flags = flags or TL_FLAG_IMAGE
                if (clip.isMuted) flags = flags or TL_FLAG_MUTED
                if (clip.groupId != null) flags = flags or TL_FLAG_GROUP_EDGE
                if (clip.type == LayerType.CONTROLLER) flags = flags or TL_FLAG_CONTROLLER
                if (clip.type == LayerType.VIDEO) flags = flags or TL_FLAG_VIDEO
                if (clip.type == LayerType.AUDIO) flags = flags or TL_FLAG_AUDIO
                val labels = perTrack[ti][ci]
                // Build 259: the filmstrip strip for media bars — entryFor
                // kicks the async extraction on first sight and returns -1
                // while it is pending (the bar keeps its placeholder fill).
                // Photos key their strip by the still itself; their window
                // spans the clip's own duration.
                var thumb = -1
                var srcDurMs = 0L
                if (clip.type == LayerType.VIDEO && !inChain && clip.uri != null) {
                    srcDurMs = if (clip.isImage) clip.durationMs else clip.sourceDurationMs
                    if (srcDurMs > 0L) thumb = thumbs.entryFor(clip.uri, srcDurMs, clip.isImage)
                }
                TimelineNative.nativeAddClip(
                    h, nativeTrack,
                    clip.startMs, clip.durationMs,
                    glyphKindOf(clip),
                    (barColorFor(clip).value shr 32).toInt(),
                    flags,
                    labels.label, labels.chip, labels.badge,
                    clip.trimStartMs, clip.speed, clip.volume,
                    clip.fadeInMs, clip.fadeOutMs,
                    if (clip.id == input.selectedClipId) clip.keyframeTimes().toLongArray() else null,
                    clip.uri?.let { input.waveforms[it] },
                    thumb, srcDurMs
                )
            }
        }
        TimelineNative.nativeEndSnapshot(h)
        return true
    }

    /**
     * Build 227: destroy SYNCHRONOUSLY under the write lock. Build 224 posted
     * the destroy to the render thread and quit it, leaving the main thread
     * free to enter JNI with a handle that was about to be (or had been)
     * freed. Now: the write lock waits for any in-flight JNI call to finish,
     * [destroyed] is set first so no new call can start, and only then is the
     * handle destroyed. Queued render-thread runnables (set/clear window,
     * frame callbacks) observe [destroyed] through [withHandle] and no-op.
     */
    fun release() {
        rwLock.writeLock().lock()
        try {
            if (destroyed) return
            destroyed = true
            playing = false
            if (handle != 0L) {
                TimelineNative.nativeClearWindow(handle)
                TimelineNative.nativeDestroy(handle)
                handle = 0L
            }
        } finally {
            rwLock.writeLock().unlock()
        }
        thumbs.release()
        thread.quitSafely()
    }
}
