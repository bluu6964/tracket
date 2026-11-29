package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.UiLabelAtlas
import com.example.engine.UiLabelStyle
import com.example.engine.rememberUiAtlas
import com.example.model.PanelGeometry
import com.example.ui.theme.AmBase
import kotlin.math.roundToInt

/** Which badge rides after a tools-list row's label (the reference's two badges). */
enum class SelToolBadge { NEW, AI }

/**
 * One entry of the selected layer's tools surface (build 277): the
 * quick strip's pill buttons and the tools list's rows share the
 * model. [active] is REAL state only — a toggle's on-state (mute /
 * solo / lock / flipped), a panel's open state — never a decorative
 * highlight: an entry with no real state is never gold.
 */
data class SelToolEntry(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val badge: SelToolBadge? = null,
    val enabled: Boolean = true,
    val active: Boolean = false,
    /** Icon rotation in degrees (Flip V reuses the Flip glyph at 90°). */
    val iconRotate: Float = 0f,
    /**
     * A drawn glyph (Sarowar's Split / Trim bracket family —
     * BracketGlyphs.kt) replacing [icon]'s raster, the pager pattern:
     * drawn once into the UI atlas; only alpha is read, the tint
     * supplies the colour. [icon] stays as the fallback identity.
     */
    val glyphDraw: (DrawScope.() -> Unit)? = null,
    val onClick: () -> Unit = {}
)

/** [fg] at [alpha] composited over [bg] — the reference's translucent gold fill, made opaque. */
private fun blendOver(fgArgb: Int, bgArgb: Int, alpha: Float): Int {
    val f = Color(fgArgb)
    val b = Color(bgArgb)
    return Color(
        red = f.red * alpha + b.red * (1f - alpha),
        green = f.green * alpha + b.green * (1f - alpha),
        blue = f.blue * alpha + b.blue * (1f - alpha),
        alpha = 1f
    ).toArgb()
}

private fun dim(argb: Int, f: Float): Int =
    if (f >= 1f) argb else Color(argb).copy(alpha = Color(argb).alpha * f).toArgb()

/**
 * Rasterize an entry's icon, pre-rotated by [rotateDeg] (Flip V
 * reuses the Flip glyph at 90° — the build-219 pager raster rule:
 * the rotation is applied to the raster so the GL blit stays
 * axis-aligned; the icon box is square, so the rotation is exact).
 */
private fun rasterizeSelIcon(
    painter: androidx.compose.ui.graphics.vector.VectorPainter,
    sizePx: Int,
    density: Float,
    rotateDeg: Float
): android.graphics.Bitmap {
    val src = rasterizePainterBitmap(painter, sizePx, density)
    if (rotateDeg == 0f) return src
    val out = android.graphics.Bitmap.createBitmap(sizePx, sizePx, android.graphics.Bitmap.Config.ARGB_8888)
    val cv = android.graphics.Canvas(out)
    val m = android.graphics.Matrix()
    m.postRotate(rotateDeg, sizePx / 2f, sizePx / 2f)
    cv.drawBitmap(src, m, null)
    src.recycle()
    return out
}

/** One entry's resolved atlas artwork (icon + label + badge text). */
private class SelResolved(
    val icon: UiLabelAtlas.Entry?,
    val label: UiLabelAtlas.Entry?,
    val badge: UiLabelAtlas.Entry?
)

/**
 * Build 277 (Sarowar's HTML reference ai_studio_code__98.html): the
 * selected layer's tools surface — a horizontally scrolling QUICK
 * STRIP of pill buttons over a divider, then a vertically scrolling
 * TOOLS LIST of icon-box + label rows. It replaces the build-219
 * 3-page pager in the SAME lower-zone slot: [height] is the slot's
 * 170 dp (PanelGeometry.SelTools.TOTAL_H_DP), so the zone budget —
 * and with it the canvas — is byte-identical (CANVAS LAW).
 *
 * Both halves are drawn on native GL surfaces (the stage-4 pattern:
 * positions from PanelGeometry.SelTools, glyphs and labels through
 * the UI atlas, tap targets as invisible Compose boxes at the law's
 * rects riding in the same scrolling box as the surface). Gold
 * #DB9A2B is this surface's active colour only.
 */
