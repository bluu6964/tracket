package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.engine.UiLabelAtlas
import com.example.engine.UiLabelStyle
import com.example.engine.VectorCmdBuilder
import com.example.engine.rememberUiAtlas
import com.example.model.ChromeGeometry
import com.example.model.DurationText
import kotlin.math.roundToInt

/**
 * Build 278 — the SELECTED state's controls bar (Sarowar's reference
 * ai_studio_code__98.html, .controls-bar): play/pause + a 1 dp divider
 * + the select-clips button on the left, the stacked REAL timestamp
 * (current over total, "MM:SS") in the centre, undo / redo on the
 * right — each dimmed to the reference's #555 exactly when its own
 * stack is empty. The reference bar is 46 px; the screen's
 * playControlsH slot is 34 dp (it feeds the canvas math — CANVAS LAW),
 * so the bar fills the slot and centres its content. The NO-selection
 * state keeps the build-276 PlayControlsSection untouched.
 *
 * The select-clips button enters multi-select with the selected clip
 * as the first check — the same transition the timeline rail's
 * long-press performs (VideoEditorViewModel.enterMultiSelect).
 *
 * The displaced build-276 controls (Fullscreen, the Tools wrench,
 * the grid toggle, Add-Keyframe) live in the selected header's
 * chevron menu in this state.
 *
 * Drawn on ONE native GL surface (the chrome pattern): positions from
 * [ChromeGeometry.SelControls], the undo/redo glyphs and the timestamp
 * through the UI atlas, tap targets as invisible Compose boxes;
 * pressed = the chrome's 0.6 alpha.
 */
