package com.example.ui

import com.example.model.keyframeTimes
import com.example.ui.theme.AmCornerCard
import com.example.ui.theme.AmPanel
import androidx.compose.ui.graphics.RectangleShape

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.ui.components.TextEditPanel
import com.example.ui.components.swipeDownToDismiss
import com.example.ui.util.amChromeSpec
import com.example.ui.util.enterPop
import com.example.ui.components.pickColorFromWindow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import android.content.Intent
import android.graphics.Bitmap
import com.example.engine.MediaImporter
import com.example.engine.VideoExporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BorderLeft
import androidx.compose.material.icons.filled.BorderOuter
import androidx.compose.material.icons.filled.BorderRight
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.FindReplace
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Tonality
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.ui.platform.testTag
import com.example.ui.util.bouncyClickable
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.ChromeGeometry
import com.example.model.LayerType
import com.example.model.ScopeData
import com.example.model.ScopeStats
import com.example.model.TimelineTrack
import com.example.model.at
import com.example.model.withClipAnim
import com.example.model.withoutClipAnim
import com.example.model.depthFactor
import com.example.model.isBehindCamera
import com.example.model.isPathBearing
import com.example.model.hasBlending
import com.example.model.TIMELINE_PX_PER_MS
import com.example.ui.components.AudioClipToolsPanel
import com.example.ui.components.AudioDuckingSheet
import com.example.ui.components.AudioFadeSheet
import com.example.ui.components.AudioNoiseSheet
import com.example.ui.components.AudioSpeedSheet
import com.example.ui.components.AudioVolumeSheet
import com.example.ui.components.AddShapeSheet
import com.example.ui.components.StickerPickerSheet
import com.example.ui.components.StickerSpeedSheet
import com.example.ui.components.AddTextSheet
import com.example.ui.components.AppliedEffectsView
import com.example.ui.components.AspectRatioSheet
import com.example.ui.components.BottomToolbar
import com.example.ui.components.drawSplitGlyph
import com.example.ui.components.drawTrimGlyph
import com.example.ui.components.CanvasArea
import com.example.ui.components.ClipEditToolsPanel
import com.example.ui.components.ClipEffectsSheet
import com.example.ui.components.ClipAnimationsPanel
import com.example.ui.components.ClipReplaceSheet
import com.example.ui.components.ClipBlendSheet
import com.example.ui.components.ClipCropSheet
import com.example.ui.components.EditorHeader
import com.example.ui.components.ExportModalDialog
import com.example.ui.components.FullscreenPlayerModal
import com.example.ui.components.OnionSkinRow
import com.example.ui.components.ScopesPanel
import com.example.ui.components.ScopesPanelHeight
import com.example.ui.components.PlayControlsSection
import com.example.ui.components.ResolutionSheet
import com.example.ui.components.TimelineSlot
import com.example.ui.components.TimescaleSection
import com.example.ui.theme.EditorBackground
import com.example.viewmodel.VideoEditorViewModel
import com.example.ui.components.TrackLayerPickDialog
import com.example.ui.components.PlanarRunOverlay
import com.example.ui.components.PlanarSetupOverlay
import com.example.ui.components.RemoveMaskOverlay
import com.example.ui.components.TrackRunOverlay
import com.example.ui.components.TrackSetupOverlay
import com.example.ui.components.TrackTarget
import kotlinx.coroutines.launch
import com.example.model.sourceOffsetMs
import com.example.model.ImportedMedia
import androidx.core.net.toUri
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