@Composable
fun SelectedToolsSurface(
    height: Dp,
    strip: List<SelToolEntry>,
    tools: List<SelToolEntry>,
    modifier: Modifier = Modifier,
    // Build 278: the header search icon's tools-list search. While open,
    // a field row takes the strip zone's place at the SAME height (the
    // slot never moves) and [tools] arrives pre-filtered by the caller.
    searchOpen: Boolean = false,
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    onSearchClose: () -> Unit = {}
) {
    val g = PanelGeometry.SelTools
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(AmBase)
            .testTag("selected_tools_surface")
    ) {
        if (searchOpen) {
            SelSearchRow(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                onClose = onSearchClose,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(g.searchRowHeightDp().dp)
            )
        } else {
            SelStripGl(
                entries = strip,
                modifier = Modifier
                    .fillMaxWidth()
                    .height((g.PAD_TOP_DP + g.stripZoneHeightDp()).dp)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(g.DIVIDER_H_DP.dp)
                .background(Color(g.DIVIDER_ARGB))
        )
        SelListGl(
            entries = tools,
            modifier = Modifier
                .fillMaxWidth()
                .height(g.listViewportHeightDp().dp)
        )
    }
}

@Composable
private fun SelStripGl(entries: List<SelToolEntry>, modifier: Modifier = Modifier) {
    val g = PanelGeometry.SelTools
    val density = LocalDensity.current.density
    val atlas = rememberUiAtlas()
    val pad = UiLabelAtlas.PAD.toFloat()
    val goldFill = blendOver(g.GOLD_ARGB, AmBase.toArgb(), g.GOLD_FILL_ALPHA)

    val painters = entries.map { e -> key(e.id) { rememberVectorPainter(e.icon) } }
    val widths = entries.map {
        g.stripButtonWidthPx(atlas.measure(it.label, UiLabelStyle.SEL_STRIP_LABEL), density)
    }
    val contentW = g.stripContentWidthPx(widths, density)
    val labelLinePx = atlas.textHeightPx(UiLabelStyle.SEL_STRIP_LABEL)
    val labelFm = atlas.fontMetrics(UiLabelStyle.SEL_STRIP_LABEL)

    fun resolveAll(): List<SelResolved> = entries.mapIndexed { i, e ->
        val iconPx = (g.STRIP_ICON_DP * density).roundToInt()
        val rot = e.iconRotate.roundToInt()
        val glyphDraw = e.glyphDraw
        val icon = if (glyphDraw != null) {
            atlas.resolveIcon("seltools-drawn:${e.id}:${g.STRIP_ICON_DP}", iconPx, iconPx) { cv, x, y ->
                val bmp = rasterizeDrawBitmap(iconPx, iconPx, density) { glyphDraw() }
                cv.drawBitmap(bmp, x, y, null)
                bmp.recycle()
            }
        } else {
            atlas.resolveIcon("seltools-icon:${e.icon.name}:${g.STRIP_ICON_DP}:$rot", iconPx, iconPx) { cv, x, y ->
                val bmp = rasterizeSelIcon(painters[i], iconPx, density, e.iconRotate)
                cv.drawBitmap(bmp, x, y, null)
                bmp.recycle()
            }
        }
        SelResolved(icon, atlas.resolve(e.label, UiLabelStyle.SEL_STRIP_LABEL), null)
    }
    var resolved = resolveAll()
    if (atlas.overflowed) {
        atlas.reset()
        resolved = resolveAll()
    }

    val scrollState = rememberScrollState()
    Box(modifier = modifier.horizontalScroll(scrollState)) {
        Box(
            modifier = Modifier
                .width((contentW / density).dp)
                .fillMaxHeight()
        ) {
            NativeVectorCanvas(
                modifier = Modifier.fillMaxSize(),
                clearArgb = 0,
                atlas = atlas,
                drawKey = listOf(
                    resolved,
                    entries.map { Triple(it.id, it.active, it.enabled) },
                    atlas.generation
                ),
                buildCmds = { _, _, dd ->
                    val btnTop = g.stripButtonTopPx(dd)
                    entries.forEachIndexed { i, e ->
                        val left = g.stripButtonLeftPx(i, widths, dd)
                        val w = widths[i]
                        val h = g.STRIP_BTN_H_DP * dd
                        val dimF = if (e.enabled) 1f else g.DISABLED_DIM
                        val fill = if (e.active) goldFill else g.BTN_FILL_ARGB
                        val stroke = if (e.active) g.GOLD_ARGB else g.BTN_BORDER_ARGB
                        addRoundRect(
                            left + w / 2f, btnTop + h / 2f,
                            w - g.BORDER_DP * dd, h - g.BORDER_DP * dd,
                            (g.STRIP_BTN_CORNER_DP - g.BORDER_DP / 2f) * dd,
                            dim(fill, dimF), g.BORDER_DP * dd, dim(stroke, dimF)
                        )
                        val ink = dim(
                            if (e.active) g.GOLD_ARGB else g.ICON_ARGB, dimF
                        )
                        val stackTop = g.stripStackTopPx(btnTop, labelLinePx, dd)
                        resolved[i].icon?.let { ic ->
                            addText(
                                ic.index,
                                left + (w - g.STRIP_ICON_DP * dd) / 2f - pad,
                                stackTop - pad,
                                0f, 0f, ic.rectW.toFloat(), ic.rectH.toFloat(),
                                tintArgb = ink
                            )
                        }
                        resolved[i].label?.let { le ->
                            val baseline = PanelGeometry.lineBaselinePx(
                                stackTop + (g.STRIP_ICON_DP + g.STRIP_ICON_GAP_DP) * dd,
                                labelLinePx, labelFm.ascent, labelFm.descent
                            )
                            addText(
                                le.index,
                                left + (w - le.advance) / 2f + le.bearing - pad,
                                baseline - le.base,
                                0f, 0f, le.rectW.toFloat(), le.rectH.toFloat(),
                                tintArgb = ink
                            )
                        }
                    }
                }
            )
            entries.forEachIndexed { i, e ->
                Box(
                    modifier = Modifier
                        .offset(
                            x = (g.stripButtonLeftPx(i, widths, density) / density).dp,
                            y = (g.stripButtonTopPx(density) / density).dp
                        )
                        .width((widths[i] / density).dp)
                        .height(g.STRIP_BTN_H_DP.dp)
                        .clip(RoundedCornerShape(g.STRIP_BTN_CORNER_DP.dp))
                        .clickable(enabled = e.enabled, onClick = e.onClick)
                        .testTag("sel_strip_${e.id}")
                )
            }
        }
    }
}