@Composable
fun SelectedControlsBar(
    height: Dp,
    isPlaying: Boolean,
    canUndo: Boolean,
    canRedo: Boolean,
    playheadMs: Long,
    totalMs: Long,
    onPlayPauseClick: () -> Unit,
    onSelectClipsClick: () -> Unit,
    onUndoClick: () -> Unit,
    onRedoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val g = ChromeGeometry.SelControls
    val density = LocalDensity.current.density
    val atlas = rememberUiAtlas()
    val undoPainter = rememberVectorPainter(Icons.AutoMirrored.Filled.Undo)
    val redoPainter = rememberVectorPainter(Icons.AutoMirrored.Filled.Redo)

    val curText = DurationText.formatBarClock(playheadMs)
    val totText = DurationText.formatBarClock(totalMs)
    val curTextH = atlas.textHeightPx(UiLabelStyle.TIME_CUR_278)
    val totTextH = atlas.textHeightPx(UiLabelStyle.TIME_TOT_278)
    val curAscent = atlas.fontMetrics(UiLabelStyle.TIME_CUR_278).ascent
    val totAscent = atlas.fontMetrics(UiLabelStyle.TIME_TOT_278).ascent

    val playInteraction = remember { MutableInteractionSource() }
    val playPressed by playInteraction.collectIsPressedAsState()
    val selectInteraction = remember { MutableInteractionSource() }
    val selectPressed by selectInteraction.collectIsPressedAsState()
    val undoInteraction = remember { MutableInteractionSource() }
    val undoPressed by undoInteraction.collectIsPressedAsState()
    val redoInteraction = remember { MutableInteractionSource() }
    val redoPressed by redoInteraction.collectIsPressedAsState()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(Color(g.BG_ARGB))
            .testTag("selected_controls_bar")
    ) {
        val slotWidthPx = maxWidth.value * density
        fun resolveAll(): SelControlsEntries {
            val glyphPx = (g.GLYPH_SMALL_DP * density).roundToInt()
            val undo = atlas.resolveIcon("selctrl:undo", glyphPx, glyphPx) { cv, x, y ->
                val b = rasterizePainterBitmap(undoPainter, glyphPx, density)
                cv.drawBitmap(b, x, y, null)
                b.recycle()
            }
            val redo = atlas.resolveIcon("selctrl:redo", glyphPx, glyphPx) { cv, x, y ->
                val b = rasterizePainterBitmap(redoPainter, glyphPx, density)
                cv.drawBitmap(b, x, y, null)
                b.recycle()
            }
            return SelControlsEntries(
                undo, redo,
                atlas.resolve(curText, UiLabelStyle.TIME_CUR_278),
                atlas.resolve(totText, UiLabelStyle.TIME_TOT_278)
            )
        }
        var entries = resolveAll()
        if (atlas.overflowed) {
            atlas.reset()
            entries = resolveAll()
        }
        val pad = UiLabelAtlas.PAD.toFloat()

        NativeVectorCanvas(
            modifier = Modifier.fillMaxSize(),
            clearArgb = 0,
            atlas = atlas,
            drawKey = listOf(
                entries, isPlaying, canUndo, canRedo,
                playPressed, selectPressed, undoPressed, redoPressed,
                atlas.generation
            ),
            buildCmds = { w, h, dd ->
                // Bottom hairline (the reference's #050505 rule).
                addRect(0f, h - 1f * dd, w, 1f * dd, g.HAIRLINE_ARGB)
                // Play / pause.
                setTranslate(
                    g.glyphLeftPx(g.playLeftPx(dd), g.GLYPH_PLAY_DP, dd),
                    g.glyphTopPx(h, g.GLYPH_PLAY_DP, dd)
                )
                glyphPlay278Body(
                    g.GLYPH_PLAY_DP * dd, g.GLYPH_PLAY_DP * dd, isPlaying,
                    if (playPressed) 0.6f else 1f
                )
                setTranslate(0f, 0f)
                // The 1 dp divider.
                addRect(
                    g.dividerLeftPx(dd), g.dividerTopPx(h, dd),
                    g.DIVIDER_W_DP * dd, g.DIVIDER_H_DP * dd,
                    g.DIVIDER_ARGB
                )
                // Select clips (overlapping rects + check).
                setTranslate(
                    g.glyphLeftPx(g.selectLeftPx(dd), g.GLYPH_SELECT_DP, dd),
                    g.glyphTopPx(h, g.GLYPH_SELECT_DP, dd)
                )
                glyphSelectClips278Body(
                    g.GLYPH_SELECT_DP * dd, if (selectPressed) 0.6f else 1f
                )
                setTranslate(0f, 0f)
                // The stacked timestamp, each line centred on the bar.
                val stackTop = g.stackTopPx(h, curTextH, totTextH)
                entries.cur?.let { e ->
                    addText(
                        e.index,
                        g.lineLeftPx(w, e.advance) + e.bearing - pad,
                        ChromeGeometry.baselinePx(stackTop, curAscent) - e.base,
                        0f, 0f, e.rectW.toFloat(), e.rectH.toFloat(),
                        tintArgb = g.INK_ARGB
                    )
                }
                entries.tot?.let { e ->
                    addText(
                        e.index,
                        g.lineLeftPx(w, e.advance) + e.bearing - pad,
                        ChromeGeometry.baselinePx(stackTop + curTextH, totAscent) - e.base,
                        0f, 0f, e.rectW.toFloat(), e.rectH.toFloat(),
                        tintArgb = g.TOTAL_ARGB
                    )
                }
                // Undo / redo (dimmed exactly when their stack is empty).
                entries.undo?.let { e ->
                    addText(
                        e.index,
                        g.glyphLeftPx(g.undoLeftPx(w, dd), g.GLYPH_SMALL_DP, dd) - pad,
                        g.glyphTopPx(h, g.GLYPH_SMALL_DP, dd) - pad,
                        0f, 0f, e.rectW.toFloat(), e.rectH.toFloat(),
                        tintArgb = dim278(
                            if (canUndo) g.INK_ARGB else g.DIM_ARGB,
                            if (undoPressed) 0.6f else 1f
                        )
                    )
                }
                entries.redo?.let { e ->
                    addText(
                        e.index,
                        g.glyphLeftPx(g.redoLeftPx(w, dd), g.GLYPH_SMALL_DP, dd) - pad,
                        g.glyphTopPx(h, g.GLYPH_SMALL_DP, dd) - pad,
                        0f, 0f, e.rectW.toFloat(), e.rectH.toFloat(),
                        tintArgb = dim278(
                            if (canRedo) g.INK_ARGB else g.DIM_ARGB,
                            if (redoPressed) 0.6f else 1f
                        )
                    )
                }
            }
        )

        // Tap targets (invisible; positions from the same law).
        SelCtrlTouchBox(
            tag = "sel_ctrl_play", description = if (isPlaying) "Pause" else "Play",
            interaction = playInteraction, onClick = onPlayPauseClick,
            modifier = Modifier
                .offset(x = (g.playLeftPx(density) / density).dp, y = (g.btnTopPx(maxHeight.value * density, density) / density).dp)
                .size(g.BTN_DP.dp)
        )
        SelCtrlTouchBox(
            tag = "sel_ctrl_select", description = "Select clips",
            interaction = selectInteraction, onClick = onSelectClipsClick,
            modifier = Modifier
                .offset(x = (g.selectLeftPx(density) / density).dp, y = (g.btnTopPx(maxHeight.value * density, density) / density).dp)
                .size(g.BTN_DP.dp)
        )
        SelCtrlTouchBox(
            tag = "sel_ctrl_undo", description = "Undo",
            interaction = undoInteraction, onClick = onUndoClick,
            modifier = Modifier
                .offset(x = (g.undoLeftPx(slotWidthPx, density) / density).dp, y = (g.btnTopPx(maxHeight.value * density, density) / density).dp)
                .size(g.BTN_DP.dp)
        )
        SelCtrlTouchBox(
            tag = "sel_ctrl_redo", description = "Redo",
            interaction = redoInteraction, onClick = onRedoClick,
            modifier = Modifier
                .offset(x = (g.redoLeftPx(slotWidthPx, density) / density).dp, y = (g.btnTopPx(maxHeight.value * density, density) / density).dp)
                .size(g.BTN_DP.dp)
        )
    }
}