/** The video layer being prepared for tracking and the picture's width / height. */
private data class TrackSetupState(
    val clipId: String,
    val aspect: Float,
    val targetId: String,
    val maskId: String? = null,
    /** Planar track + corner pin (the 4 corners of a flat surface) instead of the circle. */
    val planar: Boolean = false,
    /** Remove (clean patch): the planar setup is followed by painting over the flaw. */
    val remove: Boolean = false,
    /** Stabilize: the planar setup is followed by tracking, the layer is then pinned on itself. */
    val stabilize: Boolean = false,
    /** Camera track: the video itself moves so the tracked part stays in the middle of the screen. */
    val camera: Boolean = false
)

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class, kotlinx.coroutines.FlowPreview::class)
@Composable
fun VideoEditorScreen(
    viewModel: VideoEditorViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    // The playhead changes every frame. It is held as a State and only READ in lambdas / draw /
    // layout phases (or inside modes that are open), so the whole editor no longer recomposes per frame.
    val playheadState = viewModel.currentPlayheadMs.collectAsState()
    val playheadProvider: () -> Long = remember { { playheadState.value } }
    val totalDurationMs by viewModel.totalDurationMs.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val rawAspectRatio by viewModel.selectedAspectRatio.collectAsState()
    val canvasColor by viewModel.canvasColor.collectAsState()
    val selectedResolution by viewModel.selectedResolution.collectAsState()
    val selectedClipId by viewModel.selectedClipId.collectAsState()
    val hasKeyframesClipboard by viewModel.hasKeyframesClipboard.collectAsState()
    val hasEffectsClipboard by viewModel.hasEffectsClipboard.collectAsState()
    val multiSelectIds by viewModel.multiSelectIds.collectAsState()
    val isMasterMuted by viewModel.isMasterMuted.collectAsState()
    val beatMarks by viewModel.beatMarks.collectAsState()
    val onionSkin by viewModel.onionSkin.collectAsState()
    val scopesOn by viewModel.scopesOn.collectAsState()
    // Build 199: snap switch (A3), export range points (A10), layer clipboard (A7), solo (A6).
    val snapEnabled by viewModel.snapEnabled.collectAsState()
    val exportInMs by viewModel.exportInMs.collectAsState()
    val exportOutMs by viewModel.exportOutMs.collectAsState()
    val hasLayerClipboard by viewModel.hasLayerClipboard.collectAsState()
    val soloClipId by viewModel.soloClipId.collectAsState()
    // Video scopes (build 196): the latest ScopeStats of the composed preview
    // frame at the playhead; null while no frame has been read (the panel then
    // shows its honest empty state). Filled by the refresh effect below.
    var scopeData by remember { mutableStateOf<ScopeData?>(null) }
    // Tools panel (build 202's "More tools", re-hosted in layout flow by
    // build 206; TOOLS PANEL LAW, build 210 — Sarowar 2026-11-15 ~16:00):
    // the panel AUTO-SHOWS the moment a layer is selected and closes on
    // deselect — no + tap needed. [toolsPanelManual] is the user's
    // override of that auto behaviour: the transport disc sets it (open
    // the utility panel with nothing selected, or close the panel while a
    // layer stays selected), a momentary utility action's close request
    // sets it to false (build 206's close semantics, kept), and EVERY
    // selection change resets it to null so the auto rule re-arms.
    var toolsPanelManual by remember { mutableStateOf<Boolean?>(null) }
    // Build 216: the workspace row's view toggles — view-only editor
    // state (the thirds grid over the stage; the transform box's
    // visibility). No engine / ViewModel state is touched by either.
    var gridOn by remember { mutableStateOf(false) }
    var transformBoxOn by remember { mutableStateOf(true) }
    // Build 217: the reference's lane density (32 dp rows; comfort = 44 dp),
    // toggled from the timeline options sheet's Density tile.
    var comfortDensity by remember { mutableStateOf(false) }
    // Build 263: the build-224 A/B switch is gone — the timeline is the C++
    // surface, unconditionally (the Compose branch and its crash-loop
    // breaker were removed at Sarowar's order).
    LaunchedEffect(selectedClipId) { toolsPanelManual = null }
    val toolsPanelOpen = toolsPanelManual ?: (selectedClipId != null)
    // Build 219 (Sarowar's HTML reference v4): the SELECTED state's
    // surfaces — while exactly one layer is selected (not multi-select),
    // the header is the reference's selected header and the footer is
    // its 3-page tool pager. [selGridOpen] is that state's all-tools
    // grid (the header's Layers button): it opens as a lower-zone sheet
    // above the pager, because the reference's 222 dp pager leaves the
    // in-flow stage no room at phone height (see the layout math).
    var selGridOpen by remember { mutableStateOf(false) }
    // Build 278: the selected header's tools-list search (the search
    // field lives in the build-277 surface's strip zone while open).
    var selToolsSearchOpen by remember { mutableStateOf(false) }
    var selToolsQuery by remember { mutableStateOf("") }
    LaunchedEffect(selectedClipId) {
        selGridOpen = false
        selToolsSearchOpen = false
        selToolsQuery = ""
    }
    val sel219 = selectedClipId != null && multiSelectIds.isEmpty()
    // The bridge the footer clip panels publish their tools through
    // (MorePanelState): while the panel is open they publish their FULL
    // tool list and the panel's grid is the one scrolling home for them.
    val morePanelState = remember { com.example.ui.components.MorePanelState() }
    // Build 211 (NO STICKY TOOL LINES): the bar-actions bridge — while
    // the tools panel is open the timeline's SelectedBar / MultiBar
    // publish their actions here instead of rendering, and the tools
    // grid renders them as the head tiles of its one scrolling list.
    val barActionsState = remember { com.example.ui.components.BarActionsState() }
    val tracks by viewModel.tracks.collectAsState()
    // Edit Group: inside a group only its layers are shown (timeline + canvas); outside, a group is one single layer.
    val editingGroupId by viewModel.editingGroupId.collectAsState()
    val shownTracks = remember(tracks, editingGroupId) { com.example.model.GroupOps.scopeTracks(tracks, editingGroupId) }
    // "Original" = the shape of the first video / photo.
    val originalAspect = remember(tracks) {
        tracks.flatMap { it.clips }
            .filter { it.type == LayerType.VIDEO && it.uri != null && it.sourceAspect > 0f }
            .minByOrNull { it.startMs }?.sourceAspect ?: 0f
    }
    val selectedAspectRatio = remember(rawAspectRatio, originalAspect) {
        rawAspectRatio.withOriginalAspect(originalAspect)
    }
    val canUndo by viewModel.canUndo.collectAsState()
    val canRedo by viewModel.canRedo.collectAsState()
    val isExporting by viewModel.isExporting.collectAsState()
    val exportProgress by viewModel.exportProgress.collectAsState()
    val waveforms by viewModel.waveforms.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    // Full-video cutout (RVM): progress 0..1 while it runs, null when idle.
    var cutoutProgress by remember { androidx.compose.runtime.mutableStateOf<Float?>(null) }
    var cutoutJob by remember { androidx.compose.runtime.mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var cutoutLabel by remember { androidx.compose.runtime.mutableStateOf("Cutting out the person…") }
    // Video layer waiting for the user to agree to download the cutout model.
    var askModelDownload by remember { androidx.compose.runtime.mutableStateOf<com.example.model.TimelineClip?>(null) }

    // Runs the video cutout; downloads the model first when it is not on the phone yet.
    val runVideoCutout: (com.example.model.TimelineClip, Boolean) -> Unit = { target, needDownload ->
        cutoutProgress = 0f
        cutoutLabel = if (needDownload) "Downloading cutout model…" else "Cutting out the person…"
        cutoutJob = scope.launch {
            try {
                if (needDownload) {
                    withContext(Dispatchers.IO) {
                        com.example.engine.ModelDownloader.download(context) { p -> cutoutProgress = p }
                    }
                    cutoutLabel = "Cutting out the person…"
                    cutoutProgress = 0f
                }
                val r = withContext(Dispatchers.Default) {
                    com.example.engine.CutoutVideo.generate(context, target) { p -> cutoutProgress = p }
                }
                viewModel.beginAdjust()
                viewModel.updateClip(target.id) {
                    it.copy(
                        cutoutDir = r.dir, cutoutFps = r.fps,
                        cutoutStartMs = r.startMs, cutoutFrames = r.frames
                    )
                }
                cutoutProgress = null
                snackbarHostState.showSnackbar("Cutout done" + (if (r.summary.isNotEmpty()) " · " + r.summary else ""))
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Throwable) {
                cutoutProgress = null
                snackbarHostState.showSnackbar("Cutout failed: " + (e.message ?: e.javaClass.simpleName))
            } finally {
                cutoutProgress = null
                cutoutJob = null
            }
        }
    }
    // Runs the photo cutout (RVM only since build 237 — the ML Kit selfie fallback is gone);
    // downloads the model first when it is not on the phone yet.
    val runPhotoCutout: (com.example.model.TimelineClip, Boolean) -> Unit = { target, needDownload ->
        val srcUri = target.uri
        if (srcUri == null) {
            scope.launch { snackbarHostState.showSnackbar("Cutout failed: no image") }
        } else {
            cutoutProgress = 0f
            cutoutLabel = if (needDownload) "Downloading cutout model…" else "Cutting out the person…"
            cutoutJob = scope.launch {
                try {
                    if (needDownload) {
                        withContext(Dispatchers.IO) {
                            com.example.engine.ModelDownloader.download(context) { p -> cutoutProgress = p }
                        }
                        cutoutLabel = "Cutting out the person…"
                        cutoutProgress = 0f
                    }
                    val r = withContext(Dispatchers.Default) {
                        val src = com.example.engine.RvmEngine.loadPhoto(context, srcUri.toUri())
                            ?: error("Could not read the photo")
                        val out = com.example.engine.RvmEngine.matte(context, src)
                        Triple(com.example.engine.RvmEngine.savePng(context, out), out.width, out.height)
                    }
                    viewModel.beginAdjust()
                    viewModel.updateClip(target.id) {
                        it.copy(uri = r.first, mimeType = "image/png", name = target.name + " cutout", sourceAspect = r.second.toFloat() / r.third.toFloat())
                    }
                    cutoutProgress = null
                    snackbarHostState.showSnackbar("Cutout done")
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    cutoutProgress = null
                    snackbarHostState.showSnackbar("Cutout failed: " + (e.message ?: e.javaClass.simpleName))
                } finally {
                    cutoutProgress = null
                    cutoutJob = null
                }
            }
        }
    }
    askModelDownload?.let { pending ->
        com.example.ui.components.AppAlertDialog(
            onDismissRequest = { askModelDownload = null },
            containerColor = AmPanel,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(AmCornerCard),
            title = { Text("Download cutout model?") },
            text = { Text("Cutout needs a one-time download of about 14 MB. It is kept on your phone and works offline after that.") },
            confirmButton = {
                com.example.ui.components.DialogPrimaryButton(text = "Download", onClick = {
                    askModelDownload = null
                    if (pending.isImage) runPhotoCutout(pending, true) else runVideoCutout(pending, true)
                })
            },
            dismissButton = {
                com.example.ui.components.DialogSecondaryButton(text = "Not now", onClick = { askModelDownload = null })
            }
        )
    }
    val exportSettings by viewModel.exportSettings.collectAsState()
    // Size of the canvas frame in the preview: the export draws shapes / text at the same relative size.
    var previewFrameWidthPx by remember { mutableFloatStateOf(0f) }
    var previewDensity by remember { mutableFloatStateOf(1f) }
    // Text-layer boxes measured on the canvas, shared with CanvasArea (build 184): the
    // Transform panel's PositionPad snapper measures layers through the same map.
    val canvasTextSizes = remember { androidx.compose.runtime.mutableStateMapOf<String, androidx.compose.ui.geometry.Size>() }
    // Snap guide lines of the Transform panel's PositionPad (build 184): owned here,
    // drawn by CanvasArea next to its own drag guides; cleared on pad release / panel close.
    var transformSnapGuideX by remember { mutableStateOf<Float?>(null) }
    var transformSnapGuideY by remember { mutableStateOf<Float?>(null) }

    // Build 199 (A3): the snap switch is persisted in the editor preferences (the app's
    // SharedPreferences mechanism, like face_ai above); load it once into the
    // view-model, whose StateFlow the canvas + transform pad consult.
    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.setSnapEnabled(
            context.getSharedPreferences("editor", android.content.Context.MODE_PRIVATE)
                .getBoolean("snap_enabled", true)
        )
    }

    // Build 224: the native-timeline switch's persisted state (default ON).
    // Build 227: the initial value comes from the crash-loop breaker — if the
    // previous session died with the native surface up, this session starts
    // with the native timeline OFF (the toggle below shows this same state,
    // so it reflects the effective value; the saved preference is untouched).
    // (Build 228: the initial value is now read synchronously where the state is declared.)

    // ---- Face AI (MediaPipe Face Landmarker): blur that follows the face / eyes / nose / lips ----
    var faceProgress by remember { androidx.compose.runtime.mutableStateOf<Float?>(null) }
    var faceLabel by remember { androidx.compose.runtime.mutableStateOf("Finding the face…") }
    var faceJob by remember { androidx.compose.runtime.mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var askFaceAi by remember { androidx.compose.runtime.mutableStateOf<com.example.model.TimelineClip?>(null) }
    var faceRegion by remember {
        androidx.compose.runtime.mutableStateOf(
            com.example.engine.FaceRegion.fromName(
                context.getSharedPreferences("face_ai", android.content.Context.MODE_PRIVATE).getString("region", null)
            )
        )
    }
    var faceStrength by remember {
        androidx.compose.runtime.mutableStateOf(
            context.getSharedPreferences("face_ai", android.content.Context.MODE_PRIVATE).getFloat("strength", 0.5f)
        )
    }

    val requestFaceAi: (String?) -> Unit = req@{ id ->
        val clip = tracks.flatMap { it.clips }.find { it.id == id } ?: return@req
        snackbarHostState.currentSnackbarData?.dismiss()
        if (clip.type != LayerType.VIDEO || clip.isImage || clip.uri == null) {
            scope.launch { snackbarHostState.showSnackbar("Face AI works on video layers") }
        } else if (faceProgress != null) {
            scope.launch { snackbarHostState.showSnackbar("Face AI is already running") }
        } else {
            // Start with what this layer already has, so the dialog shows the current choice.
            if (clip.faceBlurDir != null) {
                faceRegion = com.example.engine.FaceRegion.fromName(clip.faceBlurRegion)
                faceStrength = clip.faceBlurStrength
            }
            askFaceAi = clip
        }
    }

    // Downloads the face model when it is missing, finds the face in every frame, saves the masks.
    val runFaceBlur: (com.example.model.TimelineClip, com.example.engine.FaceRegion, Float) -> Unit = { target, region, strength ->
        context.getSharedPreferences("face_ai", android.content.Context.MODE_PRIVATE)
            .edit().putString("region", region.name).putFloat("strength", strength).apply()
        faceProgress = 0f
        faceJob = scope.launch {
            try {
                if (!com.example.engine.FaceModelDownloader.isDownloaded(context)) {
                    faceLabel = "Downloading face model…"
                    withContext(Dispatchers.IO) {
                        com.example.engine.FaceModelDownloader.download(context) { p -> faceProgress = p }
                    }
                    faceProgress = 0f
                }
                faceLabel = "Finding the face…"
                val r = withContext(Dispatchers.Default) {
                    com.example.engine.FaceBlurVideo.generate(context, target, region) { p -> faceProgress = p }
                }
                viewModel.beginAdjust()
                viewModel.updateClip(target.id) {
                    it.copy(
                        faceBlurDir = r.dir, faceBlurFps = r.fps,
                        faceBlurStartMs = r.startMs, faceBlurFrames = r.frames,
                        faceBlurStrength = strength, faceBlurRegion = region.name
                    )
                }
                faceProgress = null
                val pct = (100f * r.framesWithFace / r.frames.coerceAtLeast(1)).toInt().coerceIn(0, 100)
                snackbarHostState.showSnackbar(
                    region.label + " blur done · face in $pct% of the frames · " + r.summary
                )
            } catch (e: kotlinx.coroutines.CancellationException) {
                faceProgress = null
                scope.launch { snackbarHostState.showSnackbar("Face AI cancelled") }
                throw e
            } catch (e: Throwable) {
                faceProgress = null
                snackbarHostState.showSnackbar("Face AI failed: " + (e.message ?: e.javaClass.simpleName))
            } finally {
                faceProgress = null
                faceJob = null
            }
        }
    }
    askFaceAi?.let { pending ->
        val modelReady = com.example.engine.FaceModelDownloader.isDownloaded(context)
        val hasBlur = pending.faceBlurDir != null
        com.example.ui.components.AppAlertDialog(
            onDismissRequest = { askFaceAi = null },
            containerColor = AmPanel,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(AmCornerCard),
            title = { Text("Face AI · Blur") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        if (modelReady) "The blur follows the face in every frame. Works offline."
                        else "Face AI needs a one-time download of the face model (" +
                            com.example.engine.FaceModelDownloader.APPROX_SIZE_TEXT +
                            "). It is kept on your phone and works offline after that.",
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("What to blur", fontSize = 12.sp, color = Color(0xFFA6A6A6))
                    com.example.engine.FaceRegion.values().forEach { r ->
                        androidx.compose.foundation.layout.Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { faceRegion = r }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.material3.RadioButton(selected = faceRegion == r, onClick = { faceRegion = r })
                            Text(r.label, fontSize = 14.sp)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Blur strength", fontSize = 12.sp, color = Color(0xFFA6A6A6))
                    listOf("Low" to 0.15f, "Medium" to 0.5f, "High" to 0.9f).forEach { (name, v) ->
                        androidx.compose.foundation.layout.Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { faceStrength = v }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.material3.RadioButton(
                                selected = kotlin.math.abs(faceStrength - v) < 0.2f &&
                                    listOf(0.15f, 0.5f, 0.9f).minByOrNull { kotlin.math.abs(it - faceStrength) } == v,
                                onClick = { faceStrength = v }
                            )
                            Text(name, fontSize = 14.sp)
                        }
                    }
                }
            },
            confirmButton = {
                com.example.ui.components.DialogPrimaryButton(
                    text = if (modelReady) "Process" else "Download & process",
                    onClick = {
                        askFaceAi = null
                        runFaceBlur(pending, faceRegion, faceStrength)
                    }
                )
            },
            dismissButton = {
                androidx.compose.foundation.layout.Row {
                    if (hasBlur) {
                        com.example.ui.components.DialogDangerButton(text = "Remove", onClick = {
                            askFaceAi = null
                            viewModel.beginAdjust()
                            viewModel.updateClip(pending.id) {
                                it.copy(faceBlurDir = null, faceBlurFps = 0f, faceBlurStartMs = 0L, faceBlurFrames = 0, faceBlurRegion = "")
                            }
                            scope.launch { snackbarHostState.showSnackbar("Face blur removed") }
                        })
                    }
                    com.example.ui.components.DialogSecondaryButton(text = "Cancel", onClick = { askFaceAi = null })
                }
            }
        )
    }

    // ---- Motion tracking: pick a layer, put a circle on the object, watch the layer follow live ----
    var trackPickFor by remember { mutableStateOf<String?>(null) } // video waiting for "which layer follows?"
    var trackSetup by remember { mutableStateOf<TrackSetupState?>(null) }
    var trackFollowRot by remember { mutableStateOf(false) } // the follower also turns with the object
    var trackFollowScale by remember { mutableStateOf(false) } // ... and zooms with it
    var trackCircle by remember { mutableStateOf(com.example.ui.components.TrackCircle()) }
    var trackRunning by remember { mutableStateOf(false) }
    var trackProgress by remember { mutableStateOf<Float?>(null) }
    var trackLive by remember { mutableStateOf<com.example.ui.components.TrackLive?>(null) }
    var trackJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    val trackStop = remember { java.util.concurrent.atomic.AtomicBoolean(false) }
    // Planar track (Mocha-style corner pin): the 4 corners of the surface, and what the tracker sees while it runs
    var planarQuad by remember { mutableStateOf(com.example.ui.components.PlanarQuad()) }
    var planarRunning by remember { mutableStateOf(false) }
    var planarLive by remember { mutableStateOf<com.example.ui.components.PlanarLive?>(null) }
    // Remove (clean patch over a flaw): the menu, the step (0 = corners, 1 = paint), what was painted, what the bar says
    var removeMenuFor by remember { mutableStateOf<String?>(null) }
    var removeStage by remember { mutableStateOf(0) }
    var removePaint by remember { mutableStateOf(com.example.ui.components.RemovePaint()) }
    var removeUseFrames by remember { mutableStateOf(true) }
    var removeLabel by remember { mutableStateOf<String?>(null) }
    var stabilizeMenuFor by remember { mutableStateOf<String?>(null) }
    var stabilizeStrength by remember { mutableStateOf(0.55f) }

    // Tool "Track" (video layer selected): first ask which layer should follow the object.
    val requestTrack: (String?) -> Unit = req@{ id ->
        if (trackRunning) {
            scope.launch { snackbarHostState.showSnackbar("A track is already running") }
            return@req
        }
        trackPickFor = id
    }

    // A follower layer was picked: show the circle over the canvas (the track starts at the playhead).
    val openTrackSetup: (String, String, String?, Boolean) -> Unit = openSetup@{ clipId, targetId, maskId, camera ->
        val video = tracks.flatMap { it.clips }.find { it.id == clipId } ?: return@openSetup
        val uri = video.uri ?: return@openSetup
        if (!video.isActiveAt(playheadState.value)) viewModel.seekTo(video.startMs)
        viewModel.pause()
        scope.launch {
            val a = withContext(Dispatchers.IO) { com.example.engine.MotionTrack.pictureAspect(context, uri) }
            trackCircle = com.example.ui.components.TrackCircle()
            trackSetup = TrackSetupState(video.id, if (a > 0f) a else video.sourceAspect, targetId, maskId, camera = camera)
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                if (camera) "Put the circle on the part that must stay in the center, then press Track"
                else if (maskId != null) "Put the circle on the object the mask sits on, then press Track"
                else "Put the circle on a part of the object, then press Track"
            )
        }
    }

    // "Track" button of the circle: follows the object from the playhead to the end of the layer.
    // The circle, the followed corners and the follower layer move live; Stop keeps what is done.
    val startTracking: () -> Unit = start@{
        val setup = trackSetup ?: return@start
        val all = tracks.flatMap { it.clips }
        val video = all.find { it.id == setup.clipId } ?: return@start
        val target = all.find { it.id == setup.targetId }
        if (target == null) {
            trackSetup = null
            scope.launch { snackbarHostState.showSnackbar("The layer that should follow is gone") }
            return@start
        }
        val fw = previewFrameWidthPx
        if (fw <= 0f) return@start
        val fh = fw / selectedAspectRatio.ratioFloat
        val t = playheadState.value
        if (!video.isActiveAt(t)) {
            scope.launch { snackbarHostState.showSnackbar("Move the playhead onto the video layer") }
            return@start
        }
        val placement = com.example.model.VideoPlacement(video.at(t), setup.aspect, fw, fh)
        val c = trackCircle
        val p = placement.fromCanvas(c.cx * fw, c.cy * fh)
        if (p.x < 0f || p.x > 1f || p.y < 0f || p.y > 1f) {
            scope.launch { snackbarHostState.showSnackbar("Put the circle on the video picture") }
            return@start
        }
        val rNorm = (c.r * fw) / placement.pixelsPerPictureWidth
        val followRot = trackFollowRot
        val followScale = trackFollowScale
        val maskId = setup.maskId
        val isCamera = setup.camera
        val oldMasks = video.masks
        // camera track: the video moves the other way (point stays in the middle); otherwise a layer follows the object
        fun followOf(res: com.example.model.TrackResult): com.example.model.TrackFollow? =
            if (isCamera) com.example.model.MotionTrackApply.cameraFollow(video, res, fw, fh)
            else com.example.model.MotionTrackApply.follow(video, res, fw, fh, followRot, followScale)
        // a mask of the video itself follows the object (Mocha-style); a layer follows it with a position track
        fun withMaskTrack(res: com.example.model.TrackResult): List<com.example.model.ClipMask> {
            val mt = com.example.model.MaskTrack.from(res, followRot, followScale)
            return oldMasks.map { if (it.id == maskId) it.copy(track = mt) else it }
        }
        val startSrc = com.example.engine.CutoutMasks.sourceMs(video, t)
        viewModel.pause()
        viewModel.beginAdjust() // one undo step for the whole track
        trackSetup = null
        trackStop.set(false)
        trackLive = null
        trackProgress = 0f
        trackRunning = true
        trackJob = scope.launch {
            var lastHeavy = 0L
            var done = false
            try {
                val r = com.example.engine.MotionTrack.run(
                    context, video, startSrc, p.x, p.y, rNorm,
                    onProgress = { pr -> trackProgress = pr },
                    onLive = { lf ->
                        // circle + corners on the canvas, in the video's own (possibly moving) place
                        val tl = com.example.model.MotionTrackApply.timelineMsAt(video, lf.srcMs)
                        val pl = com.example.model.VideoPlacement(video.at(tl), lf.aspect, fw, fh)
                        val cp = pl.toCanvas(lf.u, lf.v)
                        // camera track: the video is moved so the point sits in the middle, the circle goes with it
                        val shX = if (isCamera) fw / 2f - cp.x else 0f
                        val shY = if (isCamera) fh / 2f - cp.y else 0f
                        val pts = FloatArray(lf.pts.size)
                        var i = 0
                        while (i + 1 < pts.size) {
                            val q = pl.toCanvas(lf.pts[i], lf.pts[i + 1])
                            pts[i] = (q.x + shX) / fw
                            pts[i + 1] = (q.y + shY) / fh
                            i += 2
                        }
                        trackLive = com.example.ui.components.TrackLive(
                            (cp.x + shX) / fw, (cp.y + shY) / fh, lf.rNorm * pl.pixelsPerPictureWidth / fw, pts
                        )
                        // the follower layer and the playhead move along (a few times a second)
                        val now = android.os.SystemClock.uptimeMillis()
                        if (now - lastHeavy >= 120L) {
                            lastHeavy = now
                            val part = com.example.model.TrackResult(video.id, lf.samples.toList(), lf.aspect)
                            val fol = if (maskId != null) null else followOf(part)
                            val liveMasks = if (maskId != null) withMaskTrack(part) else null
                            scope.launch {
                                if (liveMasks != null) viewModel.setClipMasks(video.id, liveMasks)
                                if (fol != null) {
                                    viewModel.setTrackFollow(target.id, fol, undoStep = false)
                                    // keep the layer on screen as long as the object is followed (the video keeps its length)
                                    val need = fol.timesMs.last() - target.startMs
                                    if (!isCamera && need > target.durationMs) viewModel.setOverlayDurationMs(target.id, need)
                                }
                                viewModel.seekTo(tl)
                            }
                        }
                    },
                    shouldStop = { trackStop.get() }
                )
                val fol = if (maskId != null) null else followOf(r)
                if (if (maskId != null) r.samples.isEmpty() else fol == null) {
                    scope.launch { snackbarHostState.showSnackbar("Nothing could be tracked") }
                } else {
                    if (maskId != null) {
                        viewModel.setClipMasks(video.id, withMaskTrack(r))
                    } else if (fol != null) {
                        viewModel.setTrackFollow(target.id, fol, undoStep = false)
                        val need = fol.timesMs.last() - target.startMs
                        if (!isCamera && need > target.durationMs) viewModel.setOverlayDurationMs(target.id, need)
                    }
                    done = true
                    val lost = r.lostAtSrcMs
                    val msg = if (lost != null) {
                        "Lost the object after " +
                            String.format(java.util.Locale.US, "%.1f", (lost - startSrc) / 1000f) +
                            " s. The " + (if (maskId != null) "mask" else "layer") + " follows up to there."
                    } else if (trackStop.get()) "Stopped. The " + (if (maskId != null) "mask" else "layer") + " follows the part tracked so far."
                    else {
                        val lastSrc = r.samples.last().srcMs
                        val endSrc = video.trimStartMs + video.sourceOffsetMs(video.durationMs)
                        val secs = String.format(java.util.Locale.US, "%.1f", (lastSrc - startSrc) / 1000f)
                        val total = String.format(java.util.Locale.US, "%.1f", (endSrc - startSrc) / 1000f)
                        if (endSrc - lastSrc > 700L) "Video reading stopped early: tracked $secs s of $total s."
                        else "Done. Tracked $secs s of $total s."
                    }
                    scope.launch { snackbarHostState.showSnackbar(msg) }
                }
                viewModel.seekTo(t)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                scope.launch { snackbarHostState.showSnackbar("Tracking failed: " + (e.message ?: e.javaClass.simpleName)) }
            } finally {
                if (!done) {
                    if (maskId != null) {
                        viewModel.setClipMasks(video.id, oldMasks)
                    } else {
                        viewModel.setTrackFollow(target.id, target.trackFollow, undoStep = false)
                        if (!isCamera) viewModel.setOverlayDurationMs(target.id, target.durationMs)
                    }
                }
                trackRunning = false
                trackProgress = null
                trackLive = null
                trackJob = null
            }
        }
    }

    // "Pin" was picked: show the 4 corners over the canvas (the planar track starts at the playhead).
    val openPlanarSetup: (String, String) -> Unit = openPlanar@{ clipId, targetId ->
        val video = tracks.flatMap { it.clips }.find { it.id == clipId } ?: return@openPlanar
        val uri = video.uri ?: return@openPlanar
        if (!com.example.engine.PlanarTrack.isAvailable) {
            scope.launch { snackbarHostState.showSnackbar("The native engine is not available on this phone") }
            return@openPlanar
        }
        if (!video.isActiveAt(playheadState.value)) viewModel.seekTo(video.startMs)
        viewModel.pause()
        scope.launch {
            val a = withContext(Dispatchers.IO) { com.example.engine.MotionTrack.pictureAspect(context, uri) }
            planarQuad = com.example.ui.components.PlanarQuad()
            trackSetup = TrackSetupState(video.id, if (a > 0f) a else video.sourceAspect, targetId, null, planar = true)
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar("Drag the 4 corners onto a flat surface (screen, poster, wall), then press Track")
        }
    }

    // "Track" button of the 4 corners: follows the surface (perspective included) from the playhead to the end of the layer.
    // The corners, the followed points and the pinned layer move live; Stop keeps what is done.
    val startPlanarTracking: () -> Unit = startPlanar@{
        val setup = trackSetup ?: return@startPlanar
        val all = tracks.flatMap { it.clips }
        val video = all.find { it.id == setup.clipId } ?: return@startPlanar
        val target = all.find { it.id == setup.targetId }
        if (target == null) {
            trackSetup = null
            scope.launch { snackbarHostState.showSnackbar("The layer to pin is gone") }
            return@startPlanar
        }
        val fw = previewFrameWidthPx
        if (fw <= 0f) return@startPlanar
        val fh = fw / selectedAspectRatio.ratioFloat
        val t = playheadState.value
        if (!video.isActiveAt(t)) {
            scope.launch { snackbarHostState.showSnackbar("Move the playhead onto the video layer") }
            return@startPlanar
        }
        // the 4 corners: canvas frame -> the video's own picture (0..1)
        val placement = com.example.model.VideoPlacement(video.at(t), setup.aspect, fw, fh)
        val quadUv = FloatArray(8)
        for (i in 0 until 4) {
            val o = planarQuad.c[i]
            val p = placement.fromCanvas(o.x * fw, o.y * fh)
            if (p.x < 0f || p.x > 1f || p.y < 0f || p.y > 1f) {
                scope.launch { snackbarHostState.showSnackbar("Put all 4 corners on the video picture") }
                return@startPlanar
            }
            quadUv[2 * i] = p.x
            quadUv[2 * i + 1] = p.y
        }
        val startSrc = com.example.engine.CutoutMasks.sourceMs(video, t)
        viewModel.pause()
        viewModel.beginAdjust() // one undo step for the whole track
        trackSetup = null
        trackStop.set(false)
        planarLive = null
        trackProgress = 0f
        trackRunning = true
        planarRunning = true
        trackJob = scope.launch {
            var lastHeavy = 0L
            var done = false
            try {
                val r = com.example.engine.PlanarTrack.run(
                    context, video, startSrc, quadUv,
                    onProgress = { pr -> trackProgress = pr },
                    onLive = { lf ->
                        // corners + followed points on the canvas, in the video's own (possibly moving) place
                        val tl = com.example.model.MotionTrackApply.timelineMsAt(video, lf.srcMs)
                        val pl = com.example.model.VideoPlacement(video.at(tl), lf.aspect, fw, fh)
                        val qc = FloatArray(8)
                        for (i in 0 until 4) {
                            val q = pl.toCanvas(lf.quad[2 * i], lf.quad[2 * i + 1])
                            qc[2 * i] = q.x / fw
                            qc[2 * i + 1] = q.y / fh
                        }
                        val pts = FloatArray(lf.pts.size)
                        var i = 0
                        while (i + 1 < pts.size) {
                            val q = pl.toCanvas(lf.pts[i], lf.pts[i + 1])
                            pts[i] = q.x / fw
                            pts[i + 1] = q.y / fh
                            i += 2
                        }
                        planarLive = com.example.ui.components.PlanarLive(qc, pts)
                        // the pinned layer and the playhead move along (a few times a second)
                        val now = android.os.SystemClock.uptimeMillis()
                        if (now - lastHeavy >= 120L) {
                            lastHeavy = now
                            val part = com.example.model.PlanarResult(video.id, lf.samples.toList(), lf.aspect)
                            val pin = com.example.model.CornerPinApply.from(video, part)
                            scope.launch {
                                if (pin != null) {
                                    viewModel.setCornerPin(target.id, pin, undoStep = false)
                                    val need = pin.timesMs.last() - target.startMs
                                    if (need > target.durationMs) viewModel.setOverlayDurationMs(target.id, need)
                                }
                                viewModel.seekTo(tl)
                            }
                        }
                    },
                    shouldStop = { trackStop.get() }
                )
                val pin = com.example.model.CornerPinApply.from(video, r)
                if (pin == null) {
                    scope.launch { snackbarHostState.showSnackbar("Nothing could be tracked") }
                } else {
                    viewModel.setCornerPin(target.id, pin, undoStep = false)
                    val need = pin.timesMs.last() - target.startMs
                    if (need > target.durationMs) viewModel.setOverlayDurationMs(target.id, need)
                    done = true
                    val lost = r.lostAtSrcMs
                    val msg = if (lost != null) {
                        "Lost the surface after " + String.format(java.util.Locale.US, "%.1f", (lost - startSrc) / 1000f) +
                            " s. The layer is pinned up to there."
                    } else if (trackStop.get()) "Stopped. The layer is pinned for the part tracked so far."
                    else {
                        val lastSrc = r.samples.last().srcMs
                        val secs = String.format(java.util.Locale.US, "%.1f", (lastSrc - startSrc) / 1000f)
                        "Done. Pinned for $secs s."
                    }
                    scope.launch { snackbarHostState.showSnackbar(msg) }
                }
                viewModel.seekTo(t)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                scope.launch { snackbarHostState.showSnackbar("Tracking failed: " + (e.message ?: e.javaClass.simpleName)) }
            } finally {
                if (!done) {
                    viewModel.setCornerPin(target.id, target.cornerPin, undoStep = false)
                    viewModel.setOverlayDurationMs(target.id, target.durationMs)
                }
                trackRunning = false
                planarRunning = false
                trackProgress = null
                planarLive = null
                trackJob = null
            }
        }
    }


    // Tool "Remove" (video layer selected): menu first (start / redo / take away).
    val requestRemove: (String?) -> Unit = req@{ id ->
        if (id == null) return@req
        if (trackRunning) {
            scope.launch { snackbarHostState.showSnackbar("A track is already running") }
            return@req
        }
        removeMenuFor = id
    }

    // "Start" of the Remove menu: the 4 corners over the canvas first, then the painting (the track starts at the playhead).
    val openRemoveSetup: (String) -> Unit = openRm@{ clipId ->
        val video = tracks.flatMap { it.clips }.find { it.id == clipId } ?: return@openRm
        val uri = video.uri ?: return@openRm
        if (!com.example.engine.RemoveBuilder.isAvailable) {
            scope.launch { snackbarHostState.showSnackbar("The native engine is not available on this phone") }
            return@openRm
        }
        if (!video.isActiveAt(playheadState.value)) viewModel.seekTo(video.startMs)
        viewModel.pause()
        scope.launch {
            val a = withContext(Dispatchers.IO) { com.example.engine.MotionTrack.pictureAspect(context, uri) }
            planarQuad = com.example.ui.components.PlanarQuad()
            removePaint = com.example.ui.components.RemovePaint()
            removeStage = 0
            trackSetup = TrackSetupState(video.id, if (a > 0f) a else video.sourceAspect, video.id, null, planar = true, remove = true)
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar("Drag the 4 corners onto the flat surface around the flaw, then press Next")
        }
    }

    // "Remove" button of the painting step: follows the surface, makes the clean patch, puts it on the layer.
    val startRemove: () -> Unit = startRm@{
        val setup = trackSetup ?: return@startRm
        val video = tracks.flatMap { it.clips }.find { it.id == setup.clipId } ?: return@startRm
        val fw = previewFrameWidthPx
        if (fw <= 0f) return@startRm
        val fh = fw / selectedAspectRatio.ratioFloat
        val t = playheadState.value
        if (!video.isActiveAt(t)) {
            scope.launch { snackbarHostState.showSnackbar("Move the playhead onto the video layer") }
            return@startRm
        }
        val paint = removePaint
        if (paint.isEmpty) {
            scope.launch { snackbarHostState.showSnackbar("Paint over the thing you want to remove") }
            return@startRm
        }
        val placement = com.example.model.VideoPlacement(video.at(t), setup.aspect, fw, fh)
        val quadUv = FloatArray(8)
        for (i in 0 until 4) {
            val o = planarQuad.c[i]
            val p = placement.fromCanvas(o.x * fw, o.y * fh)
            if (p.x < 0f || p.x > 1f || p.y < 0f || p.y > 1f) {
                scope.launch { snackbarHostState.showSnackbar("Put all 4 corners on the video picture") }
                return@startRm
            }
            quadUv[2 * i] = p.x
            quadUv[2 * i + 1] = p.y
        }
        // The painted area on the video's own picture (a small grey picture, 255 = remove).
        val asp = if (setup.aspect > 0.01f) setup.aspect else 16f / 9f
        val side = com.example.engine.RemoveBuilder.MASK_SIDE
        val mw = if (asp >= 1f) side else maxOf(8, Math.round(side * asp))
        val mh = if (asp >= 1f) maxOf(8, Math.round(side / asp)) else side
        val bmp = android.graphics.Bitmap.createBitmap(mw, mh, android.graphics.Bitmap.Config.ARGB_8888)
        val cv = android.graphics.Canvas(bmp)
        val c0 = placement.fromCanvas(fw / 2f, fh / 2f)
        val c1 = placement.fromCanvas(fw / 2f + paint.brush * fw, fh / 2f)
        val rad = Math.hypot(((c1.x - c0.x) * mw).toDouble(), ((c1.y - c0.y) * mh).toDouble()).toFloat().coerceAtLeast(2f)
        val fillPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.WHITE
            isAntiAlias = true
            style = android.graphics.Paint.Style.FILL
        }
        val strokePaint = android.graphics.Paint().apply {
            color = android.graphics.Color.WHITE
            isAntiAlias = true
            style = android.graphics.Paint.Style.STROKE
            strokeCap = android.graphics.Paint.Cap.ROUND
            strokeJoin = android.graphics.Paint.Join.ROUND
            strokeWidth = 2f * rad
        }
        for (s in paint.strokes) {
            val pts = s.map { placement.fromCanvas(it.x * fw, it.y * fh) }
            if (pts.isEmpty()) continue
            if (pts.size == 1) {
                cv.drawCircle(pts[0].x * mw, pts[0].y * mh, rad, fillPaint)
            } else {
                val path = android.graphics.Path()
                path.moveTo(pts[0].x * mw, pts[0].y * mh)
                for (i in 1 until pts.size) path.lineTo(pts[i].x * mw, pts[i].y * mh)
                cv.drawPath(path, strokePaint)
            }
        }
        val px = IntArray(mw * mh)
        bmp.getPixels(px, 0, mw, 0, 0, mw, mh)
        bmp.recycle()
        val mask = ByteArray(mw * mh) { ((px[it] ushr 24) and 0xFF).toByte() }

        val startSrc = com.example.engine.CutoutMasks.sourceMs(video, t)
        val useFrames = removeUseFrames
        viewModel.pause()
        viewModel.beginAdjust() // one undo step for the whole job
        trackSetup = null
        trackStop.set(false)
        planarLive = null
        trackProgress = 0f
        trackRunning = true
        planarRunning = true
        removeLabel = "Tracking the surface…"
        trackJob = scope.launch {
            var lastSeek = 0L
            try {
                val rm = com.example.engine.RemoveBuilder.run(
                    context, video, startSrc, quadUv, mask, mw, mh, useFrames,
                    onProgress = { pr, label ->
                        trackProgress = pr
                        removeLabel = label
                    },
                    onLive = { lf ->
                        val tl = com.example.model.MotionTrackApply.timelineMsAt(video, lf.srcMs)
                        val pl = com.example.model.VideoPlacement(video.at(tl), lf.aspect, fw, fh)
                        val qc = FloatArray(8)
                        for (i in 0 until 4) {
                            val q = pl.toCanvas(lf.quad[2 * i], lf.quad[2 * i + 1])
                            qc[2 * i] = q.x / fw
                            qc[2 * i + 1] = q.y / fh
                        }
                        val pts = FloatArray(lf.pts.size)
                        var i = 0
                        while (i + 1 < pts.size) {
                            val q = pl.toCanvas(lf.pts[i], lf.pts[i + 1])
                            pts[i] = q.x / fw
                            pts[i + 1] = q.y / fh
                            i += 2
                        }
                        planarLive = com.example.ui.components.PlanarLive(qc, pts)
                        val now = android.os.SystemClock.uptimeMillis()
                        if (now - lastSeek >= 120L) {
                            lastSeek = now
                            scope.launch { viewModel.seekTo(tl) }
                        }
                    },
                    shouldStop = { trackStop.get() }
                )
                viewModel.setPlanarRemove(video.id, rm, undoStep = false)
                val secs = String.format(java.util.Locale.US, "%.1f", (rm.lastMs - rm.firstMs) / 1000f)
                val msg = if (trackStop.get()) "Stopped. The patch covers the $secs s tracked so far."
                else "Done. The patch covers $secs s."
                scope.launch { snackbarHostState.showSnackbar(msg) }
                viewModel.seekTo(t)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                scope.launch { snackbarHostState.showSnackbar("Remove failed: " + (e.message ?: e.javaClass.simpleName)) }
            } finally {
                trackRunning = false
                planarRunning = false
                trackProgress = null
                planarLive = null
                trackJob = null
                removeLabel = null
            }
        }
    }

    removeMenuFor?.let { id ->
        val hasPatch = tracks.flatMap { it.clips }.firstOrNull { it.id == id }?.planarRemove != null
        com.example.ui.components.AppAlertDialog(
            onDismissRequest = { removeMenuFor = null },
            containerColor = AmPanel,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(AmCornerCard),
            title = { Text("Remove") },
            text = {
                Text(
                    if (hasPatch) "A clean patch covers a flaw on this layer. Make it again, or take it away."
                    else "Covers a mark, wire, text or dust on a flat surface (wall, table, poster, screen) with a clean patch that follows the camera. Not for people, moving things or bent surfaces."
                )
            },
            confirmButton = {
                com.example.ui.components.DialogPrimaryButton(
                    text = if (hasPatch) "Redo" else "Start",
                    onClick = {
                        removeMenuFor = null
                        openRemoveSetup(id)
                    }
                )
            },
            dismissButton = {
                androidx.compose.foundation.layout.Row(
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                ) {
                    if (hasPatch) {
                        com.example.ui.components.DialogDangerButton(text = "Take away", onClick = {
                            removeMenuFor = null
                            viewModel.setPlanarRemove(id, null)
                            scope.launch { snackbarHostState.showSnackbar("Remove taken away") }
                        })
                    }
                    com.example.ui.components.DialogSecondaryButton(text = "Close", onClick = { removeMenuFor = null })
                }
            }
        )
    }


    // Tool "Stabilize" (video layer selected): menu, then the 4 corners of the thing that should stay still, then track.
    val requestStabilize: (String?) -> Unit = req@{ id ->
        if (id == null) return@req
        if (trackRunning) {
            scope.launch { snackbarHostState.showSnackbar("A track is already running") }
            return@req
        }
        stabilizeMenuFor = id
    }

    val openStabilizeSetup: (String) -> Unit = openSt@{ clipId ->
        val video = tracks.flatMap { it.clips }.find { it.id == clipId } ?: return@openSt
        val uri = video.uri ?: return@openSt
        if (!com.example.engine.PlanarTrack.isAvailable) {
            scope.launch { snackbarHostState.showSnackbar("The native engine is not available on this phone") }
            return@openSt
        }
        if (!video.isActiveAt(playheadState.value)) viewModel.seekTo(video.startMs)
        viewModel.pause()
        scope.launch {
            val a = withContext(Dispatchers.IO) { com.example.engine.MotionTrack.pictureAspect(context, uri) }
            planarQuad = com.example.ui.components.PlanarQuad()
            trackSetup = TrackSetupState(video.id, if (a > 0f) a else video.sourceAspect, video.id, null, planar = true, stabilize = true)
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar("Drag the 4 corners onto a flat part that should stay still, then press Stabilize")
        }
    }

    /** Tracks and builds the stabilize. [strength] null = Lock surface (the marked 4 corners), else Auto (whole picture, smoothed). */
    val runStabilize: (com.example.model.TimelineClip, FloatArray, Float?, Long) -> Unit = runSt@{ video, quadUv, strength, t ->
        val fw = previewFrameWidthPx
        if (fw <= 0f) return@runSt
        val fh = fw / selectedAspectRatio.ratioFloat
        val startSrc = com.example.engine.CutoutMasks.sourceMs(video, t)
        viewModel.pause()
        viewModel.beginAdjust()
        trackSetup = null
        trackStop.set(false)
        planarLive = null
        trackProgress = 0f
        trackRunning = true
        planarRunning = true
        removeLabel = if (strength == null) "Tracking the surface…" else "Following the camera…"
        trackJob = scope.launch {
            var lastSeek = 0L
            try {
                val pin = com.example.engine.StabilizeBuilder.run(
                    context, video, startSrc, quadUv,
                    onProgress = { pr -> trackProgress = pr },
                    onLive = { lf ->
                        val tl = com.example.model.MotionTrackApply.timelineMsAt(video, lf.srcMs)
                        val pl = com.example.model.VideoPlacement(video.at(tl), lf.aspect, fw, fh)
                        val qc = FloatArray(8)
                        for (i in 0 until 4) {
                            val q = pl.toCanvas(lf.quad[2 * i], lf.quad[2 * i + 1])
                            qc[2 * i] = q.x / fw
                            qc[2 * i + 1] = q.y / fh
                        }
                        val pts = FloatArray(lf.pts.size)
                        var i = 0
                        while (i + 1 < pts.size) {
                            val q = pl.toCanvas(lf.pts[i], lf.pts[i + 1])
                            pts[i] = q.x / fw
                            pts[i + 1] = q.y / fh
                            i += 2
                        }
                        planarLive = com.example.ui.components.PlanarLive(qc, pts)
                        val now = android.os.SystemClock.uptimeMillis()
                        if (now - lastSeek >= 120L) {
                            lastSeek = now
                            scope.launch { viewModel.seekTo(tl) }
                        }
                    },
                    shouldStop = { trackStop.get() },
                    smoothStrength = strength
                )
                viewModel.setCornerPin(video.id, pin, undoStep = false)
                val secs = String.format(java.util.Locale.US, "%.1f", (pin.timesMs.last() - pin.timesMs.first()) / 1000f)
                scope.launch { snackbarHostState.showSnackbar((if (strength == null) "Done. Stabilized $secs s (the picture is zoomed a little to hide the edges)." else "Done. Shake removed from $secs s (the picture is zoomed a little to hide the edges).")) }
                viewModel.seekTo(t)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                scope.launch { snackbarHostState.showSnackbar("Stabilize failed: " + (e.message ?: e.javaClass.simpleName)) }
            } finally {
                trackRunning = false
                planarRunning = false
                trackProgress = null
                planarLive = null
                trackJob = null
                removeLabel = null
            }
        }
    }

    val startStabilize: () -> Unit = startSt@{
        val setup = trackSetup ?: return@startSt
        val video = tracks.flatMap { it.clips }.find { it.id == setup.clipId } ?: return@startSt
        val fw = previewFrameWidthPx
        if (fw <= 0f) return@startSt
        val fh = fw / selectedAspectRatio.ratioFloat
        val t = playheadState.value
        if (!video.isActiveAt(t)) {
            scope.launch { snackbarHostState.showSnackbar("Move the playhead onto the video layer") }
            return@startSt
        }
        val placement = com.example.model.VideoPlacement(video.at(t), setup.aspect, fw, fh)
        val quadUv = FloatArray(8)
        for (i in 0 until 4) {
            val o = planarQuad.c[i]
            val p = placement.fromCanvas(o.x * fw, o.y * fh)
            if (p.x < 0f || p.x > 1f || p.y < 0f || p.y > 1f) {
                scope.launch { snackbarHostState.showSnackbar("Put all 4 corners on the video picture") }
                return@startSt
            }
            quadUv[2 * i] = p.x
            quadUv[2 * i + 1] = p.y
        }
        runStabilize(video, quadUv, null, t)
    }

    /** Auto stabilize: no points. The whole picture is followed from the start of the layer and the shake is smoothed away. */
    val startAutoStabilize: (String) -> Unit = startAuto@{ clipId ->
        val video = tracks.flatMap { it.clips }.find { it.id == clipId } ?: return@startAuto
        if (video.uri == null) return@startAuto
        if (!com.example.engine.PlanarTrack.isAvailable) {
            scope.launch { snackbarHostState.showSnackbar("The native engine is not available on this phone") }
            return@startAuto
        }
        runStabilize(video, com.example.engine.StabilizeBuilder.FULL_FRAME_QUAD, stabilizeStrength, video.startMs)
    }

    /** Video Reverse: pre-renders the layer backwards, then swaps the layer to the new file (no sound). */
    val startVideoReverse: (String) -> Unit = startRv@{ clipId ->
        val video = tracks.flatMap { it.clips }.find { it.id == clipId } ?: return@startRv
        if (video.type != LayerType.VIDEO || video.isImage || video.uri == null) return@startRv
        if (trackRunning) return@startRv
        if (video.cutoutDir != null || video.faceBlurDir != null || video.cornerPin != null || video.planarRemove != null) {
            // Build 201 (audit S-2): the old text instructed the OPPOSITE of
            // the remedy — reversing is what is blocked here; the fix is to
            // remove the existing effect first, then reverse.
            scope.launch { snackbarHostState.showSnackbar("Remove the Cutout / Face AI / Remove / Pin effect from this layer first, then reverse") }
            return@startRv
        }
        if (!com.example.engine.DecoderPool.isAvailable) {
            scope.launch { snackbarHostState.showSnackbar("The native engine is not available on this phone") }
            return@startRv
        }
        viewModel.pause()
        viewModel.beginAdjust()
        trackStop.set(false)
        trackProgress = 0f
        trackRunning = true
        removeLabel = "Reversing the video…"
        trackJob = scope.launch {
            try {
                val res = com.example.engine.VideoReverse.render(
                    context, video,
                    onProgress = { trackProgress = it },
                    shouldStop = { trackStop.get() }
                )
                viewModel.applyBakedSlowMo(video.id, android.net.Uri.fromFile(res.file).toString(), res.durationMs)
                snackbarHostState.showSnackbar("Done. The video is reversed (the new copy has no sound).")
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: com.example.engine.VideoReverse.Stopped) {
                snackbarHostState.showSnackbar("Stopped")
            } catch (e: Throwable) {
                snackbarHostState.showSnackbar("Reverse failed: ${e.message ?: "unknown error"}")
            } finally {
                trackRunning = false
                trackProgress = null
                trackJob = null
                removeLabel = null
            }
        }
    }

    /** Audio Reverse: decodes the part the layer plays, turns it around, saves a new WAV and swaps the layer to it. */
    val startAudioReverse: (String) -> Unit = startAr@{ clipId ->
        val audio = tracks.flatMap { it.clips }.find { it.id == clipId } ?: return@startAr
        if (audio.type != LayerType.AUDIO || audio.uri == null) return@startAr
        if (trackRunning) return@startAr
        viewModel.pause()
        viewModel.beginAdjust()
        trackStop.set(false)
        trackProgress = 0f
        trackRunning = true
        removeLabel = "Reversing the sound…"
        trackJob = scope.launch {
            try {
                val res = com.example.engine.AudioReverse.render(
                    context, audio,
                    onProgress = { trackProgress = it },
                    shouldStop = { trackStop.get() }
                )
                val newUri = android.net.Uri.fromFile(res.file).toString()
                viewModel.applyBakedAudioReverse(audio.id, newUri, res.durationMs)
                viewModel.requestWaveform(context, newUri, res.durationMs)
                snackbarHostState.showSnackbar("Done. The sound is reversed.")
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: com.example.engine.AudioReverse.Stopped) {
                snackbarHostState.showSnackbar("Stopped")
            } catch (e: Throwable) {
                snackbarHostState.showSnackbar("Reverse failed: ${e.message ?: "unknown error"}")
            } finally {
                trackRunning = false
                trackProgress = null
                trackJob = null
                removeLabel = null
            }
        }
    }

    /**
     * Detect beats (build 193): decodes exactly the source window the audio layer plays, runs the
     * spectral-flux detector over it, maps the beats back through the layer's trim + speed law
     * ([com.example.model.BeatDetect.timelineMsForSourceOffsets] — the inverse of sourceOffsetMs,
     * so a speed ramp is handled exactly, not by an average) and merges them into the beat marks.
     * Hand-placed marks are never removed (the merge dedupes against them). Same long-operation
     * surface as Audio Reverse: progress, a Stop button, a result snackbar, failures spoken.
     */
    val startBeatDetect: (String) -> Unit = startBd@{ clipId ->
        val audio = tracks.flatMap { it.clips }.find { it.id == clipId } ?: return@startBd
        val uri = audio.uri
        if (audio.type != LayerType.AUDIO || uri == null) return@startBd
        if (trackRunning) return@startBd
        val spanMs = audio.sourceOffsetMs(audio.durationMs)
        if (spanMs <= 0L) {
            scope.launch { snackbarHostState.showSnackbar("This layer has no sound to scan") }
            return@startBd
        }
        if (spanMs > com.example.engine.AudioBeatDecode.MAX_SPAN_MS) {
            scope.launch {
                snackbarHostState.showSnackbar("This layer's sound is too long to scan for beats (over 10 minutes)")
            }
            return@startBd
        }
        viewModel.pause()
        trackStop.set(false)
        trackProgress = 0f
        trackRunning = true
        removeLabel = "Detecting beats…"
        trackJob = scope.launch {
            try {
                val pcm = com.example.engine.AudioBeatDecode.decodeWindow(
                    context, uri, audio.trimStartMs, spanMs,
                    onProgress = { trackProgress = it * 0.9f },
                    shouldStop = { trackStop.get() }
                )
                trackProgress = 0.95f
                val (found, added) = withContext(Dispatchers.Default) {
                    val result = com.example.model.BeatDetect.detect(pcm.samples, pcm.sampleRate)
                    val rel = com.example.model.BeatDetect.timelineMsForSourceOffsets(audio, result.beatsMs)
                    val timeline = rel.map { (audio.startMs + it).coerceIn(audio.startMs, audio.endMs) }
                    result to viewModel.addDetectedBeatMarks(timeline)
                }
                val bpm = found.bpm
                snackbarHostState.showSnackbar(
                    when {
                        found.beatsMs.isEmpty() -> "No beats found in this layer"
                        added == 0 -> "Found ${found.beatsMs.size} beats — every one is already marked"
                        bpm != null -> {
                            val bpmText = if (bpm % 1.0 == 0.0) bpm.toInt().toString() else bpm.toString()
                            "Found ${found.beatsMs.size} beats · about $bpmText BPM · $added new marks added"
                        }
                        else -> "Found ${found.beatsMs.size} beats · $added new marks added"
                    }
                )
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: com.example.engine.AudioBeatDecode.Stopped) {
                snackbarHostState.showSnackbar("Stopped")
            } catch (e: Throwable) {
                snackbarHostState.showSnackbar("Beat detection failed: ${e.message ?: "unknown error"}")
            } finally {
                trackRunning = false
                trackProgress = null
                trackJob = null
                removeLabel = null
            }
        }
    }

    var renameTargetId by remember { mutableStateOf<String?>(null) }
    // Build 199 (A2): the layer whose colour-label picker is open.
    var labelTargetId by remember { mutableStateOf<String?>(null) }
    /** "Save as Template" (Templates v2): the Group layer waiting for its template name. */
    var saveTemplateGroupId by remember { mutableStateOf<String?>(null) }
    /** The person's own template library (filesDir/templates, next to the projects). */
    val userTemplateStore = remember { com.example.engine.UserTemplateStore(context) }

    /** Freeze frame: the picture of the video layer at the playhead becomes a 2 s photo layer; the video goes on after it. */
    val startFreezeFrame: (String) -> Unit = startFz@{ clipId ->
        val video = tracks.flatMap { it.clips }.find { it.id == clipId } ?: return@startFz
        val srcUri = video.uri
        if (video.type != LayerType.VIDEO || video.isImage || srcUri == null) return@startFz
        val t = playheadState.value
        if (!video.isActiveAt(t)) {
            scope.launch { snackbarHostState.showSnackbar("Move the playhead onto the video first") }
            return@startFz
        }
        val srcUs = (video.trimStartMs + video.sourceOffsetMs(t - video.startMs)) * 1000L
        scope.launch {
            val saved = withContext(Dispatchers.IO) {
                runCatching {
                    val r = android.media.MediaMetadataRetriever()
                    try {
                        r.setDataSource(context, android.net.Uri.parse(srcUri))
                        val bmp = r.getFrameAtTime(srcUs, android.media.MediaMetadataRetriever.OPTION_CLOSEST)
                            ?: r.getFrameAtTime(srcUs, android.media.MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                            ?: error("Could not read the picture")
                        com.example.engine.RvmEngine.savePng(context, bmp)
                    } finally {
                        runCatching { r.release() }
                    }
                }
            }
            val stillUri = saved.getOrNull()
            snackbarHostState.currentSnackbarData?.dismiss()
            if (stillUri == null) {
                snackbarHostState.showSnackbar("Freeze failed: " + (saved.exceptionOrNull()?.message ?: "could not read the picture"))
            } else if (!viewModel.insertFreezeFrame(video.id, stillUri, 2000L)) {
                snackbarHostState.showSnackbar("Could not freeze here")
            } else {
                snackbarHostState.showSnackbar("Freeze frame added (2 s). Change its length like any layer.")
            }
        }
    }

    // ---- Face swap (light): the face of a photo onto the face in a video layer. Asks for consent first. -----------------------
    var askFaceSwap by remember { mutableStateOf<com.example.model.TimelineClip?>(null) }
    var swapConsent by remember { mutableStateOf(false) }
    var swapPhoto by remember { mutableStateOf<android.net.Uri?>(null) }
    val swapPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) swapPhoto = uri
    }
    val requestFaceSwap: (String?) -> Unit = reqSw@{ id ->
        val clip = tracks.flatMap { it.clips }.find { it.id == id } ?: return@reqSw
        snackbarHostState.currentSnackbarData?.dismiss()
        if (clip.type != LayerType.VIDEO || clip.isImage || clip.uri == null) {
            scope.launch { snackbarHostState.showSnackbar("Face swap works on video layers") }
        } else if (faceProgress != null) {
            scope.launch { snackbarHostState.showSnackbar("Face AI is already running") }
        } else if (!com.example.engine.DecoderPool.isAvailable) {
            scope.launch { snackbarHostState.showSnackbar("The native engine is not available on this phone") }
        } else {
            swapConsent = false
            swapPhoto = null
            askFaceSwap = clip
        }
    }
    val runFaceSwap: (com.example.model.TimelineClip, android.net.Uri) -> Unit = { target, photo ->
        viewModel.pause()
        faceProgress = 0f
        faceLabel = "Swapping the face…"
        faceJob = scope.launch {
            try {
                if (!com.example.engine.FaceModelDownloader.isDownloaded(context)) {
                    faceLabel = "Downloading face model…"
                    withContext(Dispatchers.IO) {
                        com.example.engine.FaceModelDownloader.download(context) { p -> faceProgress = p }
                    }
                    faceProgress = 0f
                    faceLabel = "Swapping the face…"
                }
                val res = com.example.engine.FaceSwapBuilder.render(context, target, photo) { p -> faceProgress = p }
                viewModel.beginAdjust()
                viewModel.applyBakedSlowMo(target.id, android.net.Uri.fromFile(res.file).toString(), res.durationMs)
                faceProgress = null
                val pct = (100f * res.swapped / res.frames.coerceAtLeast(1)).toInt().coerceIn(0, 100)
                snackbarHostState.showSnackbar("Face swap done · face found in $pct% of the frames · file marked AI-edited")
            } catch (e: kotlinx.coroutines.CancellationException) {
                faceProgress = null
                scope.launch { snackbarHostState.showSnackbar("Face swap cancelled") }
                throw e
            } catch (e: Throwable) {
                faceProgress = null
                snackbarHostState.showSnackbar("Face swap failed: " + (e.message ?: e.javaClass.simpleName))
            } finally {
                faceProgress = null
                faceJob = null
            }
        }
    }
    renameTargetId?.let { id ->
        val named = tracks.flatMap { it.clips }.find { it.id == id }
        if (named != null) {
            com.example.ui.components.RenameLayerDialog(
                initial = named.name,
                onConfirm = { newName ->
                    viewModel.renameClip(id, newName)
                    renameTargetId = null
                },
                onDismiss = { renameTargetId = null }
            )
        }
    }
    saveTemplateGroupId?.let { id ->
        val group = tracks.flatMap { it.clips }.find { it.id == id && it.type == LayerType.GROUP }
        if (group != null) {
            com.example.ui.components.SaveTemplateDialog(
                initial = group.name,
                onConfirm = { tplName ->
                    saveTemplateGroupId = null
                    val snapshotTracks = tracks
                    scope.launch {
                        val saved = withContext(Dispatchers.IO) {
                            userTemplateStore.save(tplName, snapshotTracks, id)
                        }
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(
                            if (saved != null) "Template “${saved.name}” saved — find it in Add → Templates → My Templates"
                            else "Could not save the template"
                        )
                    }
                },
                onDismiss = { saveTemplateGroupId = null }
            )
        }
    }
    askFaceSwap?.let { pending ->
        val modelReady = com.example.engine.FaceModelDownloader.isDownloaded(context)
        com.example.ui.components.AppAlertDialog(
            onDismissRequest = { askFaceSwap = null },
            containerColor = AmPanel,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(AmCornerCard),
            title = { Text("Face swap") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        "Puts the face from a photo onto the face in this video layer (the biggest face at the start). " +
                            "Light version: best with a front-facing photo and a face that does not turn far away. " +
                            "The layer is re-made as a new video without sound, marked AI-edited. Undo brings the old one back." +
                            if (modelReady) "" else " Needs a one-time download of the face model (" +
                                com.example.engine.FaceModelDownloader.APPROX_SIZE_TEXT + ").",
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    com.example.ui.components.DialogSecondaryButton(
                        text = if (swapPhoto == null) "Choose the photo" else "Photo chosen · change",
                        onClick = {
                            swapPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    )
                    Spacer(Modifier.height(8.dp))
                    androidx.compose.foundation.layout.Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { swapConsent = !swapConsent },
                        verticalAlignment = Alignment.Top
                    ) {
                        androidx.compose.material3.Checkbox(checked = swapConsent, onCheckedChange = { swapConsent = it })
                        Text(
                            "The face in the photo and the face in the video are mine, or those people agreed. " +
                                "I will not use this to fool, harass or harm anyone.",
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }
            },
            confirmButton = {
                com.example.ui.components.DialogPrimaryButton(
                    text = "Make",
                    enabled = swapConsent && swapPhoto != null,
                    onClick = {
                        val photo = swapPhoto
                        if (photo != null) {
                            askFaceSwap = null
                            runFaceSwap(pending, photo)
                        }
                    }
                )
            },
            dismissButton = {
                com.example.ui.components.DialogSecondaryButton(text = "Cancel", onClick = { askFaceSwap = null })
            }
        )
    }

    stabilizeMenuFor?.let { id ->
        val clip = tracks.flatMap { it.clips }.firstOrNull { it.id == id }
        val has = clip != null && com.example.engine.StabilizeBuilder.isStabilize(clip)
        val followerPin = clip?.cornerPin != null && !has
        com.example.ui.components.AppAlertDialog(
            onDismissRequest = { stabilizeMenuFor = null },
            containerColor = AmPanel,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(AmCornerCard),
            title = { Text("Stabilize") },
            text = {
                androidx.compose.foundation.layout.Column {
                Text(
                    if (followerPin) "This layer is pinned on another video. Take that pin away first."
                    else if (has) "This layer is stabilized. Make it again, or take it away."
                    else "Auto: removes the shake of the whole video, no points to mark. The slider sets how steady it gets (right end = tripod). Lock surface: holds a flat part (wall, table, screen) exactly still; you mark its 4 corners."
                )
                    if (!followerPin) {
                        Text(
                            "Steadiness: " + (if (stabilizeStrength >= 0.995f) "tripod" else String.format(java.util.Locale.US, "%.1f s", com.example.engine.StabilizeBuilder.sigmaSeconds(stabilizeStrength))),
                            modifier = androidx.compose.ui.Modifier.padding(top = 12.dp)
                        )
                        androidx.compose.material3.Slider(value = stabilizeStrength, onValueChange = { stabilizeStrength = it })
                    }
                }
            },
            confirmButton = {
                if (!followerPin) {
                    androidx.compose.foundation.layout.Row(
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                    ) {
                        com.example.ui.components.DialogPrimaryButton(text = "Lock", onClick = {
                            stabilizeMenuFor = null
                            openStabilizeSetup(id)
                        })
                        com.example.ui.components.DialogPrimaryButton(text = "Auto", onClick = {
                            stabilizeMenuFor = null
                            startAutoStabilize(id)
                        })
                    }
                }
            },
            dismissButton = {
                androidx.compose.foundation.layout.Row(
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                ) {
                    if (has) {
                        com.example.ui.components.DialogDangerButton(text = "Remove", onClick = {
                            stabilizeMenuFor = null
                            viewModel.setCornerPin(id, null)
                            scope.launch { snackbarHostState.showSnackbar("Stabilize taken away") }
                        })
                    }
                    com.example.ui.components.DialogSecondaryButton(text = "Close", onClick = { stabilizeMenuFor = null })
                }
            }
        )
    }

    trackPickFor?.let { videoId ->
        val targets = tracks.flatMap { it.clips }
            .filter { it.id != videoId && it.type != LayerType.AUDIO }
            .map {
                TrackTarget(
                    it.id, it.type.displayName + ": " + (it.text?.take(24)?.ifBlank { null } ?: it.name),
                    canPin = it.type == LayerType.VIDEO && it.uri != null,
                    pinned = it.cornerPin != null
                )
            }
        TrackLayerPickDialog(
            targets = targets,
            onPick = { id ->
                trackPickFor = null
                openTrackSetup(videoId, id, null, false)
            },
            onDismiss = { trackPickFor = null },
            onPickCamera = {
                trackPickFor = null
                openTrackSetup(videoId, videoId, null, true)
            },
            onRemoveCamera = if (tracks.flatMap { it.clips }.find { it.id == videoId }?.trackFollow != null) {
                {
                    trackPickFor = null
                    viewModel.setTrackFollow(videoId, null)
                    scope.launch { snackbarHostState.showSnackbar("Camera track removed") }
                }
            } else null,
            onPickPin = { id ->
                trackPickFor = null
                openPlanarSetup(videoId, id)
            },
            onRemovePin = { id ->
                trackPickFor = null
                viewModel.setCornerPin(id, null)
                scope.launch { snackbarHostState.showSnackbar("Corner pin removed") }
            }
        )
    }

    // v0.1 only supports main-track editing; everything else shows this message.
    val comingSoon: () -> Unit = {
        snackbarHostState.currentSnackbarData?.dismiss()
        scope.launch { snackbarHostState.showSnackbar("Coming in a later version") }
    }

    // ---- Real engine: preview player, scrub frame cache, exporter, media picker ----
    val exporter = remember { VideoExporter(context) }
    // The preview: the C++ engine draws the pictures (GL) and plays the sound (AAudio). No Media3 in the preview any more.
    val nativePreview = remember { com.example.engine.NativePreviewEngine(context) }
    val nativeAudio = remember { com.example.engine.NativeAudioPreview(context) }
    DisposableEffect(Unit) {
        onDispose {
            exporter.cancel()
            nativeAudio.release()
            nativePreview.release()
        }
    }

    // ---- Projects: the last project is restored at start, every change is autosaved, the X button opens the list ----
    val projectStore = remember { com.example.engine.ProjectStore(context) }
    val projectId by viewModel.projectId.collectAsState()
    var showProjects by remember { mutableStateOf(false) }
    var showTemplates by remember { mutableStateOf(false) }
    /** The person's saved templates for the Templates dialog's "My Templates" section. */
    var userTemplates by remember { mutableStateOf(emptyList<com.example.model.SavedTemplate>()) }
    LaunchedEffect(showTemplates) {
        if (showTemplates) {
            userTemplates = withContext(Dispatchers.IO) { userTemplateStore.list() }
        }
    }
    var projectList by remember { mutableStateOf(emptyList<com.example.model.ProjectMeta>()) }

    // ---- Missing media substitution (build 111): files an imported preset points at lived on the
    // phone that made it. The user can drop their own file into each such spot — right after the
    // import, or later from the Projects dialog. ----
    val ownAuthority = remember { context.packageName + ".fileprovider" }
    var missingMediaItems by remember { mutableStateOf<List<com.example.engine.MissingMedia.Item>>(emptyList()) }
    var showMissingMedia by remember { mutableStateOf(false) }
    var pendingMissingItem by remember { mutableStateOf<com.example.engine.MissingMedia.Item?>(null) }

    fun reportMissingMedia(snap: com.example.model.ProjectSnapshot) {
        val missing = com.example.engine.ProjectFiles.missingMedia(snap.tracks, context.filesDir)
        if (missing.isNotEmpty()) {
            val more = if (missing.size > 3) " +" + (missing.size - 3) else ""
            android.widget.Toast.makeText(
                context, "Media missing: " + missing.take(3).joinToString() + more, android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }

    fun saveProjectNow() {
        val id = viewModel.projectId.value ?: return
        runCatching { projectStore.save(id, viewModel.snapshot()) }
    }

    /** Points at the Projects-dialog entry when an opened project has files only another phone had. */
    fun noteUnresolvableMedia(snap: com.example.model.ProjectSnapshot) {
        val n = com.example.engine.MissingMedia.collect(snap, ownAuthority).size
        if (n > 0) {
            android.widget.Toast.makeText(
                context,
                if (n == 1) "1 media file is missing — Projects ▸ Missing media to replace it"
                else "$n media files are missing — Projects ▸ Missing media to replace them",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }

    /** A picked replacement was copied into the project's storage: re-point every layer that used the missing file. */
    fun applyMissingSubstitution(item: com.example.engine.MissingMedia.Item, copiedUri: String) {
        val before = viewModel.snapshot()
        val after = com.example.engine.MissingMedia.substitute(before, item.sourceUri, copiedUri)
        if (after === before) return
        val byId = after.tracks.flatMap { it.clips }.associateBy { it.id }
        item.clipIds.forEach { cid -> byId[cid]?.let { nc -> viewModel.updateClip(cid) { nc } } }
        missingMediaItems = com.example.engine.MissingMedia.collect(after, ownAuthority)
        saveProjectNow()
        scope.launch { snackbarHostState.showSnackbar("\"" + item.label + "\" now uses your file") }
    }

    // Restore once (a rotation keeps the ViewModel, so its project id is already set then).
    LaunchedEffect(Unit) {
        if (viewModel.projectId.value == null) {
            val loaded = withContext(Dispatchers.IO) {
                runCatching { projectStore.openLastOrCreate() }.getOrNull()
            }
            if (loaded != null) {
                viewModel.loadProject(loaded.second, loaded.first)
                withContext(Dispatchers.IO) { projectStore.lastId = loaded.first }
                reportMissingMedia(loaded.second)
                noteUnresolvableMedia(loaded.second)
            }
        }
    }

    // Autosave one second after the last change. It only starts after a project is open, so a failed restore
    // can never overwrite a saved project with an empty one.
    LaunchedEffect(projectId) {
        if (projectId == null) return@LaunchedEffect
        merge(
            viewModel.tracks.map { 0 },
            viewModel.selectedAspectRatio.map { 0 },
            viewModel.canvasColor.map { 0 },
            viewModel.exportSettings.map { 0 },
            viewModel.selectedResolution.map { 0 },
            viewModel.isMasterMuted.map { 0 },
            viewModel.beatMarks.map { 0 }
        ).debounce(1000L).collect {
            val id = viewModel.projectId.value ?: return@collect
            val snap = viewModel.snapshot()
            withContext(Dispatchers.IO) { runCatching { projectStore.save(id, snap) } }
        }
    }

    // Project file (.ampro): export one project with its media, import it on this or another phone.
    var projectBusy by remember { mutableStateOf<String?>(null) }
    var projectBusyProgress by remember { mutableStateOf(-1f) }
    // Build 272: the cute-pill mascot branding the busy dialog (per operation).
    var projectBusyMascot by remember {
        mutableStateOf(com.example.model.LoadingPillAssignments.PROJECT_IMPORT)
    }
    var pendingExportId by remember { mutableStateOf<String?>(null) }

    val exportProjectLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { target: android.net.Uri? ->
        val id = pendingExportId
        pendingExportId = null
        if (target != null && id != null) {
            scope.launch {
                projectBusy = "Exporting project..."
                projectBusyProgress = 0f
                projectBusyMascot = com.example.model.LoadingPillAssignments.PROJECT_EXPORT
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        if (id == viewModel.projectId.value) projectStore.save(id, viewModel.snapshot())
                        val snap = projectStore.load(id) ?: error("The project cannot be read")
                        val name = projectStore.list().firstOrNull { it.id == id }?.name ?: "Project"
                        val out = context.contentResolver.openOutputStream(target) ?: error("Cannot write there")
                        out.use { o ->
                            com.example.engine.ProjectArchive.export(
                                snap, name, com.example.BuildConfig.VERSION_NAME, context.filesDir, o
                            ) { p -> projectBusyProgress = p }
                        }
                    }
                }
                projectBusy = null
                val report = result.getOrNull()
                val msg = if (report != null) {
                    "Project saved (" + report.assetCount + " files)" +
                        if (report.notPacked.isNotEmpty()) ". Not included: " + report.notPacked.take(3).joinToString() else ""
                } else {
                    "Export failed: " + (result.exceptionOrNull()?.message ?: "unknown error")
                }
                android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }

    val importProjectLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { source: android.net.Uri? ->
        if (source != null) {
            scope.launch {
                projectBusy = "Importing project..."
                projectBusyProgress = -1f
                projectBusyMascot = com.example.model.LoadingPillAssignments.PROJECT_IMPORT
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        val input = context.contentResolver.openInputStream(source) ?: error("Cannot read that file")
                        input.use { b ->
                            val r = com.example.engine.ProjectArchive.import(b, context.filesDir) { f ->
                                androidx.core.content.FileProvider.getUriForFile(
                                    context, context.packageName + ".fileprovider", f
                                ).toString()
                            }
                            val meta = projectStore.create(r.name, r.snapshot)
                            Triple(
                                meta, r.snapshot,
                                if (r.missing.isNotEmpty()) ". Media missing: " + r.missing.take(3).joinToString() else ""
                            )
                        }
                    }
                }
                projectBusy = null
                val ok = result.getOrNull()
                if (ok != null) {
                    saveProjectNow()
                    viewModel.loadProject(ok.second, ok.first.id)
                    withContext(Dispatchers.IO) { projectStore.lastId = ok.first.id }
                    showProjects = false
                    android.widget.Toast.makeText(context, "Project imported" + ok.third, android.widget.Toast.LENGTH_LONG).show()
                    // Files this preset points at lived on the exporting phone: offer the user's
                    // own files for those spots right away (skipping is fine — they stay empty,
                    // and Projects ▸ Missing media offers the same step later).
                    val missing = com.example.engine.MissingMedia.collect(ok.second, ownAuthority)
                    if (missing.isNotEmpty()) {
                        missingMediaItems = missing
                        showMissingMedia = true
                    }
                } else {
                    android.widget.Toast.makeText(
                        context, "Import failed: " + (result.exceptionOrNull()?.message ?: "unknown error"),
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    // Missing-media pickers (build 111): one item at a time; the pick is copied into the project's
    // own storage through the same path as the import-time media copy, then every layer that used
    // the missing file is re-pointed at the copy.
    fun onMissingPicked(uri: android.net.Uri?) {
        val item = pendingMissingItem
        pendingMissingItem = null
        if (uri == null || item == null) return
        scope.launch {
            val copied = withContext(Dispatchers.IO) {
                com.example.engine.MediaImporter.copyToImports(context, uri)
            }
            if (copied != null) {
                applyMissingSubstitution(item, copied)
            } else {
                snackbarHostState.showSnackbar("Could not read the selected file")
            }
        }
    }

    val missingVisualPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> onMissingPicked(uri) }

    val missingAudioPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { uri -> onMissingPicked(uri) }

    fun onReplaceMissing(item: com.example.engine.MissingMedia.Item) {
        pendingMissingItem = item
        when (item.kind) {
            com.example.engine.MissingMedia.Kind.IMAGE ->
                missingVisualPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            com.example.engine.MissingMedia.Kind.VIDEO ->
                missingVisualPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
            com.example.engine.MissingMedia.Kind.AUDIO ->
                missingAudioPicker.launch(arrayOf("audio/*"))
        }
    }

    LaunchedEffect(showProjects) {
        if (showProjects) {
            saveProjectNow()
            projectList = withContext(Dispatchers.IO) { runCatching { projectStore.list() }.getOrDefault(emptyList()) }
        }
    }

    // Leaving the app stops playback (video and audio layers) and saves the project.
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP) {
                viewModel.pause()
                saveProjectNow()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Audio layers follow the playhead. While playing they are synced 10x/s (not per frame);
    // while scrubbing the sync is debounced so swiping stays fluid.
    LaunchedEffect(tracks, isPlaying, isMasterMuted) {
        if (isPlaying) {
            while (isActive) {
                nativeAudio.sync(tracks, viewModel.currentPlayheadMs.value, true, isMasterMuted)
                delay(100L)
            }
        } else {
            viewModel.currentPlayheadMs.collectLatest { ms ->
                delay(100L)
                nativeAudio.sync(tracks, ms, false, isMasterMuted)
            }
        }
    }
    // C++ preview: a new picture whenever the playhead or the layers change (requests are coalesced).
    LaunchedEffect(tracks) {
        viewModel.currentPlayheadMs.collect { nativePreview.requestFrame() }
    }
    // Video scopes (build 196) — the refresh law. While the panel is open this
    // keeps scopeData describing the composed frame at the playhead, read back
    // through the engine's own captureFrame (PixelCopy of the canvas surface:
    // exactly the composed picture — layers, effects, canvas colour — with no
    // Compose overlay in it). CHANGE-DRIVEN and SINGLE-FLIGHT: a capture runs
    // only when the playhead or the tracks instance has moved past what the
    // displayed stats were captured for, and the next one starts only after
    // the previous capture + analysis finished — during playback that means
    // back-to-back refreshes at the pipeline's own throughput (a PixelCopy
    // plus a ≤320 px stats pass), never a free-running timer; while paused
    // and unchanged it reads nothing at all. One frame wait before each
    // capture gives the frame requested for this playhead its vsync to reach
    // the surface; a capture taken mid-scrub can still land on the previously
    // presented frame, but the loop then sees the playhead has moved and
    // re-captures, so staleness is bounded by one pipeline round-trip and the
    // scopes always settle on the frame the playhead rests on. A FAILED
    // readback clears the stats to the panel's empty state — stale traces are
    // never presented as current — and the failed (playhead, tracks) pair is
    // remembered so a dead surface is not retried in a hot loop. Closing the
    // panel cancels the effect: zero readback cost while off. The analysis
    // itself (ScopeStats) runs on Dispatchers.Default, never on the UI thread.
    LaunchedEffect(scopesOn) {
        if (!scopesOn) {
            scopeData = null
            return@LaunchedEffect
        }
        // The (playhead, tracks) pair the last capture ATTEMPT was made for —
        // success or failure. The loop only captures for a new pair.
        var seenHead = Long.MIN_VALUE
        var seenTracks: List<TimelineTrack>? = null
        while (isActive) {
            val head = playheadState.value
            val tr = tracks
            if (head == seenHead && tr === seenTracks) {
                delay(50)
                continue
            }
            androidx.compose.runtime.withFrameNanos { }
            val bmp = suspendCancellableCoroutine<android.graphics.Bitmap?> { cont ->
                nativePreview.captureFrame { b -> if (cont.isActive) cont.resume(b) }
            }
            seenHead = head
            seenTracks = tr
            if (bmp == null) {
                scopeData = null
                continue
            }
            val data = withContext(Dispatchers.Default) {
                val pixels = IntArray(bmp.width * bmp.height)
                bmp.getPixels(pixels, 0, bmp.width, 0, 0, bmp.width, bmp.height)
                ScopeStats.analyze(pixels, bmp.width, bmp.height)
            }
            bmp.recycle()
            scopeData = data
        }
    }
    // Decode the waveform of every audio file and of every video's own sound once, in the
    // background (a video without an audio track just gets an empty waveform = nothing drawn).
    LaunchedEffect(tracks) {
        tracks.flatMap { it.clips }
            .filter { it.uri != null && (it.type == LayerType.AUDIO || (it.type == LayerType.VIDEO && !it.isImage)) }
            .forEach {
                val dur = maxOf(it.sourceDurationMs, it.trimStartMs + (it.durationMs * it.speed).toLong())
                viewModel.requestWaveform(context.applicationContext, it.uri!!, dur)
            }
    }

    remember { com.example.engine.FillImages.init(context) }

    // Image fill: the picture picked in the Color editor is stored on the layer being edited.
    var editingColorIdForPicker by remember { mutableStateOf<String?>(null) }
    val fillImagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val id = editingColorIdForPicker
        if (uri != null && id != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            viewModel.updateClip(id) {
                it.copy(fillMode = com.example.model.FILL_IMAGE, fillImageUri = uri.toString())
            }
        }
    }

    // Replace: pick a new picture/video for the selected layer.
    val replacePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val items = MediaImporter.read(context, listOf(uri))
                if (items.isEmpty()) {
                    snackbarHostState.showSnackbar("Could not read the selected file")
                } else {
                    viewModel.replaceSelectedClipWithMedia(items.first())
                }
            }
        }
    }

    val mediaPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(20)
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                val items = MediaImporter.read(context, uris)
                if (items.isEmpty()) {
                    snackbarHostState.showSnackbar("Could not read the selected files")
                } else {
                    viewModel.importMedia(items)
                }
            }
        }
    }

    val audioPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            uris.forEach { u ->
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        u, Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
            }
            scope.launch {
                val items = MediaImporter.read(context, uris)
                if (items.isEmpty()) {
                    snackbarHostState.showSnackbar("Could not read the selected audio")
                } else {
                    viewModel.importAudio(items)
                }
            }
        }
    }

    // Add Audio → "Extract from video" (build 203): pick a video (the media
    // import picker, videos only); its sound becomes an audio layer at the
    // playhead. A video without an audio stream adds nothing and says so.
    val extractVideoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val item = MediaImporter.read(context, listOf(uri)).firstOrNull()
                if (item == null) {
                    snackbarHostState.showSnackbar("Could not read the selected video")
                } else {
                    val has = withContext(Dispatchers.IO) {
                        MediaImporter.hasAudio(context, android.net.Uri.parse(item.uri))
                    }
                    if (!has) {
                        snackbarHostState.showSnackbar("That video has no sound to extract")
                    } else {
                        viewModel.addExtractedAudio(item)
                    }
                }
            }
        }
    }

    // Dialog & Sheet States
    var showAspectRatioSheet by remember { mutableStateOf(false) }
    var showAddLayerSheet by remember { mutableStateOf(false) }
    // Add Audio (build 203): the Audio entry opens a small sheet first —
    // "Audio file" (the document picker below) or "Extract from video".
    var showAddAudioSheet by remember { mutableStateOf(false) }
    // Parent picker (Null object): the layer it is open for, null = closed.
    var parentSheetClipId by remember { mutableStateOf<String?>(null) }
    var showResolutionSheet by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var exportDone by remember { mutableStateOf(false) }
    var exportedUri by remember { mutableStateOf<android.net.Uri?>(null) }
    // The format of the export that is running / just finished (drives the saved-to
    // label and the share mime type; the settings page is unreachable mid-export).
    var lastExportFormat by remember { mutableStateOf(com.example.model.ExportFormats.MP4) }
    var timelinePxPerMs by remember { mutableFloatStateOf(TIMELINE_PX_PER_MS) }
    var showFullscreenPlayer by remember { mutableStateOf(false) }
    var showAudioVolumeSheet by remember { mutableStateOf(false) }
    var showAudioFadeSheet by remember { mutableStateOf(false) }
    var showAudioSpeedSheet by remember { mutableStateOf(false) }
    var showAudioDuckingSheet by remember { mutableStateOf(false) }
    var showAudioNoiseSheet by remember { mutableStateOf(false) }
    var showAddTextSheet by remember { mutableStateOf(false) }
    var showAddShapeSheet by remember { mutableStateOf(false) }
    var showStickerSheet by remember { mutableStateOf(false) }
    var showStickerSpeedSheet by remember { mutableStateOf(false) }
    var showEditShapeMode by remember { mutableStateOf(false) }
    // Editing an existing shape (build 173): the id of the shape the shape editor is open for (null = adding).
    var editShapeClipId by remember { mutableStateOf<String?>(null) }
    var showClipEffectsSheet by remember { mutableStateOf(false) }
    // Effects panel, build 200 (the reference-layout rebuild): the header title follows the
    // panel's state ("Applied Effects", or the edited effect's name); the browser's selected
    // effect drives the bookmark / info buttons floating at the preview's bottom-left; the
    // per-user Favorites / Recent lists persist as comma-joined ids in the editor
    // SharedPreferences (the model/FxLists laws), loaded once here.
    var fxPanelTitle by remember { mutableStateOf("Applied Effects") }
    var fxBrowserSelDefId by remember { mutableStateOf<String?>(null) }
    var fxInfoDefId by remember { mutableStateOf<String?>(null) }
    val fxPrefs = remember {
        context.getSharedPreferences("editor", android.content.Context.MODE_PRIVATE)
    }
    var fxFavorites by remember {
        mutableStateOf(com.example.model.FxLists.parse(fxPrefs.getString("fx_favorites", null)))
    }
    var fxRecent by remember {
        mutableStateOf(com.example.model.FxLists.parse(fxPrefs.getString("fx_recent", null)))
    }
    // Masks panel: open flag, selected mask, selected pen point, and the points of a pen path being drawn (null = not drawing).
    var showClipMasksSheet by remember { mutableStateOf(false) }
    var maskSelectedId by remember { mutableStateOf<String?>(null) }
    var maskSelPoint by remember { mutableStateOf(-1) }
    var maskPenPoints by remember { mutableStateOf<List<Pair<Float, Float>>?>(null) }
    var showClipAnimationsSheet by remember { mutableStateOf(false) }
    // Freehand drawing (build 166): draw mode, the stroke being drawn (frame fractions), its options.
    var showDrawMode by remember { mutableStateOf(false) }
    var drawPoints by remember { mutableStateOf<List<Pair<Float, Float>>>(emptyList()) }
    var drawSmooth by remember { mutableStateOf(true) }
    var drawClosed by remember { mutableStateOf(false) }
    var drawWidth by remember { mutableFloatStateOf(6f) }
    // Point-based Pen (build 177): pen mode, the anchors placed so far (frame fractions), closed flag.
    var showPenMode by remember { mutableStateOf(false) }
    var penAnchors by remember { mutableStateOf<List<com.example.model.PathAnchor>>(emptyList()) }
    var penClosed by remember { mutableStateOf(false) }
    var penWidth by remember { mutableFloatStateOf(6f) }
    // Node editing (build 177): the PATH layer being edited, its working anchors (stored units), the selected anchor.
    var editPointsClipId by remember { mutableStateOf<String?>(null) }
    var editPath by remember { mutableStateOf<com.example.model.EditablePath?>(null) }
    var editSelSub by remember { mutableIntStateOf(-1) }
    var editSelIdx by remember { mutableIntStateOf(-1) }
    var animPreviewJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var showClipReplaceSheet by remember { mutableStateOf(false) }
    var showClipBlendSheet by remember { mutableStateOf(false) }
    var showClipCropSheet by remember { mutableStateOf(false) }
    var showAppliedEffectsMode by remember { mutableStateOf(false) }
    var showTransformMode by remember { mutableStateOf(false) }
    // Build 262: the 3D Space panel (the space's own camera / grid / extrusion).
    var showSpaceMode by remember { mutableStateOf(false) }

    // Play / pause: the view model's wall clock drives the playhead (see VideoEditorViewModel.play).
    // Full-screen editors (Shape / Crop) show the media layers themselves.
    val editorMediaLayers = remember(tracks, playheadState.value) {
        val t = playheadState.value
        tracks.asReversed().flatMap { it.clips }
            .filter { it.type == LayerType.VIDEO && it.isVisible && it.uri != null && it.isActiveAt(t) }
    }
    // Text edit: id of the text layer that is being edited (null = closed).
    var editingTextId by remember { mutableStateOf<String?>(null) }
    // Build 268: the Text panel's remembered height (dp) for this
    // editor session — where the user's last head-drag released it.
    // Null = never dragged (the panel opens at its default height).
    var textPanelHeightDp by remember { mutableStateOf<Float?>(null) }
    // Color (fill) editor: id of the shape / text layer whose fill is being edited (null = closed).
    var editingColorId by remember { mutableStateOf<String?>(null) }
    // Blending editor (opacity + blend mode): id of the layer being edited (null = closed).
    var editingBlendId by remember { mutableStateOf<String?>(null) }
    // Eyedropper: while set, a tap on the canvas picks a color and passes it to this callback.
    var eyedropperCallback by remember { mutableStateOf<((Long) -> Unit)?>(null) }
    // Chroma Key eyedropper: what to do when the pick is abandoned (puts the effect back the way it was).
    var eyedropperCancel by remember { mutableStateOf<(() -> Unit)?>(null) }

    // System back / gesture back closes Transform first instead of leaving the editor.
    BackHandler(enabled = showTransformMode) { showTransformMode = false }
    BackHandler(enabled = showSpaceMode) { showSpaceMode = false }
    // Back leaves multi-select first.
    BackHandler(enabled = multiSelectIds.isNotEmpty() && !showTransformMode && editingTextId == null && editingColorId == null && editingBlendId == null) {
        viewModel.exitMultiSelect()
    }
    BackHandler(enabled = editingBlendId != null) { editingBlendId = null }
    BackHandler(enabled = editingTextId != null) {
        if (eyedropperCallback != null) eyedropperCallback = null else editingTextId = null
    }
    BackHandler(enabled = editingColorId != null) {
        if (eyedropperCallback != null) eyedropperCallback = null else editingColorId = null
    }

    androidx.compose.runtime.CompositionLocalProvider(
        com.example.ui.theme.LocalCanvasColor provides androidx.compose.ui.graphics.Color(canvasColor)
    ) {
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(EditorBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
        snackbarHost = {
            androidx.compose.foundation.layout.Column {
                cutoutProgress?.let { p ->
                    com.example.ui.components.CutoutProgressBar(
                        p, cutoutLabel, onCancel = { cutoutJob?.cancel() },
                        mascot = if (cutoutLabel.startsWith("Downloading")) {
                            com.example.model.LoadingPillAssignments.MODEL_DOWNLOAD
                        } else {
                            com.example.model.LoadingPillAssignments.CUTOUT
                        }
                    )
                }
                faceProgress?.let { p ->
                    com.example.ui.components.CutoutProgressBar(
                        p, faceLabel, onCancel = { faceJob?.cancel() },
                        mascot = if (faceLabel.startsWith("Downloading")) {
                            com.example.model.LoadingPillAssignments.MODEL_DOWNLOAD
                        } else {
                            com.example.model.LoadingPillAssignments.FACE
                        }
                    )
                }
                trackProgress?.let { p ->
                    com.example.ui.components.CutoutProgressBar(
                        p, removeLabel ?: if (planarRunning) "Tracking the surface…" else "Tracking the object…", onCancel = { trackStop.set(true) }, actionLabel = "Stop",
                        mascot = when {
                            removeLabel == "Detecting beats…" ->
                                com.example.model.LoadingPillAssignments.BEATS
                            removeLabel?.startsWith("Reversing") == true ->
                                com.example.model.LoadingPillAssignments.REVERSE
                            else -> com.example.model.LoadingPillAssignments.TRACKING
                        }
                    )
                }
                // Square snackbar surface (Sarowar's square order 2026-11-14 —
                // the Material default snackbar shape is rounded).
                SnackbarHost(snackbarHostState) { data ->
                    // Build 216 (reference toast): a dark pill, white text.
                    // (Position stays the Scaffold's snackbar slot — moving
                    // it top-centre would restructure the host; the pill
                    // styling follows the reference.)
                    androidx.compose.material3.Snackbar(
                        data,
                        shape = RoundedCornerShape(percent = 50),
                        containerColor = androidx.compose.ui.graphics.Color(0xF0202026), // build 217: the reference toast rgba(32,32,38,0.94)
                        contentColor = androidx.compose.ui.graphics.Color.White
                    )
                }
            }
        },
        containerColor = EditorBackground
    ) { paddingValues ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
        ) {
            val totalHeight = maxHeight

            // Vertical budget — proportions (ideal):
            // Header 1/18 · Canvas 9/18 · Play 1/18 · Timescale 1/30 · Layer 5/18 · Toolbar ~rest
            //
            // CANVAS LAW (Sarowar 2026-11-15, build 207): the canvas is a
            // FIXED area. canvasH is computed ONCE from the all-closed base
            // layout below and NEVER changes when the onion row, the scopes
            // panel or the tools grid open — build 206 deducted the grid
            // from the canvas share and the canvas shrank on his phone,
            // which he rejected. The extra rows live in the LOWER ZONE
            // below the transport row (onion + scopes between play controls
            // and timescale; the grid between the layer panel and the
            // footer), whose total height is constant, and they are paid
            // for from inside that zone only — see the allocation below.
            // Sum of all rows ALWAYS equals totalHeight — nothing off-screen.
            val onionRowH = if (onionSkin.enabled) 32.dp else 0.dp
            val scopesPanelH = if (scopesOn) ScopesPanelHeight else 0.dp
            val toolsGridTiles =
                (if (selectedClipId == null && multiSelectIds.isEmpty())
                    com.example.ui.components.TOOLS_GRID_UTILITY_COUNT else 0) +
                    (morePanelState.clipSection()?.tools?.size ?: 0) +
                    (barActionsState.section()?.tiles?.size ?: 0)

            var headerH = totalHeight * (1f / 18f)
            var playControlsH = totalHeight * (1f / 18f)
            var timescaleH = totalHeight * (1f / 30f)
            var layerPanelH = totalHeight * (5f / 18f)
            var canvasH = totalHeight * (9f / 18f)
            var toolbarH = totalHeight - (headerH + canvasH + playControlsH + timescaleH + layerPanelH)

            // Soft minima — preferred when they still fit (base layout only).
            val minHeader = 36.dp
            val minPlay = 32.dp
            val minTimescale = 20.dp
            val minLayer = 100.dp
            val minCanvas = 180.dp
            val minToolbar = 44.dp

            val minSum = minHeader + minPlay + minTimescale + minLayer + minCanvas + minToolbar
            if (minSum <= totalHeight) {
                headerH = headerH.coerceAtLeast(minHeader)
                playControlsH = playControlsH.coerceAtLeast(minPlay)
                timescaleH = timescaleH.coerceAtLeast(minTimescale)
                layerPanelH = layerPanelH.coerceAtLeast(minLayer)
                canvasH = canvasH.coerceAtLeast(minCanvas)
                toolbarH = (totalHeight - (headerH + canvasH + playControlsH + timescaleH + layerPanelH))
                    .coerceAtLeast(minToolbar)
                // If we overshot, shrink flexible sections (canvas + layer) proportionally.
                val used = headerH + canvasH + playControlsH + timescaleH + layerPanelH + toolbarH
                if (used > totalHeight) {
                    val excess = used - totalHeight
                    val flexible = canvasH + layerPanelH
                    if (flexible > 0.dp && flexible > excess) {
                        val scale = 1f - (excess / flexible)
                        canvasH *= scale
                        layerPanelH *= scale
                    }
                }
            } else {
                // Extremely short screen: keep pure proportions; ensure toolbar usable.
                if (toolbarH < 40.dp) {
                    val need = 40.dp - toolbarH
                    canvasH = (canvasH - need).coerceAtLeast(140.dp)
                    toolbarH = totalHeight - (headerH + canvasH + playControlsH + timescaleH + layerPanelH)
                }
            }

            // Final safety on the base layout: force exact fit (float noise / edge cases).
            run {
                val used = headerH + canvasH + playControlsH + timescaleH + layerPanelH + toolbarH
                val drift = totalHeight - used
                if (drift != 0.dp) canvasH = (canvasH + drift).coerceAtLeast(120.dp)
            }

            // ── Lower-zone allocation (CANVAS LAW) ──────────────────────
            // The zone below the transport row — timescale, onion row,
            // scopes panel, layer panel, tools grid, toolbar — has a
            // CONSTANT total height: totalHeight − header − canvas −
            // transport. The extra rows are paid from inside it: the
            // layer panel gives up height first, down to its floor; if
            // the tools grid still does not fit it shows fewer rows and
            // scrolls vertically in-sheet. canvasH is never touched again.
            //
            // TOOLS PANEL LAW, part 3 (build 210 — Sarowar 2026-11-15
            // ~16:03, corrected): while the tools panel is open with a
            // selection, the layer panel shows ONLY the selected layers'
            // rows — [restrictedTracks] is what section 5 passes to the
            // timeline panel — and the layer floor becomes exactly those
            // rows' height (9 dp top pad + lane heights). The freed pool
            // goes to the grid, whose row cap lifts in this mode so the
            // space becomes visible tool rows. Closing the panel or
            // clearing the selection restores the full list and the
            // plain 64 dp floor.
            // Build 211 (NO STICKY TOOL LINES): build 210's floor also
            // reserved the selected-layer bar's 52 + 4 (or the multi
            // bar's 68) INSIDE the panel — the bars are gone now (their
            // actions are tiles in the grid), so the reserve is 0 and
            // the rows' exact height is the whole floor.
            val minLayerZoneH = 56.dp
            headerH = 44.dp
            playControlsH = ChromeGeometry.Controls.BAR_H_DP.dp
            // Build 260 item 6 (Sarowar's order 2026-11-22 19:07 +
            // confirmation 19:07): the canvas zone grows by EXACTLY
            // the controls bar's height (BAR_H_DP = 34 dp). The money
            // comes entirely from the layer panel: lowerZoneH below is
            // DERIVED (total − header − canvas − transport), so it
            // shrinks by the same 34 dp, the controls bar and the time
            // ruler shift down by 34 dp, and the preview frame stays
            // aspect-locked/letterboxed inside the taller zone.
            // INVARIANCE (hard requirement): canvasH is assigned here,
            // once, from the base budget — no state below ever
            // reassigns it. No selection, a selected layer (pager),
            // the tools grid, any editor panel (Transform / Colour /
            // Blend / Effects — bottom-anchored overlays whose top is
            // DERIVED from canvasH via panelTop, so they overlay the
            // lower zone only), multi-select (footer swap inside the
            // lower zone), onion row and scopes (paid inside the
            // lower zone) all resolve to this same canvasH.
            canvasH += playControlsH
            val lowerZoneH = totalHeight - headerH - canvasH - playControlsH
            val footerH = if (sel219) com.example.ui.components.SELECTED_PAGER_HEIGHT_DP.dp
                else if (toolbarH >= 70.dp) toolbarH else 70.dp
            // Build 257: the dock floor grows 56 -> 60 dp for the bigger
            // dock column (44 dp tile + 2 dp gap + ~11.5 dp label + the
            // 1 dp divider ~= 58.5 dp) — Sarowar's 44 dp tiles / +40%
            // glyphs order; the footer still takes space from the lower
            // zone only (canvas law untouched).
            val dockH = if (toolbarH >= 60.dp) toolbarH else 60.dp
            // Build 260 (Sarowar's order): while multi-select is active
            // the footer slot belongs to the multi-select bar — it
            // replaces the dock automatically, no tap. The slot budgets
            // the bar's own height (ChromeGeometry.Multi's law, the
            // boolean row included when the SAME eligibility rule the
            // bar uses says so); while the tools panel is open the bar
            // renders nowhere (build 211) and the slot collapses.
            val multiFooterH = when {
                multiSelectIds.isEmpty() -> 0.dp
                toolsPanelOpen -> 0.dp
                else -> ChromeGeometry.Multi.totalHeightDp(
                    com.example.ui.components.multiBooleanReady(tracks, multiSelectIds, playheadState.value)
                ).dp
            }
            val renderedFooterH = if (multiSelectIds.isNotEmpty()) multiFooterH
                else if (selectedClipId == null) dockH else footerH
            val rulerH = 34.dp
            val workspaceH = 0.dp
            val contextualH = 0.dp
            val zonePoolH = (lowerZoneH - rulerH - renderedFooterH - onionRowH - scopesPanelH - workspaceH - contextualH)
                .coerceAtLeast(0.dp)
            val allLanesH = if (shownTracks.isEmpty()) 0.dp else (shownTracks.sumOf { t ->
                (t.clips.maxOfOrNull { c -> com.example.ui.components.laneHeightFor(c.type, comfortDensity) }
                    ?: 20.dp).value.toDouble() + 3.0
            } - 3.0 + 3.0).toFloat().dp
            // Build 214: the panel stage's header rides on top of the
            // tools row inside the stage — the fit test budgets both.
            val oneRowGridH = com.example.ui.components
                .toolsGridHeightDp(maxOf(toolsGridTiles, 1), 1).dp +
                com.example.ui.components.PANEL_STAGE_HEADER_DP.dp
            val allLanesFit = allLanesH + oneRowGridH <= zonePoolH
            val selIdForRestrict = selectedClipId
            val restrictIds: Set<String>? = when {
                // Build 220 (Sarowar's phone correction on 219): in the
                // selected (pager) state the timeline shows ONLY the
                // selected layer's lane — the build-210 tools-panel law.
                // Build 219 left the full list in place, so the lane
                // visible above the pager was the one ABOVE the selection.
                // A chain's lane is its whole section (the chain clip and
                // its children live in one track), exactly as the <=218
                // panel state filtered it. sel219 guarantees a single
                // selection here, so this never touches multi-select.
                sel219 -> selIdForRestrict?.let { setOf(it) }
                !toolsPanelOpen -> null
                allLanesFit -> null
                selIdForRestrict != null -> setOf(selIdForRestrict)
                multiSelectIds.isNotEmpty() -> multiSelectIds
                else -> null
            }
            val restrictedTracks = restrictIds?.let { ids ->
                shownTracks.filter { t -> t.clips.any { c -> c.id in ids } }
                    .takeIf { it.isNotEmpty() }
            }
            val restrictedLanesH = restrictedTracks?.let { rt ->
                val lanesDp = rt.sumOf { t ->
                    (t.clips.maxOfOrNull { c -> com.example.ui.components.laneHeightFor(c.type, comfortDensity) }
                        ?: 20.dp).value.toDouble() + 3.0
                } - 3.0
                val chromeDp = 0f
                (3f + lanesDp.toFloat() + chromeDp).dp
            }
            var toolsGridH = 0.dp
            var toolsGridRows = 0
            // Build 219: in the selected state the in-flow stage stays
            // closed (the grid is the header-Layers sheet above the
            // pager instead); the publisher panels still publish their
            // full lists to that sheet, while the LANES follow the
            // build-220 restriction above (selected layer only).
            if (toolsPanelOpen && !sel219) {
                val layerFloor = restrictedLanesH ?: minLayerZoneH
                val gridBudgetH = (zonePoolH - layerFloor).coerceAtLeast(0.dp)
                val rowCap = if (restrictedTracks != null) Int.MAX_VALUE
                    else com.example.ui.components.TOOLS_GRID_MAX_ROWS
                toolsGridRows = com.example.ui.components.toolsGridRowsForHeight(gridBudgetH.value.toInt())
                    .coerceIn(1, rowCap)
                toolsGridH = com.example.ui.components
                    .toolsGridHeightDp(toolsGridTiles, toolsGridRows).dp +
                    com.example.ui.components.PANEL_STAGE_HEADER_DP.dp // build 214: the stage header
                // Pathological corner (every extra open on a short screen):
                // the grid never pushes the layer panel out of the zone.
                if (toolsGridH > zonePoolH) toolsGridH = zonePoolH
            }
            layerPanelH = (zonePoolH - toolsGridH).coerceAtLeast(0.dp)

            // Alight-style editor panels (Transform / Color / Blending): the play-controls card stays
            // exactly where it is. The panel starts right under it, at the timescale, so the selected
            // layer's strip takes the first layer row and the other layers are hidden behind the panel.
            // (The tools grid's height is NOT added here: these panels are bottom-anchored
            // over everything below the play controls, the in-flow grid included.)
            // Build 216: + workspaceH — the workspace controls row (36 dp)
            // sits between the play controls and the ruler now; without it
            // these panels would start 36 dp too high and cover that row
            // (and the undo / redo that live there). Lands at the ruler's
            // top, exactly the build-215 relationship.
            val panelTop = headerH + canvasH + playControlsH + workspaceH + onionRowH + scopesPanelH
            val panelH = (totalHeight - panelTop).coerceAtLeast(140.dp)
            // Build 269: the Text panel's OWNED zone — from the
            // canvas's bottom edge to the screen bottom (the
            // play-controls row included: at max height the panel's
            // top reaches exactly the canvas's bottom edge, never
            // above it — canvasH is untouched). While the panel is
            // open the timeline / tools stage / footer are not
            // composed at all (the swap in the Column below), so
            // this whole zone is the panel's drag range — not the
            // leftover strip under a still-laid-out timeline, which
            // is what squeezed build 268's panel to its minimum.
            val textZoneH = totalHeight - headerH - canvasH

            // The selected layer, drawn by the real timeline panel (identical look) as the first row.
            val layerRow: @Composable (String) -> Unit = { id ->
                com.example.ui.components.SelectedLayerRow(
                    clipId = id,
                    tracks = tracks,
                    playheadMs = playheadProvider,
                    totalDurationMs = totalDurationMs,
                    onSeekTo = { viewModel.seekTo(it) },
                    onScrubStart = { viewModel.pause() },
                    isPlaying = isPlaying,
                    onMoveClipInTime = { cid, delta -> viewModel.moveClipInTime(cid, delta) },
                    onBeginClipTimeDrag = { viewModel.beginAdjust() },
                    onTrimClipEdge = { cid, left, d -> viewModel.trimClipEdge(cid, left, d) },
                    onToggleClipVisibility = { cid -> viewModel.toggleClipVisibility(cid) },
                    pxPerMs = timelinePxPerMs,
                    onPxPerMsChange = { timelinePxPerMs = it },
                    waveforms = waveforms
                )
            }
            var transformResetTick by remember { mutableStateOf(0) }

            Column(modifier = Modifier.fillMaxSize()) {
                // 1. Header (1/18 of screen). While a layer is selected it
                //    shows that layer's header instead (build 211: the
                //    single-row slate design — back, the underlined name,
                //    duplicate, delete, circled three-dots; nothing else).
                val headerClip = selectedClipId?.let { sid -> tracks.flatMap { it.clips }.find { it.id == sid } }
                // Build 216: with ONE layer selected the app bar STAYS the
                // project bar — the layer's actions (rename / Edit /
                // Duplicate / Delete / Done) live in the contextual bar
                // above the dock (see below), wired to the same callbacks
                // this slot's build-211 LayerHeader used. Multi-select
                // keeps its count header.
                // Build 217: Save frame — the reference's top bar has no
                // save-frame button, so the action (unchanged) now lives
                // on the tools sheet's Save frame tile.
                val onSaveFrameAction: () -> Unit = {
                    // current canvas frame -> PNG in Pictures/Timeline Pro
                    nativePreview.captureFrame { bmp ->
                        if (bmp == null) {
                            scope.launch { snackbarHostState.showSnackbar("Could not read the frame") }
                        } else {
                            scope.launch {
                                val uri = withContext(Dispatchers.IO) {
                                    try { com.example.engine.FrameSaver.savePng(context, bmp) } finally { bmp.recycle() }
                                }
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(
                                    if (uri != null) "Frame saved (Pictures/Timeline Pro)" else "Could not save the frame"
                                )
                            }
                        }
                    }
                }
                if (multiSelectIds.isNotEmpty()) {
                    // Multi-select: the same slate bar with the honest
                    // count only (no rename / duplicate / delete — those
                    // act through the multi actions); back exits the mode.
                    com.example.ui.components.LayerHeader(
                        height = headerH,
                        name = "${multiSelectIds.size} layers",
                        onBack = { viewModel.exitMultiSelect() },
                        onRename = null
                    )
                } else if (sel219) {
                    // Build 219 (Sarowar's HTML reference v4): while ONE
                    // layer is selected the top bar IS the reference's
                    // selected header — back (deselect), the layer's real
                    // name (tap = rename), Layers (the all-tools grid),
                    // Delete, and More (the layer menu: duplicate,
                    // parent, lock, visibility, label, copy/paste and
                    // the panel-header resets live there in this state).
                    com.example.ui.components.SelectedHeader219(
                        height = headerH,
                        layerName = headerClip?.name ?: "",
                        onBack = { viewModel.selectClip(null) },
                        onRename = { renameTargetId = selectedClipId },
                        onLayers = { selGridOpen = !selGridOpen },
                        onDelete = { viewModel.deleteSelectedClip() },
                        locked = headerClip?.isLocked ?: false,
                        hidden = headerClip?.let { !it.isVisible } ?: false,
                        canParent = headerClip != null && headerClip.type != LayerType.GROUP,
                        hasClipboard = hasLayerClipboard,
                        onDuplicate = { viewModel.duplicateSelectedClip() },
                        onParent = { parentSheetClipId = selectedClipId },
                        onToggleLock = { selectedClipId?.let { viewModel.toggleClipLocked(it) } },
                        onToggleVisibility = { selectedClipId?.let { viewModel.toggleClipVisibility(it) } },
                        onLabel = { labelTargetId = selectedClipId },
                        onCopyLayer = {
                            val ok = viewModel.copySelectedLayer()
                            snackbarHostState.currentSnackbarData?.dismiss()
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    if (ok) "Layer copied" else "Groups and chains cannot be copied — use Duplicate"
                                )
                            }
                        },
                        onPasteLayer = if (hasLayerClipboard) ({
                            if (viewModel.pasteLayer()) {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                scope.launch { snackbarHostState.showSnackbar("Layer pasted") }
                            }
                        }) else null,
                        onResetTransform = { transformResetTick++ },
                        onResetBlend = {
                            headerClip?.let { c ->
                                viewModel.updateClip(c.id) {
                                    it.copy(opacity = 100f, blendMode = com.example.model.BlendModes.NORMAL)
                                }
                            }
                        },
                        onResetColor = {
                            headerClip?.let { c ->
                                val d = com.example.model.TimelineClip(id = "", name = "", type = LayerType.SHAPE, startMs = 0, durationMs = 0, color = 0)
                                viewModel.updateClipNoKeyframes(c.id) {
                                    it.copy(
                                        keyframes = it.keyframes.filterKeys { p -> !p.isColor },
                                        fillMode = com.example.model.FILL_SOLID, textColor = 0xFFFFFFFF,
                                        gradType = d.gradType, gradColor1 = d.gradColor1, gradColor2 = d.gradColor2,
                                        gradX1 = d.gradX1, gradY1 = d.gradY1, gradX2 = d.gradX2, gradY2 = d.gradY2,
                                        fillImageUri = null, fillImageMode = d.fillImageMode
                                    )
                                }
                            }
                        },
                        // Build 278: the reference top bar's right group —
                        // the REAL export resolution (the same value and
                        // popover the app header carries), Export as the
                        // white Next pill, and the tools-list search.
                        resolutionLabel = exportSettings.resolution.substringBefore(' ').uppercase(),
                        resolutionOptions = com.example.ui.components.ExportResolutions.map { it.first },
                        currentResolution = exportSettings.resolution,
                        onResolutionPick = { viewModel.setExportResolution(it) },
                        onExportClick = {
                            exportDone = false
                            exportedUri = null
                            viewModel.setExporting(false)
                            viewModel.setExportProgress(0f)
                            showExportDialog = true
                        },
                        onSearchClick = {
                            selToolsSearchOpen = !selToolsSearchOpen
                            if (!selToolsSearchOpen) selToolsQuery = ""
                        },
                        searchActive = selToolsSearchOpen,
                        // The displaced build-276 controls-bar items,
                        // housed in the header's chevron menu in this state.
                        onFullscreenClick = { showFullscreenPlayer = true },
                        gridOn = gridOn,
                        onToggleGrid = { gridOn = !gridOn },
                        onAddKeyframeClick = {
                            selectedClipId?.let { id ->
                                viewModel.toggleKeyframes(
                                    id,
                                    listOf(
                                        com.example.model.AnimProp.POSITION,
                                        com.example.model.AnimProp.SCALE,
                                        com.example.model.AnimProp.ROTATION
                                    )
                                )
                            }
                        }
                    )
                } else EditorHeader(
                    height = headerH,
                    aspectRatio = selectedAspectRatio,
                    onBackClick = { showProjects = true },
                    onAspectRatioClick = { showAspectRatioSheet = true },
                    // Build 217 (Sarowar's rule): the pill shows the app's
                    // REAL current export resolution and its popover lists
                    // the app's REAL export resolutions — the reference
                    // supplies only the pill's place, size and style.
                    resolutionLabel = exportSettings.resolution.substringBefore(' ').uppercase(),
                    resolutionOptions = com.example.ui.components.ExportResolutions.map { it.first },
                    currentResolution = exportSettings.resolution,
                    onResolutionPick = { viewModel.setExportResolution(it) },
                    // The ratio popover lists the app's REAL canvas
                    // aspect ratios in the reference's popover style.
                    ratioOptions = com.example.model.AspectRatio.values(),
                    onRatioPick = { viewModel.setAspectRatio(it) },
                    onExportClick = {
                        // Fresh state every time: a previous export must not leak into this one.
                        exportDone = false
                        exportedUri = null
                        viewModel.setExporting(false)
                        viewModel.setExportProgress(0f)
                        showExportDialog = true
                    }
                )

                // 2. Canvas Area (9/18 of screen)
                val trackOverlay: (@Composable androidx.compose.foundation.layout.BoxScope.() -> Unit)? =
                    if (trackSetup != null) {
                        {
                            if (trackSetup?.remove == true) {
                                if (removeStage == 0) {
                                    PlanarSetupOverlay(
                                        quad = planarQuad,
                                        onQuad = { planarQuad = it },
                                        onStart = { removeStage = 1 },
                                        onCancel = { trackSetup = null },
                                        startLabel = "Next",
                                        hint = "Drag the 4 corners onto the flat surface around the flaw"
                                    )
                                } else {
                                    RemoveMaskOverlay(
                                        paint = removePaint,
                                        onPaint = { removePaint = it },
                                        quad = planarQuad,
                                        useFrames = removeUseFrames,
                                        onUseFrames = { removeUseFrames = it },
                                        onBack = { removeStage = 0 },
                                        onStart = startRemove,
                                        onCancel = { trackSetup = null }
                                    )
                                }
                            } else if (trackSetup?.stabilize == true) {
                                PlanarSetupOverlay(
                                    quad = planarQuad,
                                    onQuad = { planarQuad = it },
                                    onStart = startStabilize,
                                    onCancel = { trackSetup = null },
                                    startLabel = "Stabilize",
                                    hint = "Drag the 4 corners onto a flat part that should stay still"
                                )
                            } else if (trackSetup?.planar == true) {
                                PlanarSetupOverlay(
                                    quad = planarQuad,
                                    onQuad = { planarQuad = it },
                                    onStart = startPlanarTracking,
                                    onCancel = { trackSetup = null }
                                )
                            } else {
                                TrackSetupOverlay(
                                    circle = trackCircle,
                                    onCircle = { trackCircle = it },
                                    onStart = startTracking,
                                    onCancel = { trackSetup = null },
                                    followRotation = trackFollowRot,
                                    onFollowRotation = { trackFollowRot = it },
                                    followScale = trackFollowScale,
                                    onFollowScale = { trackFollowScale = it }
                                )
                            }
                        }
                    } else if (trackRunning) {
                        {
                            if (planarRunning) PlanarRunOverlay(planarLive) else TrackRunOverlay(trackLive)
                        }
                    } else null
                // The canvas drag overlay's geometry is the media picture's (MaskEditOverlay maps the
                // layer as a fitted picture), so it engages for video / photo layers; on shape / text /
                // sticker / group layers the mask is edited with the panel's sliders instead (build 166).
                val maskEditClip = if (showClipMasksSheet) tracks.flatMap { it.clips }.firstOrNull {
                    it.id == selectedClipId && it.type == LayerType.VIDEO
                } else null
                // Node editing (build 177): the PATH layer whose points are being edited on the canvas.
                val editPointsClip = if (editPointsClipId != null) tracks.flatMap { it.clips }.firstOrNull {
                    it.id == editPointsClipId && it.shapePattern == "PATH"
                } else null
                val canvasOverlay: (@Composable androidx.compose.foundation.layout.BoxScope.() -> Unit)? =
                    if (showPenMode) {
                        {
                            com.example.ui.components.PenToolOverlay(
                                anchors = penAnchors,
                                closed = penClosed,
                                strokeWidthDp = penWidth,
                                onTap = { x, y -> penAnchors = com.example.model.PenPath.tap(penAnchors, x, y) },
                                onPull = { x, y -> penAnchors = com.example.model.PenPath.pull(penAnchors, x, y) },
                                onRelease = { pulled ->
                                    if (!pulled) penAnchors = com.example.model.PenPath.releaseTap(penAnchors)
                                },
                                onCloseTap = { penClosed = true }
                            )
                        }
                    } else if (editPointsClip != null && editPath != null) {
                        {
                            val t = playheadState.value
                            com.example.ui.components.NodeEditOverlay(
                                clip = com.example.engine.NativeRenderAt.renderAt(editPointsClip, t, t),
                                path = editPath!!,
                                selectedSub = editSelSub,
                                selectedIdx = editSelIdx,
                                onSelect = { s, i -> editSelSub = s; editSelIdx = i },
                                onDeselect = { editSelSub = -1; editSelIdx = -1 },
                                onGestureStart = { viewModel.beginAdjust() },
                                onMoveAnchor = { s, i, x, y ->
                                    // Read the state fresh: during a fast drag a captured
                                    // copy would be one event stale and drift the handles.
                                    val cur = editPath
                                    if (cur != null) {
                                        val np = com.example.model.PathEdit.moveAnchor(cur, s, i, x, y)
                                        editPath = np
                                        viewModel.setClipPathSegments(
                                            editPointsClip.id, com.example.model.PathEdit.toSegments(np)
                                        )
                                    }
                                },
                                onMoveHandle = { s, i, out, x, y ->
                                    val cur = editPath
                                    if (cur != null) {
                                        val np = com.example.model.PathEdit.moveHandle(cur, s, i, out, x, y)
                                        editPath = np
                                        viewModel.setClipPathSegments(
                                            editPointsClip.id, com.example.model.PathEdit.toSegments(np)
                                        )
                                    }
                                },
                                onAddPoint = { s, segIdx, tt ->
                                    val cur = editPath
                                    if (cur != null) {
                                        viewModel.beginAdjust()
                                        val (np, newIdx) = com.example.model.PathEdit.splitSegment(cur, s, segIdx, tt)
                                        if (newIdx >= 0) {
                                            editPath = np
                                            editSelSub = s
                                            editSelIdx = newIdx
                                            viewModel.setClipPathSegments(
                                                editPointsClip.id, com.example.model.PathEdit.toSegments(np)
                                            )
                                        }
                                    }
                                }
                            )
                        }
                    } else if (showDrawMode) {
                        {
                            com.example.ui.components.DrawVectorOverlay(
                                points = drawPoints,
                                strokeWidthDp = drawWidth,
                                closed = drawClosed,
                                onStroke = { drawPoints = it }
                            )
                        }
                    } else if (maskEditClip != null) {
                        {
                            val t = playheadState.value
                            com.example.ui.components.MaskEditOverlay(
                                clip = com.example.engine.NativeRenderAt.renderAt(maskEditClip, t, t),
                                playheadMs = t,
                                selectedId = maskSelectedId,
                                selectedPoint = maskSelPoint,
                                onSelectPoint = { maskSelPoint = it },
                                penPoints = maskPenPoints,
                                onPenAdd = { x, y ->
                                    val cur = maskPenPoints
                                    if (cur != null && cur.size < com.example.model.ClipMaskLibrary.MAX_POINTS) {
                                        maskPenPoints = cur + (x.coerceIn(0f, 1f) to y.coerceIn(0f, 1f))
                                    }
                                },
                                onMaskChange = { nm ->
                                    val list = tracks.flatMap { it.clips }.firstOrNull { it.id == maskEditClip.id }?.masks.orEmpty()
                                    viewModel.setClipMasks(maskEditClip.id, list.map { if (it.id == nm.id) nm else it })
                                }
                            )
                        }
                    } else trackOverlay
                CanvasArea(
                    nativePreview = nativePreview,
                    selectionHidden = showClipMasksSheet || showDrawMode || showPenMode || editPointsClipId != null || !transformBoxOn,
                    showGrid = gridOn,
                    snapEnabled = snapEnabled,
                    height = canvasH,
                    aspectRatio = selectedAspectRatio,
                    playheadMs = playheadProvider,
                    isPlaying = isPlaying,
                    tracks = shownTracks,
                    nativeTracks = tracks,
                    selectedClipId = selectedClipId,
                    onTogglePlayPause = { viewModel.togglePlayPause() },
                    onUpdateClipTransform = { id, x, y -> viewModel.updateClipTransform(id, x, y) },
                    onDragBake = { c, x, y -> viewModel.bakeDragClip(c, x, y) },
                    canvasDragEnabled = true,
                    onClipSelect = { viewModel.selectClip(it) },
                    onTextDoubleTap = { id ->
                        viewModel.selectClip(id)
                        viewModel.beginTextEdit()
                        editingTextId = id
                    },
                    onPreviewFrame = { w, d -> previewFrameWidthPx = w; previewDensity = d },
                    sharedTextSizes = canvasTextSizes,
                    externalSnapGuideX = transformSnapGuideX,
                    externalSnapGuideY = transformSnapGuideY,
                    onionSkin = onionSkin,
                    onionFps = exportSettings.frameRate,
                    onionDurationMs = totalDurationMs,
                    frameOverlay = canvasOverlay,
                    onSelectionBegin = { viewModel.beginAdjust() },
                    onSelectionTransform = { id, sc, rot ->
                        viewModel.setScaleRotation(id, sc, rot)
                    },
                    gradientEditId = editingColorId,
                    onGradientPoints = { id, x1, y1, x2, y2 ->
                        viewModel.updateClip(id) {
                            it.copy(gradX1 = x1, gradY1 = y1, gradX2 = x2, gradY2 = y2)
                        }
                    }
                )

                // 3. Play & Full Screen Section (1/18 of screen) — always visible (universal)
                // Build 206: the tools grid's utility actions — the same wiring
                // the build-202 More panel carried (beat mark, snap with
                // its build-199 persistence), hoisted so the transport row and
                // the grid sheet share the exact lambdas.
                val onBeatMarkAction: () -> Unit = {
                    val added = viewModel.toggleBeatMark(playheadState.value)
                    snackbarHostState.currentSnackbarData?.dismiss()
                    scope.launch { snackbarHostState.showSnackbar(if (added) "Beat mark added" else "Beat mark removed") }
                }
                val onSnapAction: () -> Unit = {
                    val next = !snapEnabled
                    viewModel.setSnapEnabled(next)
                    context.getSharedPreferences("editor", android.content.Context.MODE_PRIVATE)
                        .edit().putBoolean("snap_enabled", next).apply()
                }
                // Build 263: the controls bar's Tools button opens EXACTLY what
                // the timeline's layer-count pill used to open (the pill is
                // gone): in the selected state the selected state's grid
                // sheet, otherwise the in-flow tools panel.
                val onToolsAction: () -> Unit = {
                    if (sel219) selGridOpen = true else toolsPanelManual = true
                }
                // The selected clip panel's published overflow section
                // (null while nothing is selected or the panel fits whole).
                val moreClipSection = morePanelState.clipSection()
                // Build 211: the timeline bar's published actions (the
                // grid's head tiles while the tools panel is open).
                val barSection = barActionsState.section()
                if (sel219) {
                    // Build 278: the selected state's controls bar is the
                    // reference's (play + divider + select-clips, the
                    // stacked real timestamp, undo/redo with the redo
                    // dimmed on an empty stack). Select-clips enters
                    // multi-select with the selected clip checked first —
                    // the rail long-press's own transition. The displaced
                    // items (Fullscreen / Tools / Grid / Add-Keyframe)
                    // live in the selected header's chevron menu.
                    com.example.ui.components.SelectedControlsBar(
                        height = playControlsH,
                        isPlaying = isPlaying,
                        canUndo = canUndo,
                        canRedo = canRedo,
                        playheadMs = playheadState.value,
                        totalMs = totalDurationMs,
                        onPlayPauseClick = { viewModel.togglePlayPause() },
                        onSelectClipsClick = {
                            selectedClipId?.let { viewModel.enterMultiSelect(it) }
                        },
                        onUndoClick = { viewModel.undo() },
                        onRedoClick = { viewModel.redo() }
                    )
                } else PlayControlsSection(
                    height = playControlsH,
                    isPlaying = isPlaying,
                    canUndo = canUndo,
                    canRedo = canRedo,
                    onFullScreenClick = { showFullscreenPlayer = true },
                    onResolutionClick = { showResolutionSheet = true },
                    resolutionLabel = when (selectedResolution) {
                        com.example.model.PreviewResolution.FULL -> "Full"
                        com.example.model.PreviewResolution.HALF -> "1/2"
                        com.example.model.PreviewResolution.QUARTER -> "1/4"
                    },
                    onPreviousClick = { viewModel.jumpPrevious() },
                    onPlayPauseClick = { viewModel.togglePlayPause() },
                    onNextClick = { viewModel.jumpNext() },
                    onUndoClick = { viewModel.undo() },
                    onRedoClick = { viewModel.redo() },
                    // Build 214: the transport bar no longer carries a
                    // tools disc — the dock below owns panel opening (the
                    // no-selection toolbar's More item, the layer header's
                    // circled menu, auto-show on selection). These params
                    // are kept for caller compatibility only.
                    // Build 219: in the selected state the disc toggles
                    // that state's grid sheet (selGridOpen) instead of
                    // the in-flow stage override.
                    toolsGridExpanded = if (sel219) selGridOpen else toolsPanelOpen,
                    onToolsGridExpandedChange = { if (sel219) selGridOpen = it else toolsPanelManual = it },
                    toolsGridActive = snapEnabled || onionSkin.enabled || scopesOn ||
                        exportInMs != null || exportOutMs != null ||
                        (moreClipSection?.let { s -> s.tools.any { it.id in s.usedTools } } == true),
                    // Build 263: the controls bar's first right-group button
                    // is the TOOLS button (the snap magnet's old slot — Snap
                    // itself lives on as a tile in the sheet this opens).
                    onToolsClick = onToolsAction,
                    // Build 217: the rest of the reference's controls-bar
                    // right group — the grid toggle (the build-216
                    // workspace row) and Add-Keyframe, which drops
                    // POSITION+SCALE+ROTATION keyframes at the playhead
                    // on the selected layer (the view model's own
                    // keyframe toggle).
                    gridOn = gridOn,
                    onGridClick = { gridOn = !gridOn },
                    onAddKeyframeClick = {
                        selectedClipId?.let { id ->
                            viewModel.toggleKeyframes(
                                id,
                                listOf(
                                    com.example.model.AnimProp.POSITION,
                                    com.example.model.AnimProp.SCALE,
                                    com.example.model.AnimProp.ROTATION
                                )
                            )
                        }
                    }
                )

                // 3b. Onion-skin settings row (build 190) — only while the ghosts are
                // on; its height comes out of the lower zone's layer panel
                // (CANVAS LAW, build 207), so the canvas never moves.
                if (onionSkin.enabled) {
                    OnionSkinRow(
                        settings = onionSkin,
                        onCountChange = { viewModel.setOnionSkinCount(it) },
                        onOpacityChange = { viewModel.setOnionSkinOpacity(it) }
                    )
                }

                // 3c. Video scopes panel (build 196) — only while the scopes are on;
                // same height discipline as the onion row (out of the lower
                // zone, never the canvas).
                if (scopesOn) {
                    ScopesPanel(data = scopeData)
                }

                // Build 224: the panel call's larger lambdas, hoisted so the
                // native-timeline branch passes the SAME operations to its
                // overlays (publisher / selected bar / multi bar).
                val onDeleteCheckedLayersAction: () -> Unit = {
                    val r = viewModel.deleteMultiSelected()
                    if (r != null) {
                        val msg = buildString {
                            append("Deleted ${r.first} layer")
                            if (r.first != 1) append("s")
                            if (r.second > 0) append(" · ${r.second} locked skipped")
                        }
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(msg)
                        }
                    }
                }
                val onSpatialActionVal: (com.example.model.SpatialAction) -> Unit = { action ->
                    val t = playheadState.value
                    val fw = previewFrameWidthPx
                    if (fw > 1f) {
                        val fh = fw / selectedAspectRatio.ratioFloat
                        val rendered = shownTracks.flatMap { it.clips }
                            .filter {
                                it.id in multiSelectIds && it.isVisible && !it.isMask &&
                                    it.isActiveAt(t) && !it.isBehindCamera &&
                                    it.type != LayerType.AUDIO && it.type != LayerType.CHAIN
                            }
                            .map { com.example.engine.NativeRenderAt.renderAt(it, t, t) }
                        val rects = rendered.mapNotNull { rc ->
                            com.example.ui.components.snapRectOf(rc, fw, fh, previewDensity, canvasTextSizes, forDragged = true)
                                ?.let { r -> com.example.model.AlignRect(rc.id, r.left, r.top, r.right, r.bottom) }
                        }
                        // Build 199 (A8): the canvas-centre actions read against the
                        // FRAME (canvasDeltas); every other action is selection-relative.
                        val deltasPx = if (action == com.example.model.SpatialAction.CANVAS_CENTER_H ||
                            action == com.example.model.SpatialAction.CANVAS_CENTER_V
                        ) {
                            com.example.model.SpatialAlign.canvasDeltas(rects, fw, fh, action)
                        } else {
                            com.example.model.SpatialAlign.deltas(rects, action)
                        }
                        if (deltasPx.isNotEmpty()) {
                            val stored = HashMap<String, Pair<Float, Float>>()
                            for ((id, d) in deltasPx) {
                                val rc = rendered.firstOrNull { it.id == id } ?: continue
                                val df = rc.depthFactor.coerceAtLeast(0.001f)
                                stored[id] = (d.first / df) to (d.second / df)
                            }
                            viewModel.moveClipsBy(stored)
                        }
                    }
                }
                val onBooleanActionVal: (com.example.model.ShapeBooleanOp) -> Unit = { op ->
                    val t = playheadState.value
                    val fw = previewFrameWidthPx
                    val allClips = tracks.flatMap { it.clips }
                    val pair = multiSelectIds.mapNotNull { id -> allClips.firstOrNull { it.id == id } }
                    fun report(msg: String) {
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(msg)
                        }
                    }
                    if (fw > 1f && pair.size == 2) {
                        val fh = fw / selectedAspectRatio.ratioFloat
                        // Build 198: the frame evaluation and the combine run OFF
                        // the main thread — the combine is O(E^2) in the outlines'
                        // edges and a detailed pair froze the editor for seconds —
                        // and an over-budget pair is refused up front with an
                        // honest message instead of being computed at all. The
                        // result layer is added back on the main scope.
                        scope.launch(Dispatchers.Default) {
                            val rig = com.example.engine.ParentRig(allClips) { c, tm ->
                                com.example.engine.NativeRenderAt.renderAt(c, tm)
                            }
                            val ra = com.example.engine.ShapeBooleanGeometry.frameRings(
                                allClips, rig, pair[0], t, fw, fh, 1f, previewDensity
                            )
                            val rb = com.example.engine.ShapeBooleanGeometry.frameRings(
                                allClips, rig, pair[1], t, fw, fh, 1f, previewDensity
                            )
                            if (ra == null || rb == null) {
                                report("These two shapes cannot be combined")
                            } else if (com.example.model.ShapeBoolean.overBudget(ra, rb)) {
                                report("These shapes are too detailed to combine")
                            } else {
                                val result = com.example.model.ShapeBoolean.combine(ra, rb, op)
                                if (result.isEmpty()) {
                                    report(
                                        when (op) {
                                            com.example.model.ShapeBooleanOp.INTERSECT -> "The two shapes do not overlap"
                                            com.example.model.ShapeBooleanOp.SUBTRACT -> "Nothing is left after the cut"
                                            com.example.model.ShapeBooleanOp.XOR -> "The two shapes cancel each other out"
                                            com.example.model.ShapeBooleanOp.UNION -> "Nothing to combine"
                                        }
                                    )
                                } else {
                                    val raw = ArrayList<com.example.model.PathSeg>()
                                    for (ring in result) {
                                        ring.forEachIndexed { i, p ->
                                            raw += com.example.model.PathSeg(
                                                if (i == 0) com.example.model.PATH_OP_MOVE
                                                else com.example.model.PATH_OP_LINE,
                                                listOf((p.x / fh).toFloat(), (p.y / fh).toFloat())
                                            )
                                        }
                                        raw += com.example.model.PathSeg(com.example.model.PATH_OP_CLOSE)
                                    }
                                    val built = com.example.model.VectorDraw.normalize(raw, fw, fh, previewDensity)
                                    if (built == null) {
                                        report("Nothing to combine")
                                    } else {
                                        scope.launch {
                                            viewModel.addBooleanResultClip(
                                                drawn = built,
                                                name = op.displayName,
                                                fillFrom = pair[0],
                                                startMs = pair[0].startMs,
                                                durationMs = pair[0].durationMs
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                val onReplaceAction: () -> Unit = {
                    val target = tracks.flatMap { it.clips }.find { it.id == selectedClipId }
                    if (target != null && target.type == LayerType.VIDEO) {
                        replacePicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                        )
                    } else {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        scope.launch {
                            snackbarHostState.showSnackbar("Replace works on video and photo layers")
                        }
                    }
                }
                val onSpeedAction: (() -> Unit)? = run {
                    val sel = tracks.flatMap { it.clips }.find { it.id == selectedClipId }
                    if (sel != null && (sel.type == LayerType.AUDIO ||
                            (sel.type == LayerType.VIDEO && !sel.isImage && sel.uri != null))
                    ) {
                        {
                            viewModel.beginAdjust()
                            showAudioSpeedSheet = true
                        }
                    } else if (sel != null && sel.type == LayerType.STICKER) {
                        {
                            viewModel.beginAdjust()
                            showStickerSpeedSheet = true
                        }
                    } else null
                }
                val onReverseAction: (() -> Unit)? = run {
                    val sel = tracks.flatMap { it.clips }.find { it.id == selectedClipId }
                    if (sel != null && sel.type == LayerType.VIDEO && !sel.isImage && sel.uri != null) {
                        { startVideoReverse(sel.id) }
                    } else null
                }
                // Build 269 (Sarowar's correction on 268): while the
                // Text panel is open it OWNS the whole lower zone —
                // the timeline slot, the tools stage and the footer
                // below are NOT composed, exactly the swap every other
                // editor panel performs. No state is touched:
                // toolsPanelOpen, multi-select and the selection all
                // survive, and closing the panel (editingTextId =
                // null) recomposes everything exactly as it was.
                if (editingTextId == null) {
                // Build 224 fix round: the timeline slot subtree (ruler +
                // lanes, native + Compose branches) is extracted into
                // components/TimelineSlot.kt — inlined here it pushed this
                // composable's lambda over the JVM 64 KB per-method limit.
                TimelineSlot(
                    rulerH = rulerH,
                    layerPanelH = layerPanelH,
                    tracks = tracks,
                    shownTracks = shownTracks,
                    restrictedTracks = restrictedTracks,
                    playheadProvider = playheadProvider,
                    totalDurationMs = totalDurationMs,
                    selectedClipId = selectedClipId,
                    isPlaying = isPlaying,
                    isMasterMuted = isMasterMuted,
                    multiSelectIds = multiSelectIds,
                    waveforms = waveforms,
                    beatMarks = beatMarks,
                    exportInMs = exportInMs,
                    exportOutMs = exportOutMs,
                    timelinePxPerMs = timelinePxPerMs,
                    onTimelinePxPerMsChange = { timelinePxPerMs = it },
                    toolsPanelOpen = toolsPanelOpen,
                    barActionsState = barActionsState,
                    comfortDensity = comfortDensity,
                    onSpeedAction = onSpeedAction,
                    onReverseAction = onReverseAction,
                    onReplaceAction = onReplaceAction,
                    editingGroupId = editingGroupId,
                    viewModel = viewModel,
                    // Build 278: the selected lane's gradient add button —
                    // the dock's own add-media flow (the same picker).
                    onAddMediaAction = {
                        mediaPicker.launch(
                            androidx.activity.result.PickVisualMediaRequest(
                                androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageAndVideo
                            )
                        )
                    }
                )

                // 5b. Tools grid (build 206) — a sheet in NORMAL LAYOUT FLOW
                // between the timeline and the footer, never an overlay (the
                // build-202 More panel's clipped row is the failure this
                // replaces). Its height comes out of the lower zone's layer
                // panel in the layout math above (CANVAS LAW, build 207 —
                // the canvas never pays); toolsGridHeightDp is the shared
                // geometry, and maxRows is the zone's row budget for it.
                // Build 210: the grid is THE tools panel — it auto-shows on
                // selection (toolsPanelOpen) and carries the selected
                // panel's full tool list as its tiles, in ONE scrolling
                // list. Build 214: the footer's primary row is the DOCK —
                // it stays rendered while the stage is open (the panels
                // publish their full list via toolsInGrid AND keep their
                // primary row as the dock toolbar).
                // Build 219: not in the selected state — that state's
                // grid is the header-Layers sheet above the pager (the
                // in-flow stage has no room beside the 222 dp pager).
                if (toolsPanelOpen && !sel219) {
                    // Build 214: the tools panel opens in the PANEL STAGE —
                    // the dock's one panel architecture (header: title +
                    // layer name + close; content: the tools list). ITEM 1:
                    // with a selection the list is ONLY that layer's tools;
                    // the universal tools appear only in the no-selection
                    // (project) panel.
                    com.example.ui.components.PanelStage(
                        title = if (selectedClipId != null || multiSelectIds.isNotEmpty()) "Layer tools" else "Project tools",
                        layerName = headerClip?.name
                            ?: if (multiSelectIds.isNotEmpty()) "${multiSelectIds.size} layers" else null,
                        onClose = { toolsPanelManual = false },
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .height(toolsGridH)
                    ) {
                        com.example.ui.components.ToolsGridSheet(
                            exportInSet = exportInMs != null,
                            exportOutSet = exportOutMs != null,
                            onExportInClick = { viewModel.toggleExportInAtPlayhead() },
                            onExportOutClick = { viewModel.toggleExportOutAtPlayhead() },
                            onBeatMarkClick = onBeatMarkAction,
                            onionSkinOn = onionSkin.enabled,
                            onOnionSkinClick = { viewModel.setOnionSkinEnabled(!onionSkin.enabled) },
                            scopesOn = scopesOn,
                            onScopesClick = { viewModel.setScopesOn(!scopesOn) },
                            snapOn = snapEnabled,
                            onSnapClick = onSnapAction,
                            // Build 222: the selection-frame (transform box)
                            // visibility toggle, displaced from the controls
                            // bar by the snap toggle — same local state.
                            frameOn = transformBoxOn,
                            onFrameClick = { transformBoxOn = !transformBoxOn },
                            onCanvasClick = { showAspectRatioSheet = true },
                            // Build 217: the displaced functions, housed
                            // in this sheet (see ToolsGridSheet).
                            onPrevFrameClick = { viewModel.jumpPrevious() },
                            onNextFrameClick = { viewModel.jumpNext() },
                            previewLabel = when (selectedResolution) {
                                com.example.model.PreviewResolution.FULL -> "Full"
                                com.example.model.PreviewResolution.HALF -> "1/2"
                                com.example.model.PreviewResolution.QUARTER -> "1/4"
                            },
                            onPreviewClick = { showResolutionSheet = true },
                            onSaveFrameClick = onSaveFrameAction,
                            masterMuted = isMasterMuted,
                            onMasterAudioClick = { viewModel.toggleMasterAudio() },
                            densityComfort = comfortDensity,
                            onDensityClick = { comfortDensity = !comfortDensity },
                            // Build 218: the adds the 12-tile dock has no
                            // tile for live in this sheet.
                            onTemplatesClick = { showTemplates = true },
                            onControllerClick = { viewModel.addControllerLayer() },
                            clipOverflow = moreClipSection,
                            includeUtilities = selectedClipId == null && multiSelectIds.isEmpty(),
                            // Build 211: the bar actions head the list
                            // (SelectedBar / MultiBar tiles, in bar order).
                            barActions = barSection,
                            onCloseRequest = { toolsPanelManual = false },
                            maxRows = toolsGridRows,
                            modifier = Modifier
                        )
                    }
                }

                // 6. Footer: Clip Edit Tools Panel if clip is selected, otherwise Main Bottom Toolbar.
                // Build 260: a third state — while multi-select is active
                // the footer is the multi-select bar, swapped in
                // automatically in the dock's place (Sarowar's order).
                AnimatedContent(
                    targetState = when {
                        selectedClipId != null -> "clip:$selectedClipId"
                        multiSelectIds.isNotEmpty() -> "multi"
                        else -> "dock"
                    },
                    // Build 223: the standard chrome tween for the swap (was a spring):
                    // new bar slides up a little and fades in, the old one fades out.
                    transitionSpec = {
                        (fadeIn(amChromeSpec()) +
                            androidx.compose.animation.slideInVertically(
                                animationSpec = amChromeSpec(),
                                initialOffsetY = { it / 3 }
                            )) togetherWith
                            fadeOut(amChromeSpec())
                    },
                    label = "toolbarTransition"
                ) { targetKey ->
                    val targetClipId = targetKey.removePrefix("clip:")
                        .takeIf { targetKey.startsWith("clip:") }
                    if (targetKey == "multi") {
                        // The selection's toolbar, in the dock's place —
                        // no tap needed; it also publishes the bar's
                        // actions to the tools grid while that panel is
                        // open (build 211), exactly as the timeline
                        // overlay host did before build 260.
                        com.example.ui.components.MultiBarHost(
                            tracks = tracks,
                            multiSelectIds = multiSelectIds,
                            playheadMs = playheadProvider,
                            onAction = { viewModel.applyMultiAction(it) },
                            onSpatialAction = onSpatialActionVal,
                            onBooleanAction = onBooleanActionVal,
                            onDeleteChecked = onDeleteCheckedLayersAction,
                            onSelectAll = { viewModel.selectAllLayers() },
                            onExitMulti = { viewModel.exitMultiSelect() },
                            toolsPanelOpen = toolsPanelOpen,
                            barActionsPanel = barActionsState,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else if (targetClipId != null) {
                        val targetIsAudio = tracks.any { t ->
                            t.clips.any { it.id == targetClipId && it.type == LayerType.AUDIO }
                        }
                        val targetIsChain = tracks.any { t ->
                            t.clips.any { it.id == targetClipId && it.type == LayerType.CHAIN }
                        }
                        // Build 219: the selected branch is a column — the
                        // (0-height) publisher panel, then the pager.
                        Column(Modifier.fillMaxWidth()) {
                        if (targetIsChain) com.example.ui.components.ChainAddPanel(
                            // A Chain has no picture of its own: only ways to put layers into it (they go inside while it is selected).
                            // Build 214: footerH is the dock height — this panel is the dock's layer toolbar and always renders.
                            // Build 219: in the selected state the pager is
                            // the visible toolbar — this panel stays
                            // composed at 0 height as the tool publisher
                            // for the grid sheet and the pager.
                            height = if (sel219) 0.dp else footerH,
                            onBack = { viewModel.selectClip(null) },
                            onMedia = {
                                mediaPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                )
                            },
                            onText = {
                                val remaining = totalDurationMs - playheadState.value
                                val id = viewModel.addTextLayer(
                                    if (totalDurationMs > 0L && remaining >= 1000L) minOf(4000L, remaining) else 4000L
                                )
                                if (id.isNotEmpty()) editingTextId = id
                            },
                            onShape = { showAddShapeSheet = true },
                            onAudio = { audioPicker.launch(arrayOf("audio/*")) },
                            onStickers = { showStickerSheet = true },
                            onNull = { viewModel.addNullLayer() },
                            onController = { viewModel.addControllerLayer() },
                            onCamera = { viewModel.addCameraLayer() },
                            onDelete = { viewModel.deleteSelectedClip() },
                            morePanel = morePanelState,
                            toolsInGrid = toolsPanelOpen
                        ) else if (targetIsAudio) AudioClipToolsPanel(
                            // Build 214: footerH is the dock height — this panel is the dock's layer toolbar and always renders.
                            // Build 219: 0 height in the selected state (publisher only — see the chain panel).
                            height = if (sel219) 0.dp else footerH,
                            onDeselect = { viewModel.selectClip(null) },
                            onVolume = {
                                viewModel.beginAdjust()
                                showAudioVolumeSheet = true
                            },
                            onFade = {
                                viewModel.beginAdjust()
                                showAudioFadeSheet = true
                            },
                            onSpeed = {
                                viewModel.beginAdjust()
                                showAudioSpeedSheet = true
                            },
                            onReverse = { startAudioReverse(targetClipId) },
                            onDetectBeats = { startBeatDetect(targetClipId) },
                            onDucking = {
                                viewModel.beginAdjust()
                                showAudioDuckingSheet = true
                            },
                            onNoiseReduction = {
                                viewModel.beginAdjust()
                                showAudioNoiseSheet = true
                            },
                            onRename = { renameTargetId = targetClipId },
                            // Build 199: layer actions for audio layers too (A1/A6/A2/A7).
                            onLockLayer = { viewModel.toggleClipLocked(targetClipId) },
                            onSoloLayer = { viewModel.toggleSolo(targetClipId) },
                            onLabelColor = { labelTargetId = targetClipId },
                            onCopyLayer = {
                                val ok = viewModel.copySelectedLayer()
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    snackbarHostState.showSnackbar(if (ok) "Layer copied" else "This layer cannot be copied")
                                }
                            },
                            onPasteLayer = if (hasLayerClipboard) ({
                                if (viewModel.pasteLayer()) {
                                    scope.launch {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        snackbarHostState.showSnackbar("Layer pasted")
                                    }
                                }
                            }) else null,
                            // Used-tool state (build 201, audit S-7): the same
                            // union the visual panel below receives, so Lock /
                            // Solo / Label read white-when-on here too.
                            usedTools = tracks.flatMap { it.clips }.firstOrNull { it.id == targetClipId }
                                ?.let { c ->
                                    com.example.model.UsedTools.usedToolsOf(c) +
                                        (if (c.isLocked) setOf("lock") else emptySet()) +
                                        (if (soloClipId == c.id) setOf("solo") else emptySet()) +
                                        (if (c.color != com.example.model.defaultClipColor(c.type)) setOf("label") else emptySet())
                                } ?: emptySet(),
                            morePanel = morePanelState,
                            toolsInGrid = toolsPanelOpen
                        ) else ClipEditToolsPanel(
                            // Build 214: footerH is the dock height — this panel is the dock's layer toolbar and always renders.
                            // Build 219: 0 height in the selected state (publisher only — see the chain panel).
                            height = if (sel219) 0.dp else footerH,
                            // Null / 3D Camera: no picture, so no Effects / Animations / Color / Crop / Blend; only what moves them.
                            // Controller (build 155 — Sarowar's scope correction): ONLY the five tools whose
                            // edits fan out to the connected layers (Transform, Effects, Blend, Color,
                            // Animations — ControllerPanel.TOOLS). This supersedes build 146's full-panel parity.
                            onlyTools = when {
                                tracks.any { t -> t.clips.any { it.id == targetClipId && it.type == LayerType.CONTROLLER } } ->
                                    com.example.model.ControllerPanel.TOOLS
                                tracks.any { t -> t.clips.any { it.id == targetClipId && (it.type == LayerType.NULL || it.type == LayerType.CAMERA) } } ->
                                    setOf("transform", "parent", "rename")
                                // Build 262: a 3D Space has no picture of its own either — its panel,
                                // Transform (its camera, keyframable), Blending (the whole scene's
                                // opacity / blend) and the housekeeping tools.
                                tracks.any { t -> t.clips.any { it.id == targetClipId && it.type == LayerType.SPACE3D } } ->
                                    setOf("space3d", "transform", "blend", "parent", "rename")
                                else -> null
                            },
                            onSpace3d = if (tracks.flatMap { it.clips }.any { it.id == targetClipId && it.type == LayerType.SPACE3D }) {
                                {
                                    val target = tracks.flatMap { it.clips }.find { it.id == selectedClipId }
                                    if (target != null && !target.isActiveAt(playheadState.value)) {
                                        viewModel.seekTo(target.startMs)
                                    }
                                    viewModel.beginAdjust()
                                    showSpaceMode = true
                                }
                            } else null,
                            onDeselect = { viewModel.selectClip(null) },
                            onEffects = {
                                // Effects are drawn by the C++ engine on every picture layer: video, photo, text, shape, sticker.
                                val target = tracks.flatMap { it.clips }.find { it.id == selectedClipId }
                                if (target != null && target.type != LayerType.AUDIO && target.type != LayerType.NULL && target.type != LayerType.CAMERA && target.type != LayerType.CHAIN && target.type != LayerType.GROUP) {
                                    if (!target.isActiveAt(playheadState.value)) {
                                        viewModel.seekTo(target.startMs)
                                    }
                                    // One undo step for everything tried in the panel.
                                    viewModel.beginAdjust()
                                    showClipEffectsSheet = true
                                } else {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Effects do not work on audio, Null, Camera, Chain and Group layers")
                                    }
                                }
                            },
                            onMasks = {
                                // Masks (shapes with feather / invert / combine modes) work on every
                                // layer with a picture (build 166, item 2): video / photo, shape, text,
                                // sticker and group layers — the engines apply a layer's own masks on
                                // all of them, in preview and export alike. Layers without a picture
                                // (audio, Null, Camera, Chain, Controller) have nothing to mask.
                                val target = tracks.flatMap { it.clips }.find { it.id == selectedClipId }
                                if (target != null && (target.type == LayerType.VIDEO || target.type == LayerType.SHAPE ||
                                        target.type == LayerType.TEXT || target.type == LayerType.STICKER ||
                                        target.type == LayerType.GROUP)
                                ) {
                                    if (!target.isActiveAt(playheadState.value)) {
                                        viewModel.seekTo(target.startMs)
                                    }
                                    viewModel.pause()
                                    viewModel.beginAdjust()
                                    maskSelectedId = target.masks.firstOrNull()?.id
                                    maskSelPoint = -1
                                    maskPenPoints = null
                                    showClipMasksSheet = true
                                } else {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Masks work on video, photo, shape, text, sticker and group layers")
                                    }
                                }
                            },
                            onAnimations = {
                                // Animations of the selected layer: jump to its start if the playhead is outside it.
                                val target = tracks.flatMap { it.clips }.find { it.id == selectedClipId }
                                if (target != null && !target.isActiveAt(playheadState.value)) {
                                    viewModel.seekTo(target.startMs)
                                }
                                // One undo step for everything tried in the panel.
                                viewModel.beginAdjust()
                                showClipAnimationsSheet = true
                            },
                            onColor = {
                                // Color = the fill of a shape or text layer (none / solid / gradient).
                                // A Controller takes it too (build 155): the edit fans out to its
                                // connected shape / text layers (ControllerFanOut).
                                val target = tracks.flatMap { it.clips }.find { it.id == selectedClipId }
                                if (target != null && (target.type == LayerType.SHAPE || target.type == LayerType.TEXT || target.type == LayerType.CONTROLLER)) {
                                    if (!target.isActiveAt(playheadState.value)) {
                                        viewModel.seekTo(target.startMs)
                                    }
                                    viewModel.beginAdjust()
                                    editingColorId = target.id
                                } else {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Color works on shape and text layers")
                                    }
                                }
                            },
                            onTransform = {
                                // Open Transform on the selected layer: if the playhead is outside it,
                                // jump to the layer's start so the layer is visible straight away.
                                val target = tracks.flatMap { it.clips }.find { it.id == selectedClipId }
                                if (target != null && !target.isActiveAt(playheadState.value)) {
                                    viewModel.seekTo(target.startMs)
                                }
                                showTransformMode = true
                            },
                            onCrop = {
                                // Open Crop on the selected layer; jump to its start if the playhead is outside it.
                                val target = tracks.flatMap { it.clips }.find { it.id == selectedClipId }
                                if (target != null && !target.isActiveAt(playheadState.value)) {
                                    viewModel.seekTo(target.startMs)
                                }
                                viewModel.beginAdjust()
                                showClipCropSheet = true
                            },
                            onBlend = {
                                // Blending works on every visual layer: open it on the selected one and
                                // jump to the layer's start if the playhead is outside it.
                                val target = tracks.flatMap { it.clips }.find { it.id == selectedClipId }
                                if (target != null) {
                                    if (!target.isActiveAt(playheadState.value)) {
                                        viewModel.seekTo(target.startMs)
                                    }
                                    viewModel.beginAdjust()
                                    editingBlendId = target.id
                                }
                            },
                            onCutout = {
                                // Cutout (person only, RVM): a photo is replaced by its cutout picture;
                                // a video gets a mask for EVERY frame (preview + export). Tap again to remove.
                                val target = tracks.flatMap { it.clips }.find { it.id == selectedClipId }
                                val srcUri = target?.uri
                                snackbarHostState.currentSnackbarData?.dismiss()
                                if (target == null || target.type != LayerType.VIDEO || srcUri == null) {
                                    scope.launch { snackbarHostState.showSnackbar("Cutout works on video and photo layers") }
                                } else if (cutoutProgress != null) {
                                    scope.launch { snackbarHostState.showSnackbar("A cutout is already running") }
                                } else if (!target.isImage && target.cutoutDir != null) {
                                    viewModel.beginAdjust()
                                    viewModel.updateClip(target.id) {
                                        it.copy(cutoutDir = null, cutoutFps = 0f, cutoutStartMs = 0L, cutoutFrames = 0)
                                    }
                                    scope.launch { snackbarHostState.showSnackbar("Cutout removed") }
                                } else if (target.isImage) {
                                    // Photo cutout is RVM-only since build 237 (the ML Kit selfie fallback
                                    // is gone): without the model on the phone, the one-time download
                                    // dialog is the only path — exactly like video cutout below.
                                    if (!com.example.engine.RvmEngine.isAvailable(context)) {
                                        askModelDownload = target
                                    } else {
                                        runPhotoCutout(target, false)
                                    }
                                } else if (!com.example.engine.RvmEngine.isAvailable(context)) {
                                    askModelDownload = target
                                } else {
                                    runVideoCutout(target, false)
                                }
                            },
                            onVolume = if (tracks.flatMap { it.clips }.any {
                                    it.id == targetClipId && it.type == LayerType.VIDEO && !it.isImage && it.uri != null
                                }
                            ) {
                                {
                                    viewModel.beginAdjust()
                                    showAudioVolumeSheet = true
                                }
                            } else null,
                            onTrack = if (tracks.flatMap { it.clips }.any {
                                    it.id == targetClipId && it.type == LayerType.VIDEO && !it.isImage && it.uri != null
                                }
                            ) {
                                { requestTrack(targetClipId) }
                            } else null,
                            onRemove = if (tracks.flatMap { it.clips }.any {
                                    it.id == targetClipId && it.type == LayerType.VIDEO && !it.isImage && it.uri != null
                                }
                            ) {
                                { requestRemove(targetClipId) }
                            } else null,
                            onStabilize = if (tracks.flatMap { it.clips }.any {
                                    it.id == targetClipId && it.type == LayerType.VIDEO && !it.isImage && it.uri != null
                                }
                            ) {
                                { requestStabilize(targetClipId) }
                            } else null,
                            onFaceAi = if (tracks.flatMap { it.clips }.any {
                                    it.id == targetClipId && it.type == LayerType.VIDEO && !it.isImage && it.uri != null
                                }
                            ) {
                                { requestFaceAi(targetClipId) }
                            } else null,
                            onFaceSwap = if (tracks.flatMap { it.clips }.any {
                                    it.id == targetClipId && it.type == LayerType.VIDEO && !it.isImage && it.uri != null
                                }
                            ) {
                                { requestFaceSwap(targetClipId) }
                            } else null,
                            onEditText = if (tracks.flatMap { it.clips }
                                    .any { it.id == targetClipId && it.type == LayerType.TEXT }
                            ) {
                                {
                                    viewModel.beginTextEdit()
                                    editingTextId = targetClipId
                                }
                            } else null,
                            onEditShape = if (tracks.flatMap { it.clips }
                                    .any { it.id == targetClipId && it.type == LayerType.SHAPE }
                            ) {
                                {
                                    // One undo step for the whole editing session (chip + save).
                                    viewModel.beginAdjust()
                                    editShapeClipId = targetClipId
                                }
                            } else null,
                            onEditPoints = if (tracks.flatMap { it.clips }
                                    .any {
                                        it.id == targetClipId && it.type == LayerType.SHAPE &&
                                            it.shapePattern == "PATH" && it.pathSegments.isNotEmpty()
                                    }
                            ) {
                                {
                                    // Node editing (build 177): the working anchors are the
                                    // layer's stored segments, converted once on entry
                                    // (QUAD -> CUBIC inside PathEdit); edits write back live.
                                    val target = tracks.flatMap { it.clips }.find { it.id == targetClipId }
                                    if (target != null) {
                                        if (!target.isActiveAt(playheadState.value)) {
                                            viewModel.seekTo(target.startMs)
                                        }
                                        viewModel.pause()
                                        editPath = com.example.model.PathEdit.fromSegments(target.pathSegments)
                                        editSelSub = -1
                                        editSelIdx = -1
                                        editPointsClipId = targetClipId
                                    }
                                }
                            } else null,
                            onParent = if (tracks.flatMap { it.clips }.any { it.id == targetClipId && it.type == LayerType.GROUP }) null
                            else { { parentSheetClipId = targetClipId } },
                            onUngroup = if (tracks.flatMap { it.clips }.any { it.id == targetClipId && it.type == LayerType.GROUP }) {
                                {
                                    viewModel.ungroupSelected()
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    scope.launch { snackbarHostState.showSnackbar("Group ungrouped") }
                                }
                            } else null,
                            onSaveTemplate = if (tracks.flatMap { it.clips }.any { it.id == targetClipId && it.type == LayerType.GROUP }) {
                                { saveTemplateGroupId = targetClipId }
                            } else null,
                            onEditGroup = if (tracks.flatMap { it.clips }.any { it.id == targetClipId && it.type == LayerType.GROUP }) {
                                { viewModel.enterGroup(targetClipId) }
                            } else null,
                            onRename = { renameTargetId = targetClipId },
                            onFreeze = if (tracks.flatMap { it.clips }.any {
                                    it.id == targetClipId && it.type == LayerType.VIDEO && !it.isImage && it.uri != null
                                }
                            ) {
                                { startFreezeFrame(targetClipId) }
                            } else null,
                            // Extract audio (build 203): the video layer's sound becomes
                            // its own audio layer below it; the video layer is muted via
                            // its volume. The audio-stream probe runs off the main thread;
                            // every refusal is worded, never silent.
                            onExtractAudio = if (tracks.flatMap { it.clips }.any {
                                    it.id == targetClipId && it.type == LayerType.VIDEO && !it.isImage && it.uri != null
                                }
                            ) {
                                {
                                    val target = tracks.flatMap { it.clips }.find { it.id == targetClipId }
                                    val uriStr = target?.uri
                                    if (target != null && uriStr != null) {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        scope.launch {
                                            val has = withContext(Dispatchers.IO) {
                                                MediaImporter.hasAudio(context, android.net.Uri.parse(uriStr))
                                            }
                                            when (val r = viewModel.extractAudioFromLayer(target.id, has)) {
                                                is com.example.model.ExtractAudio.Outcome.Done ->
                                                    snackbarHostState.showSnackbar("Audio extracted — the video layer's volume is now 0")
                                                is com.example.model.ExtractAudio.Outcome.Refused ->
                                                    snackbarHostState.showSnackbar(
                                                        when (r.fail) {
                                                            com.example.model.ExtractAudio.Fail.NO_AUDIO ->
                                                                "This video has no sound to extract"
                                                            com.example.model.ExtractAudio.Fail.LOCKED ->
                                                                "The layer is locked — unlock it to extract its audio"
                                                            com.example.model.ExtractAudio.Fail.NOT_VIDEO ->
                                                                "Extract audio works on video layers"
                                                        }
                                                    )
                                            }
                                        }
                                    }
                                }
                            } else null,
                            // Clipboard (build 176): copy / paste keyframes + effects.
                            // Paste is only offered while the clipboard holds something.
                            onCopyKeyframes = {
                                val ok = viewModel.copySelectedKeyframes()
                                snackbarHostState.currentSnackbarData?.dismiss()
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (ok) "Keyframes copied" else "This layer has no keyframes to copy"
                                    )
                                }
                            },
                            onPasteKeyframes = if (hasKeyframesClipboard) {
                                {
                                    if (viewModel.pasteKeyframes()) {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        scope.launch { snackbarHostState.showSnackbar("Keyframes pasted at the playhead") }
                                    }
                                }
                            } else null,
                            onCopyEffects = {
                                val ok = viewModel.copySelectedEffects()
                                snackbarHostState.currentSnackbarData?.dismiss()
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (ok) "Effects copied" else "This layer has no effects to copy"
                                    )
                                }
                            },
                            onPasteEffects = if (hasEffectsClipboard) {
                                {
                                    if (viewModel.pasteEffects()) {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        scope.launch { snackbarHostState.showSnackbar("Effects pasted (replaced)") }
                                    }
                                }
                            } else null,
                            // Build 199 layer actions: lock (A1), solo (A6), colour label
                            // (A2), clear keyframes (A5 — only while the layer has any),
                            // copy / paste whole layer (A7).
                            onLockLayer = { viewModel.toggleClipLocked(targetClipId) },
                            onSoloLayer = { viewModel.toggleSolo(targetClipId) },
                            onLabelColor = { labelTargetId = targetClipId },
                            onClearKeyframes = if (tracks.flatMap { it.clips }.any {
                                    it.id == targetClipId && it.keyframes.values.any { kfs -> kfs.isNotEmpty() }
                                }
                            ) {
                                {
                                    if (viewModel.clearAllKeyframes(targetClipId)) {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        scope.launch { snackbarHostState.showSnackbar("Keyframes cleared") }
                                    }
                                }
                            } else null,
                            onCopyLayer = {
                                val ok = viewModel.copySelectedLayer()
                                snackbarHostState.currentSnackbarData?.dismiss()
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (ok) "Layer copied" else "Groups and chains cannot be copied — use Duplicate"
                                    )
                                }
                            },
                            onPasteLayer = if (hasLayerClipboard) {
                                {
                                    if (viewModel.pasteLayer()) {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        scope.launch { snackbarHostState.showSnackbar("Layer pasted") }
                                    }
                                }
                            } else null,
                            // Used-tool state (build 166, item 5): the tools already applied
                            // to this layer read white, the rest grey (UsedTools' rule).
                            // Build 199 unions the new tools' states in here (UsedTools
                            // itself is harness-pinned and stays untouched): locked reads
                            // white, the solo tool reads white on the soloed layer, and the
                            // label tool reads white on a non-default label colour.
                            usedTools = tracks.flatMap { it.clips }.firstOrNull { it.id == targetClipId }
                                ?.let { c ->
                                    com.example.model.UsedTools.usedToolsOf(c) +
                                        (if (c.isLocked) setOf("lock") else emptySet()) +
                                        (if (soloClipId == c.id) setOf("solo") else emptySet()) +
                                        (if (c.color != com.example.model.defaultClipColor(c.type)) setOf("label") else emptySet())
                                } ?: emptySet(),
                            morePanel = morePanelState,
                            toolsInGrid = toolsPanelOpen
                        )
                        if (sel219) {
                            // Build 277 (Sarowar's HTML reference
                            // ai_studio_code__98.html): the selected
                            // layer's tools surface — a QUICK STRIP of
                            // pill buttons over a scrolling TOOLS LIST,
                            // replacing the build-219 3-page pager in
                            // the same 170 dp footer slot. Panel-type
                            // tools dispatch through the publisher
                            // panel's own tool list (the
                            // ClipOverflowSection IS the availability
                            // truth: a tool the panel does not offer
                            // this layer type is absent there and
                            // renders DISABLED here, in place, never
                            // removed). Tapping the open panel's tool
                            // again closes its panel. Tools the
                            // reference list omits ride BELOW the
                            // reference rows in the same list, in the
                            // publisher's own order — nothing is lost.
                            val clip219 = tracks.flatMap { it.clips }.firstOrNull { it.id == targetClipId }
                            if (clip219 != null) {
                                val type219 = clip219.type
                                val section219 = moreClipSection
                                fun has219(id: String) = section219?.tools?.any { it.id == id } == true
                                fun icon219(id: String, fallback: androidx.compose.ui.graphics.vector.ImageVector) =
                                    section219?.tools?.firstOrNull { it.id == id }?.icon ?: fallback
                                fun fire219(id: String) {
                                    val s = section219 ?: return
                                    s.tools.firstOrNull { it.id == id }?.let { s.onTool(it) }
                                }
                                val ph219 = playheadState.value
                                val isVideoMedia219 = type219 == LayerType.VIDEO && !clip219.isImage && clip219.uri != null
                                fun panelEntry(
                                    toolId: String,
                                    label: String,
                                    fallback: androidx.compose.ui.graphics.vector.ImageVector,
                                    badge: com.example.ui.components.SelToolBadge? = null,
                                    entryId: String = toolId,
                                    isOpen: Boolean,
                                    close: () -> Unit
                                ) = com.example.ui.components.SelToolEntry(
                                    id = entryId, label = label, icon = icon219(toolId, fallback), badge = badge,
                                    enabled = has219(toolId), active = isOpen,
                                    onClick = { if (isOpen) close() else fire219(toolId) }
                                )
                                fun actionEntry(
                                    id: String,
                                    label: String,
                                    icon: androidx.compose.ui.graphics.vector.ImageVector,
                                    badge: com.example.ui.components.SelToolBadge? = null,
                                    enabled: Boolean = true,
                                    active: Boolean = false,
                                    iconRotate: Float = 0f,
                                    onClick: () -> Unit = {}
                                ) = com.example.ui.components.SelToolEntry(
                                    id = id, label = label, icon = icon, badge = badge,
                                    enabled = enabled, active = active, iconRotate = iconRotate, onClick = onClick
                                )
                                fun glyphEntry(
                                    id: String,
                                    label: String,
                                    fallback: androidx.compose.ui.graphics.vector.ImageVector,
                                    enabled: Boolean = true,
                                    draw: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit,
                                    onClick: () -> Unit = {}
                                ) = com.example.ui.components.SelToolEntry(
                                    id = id, label = label, icon = fallback,
                                    enabled = enabled, onClick = onClick, glyphDraw = draw
                                )
                                // The reference's quick strip, in its
                                // order. Active = real state only: a
                                // flipped / soloed / locked layer reads
                                // gold; the momentary actions never do.
                                val strip277 = listOf(
                                    glyphEntry("trim_left", "Trim Left", Icons.Default.BorderLeft,
                                        enabled = type219 != LayerType.CHAIN && ph219 > clip219.startMs,
                                        draw = { drawTrimGlyph(androidx.compose.ui.graphics.Color.White, trimLeft = true) },
                                        onClick = {
                                            val d = ph219 - clip219.startMs
                                            if (d > 0) { viewModel.beginAdjust(); viewModel.trimClipEdge(clip219.id, true, d) }
                                        }),
                                    glyphEntry("split", "Split", Icons.Default.ContentCut,
                                        enabled = type219 != LayerType.CHAIN,
                                        draw = { drawSplitGlyph(androidx.compose.ui.graphics.Color.White) },
                                        onClick = {
                                            viewModel.splitSelectedClip()
                                        }),
                                    glyphEntry("trim_right", "Trim Right", Icons.Default.BorderRight,
                                        enabled = type219 != LayerType.CHAIN && ph219 < clip219.endMs,
                                        draw = { drawTrimGlyph(androidx.compose.ui.graphics.Color.White, trimLeft = false) },
                                        onClick = {
                                            val d = ph219 - clip219.endMs
                                            if (d < 0) { viewModel.beginAdjust(); viewModel.trimClipEdge(clip219.id, false, d) }
                                        }),
                                    actionEntry("flip_v", "Flip V", Icons.Default.Flip,
                                        enabled = type219 != LayerType.AUDIO && type219 != LayerType.CHAIN,
                                        active = clip219.isFlippedV,
                                        iconRotate = 90f,
                                        onClick = { viewModel.flipVerticalSelectedClip() }),
                                    actionEntry("flip_h", "Flip H", Icons.Default.Flip,
                                        enabled = type219 != LayerType.AUDIO && type219 != LayerType.CHAIN,
                                        active = clip219.isFlippedH,
                                        onClick = { viewModel.flipHorizontalSelectedClip() }),
                                    actionEntry("solo", "Solo", Icons.Default.Visibility,
                                        active = soloClipId == clip219.id,
                                        onClick = { viewModel.toggleSolo(clip219.id) }),
                                    actionEntry("lock", "Lock", Icons.Default.Lock,
                                        active = clip219.isLocked,
                                        onClick = { viewModel.toggleClipLocked(clip219.id) }),
                                    actionEntry("replace", "Replace", Icons.Default.FindReplace,
                                        enabled = type219 == LayerType.VIDEO,
                                        onClick = {
                                            replacePicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                            )
                                        })
                                )
                                // The reference's tools list, in its order.
                                val editTarget219 = when {
                                    type219 == LayerType.TEXT -> Triple("edit_text", "Edit Text", Icons.Default.TextFields)
                                    type219 == LayerType.SHAPE -> Triple("edit_shape", "Edit Shape", Icons.Default.Category)
                                    type219 == LayerType.GROUP -> Triple("edit_group", "Edit Group", Icons.Default.Widgets)
                                    else -> null
                                }
                                val list277 = listOf(
                                    actionEntry("speed", "Speed", Icons.Default.Speed,
                                        enabled = type219 == LayerType.AUDIO || isVideoMedia219 || type219 == LayerType.STICKER,
                                        active = showAudioSpeedSheet || showStickerSpeedSheet,
                                        onClick = {
                                            if (showAudioSpeedSheet) showAudioSpeedSheet = false
                                            else if (showStickerSpeedSheet) showStickerSpeedSheet = false
                                            else if (type219 == LayerType.STICKER) { viewModel.beginAdjust(); showStickerSpeedSheet = true }
                                            else { viewModel.beginAdjust(); showAudioSpeedSheet = true }
                                        }),
                                    actionEntry("audio_mute", "Audio Mute",
                                        if (clip219.isMuted) Icons.AutoMirrored.Filled.VolumeOff
                                        else Icons.AutoMirrored.Filled.VolumeUp,
                                        enabled = type219 == LayerType.AUDIO || isVideoMedia219,
                                        active = clip219.isMuted,
                                        onClick = { viewModel.setClipMuted(clip219.id, !clip219.isMuted) }),
                                    panelEntry("color", "Color & Fill", Icons.Default.FormatColorFill,
                                        isOpen = editingColorId != null, close = { editingColorId = null }),
                                    // Border & Shadow: the text editor's
                                    // Stroke/Shadow tabs (text) and the
                                    // shape editor's Stroke/Shadow tabs
                                    // (shape) ARE the app's border+shadow
                                    // panels; media has no border/shadow
                                    // control, so it renders disabled.
                                    com.example.ui.components.SelToolEntry(
                                        id = "border_shadow", label = "Border & Shadow",
                                        icon = Icons.Default.BorderOuter,
                                        enabled = type219 == LayerType.TEXT || type219 == LayerType.SHAPE,
                                        active = editingTextId != null || editShapeClipId != null,
                                        onClick = {
                                            if (editingTextId != null) { eyedropperCallback = null; editingTextId = null }
                                            else if (editShapeClipId != null) editShapeClipId = null
                                            else fire219(if (type219 == LayerType.TEXT) "edit_text" else "edit_shape")
                                        }),
                                    panelEntry("blend", "Blending & Opacity", Icons.Default.Opacity,
                                        isOpen = editingBlendId != null, close = { editingBlendId = null }),
                                    panelEntry("transform", "Move & Transform", Icons.Default.OpenWith,
                                        isOpen = showTransformMode, close = { showTransformMode = false }),
                                    // The layer's primary editor, in the
                                    // reference's Edit Shape slot: Edit
                                    // Shape (shape) / Edit Text (text) /
                                    // Edit Group (group); layers without
                                    // one render it disabled, in place.
                                    com.example.ui.components.SelToolEntry(
                                        id = editTarget219?.first ?: "edit_text",
                                        label = editTarget219?.second ?: "Edit Text",
                                        icon = editTarget219?.third ?: Icons.Default.TextFields,
                                        enabled = editTarget219 != null && has219(editTarget219.first),
                                        active = editingTextId != null || editShapeClipId != null,
                                        onClick = {
                                            val t = editTarget219
                                            if (t != null) {
                                                if (editingTextId != null) { eyedropperCallback = null; editingTextId = null }
                                                else if (editShapeClipId != null) editShapeClipId = null
                                                else fire219(t.first)
                                            }
                                        }),
                                    // Presets = the app's animation
                                    // presets (AnimPresets live in the
                                    // Animations sheet).
                                    panelEntry("animations", "Presets", Icons.Default.Star,
                                        badge = com.example.ui.components.SelToolBadge.NEW,
                                        entryId = "presets",
                                        isOpen = showClipAnimationsSheet, close = { showClipAnimationsSheet = false }),
                                    panelEntry("effects", "Effects", Icons.Default.AutoAwesome,
                                        isOpen = showClipEffectsSheet, close = { showClipEffectsSheet = false }),
                                    panelEntry("crop", "Crop", Icons.Default.Crop,
                                        isOpen = showClipCropSheet, close = { showClipCropSheet = false }),
                                    panelEntry("cutout", "Cutout", Icons.Default.Person,
                                        isOpen = clip219.cutoutDir != null, close = { fire219("cutout") }),
                                    panelEntry("remove", "Remove Object", Icons.Default.AutoFixHigh,
                                        isOpen = false, close = {}),
                                    panelEntry("face_ai", "Face AI", Icons.Default.Face,
                                        badge = com.example.ui.components.SelToolBadge.AI, isOpen = false, close = {}),
                                    panelEntry("animations", "Animation", Icons.Default.Animation,
                                        isOpen = showClipAnimationsSheet, close = { showClipAnimationsSheet = false }),
                                    panelEntry("masks", "Mask", Icons.Default.Tonality,
                                        isOpen = showClipMasksSheet, close = { showClipMasksSheet = false }),
                                    panelEntry("track", "Track", Icons.Default.GpsFixed,
                                        isOpen = false, close = {}),
                                    panelEntry("freeze", "Freeze", Icons.Default.Image,
                                        isOpen = false, close = {}),
                                    panelEntry("extract_audio", "Extract Audio", Icons.Default.Audiotrack,
                                        isOpen = false, close = {}),
                                    panelEntry("face_swap", "Face Swap", Icons.Default.SwapHoriz,
                                        badge = com.example.ui.components.SelToolBadge.AI, isOpen = false, close = {}),
                                    actionEntry("reverse", "Reverse", Icons.Default.FastRewind,
                                        enabled = type219 == LayerType.AUDIO || isVideoMedia219,
                                        onClick = {
                                            if (type219 == LayerType.AUDIO) fire219("reverse")
                                            else startVideoReverse(clip219.id)
                                        })
                                )
                                // The app's own tools the reference list
                                // omits, appended in the publisher's
                                // order and dispatched through the
                                // section — a tap here behaves exactly
                                // like a tap in the tools grid.
                                val consumed277 = setOf(
                                    "edit_text", "edit_shape", "edit_group",
                                    "effects", "animations", "color", "transform", "crop", "blend",
                                    "cutout", "remove", "face_ai", "face_swap", "masks", "track",
                                    "freeze", "extract_audio",
                                    // The strip and the screen-level rows
                                    // carry these section ids themselves.
                                    "speed", "reverse", "lock", "solo"
                                )
                                val extra277 = section219?.tools.orEmpty()
                                    .filter { it.id !in consumed277 }
                                    .map { tool ->
                                        com.example.ui.components.SelToolEntry(
                                            id = tool.id, label = tool.label, icon = tool.icon,
                                            onClick = { section219?.onTool(tool) }
                                        )
                                    }
                                com.example.ui.components.SelectedToolsSurface(
                                    height = footerH,
                                    strip = strip277,
                                    // Build 278: while the header's tools
                                    // search is open, the list is filtered
                                    // by name (the surface swaps its strip
                                    // zone for the search field).
                                    tools = (list277 + extra277).filter { e ->
                                        !selToolsSearchOpen || selToolsQuery.isBlank() ||
                                            e.label.contains(selToolsQuery, ignoreCase = true)
                                    },
                                    searchOpen = selToolsSearchOpen,
                                    searchQuery = selToolsQuery,
                                    onSearchQueryChange = { selToolsQuery = it },
                                    onSearchClose = {
                                        selToolsSearchOpen = false
                                        selToolsQuery = ""
                                    }
                                )
                            }
                        }
                        }
                    } else {
                        BottomToolbar(
                            // Build 239: the dock's own shorter height
                            // (dockH) — footerH's 88 dp floor now serves
                            // only the publisher panels.
                            height = dockH,
                            // Build 218 (Sarowar's HTML reference v3):
                            // EXACTLY the reference's TWELVE tiles, each
                            // performing its own add directly — Video/Photo
                            // opens the media picker itself now (build
                            // 217's Add-layer-sheet detour is replaced);
                            // Fx opens the tools stage; the two adds with
                            // no tile (Templates, Controller) live in the
                            // options sheet (see the ToolsGridSheet call).
                            onMediaClick = {
                                mediaPicker.launch(
                                    androidx.activity.result.PickVisualMediaRequest(
                                        androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageAndVideo
                                    )
                                )
                            },
                            onAudioClick = { showAddAudioSheet = true },
                            onFxClick = { toolsPanelManual = true },
                            fxActive = toolsPanelOpen,
                            onTextClick = {
                                val remaining = totalDurationMs - playheadState.value
                                val id = viewModel.addTextLayer(
                                    if (totalDurationMs > 0L && remaining >= 1000L) minOf(4000L, remaining) else 4000L
                                )
                                if (id.isNotEmpty()) editingTextId = id
                            },
                            onShapesClick = { showAddShapeSheet = true },
                            onNullClick = { viewModel.addNullLayer() },
                            onStickerClick = { showStickerSheet = true },
                            onVectorClick = {
                                penAnchors = emptyList()
                                penClosed = false
                                viewModel.pause()
                                showPenMode = true
                            },
                            onDrawingClick = {
                                drawPoints = emptyList()
                                viewModel.pause()
                                showDrawMode = true
                            },
                            onCameraClick = { viewModel.addCameraLayer() },
                            onGroupClick = { viewModel.addGroupLayer() },
                            onChainClick = { viewModel.addChainLayer() },
                            onSpaceClick = { viewModel.addSpace3DLayer() }
                        )
                    }
                }
                } // Build 269: end of the Text-panel zone swap (timeline / tools / footer).
            }

            // ---- Build 219: the selected state's all-tools grid --------
            // The header's Layers button opens the SAME ToolsGridSheet
            // the stage hosts in the other states (the selected layer's
            // full tool list, bar actions at the head, NO utilities —
            // ITEM 1), in the PanelStage's card surface WITHOUT its
            // header (the selected header carries name/delete now),
            // sitting directly above the pager. It cannot live in the
            // in-flow stage here: the pager's 222 dp + the fixed canvas
            // leave the stage ~0 dp at phone height, and a 0-height grid
            // would break "every item reachable". The canvas is never
            // touched (CANVAS LAW) — the sheet covers timeline only.
            if (sel219 && selGridOpen) {
                BackHandler { selGridOpen = false }
                val onBeatMarkAction219: () -> Unit = {
                    val added = viewModel.toggleBeatMark(playheadState.value)
                    snackbarHostState.currentSnackbarData?.dismiss()
                    scope.launch { snackbarHostState.showSnackbar(if (added) "Beat mark added" else "Beat mark removed") }
                }
                val onSnapAction219: () -> Unit = {
                    val next = !snapEnabled
                    viewModel.setSnapEnabled(next)
                    context.getSharedPreferences("editor", android.content.Context.MODE_PRIVATE)
                        .edit().putBoolean("snap_enabled", next).apply()
                }
                val onSaveFrameAction219: () -> Unit = {
                    nativePreview.captureFrame { bmp ->
                        if (bmp == null) {
                            scope.launch { snackbarHostState.showSnackbar("Could not read the frame") }
                        } else {
                            scope.launch {
                                val uri = withContext(Dispatchers.IO) {
                                    try { com.example.engine.FrameSaver.savePng(context, bmp) } finally { bmp.recycle() }
                                }
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(
                                    if (uri != null) "Frame saved (Pictures/Timeline Pro)" else "Could not save the frame"
                                )
                            }
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = footerH)
                        .fillMaxWidth()
                        .zIndex(30f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp)
                            .background(
                                com.example.ui.theme.AmCardSurface,
                                RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                            )
                            .border(
                                1.dp, com.example.ui.theme.RefCardBorder,
                                RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                            )
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                            .testTag("selected_tools_grid_219")
                    ) {
                        com.example.ui.components.ToolsGridSheet(
                            exportInSet = exportInMs != null,
                            exportOutSet = exportOutMs != null,
                            onExportInClick = { viewModel.toggleExportInAtPlayhead() },
                            onExportOutClick = { viewModel.toggleExportOutAtPlayhead() },
                            onBeatMarkClick = onBeatMarkAction219,
                            onionSkinOn = onionSkin.enabled,
                            onOnionSkinClick = { viewModel.setOnionSkinEnabled(!onionSkin.enabled) },
                            scopesOn = scopesOn,
                            onScopesClick = { viewModel.setScopesOn(!scopesOn) },
                            snapOn = snapEnabled,
                            onSnapClick = onSnapAction219,
                            onCanvasClick = { showAspectRatioSheet = true },
                            onPrevFrameClick = { viewModel.jumpPrevious() },
                            onNextFrameClick = { viewModel.jumpNext() },
                            previewLabel = when (selectedResolution) {
                                com.example.model.PreviewResolution.FULL -> "Full"
                                com.example.model.PreviewResolution.HALF -> "1/2"
                                com.example.model.PreviewResolution.QUARTER -> "1/4"
                            },
                            onPreviewClick = { showResolutionSheet = true },
                            onSaveFrameClick = onSaveFrameAction219,
                            masterMuted = isMasterMuted,
                            onMasterAudioClick = { viewModel.toggleMasterAudio() },
                            densityComfort = comfortDensity,
                            onDensityClick = { comfortDensity = !comfortDensity },
                            onTemplatesClick = { showTemplates = true },
                            onControllerClick = { viewModel.addControllerLayer() },
                            clipOverflow = morePanelState.clipSection(),
                            includeUtilities = false,
                            barActions = barActionsState.section(),
                            onCloseRequest = { selGridOpen = false },
                            maxRows = com.example.ui.components.TOOLS_GRID_MAX_ROWS,
                            modifier = Modifier
                        )
                    }
                }
            }

            // ---- Text edit -------------------------------------------------------------------
            // Build 268: the Text editor is a draggable BOTTOM PANEL
            // (TextEditPanel) over the lower zone — the canvas above
            // stays visible and live (it is the preview now), the
            // panel's head drags to a free height that stays where it
            // is released, remembered in [textPanelHeightDp] for the
            // session. Build 269: its height range is [textZoneH] —
            // the whole zone it owns while open (canvas's bottom
            // edge to the screen bottom; the timeline / tools /
            // footer are swapped out of the Column above), so
            // canvasH's build-260 invariance holds exactly as for
            // the other panels.
            val editingText = editingTextId?.let { id -> tracks.flatMap { it.clips }.find { it.id == id } }
            LaunchedEffect(editingText == null, editingTextId) {
                if (editingText == null && editingTextId != null) editingTextId = null
            }
            if (editingText != null && eyedropperCallback == null) {
                // The panel hides while an eyedropper pick is armed:
                // the eyedropper overlay below (this window, zIndex
                // 32) and the canvas take the tap, and the panel
                // returns at its remembered height when the pick
                // resolves and clears the callback. Back and Done
                // both close the panel — changes apply live, exactly
                // as the old sheet's did, and the layer stays
                // selected (closing only clears editingTextId).
                val textDensity = LocalDensity.current
                val textImeBottomDp = with(textDensity) {
                    WindowInsets.ime.getBottom(textDensity).toDp()
                }
                TextEditPanel(
                    clip = editingText,
                    pathLayers = tracks.flatMap { it.clips }.filter { it.isPathBearing && it.id != editingText.id },
                    onUpdate = { change -> viewModel.updateClip(editingText.id, change) },
                    onEyedropper = { cb -> eyedropperCallback = cb },
                    onClose = {
                        eyedropperCallback = null
                        editingTextId = null
                    },
                    heightDp = textPanelHeightDp,
                    onHeightChange = { textPanelHeightDp = it },
                    availableHeightDp = textZoneH.value,
                    imeBottomDp = textImeBottomDp.value,
                    onAnimApply = { slot, preset, durationMs ->
                        // The Animations tool's own action and canvas
                        // units. setClipAnim targets the SELECTED
                        // layer — in every entry flow the edited text
                        // layer is the selected one; if that ever
                        // stops being true, apply through updateClip
                        // to the edited layer instead of risking the
                        // wrong layer. Build 271: the panel's
                        // Duration slider may override the preset's
                        // default length.
                        val animW = if (previewFrameWidthPx > 1f) previewFrameWidthPx else 1000f
                        val animH = animW / selectedAspectRatio.ratioFloat.coerceAtLeast(0.1f)
                        val dir = preset?.defaultDir() ?: com.example.model.AnimDir.LEFT
                        val ms = durationMs ?: preset?.defaultMs ?: 500L
                        if (selectedClipId == editingText.id) {
                            viewModel.setClipAnim(slot, preset, dir, ms, null, animW, animH)
                        } else {
                            viewModel.updateClip(editingText.id) { c ->
                                if (preset == null) c.withoutClipAnim(slot)
                                else c.withClipAnim(slot, preset, dir, ms, null, animW, animH)
                            }
                        }
                    },
                    onAnimPreview = { slot, ms ->
                        animPreviewJob?.cancel()
                        animPreviewJob = scope.launch {
                            val c = editingText
                            val from = if (slot == com.example.model.AnimSlot.IN) c.startMs
                                else (c.endMs - ms - 300L).coerceAtLeast(c.startMs)
                            val until = if (slot == com.example.model.AnimSlot.IN) (c.startMs + ms + 400L).coerceAtMost(c.endMs - 1L)
                                else c.endMs - 1L
                            viewModel.pause()
                            viewModel.seekTo(from)
                            viewModel.play()
                            kotlinx.coroutines.delay((until - from).coerceAtLeast(50L))
                            viewModel.pause()
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        // Build 269: this bottom padding + the Panel
                        // law's imeMaxHeightPx are the ONLY IME
                        // compensation in the app. The Activity
                        // declares adjustResize (manifest), so the
                        // system never pans the window — on 268 the
                        // undeclared softInputMode defaulted to
                        // adjustPan and the system's pan stacked on
                        // top of this padding, flying the panel a
                        // second keyboard height up off the screen.
                        // Do not add another inset mechanism here.
                        .padding(bottom = textImeBottomDp)
                        .zIndex(30f)
                )
            }

            // ---- Color (fill) editor -----------------------------------------------------
            // Same idea as Text edit: the canvas stays visible and shows every change live.
            val editingColor = editingColorId?.let { id -> tracks.flatMap { it.clips }.find { it.id == id } }
            LaunchedEffect(editingColor == null, editingColorId) {
                if (editingColor == null && editingColorId != null) editingColorId = null
            }
            if (editingColor != null) {
                val closeColor = {
                    eyedropperCallback = null
                    editingColorId = null
                }
                if (!sel219) com.example.ui.components.TransformHeaderBar(
                    height = headerH,
                    title = "Color",
                    onReset = {

                        // Reset = back to a plain white fill with the default gradient.
                        val d = com.example.model.TimelineClip(id = "", name = "", type = LayerType.SHAPE, startMs = 0, durationMs = 0, color = 0)
                        viewModel.updateClipNoKeyframes(editingColor.id) {
                            it.copy(
                                keyframes = it.keyframes.filterKeys { p -> !p.isColor },
                                fillMode = com.example.model.FILL_SOLID, textColor = 0xFFFFFFFF,
                                gradType = d.gradType, gradColor1 = d.gradColor1, gradColor2 = d.gradColor2,
                                gradX1 = d.gradX1, gradY1 = d.gradY1, gradX2 = d.gradX2, gradY2 = d.gradY2,
                                fillImageUri = null, fillImageMode = d.fillImageMode
                            )
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .zIndex(31f)
                        .enterPop()
                )

                // Bottom area: timescale + layer strip + Color editor.
                // Play controls stay visible above (universal).
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = panelTop)
                        .fillMaxWidth()
                        .height(panelH)
                        .zIndex(30f)
                        .enterPop(fromBottom = true)
                        .background(EditorBackground)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                        .swipeDownToDismiss(onDismiss = closeColor)
                ) {
                    // No TransformPlaybackRow — keep clean look (layer strip + editor only).
                    com.example.ui.components.TimescaleSection(
                        height = timescaleH,
                        playheadMs = { playheadState.value },
                        totalDurationMs = totalDurationMs,
                        onBack = closeColor
                    )
                    layerRow(editingColor.id)
                    com.example.ui.components.ColorEditSheet(
                        rawClip = editingColor,
                        currentPlayheadMs = playheadState.value,
                        onToggleKeyframes = { props -> viewModel.toggleKeyframes(editingColor.id, props) },
                        onEasingBegin = { viewModel.beginAdjust() },
                        onEasingChange = { prop, kfTime, easing ->
                            viewModel.setKeyframeEasing(editingColor.id, prop, kfTime, easing)
                        },
                        onUpdate = { change -> viewModel.updateClipColor(editingColor.id, change) },
                        onEyedropper = { cb -> eyedropperCallback = cb },
                        onPickImage = {
                            editingColorIdForPicker = editingColor.id
                            fillImagePicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onBack = closeColor,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // ---- Blending editor ---------------------------------------------------------
            // Same layout as Color: the canvas stays visible and shows opacity / blend live.
            val editingBlend = editingBlendId?.let { id -> tracks.flatMap { it.clips }.find { it.id == id } }
            LaunchedEffect(editingBlend == null, editingBlendId) {
                if (editingBlend == null && editingBlendId != null) editingBlendId = null
            }
            if (editingBlend != null) {
                if (!sel219) com.example.ui.components.TransformHeaderBar(
                    height = headerH,
                    title = "Blending",
                    onReset = {
                        // Build 221: the panel no longer carries its own reset row (the
                        // reference's design), so the header bar runs the OLD SHEET
                        // reset's exact operation — values AND the opacity keyframes.
                        viewModel.updateClipNoKeyframes(editingBlend.id) {
                            it.copy(
                                keyframes = it.keyframes.filterKeys { p -> p != com.example.model.AnimProp.OPACITY },
                                opacity = 100f,
                                blendMode = com.example.model.BlendModes.NORMAL
                            )
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .zIndex(31f)
                        .enterPop()
                )

                // Play controls stay visible above (universal). Only layer strip + blend editor below.
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = panelTop)
                        .fillMaxWidth()
                        .height(panelH)
                        .zIndex(30f)
                        .enterPop(fromBottom = true)
                        .background(EditorBackground)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                        .swipeDownToDismiss(onDismiss = { editingBlendId = null })
                ) {
                    com.example.ui.components.TimescaleSection(
                        height = timescaleH,
                        playheadMs = { playheadState.value },
                        totalDurationMs = totalDurationMs,
                        onBack = { editingBlendId = null }
                    )
                    layerRow(editingBlend.id)
                    com.example.ui.components.BlendEditSheet(
                        clip = editingBlend.at(playheadState.value),
                        rawClip = editingBlend,
                        currentPlayheadMs = playheadState.value,
                        onUpdate = { change -> viewModel.updateClipLive(editingBlend.id, change) },
                        onToggleKeyframes = { props -> viewModel.toggleKeyframes(editingBlend.id, props) },
                        onEasingBegin = { viewModel.beginAdjust() },
                        onEasingChange = { prop, kfTime, easing ->
                            viewModel.setKeyframeEasing(editingBlend.id, prop, kfTime, easing)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Eyedropper (Text edit and Color): a tap on the canvas reads the pixel under the finger.
            if (editingText != null || editingColor != null || showClipEffectsSheet) {
                val picker = eyedropperCallback
                if (picker != null && showClipEffectsSheet && editingText == null && editingColor == null) {
                    // Chroma Key: a round ring to drag over the picture; the colour under it is read live.
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = headerH)
                            .fillMaxWidth()
                            .height(canvasH)
                            .zIndex(32f)
                    ) {
                        com.example.ui.components.ChromaPickRing(
                            onConfirm = { c ->
                                picker(c)
                                eyedropperCallback = null
                            },
                            onCancel = {
                                eyedropperCancel?.invoke()
                                eyedropperCancel = null
                                eyedropperCallback = null
                            }
                        )
                    }
                } else if (picker != null) {
                    var origin by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = headerH)
                            .fillMaxWidth()
                            .height(canvasH)
                            .zIndex(32f)
                            .onGloballyPositioned { origin = it.positionInWindow() }
                            .pointerInput(picker) {
                                detectTapGestures { tap ->
                                    pickColorFromWindow(
                                        context,
                                        (origin.x + tap.x).toInt(),
                                        (origin.y + tap.y).toInt()
                                    ) { color ->
                                        if (color != null) picker(color)
                                        else {
                                            eyedropperCancel?.invoke()
                                            eyedropperCancel = null
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Could not read that color")
                                            }
                                        }
                                        eyedropperCallback = null
                                    }
                                }
                            }
                    ) {
                        Text(
                            "Tap the canvas to pick a color",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 10.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(Color.Black.copy(alpha = 0.65f), androidx.compose.foundation.shape.CircleShape)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Build 184: the Transform panel's snap guides never outlive the panel.
            LaunchedEffect(showTransformMode) {
                if (!showTransformMode) {
                    transformSnapGuideX = null
                    transformSnapGuideY = null
                }
            }

            // Transform controls intentionally overlay only the lower timeline/tools area.
            // Keep the canvas viewport and all visible layers completely unchanged.
            if (showTransformMode) {
                val selectedClip = tracks.flatMap { it.clips }.find { it.id == selectedClipId }
                    ?: tracks.flatMap { it.clips }.firstOrNull()

                // Top bar: replaces the editor header while Transform is open (back chevron + title).
                if (!sel219) com.example.ui.components.TransformHeaderBar(
                    height = headerH,
                    onReset = { transformResetTick++ },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .zIndex(21f)
                        .enterPop()
                )

                // Cover play controls so only clean layer-strip + transform panel is visible
                // Play controls stay visible above (universal). Only layer strip + transform panel below.
                // The canvas in the middle stays untouched.
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = panelTop)
                        .fillMaxWidth()
                        .height(panelH)
                        .zIndex(20f)
                        .enterPop(fromBottom = true)
                        .background(EditorBackground)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                        .swipeDownToDismiss(onDismiss = { showTransformMode = false })
                ) {
                    com.example.ui.components.TransformView(
                        // The layer as it looks at the playhead (keyframes applied).
                        clip = selectedClip?.at(playheadState.value),
                        aspectRatio = selectedAspectRatio,
                        currentPlayheadMs = playheadState.value,
                        totalDurationMs = totalDurationMs,
                        isPlaying = isPlaying,
                        canUndo = canUndo,
                        canRedo = canRedo,
                        onTogglePlay = { viewModel.togglePlayPause() },
                        onSeekTo = { viewModel.seekTo(it) },
                        onUndo = { viewModel.undo() },
                        onRedo = { viewModel.redo() },
                        onDismiss = { showTransformMode = false },
                        panelOnly = true,
                        // A Null / Controller has no picture of its own to tilt: no 3D tab for them.
                        show3d = selectedClip?.type != LayerType.NULL && selectedClip?.type != LayerType.CONTROLLER,
                        timescaleHeight = timescaleH,
                        resetTick = transformResetTick,
                        onToggleKeyframe = { prop ->
                            selectedClip?.id?.let { viewModel.toggleKeyframe(it, prop) }
                        },
                        onEasingBegin = { viewModel.beginAdjust() },
                        onEasingChange = { prop, kfTime, easing ->
                            selectedClip?.id?.let { viewModel.setKeyframeEasing(it, prop, kfTime, easing) }
                        },
                        // Build 199 (A5): the curve editor's delete affordance deletes the
                        // segment-start keyframe (Controller fan-out rides the VM call).
                        onDeleteKeyframe = { prop, kfTime ->
                            selectedClip?.id?.let { viewModel.deleteKeyframe(it, prop, kfTime) }
                        },
                        layerRow = selectedClip?.id?.let { id -> @Composable { layerRow(id) } },
                        // Magnetic snap for the PositionPad (build 184 — Sarowar's report:
                        // build 176 snapped canvas finger-drags but not Transform moves).
                        // The exact build-176 pattern, run from the screen: the same clip
                        // filter, the same renderAt, the same snapRectOf (cropped bounds
                        // included since build 182), the same pure CanvasSnap rule and
                        // threshold, the correction converted back by the depth factor.
                        // The snapped value flows into onApplyTransform below, so it is
                        // written via commitKeyframed (lands as the playhead keyframe) and
                        // a Controller's fan-out derives from the snapped delta.
                        positionSnapper = { sx, sy ->
                            // Build 199 (A3): snap off — the raw proposal passes through
                            // (TransformView treats a null snapper result as raw + clears
                            // the guides; returning a no-delta PositionSnap is equivalent
                            // here because this lambda's null case is the no-target one).
                            if (!snapEnabled) com.example.ui.components.PositionSnap(sx, sy, null, null) else {
                            val target = selectedClip
                            val fw = previewFrameWidthPx
                            if (target == null || fw <= 1f) null else {
                                val fh = fw / selectedAspectRatio.ratioFloat
                                val t = playheadState.value
                                val clipsNow = shownTracks.asReversed().flatMap { it.clips }
                                    .filter { it.isVisible && !it.isMask && it.isActiveAt(t) && !it.isBehindCamera }
                                    .map { com.example.engine.NativeRenderAt.renderAt(it, t, t) }
                                val dragged = clipsNow.firstOrNull { it.id == target.id }
                                if (dragged == null) null else {
                                    val moved = dragged.copy(
                                        transformX = sx, transformY = sy,
                                        shapeOffsetX = sx, shapeOffsetY = sy
                                    )
                                    val rect = com.example.ui.components.snapRectOf(
                                        moved, fw, fh, previewDensity, canvasTextSizes, forDragged = true
                                    )
                                    if (rect == null) {
                                        com.example.ui.components.PositionSnap(sx, sy, null, null)
                                    } else {
                                        val others = clipsNow.filter { it.id != target.id }
                                            .mapNotNull {
                                                com.example.ui.components.snapRectOf(
                                                    it, fw, fh, previewDensity, canvasTextSizes, forDragged = false
                                                )
                                            }
                                        val res = com.example.model.CanvasSnap.snap(
                                            rect, fw, fh, others, 8f * previewDensity
                                        )
                                        // Canvas px -> stored units: the stored position is drawn times the depth factor.
                                        val df = dragged.depthFactor.coerceAtLeast(0.001f)
                                        com.example.ui.components.PositionSnap(
                                            sx + res.dx / df, sy + res.dy / df, res.guideX, res.guideY
                                        )
                                    }
                                }
                            }
                            }
                        },
                        onSnapGuides = { gx, gy ->
                            transformSnapGuideX = gx
                            transformSnapGuideY = gy
                        },
                        onApplyTransform = { h, v, sc, rot, px, py, r3x, r3y, warp, z ->
                            val targetId = selectedClip?.id ?: selectedClipId
                            if (targetId != null) {
                                viewModel.updateClipFullTransform(
                                    clipId = targetId,
                                    transformX = h,
                                    transformY = v,
                                    scalePercent = sc,
                                    rotationDeg = rot,
                                    pivotX = px,
                                    pivotY = py,
                                    rot3dX = r3x,
                                    rot3dY = r3y,
                                    warp = warp,
                                    transformZ = z
                                )
                            }
                        }
                    )
                }
            }
            // ---- 3D Space panel (build 262): same overlay slot as Transform — the canvas
            // above stays untouched, the panel takes the lower zone only (CANVAS LAW). ----
            val spacePanelClip = tracks.flatMap { it.clips }.find { it.id == selectedClipId && it.type == LayerType.SPACE3D }
            LaunchedEffect(showSpaceMode, spacePanelClip == null) {
                if (showSpaceMode && spacePanelClip == null) showSpaceMode = false
            }
            if (showSpaceMode && spacePanelClip != null) {
                val spaceClip = spacePanelClip
                run {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = panelTop)
                            .fillMaxWidth()
                            .height(panelH)
                            .zIndex(20f)
                            .enterPop(fromBottom = true)
                            .background(EditorBackground)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {}
                            )
                            .swipeDownToDismiss(onDismiss = { showSpaceMode = false })
                    ) {
                        com.example.ui.components.SpaceEditView(
                            space = spaceClip.at(playheadState.value),
                            children = tracks.flatMap { it.clips }.filter { it.spaceId == spaceClip.id },
                            onCamera = { c ->
                                viewModel.updateClipFullTransform(
                                    spaceClip.id, c.transformX, c.transformY, c.scalePercent, c.rotationDeg,
                                    c.pivotX, c.pivotY, c.rotation3dX, c.rotation3dY, c.warpDistort, c.transformZ
                                )
                            },
                            onSpaceField = { c ->
                                viewModel.updateClipNoKeyframes(spaceClip.id) {
                                    it.copy(spaceGridOn = c.spaceGridOn, spaceGridSize = c.spaceGridSize, spaceExtrude = c.spaceExtrude)
                                }
                            },
                            onChildExtrude = { childId, v ->
                                viewModel.updateClipNoKeyframes(childId) { it.copy(spaceExtrudeSelf = v) }
                            },
                            onResetView = {
                                val c = spaceClip.at(playheadState.value)
                                viewModel.updateClipFullTransform(
                                    spaceClip.id, 0f, 0f, 100f, 0f,
                                    c.pivotX, c.pivotY, com.example.viewmodel.SPACE_DEFAULT_PITCH, 0f, c.warpDistort, 0f
                                )
                            }
                        )
                    }
                }
            }
            // ---- Audio panels (Volume / Fade / Speed): same layout as the other editors ----------
            val audioClip = tracks.flatMap { it.clips }
                .firstOrNull {
                    it.id == selectedClipId && (it.type == LayerType.AUDIO ||
                        (it.type == LayerType.VIDEO && !it.isImage && it.uri != null))
                }
            val audioPanelTitle = when {
                showAudioVolumeSheet -> "Volume"
                showAudioFadeSheet -> "Fade"
                showAudioSpeedSheet -> "Speed"
                showAudioDuckingSheet -> "Ducking"
                showAudioNoiseSheet -> "Noise reduction"
                else -> null
            }
            val closeAudioPanel = {
                showAudioVolumeSheet = false
                showAudioFadeSheet = false
                showAudioSpeedSheet = false
                showAudioDuckingSheet = false
                showAudioNoiseSheet = false
            }
            LaunchedEffect(audioClip == null, audioPanelTitle) {
                if (audioClip == null && audioPanelTitle != null) closeAudioPanel()
            }
            BackHandler(enabled = audioPanelTitle != null) { closeAudioPanel() }
            if (audioClip != null && audioPanelTitle != null) {
                if (!sel219) com.example.ui.components.TransformHeaderBar(
                    height = headerH,
                    title = audioPanelTitle,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .zIndex(31f)
                        .enterPop()
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = panelTop)
                        .fillMaxWidth()
                        .height(panelH)
                        .zIndex(30f)
                        .enterPop(fromBottom = true)
                        .background(EditorBackground)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                        .swipeDownToDismiss(onDismiss = closeAudioPanel)
                ) {
                    com.example.ui.components.TimescaleSection(
                        height = timescaleH,
                        playheadMs = { playheadState.value },
                        totalDurationMs = totalDurationMs,
                        onBack = closeAudioPanel
                    )
                    layerRow(audioClip.id)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        if (showAudioVolumeSheet) {
                            AudioVolumeSheet(
                                volume = audioClip.volume,
                                onVolumeChange = { viewModel.setClipVolume(audioClip.id, it) },
                                onDismiss = closeAudioPanel,
                                muted = audioClip.isMuted,
                                onMutedChange = { viewModel.setClipMuted(audioClip.id, it) }
                            )
                        } else if (showAudioFadeSheet) {
                            AudioFadeSheet(
                                fadeInMs = audioClip.fadeInMs,
                                fadeOutMs = audioClip.fadeOutMs,
                                maxFadeMs = audioClip.durationMs / 2,
                                onChange = { fin, fout -> viewModel.setClipFades(audioClip.id, fin, fout) },
                                onDismiss = closeAudioPanel
                            )
                        } else if (showAudioSpeedSheet) {
                            AudioSpeedSheet(
                                speed = audioClip.speed,
                                onSpeedChange = { viewModel.setClipSpeed(audioClip.id, it) },
                                onDismiss = closeAudioPanel
                            )
                        } else if (showAudioDuckingSheet) {
                            AudioDuckingSheet(
                                clip = audioClip,
                                triggers = tracks.flatMap { it.clips }.filter {
                                    it.id != audioClip.id &&
                                        ((it.type == LayerType.AUDIO && it.uri != null) ||
                                            (it.type == LayerType.VIDEO && !it.isImage && it.uri != null))
                                },
                                onChange = { enabled, triggerId, amountDb, smoothness ->
                                    viewModel.setClipDucking(audioClip.id, enabled, triggerId, amountDb, smoothness)
                                },
                                onDismiss = closeAudioPanel
                            )
                        } else if (showAudioNoiseSheet) {
                            AudioNoiseSheet(
                                clip = audioClip,
                                onChange = { enabled, strength ->
                                    viewModel.setClipNoiseReduction(audioClip.id, enabled, strength)
                                },
                                onDismiss = closeAudioPanel
                            )
                        }
                    }
                }
            }

            // ---- Animations panel: same place and layout as Transform / Volume / Fade (timescale + layer on top) ----
            val animClip = tracks.flatMap { it.clips }.firstOrNull { it.id == selectedClipId }
            val closeAnimPanel = {
                animPreviewJob?.cancel()
                viewModel.pause()
                showClipAnimationsSheet = false
            }
            LaunchedEffect(animClip == null, showClipAnimationsSheet) {
                if (animClip == null && showClipAnimationsSheet) closeAnimPanel()
            }
            BackHandler(enabled = showClipAnimationsSheet) { closeAnimPanel() }
            if (showClipAnimationsSheet && animClip != null) {
                // Canvas size in preview pixels = the unit of the Position values (slides need it).
                val animCanvasW = if (previewFrameWidthPx > 1f) previewFrameWidthPx else 1000f
                val animCanvasH = animCanvasW / selectedAspectRatio.ratioFloat.coerceAtLeast(0.1f)
                if (!sel219) com.example.ui.components.TransformHeaderBar(
                    height = headerH,
                    title = "Animations",
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .zIndex(31f)
                        .enterPop()
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = panelTop)
                        .fillMaxWidth()
                        .height(panelH)
                        .zIndex(30f)
                        .enterPop(fromBottom = true)
                        .background(EditorBackground)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                        .swipeDownToDismiss(onDismiss = closeAnimPanel)
                ) {
                    com.example.ui.components.TimescaleSection(
                        height = timescaleH,
                        playheadMs = { playheadState.value },
                        totalDurationMs = totalDurationMs,
                        onBack = closeAnimPanel
                    )
                    layerRow(animClip.id)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        ClipAnimationsPanel(
                            clip = animClip,
                            aspectRatio = selectedAspectRatio.ratioFloat,
                            onApply = { slot, preset, dir, ms, easing ->
                                viewModel.setClipAnim(slot, preset, dir, ms, easing, animCanvasW, animCanvasH)
                            },
                            onPreview = { slot, ms ->
                                // Plays the animation: In from the layer's start, Out from just before its end.
                                val c = tracks.flatMap { it.clips }.find { it.id == selectedClipId }
                                if (c != null) {
                                    animPreviewJob?.cancel()
                                    animPreviewJob = scope.launch {
                                        val from = if (slot == com.example.model.AnimSlot.IN) c.startMs
                                        else (c.endMs - ms - 300L).coerceAtLeast(c.startMs)
                                        val until = if (slot == com.example.model.AnimSlot.IN) (c.startMs + ms + 400L).coerceAtMost(c.endMs - 1L)
                                        else c.endMs - 1L
                                        viewModel.pause()
                                        viewModel.seekTo(from)
                                        viewModel.play()
                                        kotlinx.coroutines.delay((until - from).coerceAtLeast(50L))
                                        viewModel.pause()
                                    }
                                }
                            }
                        )
                    }
                }
            }

            // ---- Effects panel: same place and layout as Animations (timescale + layer on top, canvas shows the result live) ----
            val fxClip = tracks.flatMap { it.clips }.firstOrNull { it.id == selectedClipId }
            val closeFxPanel = {
                // Closing the panel while the eyedropper is on abandons the pick (the key comes back on).
                eyedropperCancel?.invoke()
                eyedropperCancel = null
                eyedropperCallback = null
                showClipEffectsSheet = false
                // Build 200: the browser selection / header title belong to the open panel only.
                fxBrowserSelDefId = null
                fxInfoDefId = null
                fxPanelTitle = "Applied Effects"
            }
            LaunchedEffect(fxClip == null, showClipEffectsSheet) {
                if (fxClip == null && showClipEffectsSheet) closeFxPanel()
            }
            BackHandler(enabled = showClipEffectsSheet) {
                if (eyedropperCallback != null) {
                    eyedropperCancel?.invoke()
                    eyedropperCancel = null
                    eyedropperCallback = null
                } else closeFxPanel()
            }
            if (showClipEffectsSheet && fxClip != null) {
                if (!sel219) com.example.ui.components.TransformHeaderBar(
                    height = headerH,
                    title = fxPanelTitle,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .zIndex(31f)
                        .enterPop()
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = panelTop)
                        .fillMaxWidth()
                        .height(panelH)
                        .zIndex(30f)
                        .enterPop(fromBottom = true)
                        .background(EditorBackground)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                        .swipeDownToDismiss(onDismiss = closeFxPanel)
                ) {
                    com.example.ui.components.TimescaleSection(
                        height = timescaleH,
                        playheadMs = { playheadState.value },
                        totalDurationMs = totalDurationMs,
                        onBack = closeFxPanel
                    )
                    layerRow(fxClip.id)
                    // Build 200: the panel owns its scrolling per state (applied list /
                    // parameter editor scroll; the browser is a lazy grid) — no outer scroll.
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        com.example.ui.components.ClipEffectsPanel(
                            clip = fxClip,
                            onChange = { list -> viewModel.setClipEffects(fxClip.id, list) },
                            onPickColor = { onPicked, onCancel ->
                                eyedropperCancel = onCancel
                                eyedropperCallback = { c ->
                                    eyedropperCancel = null
                                    onPicked(c)
                                }
                            },
                            favorites = fxFavorites,
                            recent = fxRecent,
                            onApplied = { defId ->
                                val next = com.example.model.FxLists.pushRecent(fxRecent, defId)
                                fxRecent = next
                                fxPrefs.edit()
                                    .putString("fx_recent", com.example.model.FxLists.serialize(next))
                                    .apply()
                            },
                            onTitleChange = { fxPanelTitle = it },
                            onBrowserSelectionChange = { fxBrowserSelDefId = it },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            // Build 200: while the effects browser has a selected tile, the reference's
            // bookmark / info buttons float at the preview's bottom-left (over the picture,
            // just above the play controls). Bookmark toggles the effect in Favorites.
            if (showClipEffectsSheet && fxBrowserSelDefId != null) {
                val selDef = com.example.model.ClipFxLibrary.def(fxBrowserSelDefId!!)
                if (selDef != null) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            // 54 dp above the bar's top. Build 201's utility row
                            // grew the bar by 40 dp (hence -94 then); build 202
                            // dissolved that row into the More panel, so the bar
                            // is one row again and the offset is back to -54.
                            .offset(x = 10.dp, y = panelTop - playControlsH - 54.dp)
                            .zIndex(29f)
                            .enterPop(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(Color.Black.copy(alpha = 0.55f))
                                .bouncyClickable(onClick = {
                                    val next = com.example.model.FxLists.toggleFavorite(fxFavorites, selDef.id)
                                    fxFavorites = next
                                    fxPrefs.edit()
                                        .putString("fx_favorites", com.example.model.FxLists.serialize(next))
                                        .apply()
                                })
                                .testTag("fx_bookmark_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.material3.Icon(
                                if (selDef.id in fxFavorites) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = if (selDef.id in fxFavorites) "Remove from favorites" else "Add to favorites",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(Color.Black.copy(alpha = 0.55f))
                                .bouncyClickable(onClick = { fxInfoDefId = selDef.id })
                                .testTag("fx_info_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.material3.Icon(
                                Icons.Default.Info,
                                contentDescription = "About this effect",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // ---- Masks panel: same place and layout as Effects; the shape is edited on the canvas above ----
            val maskClip = tracks.flatMap { it.clips }.firstOrNull { it.id == selectedClipId }
            val closeMaskPanel = {
                showClipMasksSheet = false
                maskPenPoints = null
                maskSelPoint = -1
            }
            LaunchedEffect(maskClip == null, showClipMasksSheet) {
                if (maskClip == null && showClipMasksSheet) closeMaskPanel()
            }
            BackHandler(enabled = showClipMasksSheet) {
                if (maskPenPoints != null) {
                    maskPenPoints = null
                } else {
                    closeMaskPanel()
                }
            }
            if (showClipMasksSheet && maskClip != null) {
                if (!sel219) com.example.ui.components.TransformHeaderBar(
                    height = headerH,
                    title = "Masks",
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .zIndex(31f)
                        .enterPop()
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = panelTop)
                        .fillMaxWidth()
                        .height(panelH)
                        .zIndex(30f)
                        .enterPop(fromBottom = true)
                        .background(EditorBackground)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                        .swipeDownToDismiss(onDismiss = closeMaskPanel)
                ) {
                    com.example.ui.components.TimescaleSection(
                        height = timescaleH,
                        playheadMs = { playheadState.value },
                        totalDurationMs = totalDurationMs,
                        onBack = closeMaskPanel
                    )
                    layerRow(maskClip.id)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        com.example.ui.components.ClipMasksPanel(
                            clip = maskClip,
                            playheadMs = playheadState.value,
                            selectedId = maskSelectedId,
                            onSelect = { maskSelectedId = it; maskSelPoint = -1 },
                            penPoints = maskPenPoints?.size ?: -1,
                            onPenStart = { maskPenPoints = emptyList() },
                            onPenUndo = { maskPenPoints = maskPenPoints?.dropLast(1) },
                            onPenDone = {
                                val pts = maskPenPoints
                                val nm = if (pts != null) com.example.model.ClipMaskLibrary.fromPenPoints(pts, smooth = false) else null
                                if (nm != null) {
                                    maskSelectedId = nm.id
                                    maskSelPoint = -1
                                    viewModel.setClipMasks(maskClip.id, maskClip.masks + nm)
                                }
                                maskPenPoints = null
                            },
                            onPenCancel = { maskPenPoints = null },
                            selectedPoint = maskSelPoint,
                            onDeletePoint = {
                                val m = maskClip.masks.firstOrNull { it.id == maskSelectedId }
                                if (m != null && maskSelPoint in m.points.indices && m.points.size > com.example.model.ClipMaskLibrary.MIN_POINTS) {
                                    val nm = m.copy(points = m.points.filterIndexed { i, _ -> i != maskSelPoint })
                                    viewModel.setClipMasks(maskClip.id, maskClip.masks.map { if (it.id == nm.id) nm else it })
                                    maskSelPoint = -1
                                }
                            },
                            onSeekTo = { viewModel.seekTo(it) },
                            onChange = { list -> viewModel.setClipMasks(maskClip.id, list) },
                            onTrackMask = { mid ->
                                if (trackRunning) {
                                    scope.launch { snackbarHostState.showSnackbar("A track is already running") }
                                } else if (maskClip.uri == null || maskClip.type != LayerType.VIDEO) {
                                    scope.launch { snackbarHostState.showSnackbar("Tracking works on video layers") }
                                } else {
                                    closeMaskPanel()
                                    openTrackSetup(maskClip.id, maskClip.id, mid, false)
                                }
                            }
                        )
                    }
                }
            }

        // ---- Draw panel (build 166): the vector drawing tool's options, same place as Masks ----
        val closeDraw = {
            showDrawMode = false
            drawPoints = emptyList()
        }
        BackHandler(enabled = showDrawMode) { closeDraw() }
        if (showDrawMode) {
            com.example.ui.components.TransformHeaderBar(
                height = headerH,
                title = "Draw",
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(31f)
                    .enterPop()
            )
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = panelTop)
                    .fillMaxWidth()
                    .zIndex(30f)
                    .enterPop(fromBottom = true)
                    .background(EditorBackground)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                com.example.ui.components.TimescaleSection(
                    height = timescaleH,
                    playheadMs = { playheadState.value },
                    totalDurationMs = totalDurationMs,
                    onBack = closeDraw
                )
                com.example.ui.components.DrawVectorPanel(
                    smooth = drawSmooth,
                    onSmooth = { drawSmooth = it },
                    closed = drawClosed,
                    onClosed = { drawClosed = it },
                    widthDp = drawWidth,
                    onWidth = { drawWidth = it },
                    hasStroke = drawPoints.size >= 2,
                    onClear = { drawPoints = emptyList() },
                    onCancel = closeDraw,
                    onDone = {
                        val cw = if (previewFrameWidthPx > 1f) previewFrameWidthPx else 1000f
                        val chh = cw / selectedAspectRatio.ratioFloat.coerceAtLeast(0.1f)
                        val built = com.example.model.VectorDraw.build(
                            drawPoints, cw, chh, previewDensity, drawSmooth, drawClosed
                        )
                        if (built == null) {
                            scope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar("Draw a line or a shape first")
                            }
                        } else {
                            val dur = if (totalDurationMs > 0L && playheadState.value < totalDurationMs) {
                                minOf(4000L, (totalDurationMs - playheadState.value).coerceAtLeast(1000L))
                            } else 4000L
                            viewModel.addDrawnPath(
                                drawn = built,
                                durationMs = dur,
                                fillMode = if (drawClosed) com.example.model.FILL_SOLID else com.example.model.FILL_NONE,
                                fillColor = 0xFFFFFFFF,
                                strokeWidth = drawWidth,
                                strokeColor = 0xFFFFFFFF
                            )
                            closeDraw()
                        }
                    }
                )
            }
        }

        // ---- Pen panel (build 177): the point-based pen tool, same place as Draw ----
        val closePen = {
            showPenMode = false
            penAnchors = emptyList()
            penClosed = false
        }
        BackHandler(enabled = showPenMode) { closePen() }
        if (showPenMode) {
            com.example.ui.components.TransformHeaderBar(
                height = headerH,
                title = "Pen",
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(31f)
                    .enterPop()
            )
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = panelTop)
                    .fillMaxWidth()
                    .zIndex(30f)
                    .enterPop(fromBottom = true)
                    .background(EditorBackground)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                com.example.ui.components.TimescaleSection(
                    height = timescaleH,
                    playheadMs = { playheadState.value },
                    totalDurationMs = totalDurationMs,
                    onBack = closePen
                )
                com.example.ui.components.PenToolPanel(
                    anchorCount = penAnchors.size,
                    closed = penClosed,
                    widthDp = penWidth,
                    onWidth = { penWidth = it },
                    onUndoPoint = {
                        if (penClosed) penClosed = false
                        else penAnchors = com.example.model.PenPath.undoPoint(penAnchors)
                    },
                    onCancel = closePen,
                    onDone = {
                        val cw = if (previewFrameWidthPx > 1f) previewFrameWidthPx else 1000f
                        val chh = cw / selectedAspectRatio.ratioFloat.coerceAtLeast(0.1f)
                        val built = com.example.model.PenPath.build(
                            penAnchors, penClosed, cw, chh, previewDensity
                        )
                        if (built == null) {
                            scope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar("Place at least two points first")
                            }
                        } else {
                            val dur = if (totalDurationMs > 0L && playheadState.value < totalDurationMs) {
                                minOf(4000L, (totalDurationMs - playheadState.value).coerceAtLeast(1000L))
                            } else 4000L
                            viewModel.addDrawnPath(
                                drawn = built,
                                durationMs = dur,
                                fillMode = if (penClosed) com.example.model.FILL_SOLID else com.example.model.FILL_NONE,
                                fillColor = 0xFFFFFFFF,
                                strokeWidth = penWidth,
                                strokeColor = 0xFFFFFFFF,
                                name = "Pen"
                            )
                            closePen()
                        }
                    }
                )
            }
        }

        // ---- Edit points panel (build 177): node editing of the selected PATH layer ----
        val closeEditPoints = {
            editPointsClipId = null
            editPath = null
            editSelSub = -1
            editSelIdx = -1
        }
        BackHandler(enabled = editPointsClipId != null) { closeEditPoints() }
        if (editPointsClipId != null && editPath != null) {
            com.example.ui.components.TransformHeaderBar(
                height = headerH,
                title = "Edit points",
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(31f)
                    .enterPop()
            )
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = panelTop)
                    .fillMaxWidth()
                    .zIndex(30f)
                    .enterPop(fromBottom = true)
                    .background(EditorBackground)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                com.example.ui.components.TimescaleSection(
                    height = timescaleH,
                    playheadMs = { playheadState.value },
                    totalDurationMs = totalDurationMs,
                    onBack = closeEditPoints
                )
                val selPath = editPath!!
                val panelClip = tracks.flatMap { it.clips }.firstOrNull { it.id == editPointsClipId }
                val selSubPath = selPath.subpaths.getOrNull(editSelSub)
                val canDeletePoint = panelClip != null && selSubPath != null &&
                    editSelIdx in selSubPath.anchors.indices &&
                    (if (selSubPath.closed) selSubPath.anchors.size > 3 else selSubPath.anchors.size > 2)
                com.example.ui.components.NodeEditPanel(
                    canDelete = canDeletePoint,
                    onDeletePoint = {
                        val clipNow = panelClip
                        if (clipNow != null && canDeletePoint) {
                            viewModel.beginAdjust()
                            val np = com.example.model.PathEdit.deleteAnchor(selPath, editSelSub, editSelIdx)
                            if (np != selPath) {
                                editPath = np
                                editSelSub = -1
                                editSelIdx = -1
                                viewModel.setClipPathSegments(
                                    clipNow.id, com.example.model.PathEdit.toSegments(np)
                                )
                            }
                        }
                    },
                    onDone = closeEditPoints
                )
            }
        }

        if (showClipCropSheet) {
            val selectedClip = tracks.flatMap { it.clips }.find { it.id == selectedClipId }
                ?: tracks.flatMap { it.clips }.firstOrNull()

            androidx.compose.ui.window.Dialog(
                onDismissRequest = { showClipCropSheet = false },
                properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
            ) {
                com.example.ui.components.DialogMotion180(fadeOnly = true)
                com.example.ui.components.CropView(
                    // The layer as it looks at the playhead (keyframes applied).
                    clip = selectedClip?.at(playheadState.value),
                    onToggleKeyframes = { props ->
                        selectedClip?.id?.let { viewModel.toggleKeyframes(it, props) }
                    },
                    onEasingBegin = { viewModel.beginAdjust() },
                    onEasingChange = { prop, kfTime, easing ->
                        selectedClip?.id?.let { viewModel.setKeyframeEasing(it, prop, kfTime, easing) }
                    },
                    aspectRatio = selectedAspectRatio,
                    currentPlayheadMs = playheadState.value,
                    totalDurationMs = totalDurationMs,
                    isPlaying = isPlaying,
                    nativePreview = nativePreview,
                    canUndo = canUndo,
                    canRedo = canRedo,
                    onTogglePlay = { viewModel.togglePlayPause() },
                    onSeekTo = { viewModel.seekTo(it) },
                    onUndo = { viewModel.undo() },
                    onRedo = { viewModel.redo() },
                    onDismiss = { showClipCropSheet = false },
                    onApplyCrop = { w, h, horiz, vert, preset ->
                        val targetId = selectedClip?.id ?: selectedClipId
                        if (targetId != null) {
                            viewModel.updateClipCrop(
                                clipId = targetId,
                                cropWidthPercent = w,
                                cropHeightPercent = h,
                                cropHorizontalPercent = horiz,
                                cropVerticalPercent = vert,
                                cropPreset = preset
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .background(EditorBackground)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .enterPop(),
                    chrome = com.example.ui.components.CropChrome(
                        headerH = headerH,
                        canvasH = canvasH,
                        playControlsH = playControlsH,
                        timescaleH = timescaleH,
                        layerRow = { selectedClip?.id?.let { layerRow(it) } },
                        onFullScreen = { showFullscreenPlayer = true },
                        onResolution = { showResolutionSheet = true },
                        onPrevious = { viewModel.jumpPrevious() },
                        onNext = { viewModel.jumpNext() }
                    )
                )
            }
        }


        }
    }
    }


    // Modal Sheets & Dialogs
    if (showAspectRatioSheet) {
        AspectRatioSheet(
            currentRatio = selectedAspectRatio,
            originalAspect = originalAspect,
            onRatioSelected = { viewModel.setAspectRatio(it) },
            canvasColor = canvasColor,
            onCanvasColor = { viewModel.setCanvasColor(it) },
            resolution = exportSettings.resolution,
            onResolution = { viewModel.setExportResolution(it) },
            onDismiss = { showAspectRatioSheet = false }
        )
    }

    if (showResolutionSheet) {
        ResolutionSheet(
            currentResolution = selectedResolution,
            onResolutionSelected = { viewModel.setResolution(it) },
            onDismiss = { showResolutionSheet = false }
        )
    }


    // Layer colour label (build 199, A2): pick the timeline label colour of one layer.
    labelTargetId?.let { lid ->
        val target = tracks.flatMap { it.clips }.firstOrNull { it.id == lid }
        if (target != null) {
            com.example.ui.components.LayerLabelDialog(
                currentColor = target.color,
                defaultColor = com.example.model.defaultClipColor(target.type),
                onPick = { color ->
                    viewModel.setClipColor(lid, color)
                    labelTargetId = null
                },
                onDismiss = { labelTargetId = null }
            )
        }
    }

    // Build 199 (O2): the Projects dialog's missing-media scan, computed ONCE per dialog
    // open (remember keyed on the open flag) instead of inline in the dialog's parameters,
    // where it re-ran a full snapshot + collect on every recomposition.
    val missingMediaScan = remember(showProjects) {
        if (showProjects) {
            com.example.engine.MissingMedia.collect(viewModel.snapshot(), ownAuthority)
        } else {
            emptyList()
        }
    }

    if (showProjects) {
        com.example.ui.components.ProjectsDialog(
            projects = projectList,
            currentId = projectId,
            onDismiss = { showProjects = false },
            onNew = {
                scope.launch {
                    saveProjectNow()
                    val m = withContext(Dispatchers.IO) { projectStore.create("Project") }
                    viewModel.loadProject(com.example.model.ProjectSnapshot(), m.id)
                    withContext(Dispatchers.IO) { projectStore.lastId = m.id }
                    showProjects = false
                }
            },
            onOpen = { id ->
                scope.launch {
                    if (id != viewModel.projectId.value) {
                        saveProjectNow()
                        val snap = withContext(Dispatchers.IO) { projectStore.load(id) }
                        if (snap == null) {
                            android.widget.Toast.makeText(context, "Cannot open this project", android.widget.Toast.LENGTH_LONG).show()
                            return@launch
                        }
                        viewModel.loadProject(snap, id)
                        withContext(Dispatchers.IO) { projectStore.lastId = id }
                        reportMissingMedia(snap)
                        noteUnresolvableMedia(snap)
                    }
                    showProjects = false
                }
            },
            onRename = { id, name ->
                scope.launch {
                    projectList = withContext(Dispatchers.IO) {
                        projectStore.rename(id, name)
                        projectStore.list()
                    }
                }
            },
            onExport = { p ->
                pendingExportId = p.id
                val safe = p.name.replace(Regex("[^\\p{L}\\p{N} _.-]"), "_").trim().ifEmpty { "Project" }
                exportProjectLauncher.launch(safe + "." + com.example.engine.ProjectArchive.EXTENSION)
            },
            onImport = { importProjectLauncher.launch(arrayOf("*/*")) },
            // Build 199 (audit #2 item O2): the missing-media scan used to run inline
            // here — a full collect() over a fresh snapshot on EVERY recomposition of
            // the screen while the dialog was open. It now runs once per dialog open
            // (missingMediaScan above the dialog) and both params read that one result.
            missingMediaCount = missingMediaScan.size,
            onFixMissingMedia = {
                missingMediaItems = missingMediaScan
                showProjects = false
                showMissingMedia = true
            },
            onDelete = { id ->
                scope.launch {
                    if (id == viewModel.projectId.value) {
                        // Switch to a new project first, so the autosave can never bring the deleted one back.
                        val m = withContext(Dispatchers.IO) { projectStore.create("Project") }
                        viewModel.loadProject(com.example.model.ProjectSnapshot(), m.id)
                        withContext(Dispatchers.IO) { projectStore.lastId = m.id }
                    }
                    projectList = withContext(Dispatchers.IO) {
                        projectStore.delete(id)
                        projectStore.list()
                    }
                }
            }
        )
    }

    if (showTemplates) {
        com.example.ui.components.TemplatesDialog(
            onDismiss = { showTemplates = false },
            onAddCarousel = { params ->
                scope.launch {
                    val assets = withContext(Dispatchers.IO) {
                        com.example.engine.TemplateAssets.carouselUris(context, params.cardCount)
                    }
                    if (assets == null) {
                        android.widget.Toast.makeText(
                            context, "Could not prepare the template pictures", android.widget.Toast.LENGTH_LONG
                        ).show()
                        return@launch
                    }
                    // Build 143: the template lands in THIS project as one Group layer at the
                    // playhead, authored against the live preview frame like an XML import
                    // (height from the project's own aspect ratio); nothing is saved away or
                    // switched — the current project stays open and gains one group layer.
                    // Build 154: with the dialog's chosen settings (cards / seconds / direction).
                    val groupId = viewModel.insertCarouselTemplate(
                        assets.backgroundUri, assets.cardUris,
                        previewFrameWidthPx, previewFrameWidthPx / selectedAspectRatio.ratioFloat,
                        params
                    )
                    showTemplates = false
                    android.widget.Toast.makeText(
                        context,
                        if (groupId != null)
                            "Carousel added as one group layer. Open the group, tap a card, then Color → Fill → Image to use your own photo"
                        else "Could not add the template",
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                }
            },
            onAddPopTitle = {
                // No pictures to prepare: the title is pure layers + keyframes, authored
                // against the same live preview frame as the Carousel insert.
                viewModel.insertPopTitleTemplate(
                    previewFrameWidthPx, previewFrameWidthPx / selectedAspectRatio.ratioFloat
                )
                showTemplates = false
                android.widget.Toast.makeText(
                    context,
                    "Pop Title added as one group layer. Open the group and retype the text — the animation stays on your words",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            },
            onAddLogoReveal = {
                scope.launch {
                    val uri = withContext(Dispatchers.IO) {
                        com.example.engine.TemplateAssets.logoUri(context)
                    }
                    if (uri == null) {
                        android.widget.Toast.makeText(
                            context, "Could not prepare the template picture", android.widget.Toast.LENGTH_LONG
                        ).show()
                        return@launch
                    }
                    val groupId = viewModel.insertLogoRevealTemplate(
                        uri,
                        previewFrameWidthPx, previewFrameWidthPx / selectedAspectRatio.ratioFloat
                    )
                    showTemplates = false
                    android.widget.Toast.makeText(
                        context,
                        if (groupId != null)
                            "Logo Reveal added as one group layer. Open the group, tap the logo, then Color → Fill → Image to use your own logo"
                        else "Could not add the template",
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                }
            },
            onAddWordPop = {
                // No pictures to prepare: the sentence is pure layers + keyframes, authored
                // against the same live preview frame as the Pop Title insert.
                viewModel.insertWordPopTemplate(
                    previewFrameWidthPx, previewFrameWidthPx / selectedAspectRatio.ratioFloat
                )
                showTemplates = false
                android.widget.Toast.makeText(
                    context,
                    "Word Pop added as one group layer. Open the group and tap a word to retype it — every word is its own layer",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            },
            onAddLowerThird = {
                // No pictures to prepare: two text layers + the accent bar, authored
                // against the same live preview frame as the other text templates.
                viewModel.insertLowerThirdTemplate(
                    previewFrameWidthPx, previewFrameWidthPx / selectedAspectRatio.ratioFloat
                )
                showTemplates = false
                android.widget.Toast.makeText(
                    context,
                    "Lower Third added as one group layer. Open the group and retype the name and title — the staging stays on your words",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            },
            onAddGenie = {
                scope.launch {
                    val assets = withContext(Dispatchers.IO) {
                        com.example.engine.TemplateAssets.genieUris(context)
                    }
                    if (assets == null) {
                        android.widget.Toast.makeText(
                            context, "Could not prepare the template pictures", android.widget.Toast.LENGTH_LONG
                        ).show()
                        return@launch
                    }
                    val groupId = viewModel.insertGenieTemplate(
                        assets.avatarUris, assets.photoUris,
                        previewFrameWidthPx, previewFrameWidthPx / selectedAspectRatio.ratioFloat
                    )
                    showTemplates = false
                    android.widget.Toast.makeText(
                        context,
                        if (groupId != null)
                            "Genie added as one group layer. Open the group, tap a photo, then Color → Fill → Image to use your own — names and activities are plain text"
                        else "Could not add the template",
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                }
            },
            onAddPieCounter = {
                // No pictures to prepare: two pie layers + a counter text, authored against
                // the same live preview frame as the other inserts.
                viewModel.insertPieCounterTemplate(
                    previewFrameWidthPx, previewFrameWidthPx / selectedAspectRatio.ratioFloat
                )
                showTemplates = false
                android.widget.Toast.makeText(
                    context,
                    "Pie Counter added as one group layer. The pie sweeps while the % counts — retime both together",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            },
            onAddDonutChart = {
                viewModel.insertDonutChartTemplate(
                    previewFrameWidthPx, previewFrameWidthPx / selectedAspectRatio.ratioFloat
                )
                showTemplates = false
                android.widget.Toast.makeText(
                    context,
                    "Donut Chart added as one group layer. Retype the percentages and legend lines; drag a segment's angle keys to change its share",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            },
            onAddSocialGrowth = {
                scope.launch {
                    val uri = withContext(Dispatchers.IO) {
                        com.example.engine.TemplateAssets.growthAvatarUri(context)
                    }
                    if (uri == null) {
                        android.widget.Toast.makeText(
                            context, "Could not prepare the template picture", android.widget.Toast.LENGTH_LONG
                        ).show()
                        return@launch
                    }
                    val groupId = viewModel.insertSocialGrowthTemplate(
                        uri,
                        previewFrameWidthPx, previewFrameWidthPx / selectedAspectRatio.ratioFloat
                    )
                    showTemplates = false
                    android.widget.Toast.makeText(
                        context,
                        if (groupId != null)
                            "Social Growth added as one group layer. Open the group, tap the profile photo, then Color → Fill → Image to use your own"
                        else "Could not add the template",
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                }
            },
            userTemplates = userTemplates,
            onAddUserTemplate = { tpl ->
                // The list entry was decoded when the dialog opened; insert a FRESH load so
                // what lands is exactly what is stored (never a possibly stale object).
                scope.launch {
                    val fresh = withContext(Dispatchers.IO) { userTemplateStore.load(tpl.id) }
                    val groupId = fresh?.let { viewModel.insertUserTemplate(it) }
                    showTemplates = false
                    android.widget.Toast.makeText(
                        context,
                        if (groupId != null) "Template “${tpl.name}” added as one group layer"
                        else "Could not add the template",
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                }
            },
            onDeleteUserTemplate = { tpl ->
                scope.launch {
                    userTemplates = withContext(Dispatchers.IO) {
                        userTemplateStore.delete(tpl.id)
                        userTemplateStore.list()
                    }
                }
            }
        )
    }

    if (showMissingMedia && missingMediaItems.isNotEmpty()) {
        com.example.ui.components.MissingMediaDialog(
            items = missingMediaItems,
            onReplace = { onReplaceMissing(it) },
            onDismiss = { showMissingMedia = false }
        )
    }

    projectBusy?.let { msg ->
        com.example.ui.components.AppAlertDialog(
            onDismissRequest = {},
            containerColor = AmPanel,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(AmCornerCard),
            text = {
                // Build 272: the cute loading pill carries the message.
                // A determinate operation keeps its progress bar under
                // the pill; the indeterminate import shows the pill
                // alone (it replaces the old indeterminate indicator).
                androidx.compose.foundation.layout.Column(
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                ) {
                    com.example.ui.components.LoadingPill(
                        mascot = projectBusyMascot,
                        label = msg
                    )
                    if (projectBusyProgress >= 0f) {
                        androidx.compose.foundation.layout.Spacer(
                            androidx.compose.ui.Modifier.height(12.dp)
                        )
                        androidx.compose.material3.LinearProgressIndicator(progress = { projectBusyProgress })
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (showExportDialog) {
        ExportModalDialog(
            isExporting = isExporting,
            isCompleted = exportDone,
            progress = exportProgress,
            resolutionLabel = exportSettings.resolution,
            frameRate = exportSettings.frameRate,
            onResolutionChange = { viewModel.setExportResolution(it) },
            onFrameRateChange = { viewModel.setExportFrameRate(it) },
            quality = exportSettings.quality,
            onQualityChange = { viewModel.setExportQuality(it) },
            bitrateKbps = exportSettings.customBitrateKbps,
            onBitrateChange = { viewModel.setExportBitrate(it) },
            format = exportSettings.format,
            onFormatChange = { viewModel.setExportFormat(it) },
            gifFrameRate = exportSettings.gifFrameRate,
            onGifFrameRateChange = { viewModel.setGifFrameRate(it) },
            savedToLabel = when (lastExportFormat) {
                com.example.model.ExportFormats.GIF -> "Saved to Pictures/Timeline Pro"
                com.example.model.ExportFormats.PNG_SEQUENCE -> "Saved to Pictures/Timeline Pro (PNG frames)"
                else -> "Saved to Movies/Timeline Pro"
            },
            // Build 199 (A10): the export range, when the ruler points form one.
            rangeLabel = viewModel.exportRange()?.let { r ->
                "${com.example.ui.components.formatClock(r.inMs)} – ${com.example.ui.components.formatClock(r.outMs)}"
            },
            onClearRange = { viewModel.clearExportRange() },
            onStartExport = {
                exportDone = false
                exportedUri = null
                lastExportFormat = exportSettings.format
                viewModel.pause()
                viewModel.setExporting(true)
                exporter.start(
                    tracks = tracks,
                    aspectRatio = selectedAspectRatio,
                    settings = exportSettings.copy(canvasColor = canvasColor),
                    previewFrameWidthPx = previewFrameWidthPx,
                    previewDensity = previewDensity,
                    onProgress = { viewModel.setExportProgress(it) },
                    onDone = { uri ->
                        viewModel.finishExport()
                        exportedUri = uri
                        exportDone = true
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                if (lastExportFormat == com.example.model.ExportFormats.MP4) "Saved to Movies/Timeline Pro"
                                else "Saved to Pictures/Timeline Pro"
                            )
                        }
                    },
                    onError = { msg ->
                        viewModel.setExporting(false)
                        viewModel.setExportProgress(0f)
                        showExportDialog = false
                        scope.launch { snackbarHostState.showSnackbar("Export failed: $msg") }
                    },
                    // Build 199 (A10): the range is read at tap time, so what exports is
                    // exactly the range the dialog showed.
                    range = viewModel.exportRange()
                )
            },
            onCancel = {
                exporter.cancel()
                viewModel.setExporting(false)
                viewModel.setExportProgress(0f)
                exportDone = false
                showExportDialog = false
            },
            onDismiss = {
                exportDone = false
                exportedUri = null
                viewModel.setExportProgress(0f)
                showExportDialog = false
            },
            onShare = {
                exportedUri?.let { u ->
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = when (lastExportFormat) {
                            com.example.model.ExportFormats.GIF -> "image/gif"
                            com.example.model.ExportFormats.PNG_SEQUENCE -> "image/png"
                            else -> "video/mp4"
                        }
                        putExtra(Intent.EXTRA_STREAM, u)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(send, "Share").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
        )
    }

    if (showAddTextSheet) {
        AddTextSheet(
            onAddText = { text, color ->
                viewModel.addClip(
                    type = LayerType.TEXT,
                    name = "Text: $text",
                    durationMs = 7000L,
                    text = text,
                    textColor = color
                )
            },
            onDismiss = { showAddTextSheet = false }
        )
    }

    if (showStickerSpeedSheet) {
        val stickerClip = tracks.flatMap { it.clips }.find { it.id == selectedClipId }
        if (stickerClip != null && stickerClip.type == LayerType.STICKER) {
            StickerSpeedSheet(
                clip = stickerClip,
                onSpeedChange = { viewModel.setClipSpeed(stickerClip.id, it) },
                onDismiss = { showStickerSpeedSheet = false }
            )
        }
    }

    if (showAddLayerSheet) {
        com.example.ui.components.AddLayerSheet(
            onMedia = {
                mediaPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                )
            },
            onText = {
                // New text layer at the playhead, opened straight in Text edit.
                val remaining = totalDurationMs - playheadState.value
                val id = viewModel.addTextLayer(
                    if (totalDurationMs > 0L && remaining >= 1000L) minOf(4000L, remaining) else 4000L
                )
                if (id.isNotEmpty()) editingTextId = id
            },
            onShape = { showAddShapeSheet = true },
            onAudio = { showAddAudioSheet = true },
            onSticker = { showStickerSheet = true },
            onTemplates = { showTemplates = true },
            onDraw = {
                drawPoints = emptyList()
                viewModel.pause()
                showDrawMode = true
            },
            // Build 214: the helper-layer adds (the old toolbar's items).
            onNull = { viewModel.addNullLayer() },
            onController = { viewModel.addControllerLayer() },
            onChain = { viewModel.addChainLayer() },
            onCamera = { viewModel.addCameraLayer() },
            onPen = {
                penAnchors = emptyList()
                penClosed = false
                viewModel.pause()
                showPenMode = true
            },
            onDismiss = { showAddLayerSheet = false }
        )
    }

    // Add Audio (build 203): "Audio file" keeps the document-picker flow;
    // "Extract from video" opens the video picker — the picked video's sound
    // becomes the new audio layer (see extractVideoPicker above).
    if (showAddAudioSheet) {
        com.example.ui.components.AddAudioSheet(
            onAudioFile = { audioPicker.launch(arrayOf("audio/*")) },
            onExtractFromVideo = {
                extractVideoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                )
            },
            onDismiss = { showAddAudioSheet = false }
        )
    }

    // Parent picker: choose the Null object a layer follows.
    parentSheetClipId?.let { childId ->
        val all = tracks.flatMap { it.clips }
        val child = all.firstOrNull { it.id == childId }
        if (child == null) {
            parentSheetClipId = null
        } else {
            // A Null that has this layer as (grand)parent would make a loop: not offered.
            fun loops(nullId: String): Boolean {
                var cur: String? = nullId
                var n = 0
                while (cur != null && n++ < 12) {
                    if (cur == childId) return true
                    cur = all.firstOrNull { it.id == cur }?.parent?.id
                }
                return false
            }
            com.example.ui.components.ParentSheet(
                layerName = child.text?.takeIf { it.isNotBlank() } ?: child.name,
                // Build 262: a 3D Space is a parent target too — for the layers that may live
                // inside one (SpaceOps.canBeChild: the visual layers). Picking it puts the layer
                // into the space (the spaceId relation in setClipParent).
                nulls = all.filter {
                    ((it.type == LayerType.NULL || it.type == LayerType.CONTROLLER) ||
                        (it.type == LayerType.SPACE3D && com.example.model.SpaceOps.canBeChild(child))) &&
                        it.id != childId && !loops(it.id)
                }.map { it.id to it.name },
                currentId = child.spaceId ?: child.parent?.id ?: child.controllerId,
                onPick = { pid ->
                    if (!viewModel.setClipParent(childId, pid)) {
                        scope.launch { snackbarHostState.showSnackbar("This layer cannot be the parent") }
                    }
                    parentSheetClipId = null
                },
                onDismiss = { parentSheetClipId = null }
            )
        }
    }

    if (showStickerSheet) {
        StickerPickerSheet(
            onPick = { item ->
                // Sticker at the playhead, up to 4 s (or what is left of the timeline).
                val remaining = totalDurationMs - playheadState.value
                val dur = if (totalDurationMs > 0L && remaining >= 1000L) minOf(4000L, remaining) else 4000L
                viewModel.addSticker(item.assetPath, item.name, dur)
            },
            onDismiss = { showStickerSheet = false }
        )
    }

    if (showAddShapeSheet) {
        AddShapeSheet(
            onAddShape = { name, pattern ->
                val clipDuration = if (totalDurationMs > 0L && playheadState.value < totalDurationMs) {
                    minOf(4000L, (totalDurationMs - playheadState.value).coerceAtLeast(1000L))
                } else {
                    4000L
                }
                viewModel.addShape(
                    name = name,
                    pattern = pattern,
                    durationMs = clipDuration
                )
            },
            onDismiss = { showAddShapeSheet = false }
        )
    }

    if (showFullscreenPlayer) {
        FullscreenPlayerModal(
            aspectRatio = selectedAspectRatio,
            currentPlayheadMs = playheadState.value,
            totalDurationMs = totalDurationMs,
            isPlaying = isPlaying,
            tracks = shownTracks,
            nativeTracks = tracks,
            nativePreview = nativePreview,
            playheadMs = playheadProvider,
            onTogglePlay = { viewModel.togglePlayPause() },
            onSeekTo = { viewModel.seekTo(it) },
            onDismiss = { showFullscreenPlayer = false },
            onionSkin = onionSkin,
            onionFps = exportSettings.frameRate,
            onionDurationMs = totalDurationMs
        )
    }

    // Shape editor (build 173): the same sheet adds a new shape (showEditShapeMode, the old
    // add flow) and edits the selected shape (editShapeClipId). In edit mode the sheet is
    // prefilled from the layer; saving writes the edited fields back onto it (the pattern
    // stays: the type picker is hidden while editing).
    val editShapeClip = editShapeClipId?.let { id -> tracks.flatMap { it.clips }.find { it.id == id } }
    if (showEditShapeMode || editShapeClip != null) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showEditShapeMode = false; editShapeClipId = null },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            com.example.ui.components.DialogMotion180(fadeOnly = true)
            com.example.ui.components.EditShapeView(
                aspectRatio = selectedAspectRatio,
                currentPlayheadMs = playheadState.value,
                totalDurationMs = totalDurationMs,
                isPlaying = isPlaying,
                mediaLayers = editorMediaLayers,
                nativePreview = nativePreview,
                onTogglePlay = { viewModel.togglePlayPause() },
                onSeekTo = { viewModel.seekTo(it) },
                onDismiss = { showEditShapeMode = false; editShapeClipId = null },
                onSaveShape = { shapeType, w, h, color, feather, offX, offY, strokeW, strokeCol, cornerRadiusDp, trimStart, trimEnd ->
                    val a = (color.alpha * 255).toInt().coerceIn(0, 255)
                    val r = (color.red * 255).toInt().coerceIn(0, 255)
                    val g = (color.green * 255).toInt().coerceIn(0, 255)
                    val b = (color.blue * 255).toInt().coerceIn(0, 255)
                    val argb = ((a and 0xFF) shl 24) or ((r and 0xFF) shl 16) or ((g and 0xFF) shl 8) or (b and 0xFF)
                    val colorLong = argb.toLong() and 0xFFFFFFFFL

                    val strA = (strokeCol.alpha * 255).toInt().coerceIn(0, 255)
                    val strR = (strokeCol.red * 255).toInt().coerceIn(0, 255)
                    val strG = (strokeCol.green * 255).toInt().coerceIn(0, 255)
                    val strB = (strokeCol.blue * 255).toInt().coerceIn(0, 255)
                    val strokeArgb = ((strA and 0xFF) shl 24) or ((strR and 0xFF) shl 16) or ((strG and 0xFF) shl 8) or (strB and 0xFF)
                    val strokeColorLong = strokeArgb.toLong() and 0xFFFFFFFFL

                    val editing = editShapeClip
                    if (editing != null) {
                        // Saving an edit writes the sheet's fields onto the layer; a field the
                        // sheet prefilled from the stored layer and the user did not touch
                        // compares equal, so commitKeyframed writes no keyframe for it.
                        viewModel.updateClip(editing.id) {
                            it.copy(
                                textColor = colorLong,
                                shapeOffsetX = offX,
                                shapeOffsetY = offY,
                                shapeScaleX = w / 100f,
                                shapeScaleY = h / 100f,
                                strokeWidth = strokeW,
                                strokeColor = strokeColorLong,
                                shapeCornerRadius = if (shapeType == com.example.ui.components.ShapeType.WIDE_ROUNDED_RECT ||
                                    shapeType == com.example.ui.components.ShapeType.ROUNDED_SQUARE
                                ) cornerRadiusDp else it.shapeCornerRadius,
                                strokeTrimStart = trimStart,
                                strokeTrimEnd = trimEnd
                            )
                        }
                        editShapeClipId = null
                    } else {
                        val clipDuration = if (totalDurationMs > 0L && playheadState.value < totalDurationMs) {
                            minOf(4000L, (totalDurationMs - playheadState.value).coerceAtLeast(1000L))
                        } else {
                            4000L
                        }

                        viewModel.addClip(
                            type = LayerType.SHAPE,
                            name = "${shapeType.label} Shape",
                            durationMs = clipDuration,
                            shapePattern = shapeType.name,
                            textColor = colorLong,
                            shapeOffsetX = offX,
                            shapeOffsetY = offY,
                            shapeScaleX = w / 100f,
                            shapeScaleY = h / 100f,
                            strokeWidth = strokeW,
                            strokeColor = strokeColorLong,
                            // Only the rounded rect shapes read a corner radius (see EditShapeView);
                            // the other shapes keep the model's "not set" (-1) default.
                            shapeCornerRadius = if (shapeType == com.example.ui.components.ShapeType.WIDE_ROUNDED_RECT ||
                                shapeType == com.example.ui.components.ShapeType.ROUNDED_SQUARE
                            ) cornerRadiusDp else -1f,
                            strokeTrimStart = trimStart,
                            strokeTrimEnd = trimEnd
                        )
                    }
                },
                modifier = Modifier.fillMaxSize().enterPop(),
                initialClip = editShapeClip,
                keyframedCornerRadius = editShapeClip?.let {
                    com.example.model.ShapeEditValues.isCornerRadiusKeyframed(it)
                } ?: false,
                onUseStaticRadius = editShapeClip?.let { clip ->
                    {
                        // Freeze the radius at the playhead and drop the keys: the slider
                        // reappears with the frozen value (the sheet sets its own state too).
                        // updateClipNoKeyframes, not updateClip (build 175 correction of the
                        // build-173 chip): commitKeyframed re-adds a SINGLE keyframe at the
                        // playhead whenever the frozen value differs from the stored one, so
                        // the slider would stay hidden forever — probe-verified on a 10→30 dp
                        // animation frozen at 20 dp mid-segment. The no-keyframes path drops
                        // the keys outright, exactly like the Color reset does.
                        viewModel.updateClipNoKeyframes(clip.id) {
                            it.copy(
                                keyframes = it.keyframes - com.example.model.AnimProp.SHAPE_CORNER_RADIUS,
                                shapeCornerRadius = com.example.model.ShapeEditValues.staticCornerRadiusAt(
                                    it, playheadState.value
                                )
                            )
                        }
                    }
                },
                keyframedTrim = editShapeClip?.let {
                    com.example.model.ShapeEditValues.isTrimKeyframed(it)
                } ?: false,
                onUseStaticTrim = editShapeClip?.let { clip ->
                    {
                        // Freeze the trim window at the playhead and drop the keys (build 175):
                        // updateClipNoKeyframes for the same reason as the radius chip above —
                        // commitKeyframed would re-add a single STROKE_TRIM key at the playhead
                        // and the sliders would stay hidden.
                        viewModel.updateClipNoKeyframes(clip.id) {
                            val (s, e) = com.example.model.ShapeEditValues.staticTrimAt(
                                it, playheadState.value
                            )
                            it.copy(
                                keyframes = it.keyframes - com.example.model.AnimProp.STROKE_TRIM,
                                strokeTrimStart = s,
                                strokeTrimEnd = e
                            )
                        }
                    }
                },
                saveLabel = if (editShapeClip != null) "Save" else "Add"
            )
        }
    }

    if (showClipReplaceSheet) {
        ClipReplaceSheet(
            onMediaSelected = { res, name ->
                viewModel.replaceSelectedClipMedia(res, name)
            },
            onDismiss = { showClipReplaceSheet = false }
        )
    }

    if (showClipBlendSheet) {
        val selectedClip = tracks.flatMap { it.clips }.find { it.id == selectedClipId }
        ClipBlendSheet(
            currentBlend = selectedClip?.blendMode ?: "Normal",
            onBlendSelected = { mode ->
                viewModel.setClipBlendMode(mode)
            },
            onDismiss = { showClipBlendSheet = false }
        )
    }

    // Build 200: the effects browser's info sheet (name / category / the library's blurb).
    if (fxInfoDefId != null) {
        val infoDef = com.example.model.ClipFxLibrary.def(fxInfoDefId!!)
        if (infoDef != null) {
            com.example.ui.components.FxInfoDialog(
                def = infoDef,
                onDismiss = { fxInfoDefId = null }
            )
        }
    }

    if (showAppliedEffectsMode) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showAppliedEffectsMode = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            com.example.ui.components.DialogMotion180(fadeOnly = true)
            AppliedEffectsView(
                aspectRatio = selectedAspectRatio,
                onDismiss = { showAppliedEffectsMode = false },
                onEffectApplied = { effectName ->
                    viewModel.setClipEffect(effectName)
                },
                modifier = Modifier.fillMaxSize().enterPop()
            )
        }
    }


}