@Composable
private fun SelListGl(entries: List<SelToolEntry>, modifier: Modifier = Modifier) {
    val g = PanelGeometry.SelTools
    val density = LocalDensity.current.density
    val atlas = rememberUiAtlas()
    val pad = UiLabelAtlas.PAD.toFloat()
    val goldFill = blendOver(g.GOLD_ARGB, AmBase.toArgb(), g.GOLD_FILL_ALPHA)

    val painters = entries.map { e -> key(e.id + e.label) { rememberVectorPainter(e.icon) } }
    val contentH = g.listContentHeightPx(entries.size, density)

    fun resolveAll(): List<SelResolved> = entries.mapIndexed { i, e ->
        val iconPx = (g.ROW_ICON_DP * density).roundToInt()
        val rot = e.iconRotate.roundToInt()
        val glyphDraw = e.glyphDraw
        val icon = if (glyphDraw != null) {
            atlas.resolveIcon("seltools-drawn:${e.id}:${g.ROW_ICON_DP}", iconPx, iconPx) { cv, x, y ->
                val bmp = rasterizeDrawBitmap(iconPx, iconPx, density) { glyphDraw() }
                cv.drawBitmap(bmp, x, y, null)
                bmp.recycle()
            }
        } else {
            atlas.resolveIcon("seltools-icon:${e.icon.name}:${g.ROW_ICON_DP}:$rot", iconPx, iconPx) { cv, x, y ->
                val bmp = rasterizeSelIcon(painters[i], iconPx, density, e.iconRotate)
                cv.drawBitmap(bmp, x, y, null)
                bmp.recycle()
            }
        }
        val labelStyle = if (e.active) UiLabelStyle.SEL_LIST_LABEL_MED else UiLabelStyle.SEL_LIST_LABEL
        val badge = e.badge?.let {
            atlas.resolve(if (it == SelToolBadge.NEW) "NEW" else "AI", UiLabelStyle.SEL_BADGE)
        }
        SelResolved(icon, atlas.resolve(e.label, labelStyle), badge)
    }
    var resolved = resolveAll()
    if (atlas.overflowed) {
        atlas.reset()
        resolved = resolveAll()
    }

    val scrollState = rememberScrollState()
    Box(modifier = modifier.verticalScroll(scrollState)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height((contentH / density).dp)
        ) {
            NativeVectorCanvas(
                modifier = Modifier.fillMaxSize(),
                clearArgb = 0,
                atlas = atlas,
                drawKey = listOf(
                    resolved,
                    entries.map { Triple(it.id, it.active, it.enabled) },
                    atlas.generation
                ),
                buildCmds = { _, _, dd ->
                    val boxLeft = g.rowBoxLeftPx(dd)
                    val boxSize = g.ROW_BOX_DP * dd
                    entries.forEachIndexed { i, e ->
                        val top = g.rowTopPx(i, dd)
                        val dimF = if (e.enabled) 1f else g.DISABLED_DIM
                        // The icon box (the row's only face — the
                        // reference's rows are flat on the sheet).
                        val fill = if (e.active) goldFill else g.BTN_FILL_ARGB
                        val stroke = if (e.active) g.GOLD_ARGB else g.BTN_BORDER_ARGB
                        addRoundRect(
                            boxLeft + boxSize / 2f, top + boxSize / 2f,
                            boxSize - g.BORDER_DP * dd, boxSize - g.BORDER_DP * dd,
                            (g.ROW_CORNER_DP - g.BORDER_DP / 2f) * dd,
                            dim(fill, dimF), g.BORDER_DP * dd, dim(stroke, dimF)
                        )
                        val ink = dim(
                            if (e.active) g.GOLD_ARGB else g.ICON_ARGB, dimF
                        )
                        resolved[i].icon?.let { ic ->
                            addText(
                                ic.index,
                                g.rowIconLeftPx(dd) - pad,
                                g.rowIconTopPx(top, dd) - pad,
                                0f, 0f, ic.rectW.toFloat(), ic.rectH.toFloat(),
                                tintArgb = ink
                            )
                        }
                        // The label, centred on the row's box.
                        val labelStyle =
                            if (e.active) UiLabelStyle.SEL_LIST_LABEL_MED else UiLabelStyle.SEL_LIST_LABEL
                        val fm = atlas.fontMetrics(labelStyle)
                        val labelTint = dim(
                            if (e.active) g.GOLD_ARGB else g.LABEL_ARGB, dimF
                        )
                        var labelAdvance = 0f
                        resolved[i].label?.let { le ->
                            labelAdvance = le.advance
                            val baseline = PanelGeometry.lineBaselinePx(
                                top, boxSize, fm.ascent, fm.descent
                            )
                            addText(
                                le.index,
                                g.rowLabelLeftPx(dd) + le.bearing - pad,
                                baseline - le.base,
                                0f, 0f, le.rectW.toFloat(), le.rectH.toFloat(),
                                tintArgb = labelTint
                            )
                        }
                        // The badge after the label.
                        val badgeKind = e.badge
                        val badgeEntry = resolved[i].badge
                        if (badgeKind != null && badgeEntry != null) {
                            val bw = g.badgeWidthPx(badgeEntry.advance, dd)
                            val bh = g.badgeHeightPx(atlas.textHeightPx(UiLabelStyle.SEL_BADGE), dd)
                            val bLeft = g.badgeLeftPx(labelAdvance, dd)
                            val bTop = g.badgeTopPx(top, bh, dd)
                            if (badgeKind == SelToolBadge.NEW) {
                                addRoundRect(
                                    bLeft + bw / 2f, bTop + bh / 2f, bw, bh,
                                    g.BADGE_CORNER_DP * dd,
                                    dim(g.BADGE_NEW_BG_ARGB, dimF)
                                )
                            } else {
                                // AI: the reference's violet→blue
                                // gradient — a blue base with a
                                // horizontal violet fade laid over
                                // its inset (the grad rect's corners
                                // stay inside the pill silhouette).
                                addRoundRect(
                                    bLeft + bw / 2f, bTop + bh / 2f, bw, bh,
                                    g.BADGE_CORNER_DP * dd,
                                    dim(g.BADGE_AI_TO_ARGB, dimF)
                                )
                                val inset = 2f * dd
                                addGradRect(
                                    bLeft + inset, bTop + inset,
                                    bw - 2f * inset, bh - 2f * inset,
                                    vertical = false,
                                    c0Argb = dim(g.BADGE_AI_FROM_ARGB, dimF),
                                    c1Argb = dim(g.BADGE_AI_FROM_ARGB and 0x00FFFFFF, dimF)
                                )
                            }
                            val bfm = atlas.fontMetrics(UiLabelStyle.SEL_BADGE)
                            addText(
                                badgeEntry.index,
                                bLeft + g.BADGE_PAD_H_DP * dd + badgeEntry.bearing - pad,
                                bTop + g.BADGE_PAD_V_DP * dd - bfm.ascent - badgeEntry.base,
                                0f, 0f, badgeEntry.rectW.toFloat(), badgeEntry.rectH.toFloat(),
                                tintArgb = dim(
                                    if (badgeKind == SelToolBadge.NEW) g.BADGE_NEW_TEXT_ARGB
                                    else g.BADGE_TEXT_ARGB, dimF
                                )
                            )
                        }
                    }
                }
            )
            entries.forEachIndexed { i, e ->
                Box(
                    modifier = Modifier
                        .offset(y = (g.rowTopPx(i, density) / density).dp)
                        .fillMaxWidth()
                        .height(g.ROW_BOX_DP.dp)
                        .clickable(enabled = e.enabled, onClick = e.onClick)
                        .testTag("sel_tool_${e.id}")
                )
            }
        }
    }
}