private data class SelControlsEntries(
    val undo: UiLabelAtlas.Entry?,
    val redo: UiLabelAtlas.Entry?,
    val cur: UiLabelAtlas.Entry?,
    val tot: UiLabelAtlas.Entry?
)

private fun dim278(argb: Int, f: Float): Int =
    if (f >= 1f) argb else Color(argb).copy(alpha = Color(argb).alpha * f).toArgb()

/** One invisible tap target of the selected controls bar. */
@Composable
private fun SelCtrlTouchBox(
    tag: String,
    description: String,
    interaction: MutableInteractionSource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .semantics { contentDescription = description }
            .testTag(tag)
    )
}

/** The play/pause glyph (the controls bar's own body, ported; [alpha] = pressed). */
private fun VectorCmdBuilder.glyphPlay278Body(w: Float, h: Float, isPlaying: Boolean, alpha: Float) {
    val u = w / 24f
    val cArgb = Color(ChromeGeometry.SelControls.INK_ARGB).copy(alpha = alpha).toArgb()
    if (isPlaying) {
        val bw = 4.4f * u
        val bh = 17f * u
        val cy = h / 2f
        addRoundRect(w / 2f - 6.4f * u + bw / 2f, cy, bw, bh, 1.8f * u, cArgb)
        addRoundRect(w / 2f + 2.0f * u + bw / 2f, cy, bw, bh, 1.8f * u, cArgb)
    } else {
        val r = 1.6f * u
        val tw = 14.6f * u - 2 * r
        val th = 17.2f * u - 2 * r
        val x0 = w / 2f - 14.6f * u / 2f + r + 0.6f * u
        val y0 = (h - th) / 2f
        val xs = floatArrayOf(x0, x0 + tw, x0)
        val ys = floatArrayOf(y0, y0 + th / 2f, y0 + th)
        addFilledPolygon(xs, ys, 3, cArgb)
        addPolyline(xs, ys, 3, true, 2 * r, cArgb, capRound = true)
    }
}

/**
 * The reference's select-clips glyph: two overlapping rounded rects
 * with a check over the front one (24-unit box, like the other chrome
 * glyphs). The front rect is filled with the bar's own surface colour
 * so the back rect's lines stop where they overlap.
 */
private fun VectorCmdBuilder.glyphSelectClips278Body(w: Float, alpha: Float) {
    val u = w / 24f
    val ink = Color(ChromeGeometry.SelControls.INK_ARGB).copy(alpha = alpha).toArgb()
    val bg = Color(ChromeGeometry.SelControls.BG_ARGB).copy(alpha = alpha).toArgb()
    // Back rect (top-left).
    addRoundRect(
        9f * u, 9.5f * u, 11f * u, 12f * u, 2.5f * u,
        fillArgb = 0, strokeWidth = 1.7f * u, strokeArgb = ink
    )
    // Front rect (bottom-right), surface-filled.
    addRoundRect(
        15.5f * u, 15f * u, 12f * u, 12f * u, 2.5f * u,
        fillArgb = bg, strokeWidth = 1.7f * u, strokeArgb = ink
    )
    // The check.
    addPolyline(
        floatArrayOf(11.9f * u, 14.3f * u, 18.7f * u),
        floatArrayOf(15.1f * u, 17.5f * u, 12.4f * u),
        3, false, 1.9f * u, ink, capRound = true
    )
}