/**
 * Build 278: the tools-list search row — shown in the strip zone (at
 * the strip zone's exact height) while the header's search is open.
 * A hosted text field (IME input stays on the Compose side, like
 * every text input in the app) in the surface's own button styling;
 * typing filters the tools list below by name (the caller filters).
 */
@Composable
private fun SelSearchRow(
    query: String,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val g = PanelGeometry.SelTools
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    Box(
        modifier = modifier
            .padding(horizontal = g.STRIP_PAD_H_DP.dp)
            .testTag("sel_tools_search_row"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(g.SEARCH_FIELD_H_DP.dp)
                .clip(RoundedCornerShape(g.SEARCH_CORNER_DP.dp))
                .background(Color(g.BTN_FILL_ARGB))
                .border(1.dp, Color(g.BTN_BORDER_ARGB), RoundedCornerShape(g.SEARCH_CORNER_DP.dp))
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Search, contentDescription = null,
                tint = Color(g.ICON_ARGB), modifier = Modifier.size(g.SEARCH_ICON_DP.dp)
            )
            Spacer(Modifier.width(8.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(color = Color(g.LABEL_ARGB), fontSize = 13.sp),
                cursorBrush = SolidColor(Color(g.GOLD_ARGB)),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester)
                    .testTag("sel_tools_search_field"),
                decorationBox = { inner ->
                    Box {
                        if (query.isEmpty()) {
                            Text("Search tools", color = Color(0xFF8C8C8C), fontSize = 13.sp)
                        }
                        inner()
                    }
                }
            )
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onClose)
                    .testTag("sel_tools_search_close"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Close, contentDescription = "Close search",
                    tint = Color(g.ICON_ARGB), modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
