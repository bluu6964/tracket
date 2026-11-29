package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileCopy
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.UiLabelAtlas
import com.example.engine.UiLabelStyle
import com.example.engine.VectorCmdBuilder
import com.example.engine.rememberUiAtlas
import com.example.model.ChromeGeometry
import com.example.ui.theme.AmAccent
import com.example.ui.theme.AmBase
import com.example.ui.theme.AmTextPrimary
import com.example.ui.theme.RefLime
import com.example.ui.theme.RefPopoverBg
import com.example.ui.theme.RefPopoverBorder
import com.example.ui.theme.RefPopoverText
import kotlin.math.roundToInt

/**
 * The selected state's footer slot height: build 219's pager filled
 * it (page 154 + dots row 9 + bottom padding 7); since build 277 the
 * quick-strip + tools-list surface fills it — PanelGeometry.SelTools
 * .TOTAL_H_DP is the same 170, so the zone budget never moved.
 */
const val SELECTED_PAGER_HEIGHT_DP = 170

private val SelBg = AmBase
private val SelName = AmTextPrimary
private val SelAccent = AmAccent
/** The reference's Next-pill ink. */
private val NextInk = Color(0xFF0F0F0F)

/** The chevron under the name: a small down-pointing stroke (16-unit box). */
private fun VectorCmdBuilder.glyphChevDown278Body(w: Float, alpha: Float) {
    val u = w / 16f
    val argb = Color.White.copy(alpha = alpha).toArgb()
    addPolyline(
        floatArrayOf(3f * u, 8f * u, 13f * u),
        floatArrayOf(6f * u, 10.5f * u, 6f * u),
        3, false, 1.9f * u, argb, capRound = true
    )
}

/** The Next pill's chevron: a small right-pointing stroke (13-unit box). */
private fun VectorCmdBuilder.glyphChevRight278Body(w: Float, argb: Int) {
    val u = w / 13f
    addPolyline(
        floatArrayOf(4f * u, 9.5f * u, 4f * u),
        floatArrayOf(2.5f * u, 6.5f * u, 10.5f * u),
        3, false, 1.9f * u, argb, capRound = true
    )
}

/**
 * The selected state's header — build 278 (Sarowar's HTML reference
 * ai_studio_code__98.html, .top-bar): X (deselect, the build-219 back
 * action) + the selected layer's REAL name with a chevron on the left;
 * search, the app's REAL export-resolution label and the white "Next"
 * pill (Export) on the right. The reference's bar is 54 px tall; the
 * screen's header slot is 44 dp (the slot feeds the canvas math —
 * CANVAS LAW), so the bar fills the slot and centres its content.
 *
 * Tapping the name + chevron opens the LAYER MENU, which carries
 * every function the build-219 header and the build-276 selected
 * controls bar held, so nothing is lost:
 *  - the old header buttons: Rename, Duplicate, Delete layer,
 *    All tools (the Layers grid — the same sheet the controls bar's
 *    Tools wrench opened in this state);
 *  - the old More menu: Link parent, Lock, visibility, Label colour,
 *    Copy / Paste layer, Reset transform / blending / colour;
 *  - the displaced controls-bar items: Fullscreen, Grid toggle,
 *    Add keyframe.
 * The search icon toggles the tools-list search in the build-277
 * surface below (its field filters that list by name); the resolution
 * label opens the same resolution popover the app header carries.
 *
 * Drawn on ONE native GL surface (the chrome pattern): positions from
 * [ChromeGeometry.SelHeader], texts and the Material glyphs through
 * the UI atlas, tap targets as invisible Compose boxes, the menus
 * Compose. Pressed = the chrome's 0.6 alpha.
 */
@Composable
fun SelectedHeader219(
    height: Dp,
    layerName: String,
    onBack: () -> Unit,
    onRename: () -> Unit,
    onLayers: () -> Unit,
    onDelete: () -> Unit,
    locked: Boolean,
    hidden: Boolean,
    canParent: Boolean,
    hasClipboard: Boolean,
    onDuplicate: () -> Unit,
    onParent: () -> Unit,
    onToggleLock: () -> Unit,
    onToggleVisibility: () -> Unit,
    onLabel: () -> Unit,
    onCopyLayer: () -> Unit,
    onPasteLayer: (() -> Unit)?,
    onResetTransform: () -> Unit,
    onResetBlend: () -> Unit,
    onResetColor: () -> Unit,
    // Build 278 additions.
    resolutionLabel: String,
    resolutionOptions: List<String>,
    currentResolution: String,
    onResolutionPick: (String) -> Unit,
    onExportClick: () -> Unit,
    onSearchClick: () -> Unit,
    searchActive: Boolean,
    onFullscreenClick: () -> Unit,
    gridOn: Boolean,
    onToggleGrid: () -> Unit,
    onAddKeyframeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuOpen by remember { mutableStateOf(false) }
    var resMenuOpen by remember { mutableStateOf(false) }
    val sg = ChromeGeometry.SelHeader
    val density = LocalDensity.current.density
    val atlas = rememberUiAtlas()
    val closePainter = rememberVectorPainter(Icons.Default.Close)
    val searchPainter = rememberVectorPainter(Icons.Default.Search)

    val nameTextH = atlas.textHeightPx(UiLabelStyle.SEL_NAME_278)
    val nameAscent = atlas.fontMetrics(UiLabelStyle.SEL_NAME_278).ascent
    val resTextH = atlas.textHeightPx(UiLabelStyle.SEL_RES_278)
    val resAscent = atlas.fontMetrics(UiLabelStyle.SEL_RES_278).ascent
    val nextTextH = atlas.textHeightPx(UiLabelStyle.SEL_NEXT_278)
    val nextAscent = atlas.fontMetrics(UiLabelStyle.SEL_NEXT_278).ascent

    val closeInteraction = remember { MutableInteractionSource() }
    val closePressed by closeInteraction.collectIsPressedAsState()
    val searchInteraction = remember { MutableInteractionSource() }
    val searchPressed by searchInteraction.collectIsPressedAsState()
    val resInteraction = remember { MutableInteractionSource() }
    val resPressed by resInteraction.collectIsPressedAsState()
    val nextInteraction = remember { MutableInteractionSource() }
    val nextPressed by nextInteraction.collectIsPressedAsState()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(SelBg)
            .testTag("selected_header_219")
    ) {
        val slotWidthPx = maxWidth.value * density
        val slotHeightPx = maxHeight.value * density
        fun resolveAll(): SelHeader278Entries {
            val closePx = (sg.CLOSE_GLYPH_DP * density).roundToInt()
            val searchPx = (sg.SEARCH_GLYPH_DP * density).roundToInt()
            val close = atlas.resolveIcon("sel278:close", closePx, closePx) { cv, x, y ->
                val b = rasterizePainterBitmap(closePainter, closePx, density)
                cv.drawBitmap(b, x, y, null)
                b.recycle()
            }
            val search = atlas.resolveIcon("sel278:search", searchPx, searchPx) { cv, x, y ->
                val b = rasterizePainterBitmap(searchPainter, searchPx, density)
                cv.drawBitmap(b, x, y, null)
                b.recycle()
            }
            // The right group's advances first: the name's cap depends on them.
            val nextEntry = atlas.resolve("Next", UiLabelStyle.SEL_NEXT_278)
            val resEntry = atlas.resolve(resolutionLabel, UiLabelStyle.SEL_RES_278)
            val nextW = sg.nextWidthPx(nextEntry?.advance ?: 0f, density)
            val cap = sg.nameCapPx(slotWidthPx, resEntry?.advance ?: 0f, nextW, density)
            val shown = ChromeGeometry.ellipsize(layerName, cap) { s ->
                atlas.measure(s, UiLabelStyle.SEL_NAME_278)
            }
            val nameEntry = atlas.resolve(shown, UiLabelStyle.SEL_NAME_278)
            return SelHeader278Entries(
                nameEntry, shown, atlas.measure(shown, UiLabelStyle.SEL_NAME_278),
                close, search, resEntry, nextEntry, nextW
            )
        }
        var entries = resolveAll()
        if (atlas.overflowed) {
            atlas.reset()
            entries = resolveAll()
        }
        val pad = UiLabelAtlas.PAD.toFloat()
        val nameLeftDp = (sg.nameLeftPx(density) / density).dp
        val nameBoxWidthDp =
            ((entries.shownAdvance + (sg.CHEV_GAP_DP + sg.CHEV_GLYPH_DP) * density) / density).dp

        NativeVectorCanvas(
            modifier = Modifier.fillMaxSize(),
            clearArgb = 0,
            atlas = atlas,
            drawKey = listOf(
                entries, closePressed, searchPressed, resPressed, nextPressed,
                searchActive, atlas.generation
            ),
            buildCmds = { w, h, dd ->
                // X (deselect).
                entries.close?.let { e ->
                    addText(
                        e.index,
                        sg.boxGlyphLeftPx(sg.closeLeftPx(dd), sg.CLOSE_BOX_DP, sg.CLOSE_GLYPH_DP, dd) - pad,
                        sg.glyphTopPx(h, sg.CLOSE_GLYPH_DP, dd) - pad,
                        0f, 0f, e.rectW.toFloat(), e.rectH.toFloat(),
                        tintArgb = Color.White.copy(alpha = if (closePressed) 0.6f else 1f).toArgb()
                    )
                }
                // The layer's real name (ellipsized to its cap).
                entries.name?.let { e ->
                    val lineTop = ChromeGeometry.centeredBoxTopPx(h / 2f, nameTextH)
                    addText(
                        e.index, sg.nameLeftPx(dd) + e.bearing - pad,
                        lineTop - nameAscent - e.base,
                        0f, 0f, e.rectW.toFloat(), e.rectH.toFloat(),
                        tintArgb = SelName.toArgb()
                    )
                }
                // The chevron after the name.
                setTranslate(
                    sg.chevLeftPx(entries.shownAdvance, dd),
                    sg.glyphTopPx(h, sg.CHEV_GLYPH_DP, dd)
                )
                glyphChevDown278Body(sg.CHEV_GLYPH_DP * dd, 1f)
                setTranslate(0f, 0f)
                // Search (accent while the tools search is open — real state).
                entries.search?.let { e ->
                    addText(
                        e.index,
                        sg.boxGlyphLeftPx(
                            sg.searchLeftPx(w, entries.res?.advance ?: 0f, entries.nextW, dd),
                            sg.SEARCH_BOX_DP, sg.SEARCH_GLYPH_DP, dd
                        ) - pad,
                        sg.glyphTopPx(h, sg.SEARCH_GLYPH_DP, dd) - pad,
                        0f, 0f, e.rectW.toFloat(), e.rectH.toFloat(),
                        tintArgb = (if (searchActive) SelAccent else Color.White)
                            .copy(alpha = if (searchPressed) 0.6f else 1f).toArgb()
                    )
                }
                // The real export-resolution label.
                entries.res?.let { e ->
                    val lineTop = ChromeGeometry.centeredBoxTopPx(h / 2f, resTextH)
                    addText(
                        e.index,
                        sg.resLeftPx(w, e.advance, entries.nextW, dd) + e.bearing - pad,
                        lineTop - resAscent - e.base,
                        0f, 0f, e.rectW.toFloat(), e.rectH.toFloat(),
                        tintArgb = Color.White.copy(alpha = if (resPressed) 0.6f else 1f).toArgb()
                    )
                }
                // The white Next pill (Export).
                val nextLeft = sg.nextLeftPx(w, entries.nextW, dd)
                addRoundRect(
                    nextLeft + entries.nextW / 2f, h / 2f,
                    entries.nextW, sg.NEXT_H_DP * dd, sg.NEXT_CORNER_DP * dd,
                    Color.White.copy(alpha = if (nextPressed) 0.85f else 1f).toArgb()
                )
                entries.next?.let { e ->
                    val lineTop = ChromeGeometry.centeredBoxTopPx(h / 2f, nextTextH)
                    addText(
                        e.index,
                        sg.nextTextLeftPx(nextLeft, dd) + e.bearing - pad,
                        lineTop - nextAscent - e.base,
                        0f, 0f, e.rectW.toFloat(), e.rectH.toFloat(),
                        tintArgb = NextInk.toArgb()
                    )
                }
                setTranslate(
                    sg.nextChevLeftPx(nextLeft, entries.next?.advance ?: 0f, dd),
                    sg.glyphTopPx(h, sg.NEXT_CHEV_DP, dd)
                )
                glyphChevRight278Body(sg.NEXT_CHEV_DP * dd, NextInk.toArgb())
                setTranslate(0f, 0f)
            }
        )

        // Tap targets (invisible; positions from the same law).
        SelHeaderTouchBox(
            tag = "sel_header_close", description = "Close",
            interaction = closeInteraction, onClick = onBack,
            modifier = Modifier
                .offset(
                    x = (sg.closeLeftPx(density) / density).dp,
                    y = (sg.boxTopPx(slotHeightPx, sg.CLOSE_BOX_DP, density) / density).dp
                )
                .size(sg.CLOSE_BOX_DP.dp)
        )
        // Name + chevron: opens the layer menu (all displaced actions).
        Box(
            modifier = Modifier
                .offset(x = nameLeftDp)
                .width(nameBoxWidthDp)
                .height(maxHeight)
                .clickable(onClick = { menuOpen = true })
                .testTag("sel_header_name")
        ) {
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                SelMenuItem("Rename", Icons.Default.Edit, "sel_menu_rename") { menuOpen = false; onRename() }
                SelMenuItem("Duplicate", Icons.Default.ContentCopy, "sel_menu_duplicate") { menuOpen = false; onDuplicate() }
                SelMenuItem("Delete layer", Icons.Default.DeleteOutline, "sel_menu_delete") { menuOpen = false; onDelete() }
                SelMenuItem("All tools", Icons.Default.Layers, "sel_menu_tools") { menuOpen = false; onLayers() }
                if (canParent) SelMenuItem("Link parent", Icons.Default.Link, "sel_menu_parent") { menuOpen = false; onParent() }
                SelMenuItem(
                    if (locked) "Unlock" else "Lock",
                    if (locked) Icons.Default.LockOpen else Icons.Default.Lock,
                    "sel_menu_lock"
                ) { menuOpen = false; onToggleLock() }
                SelMenuItem(
                    if (hidden) "Show layer" else "Hide layer",
                    if (hidden) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    "sel_menu_visibility"
                ) { menuOpen = false; onToggleVisibility() }
                SelMenuItem("Label colour", Icons.Default.Label, "sel_menu_label") { menuOpen = false; onLabel() }
                SelMenuItem("Copy layer", Icons.Default.FileCopy, "sel_menu_copy_layer") { menuOpen = false; onCopyLayer() }
                if (hasClipboard && onPasteLayer != null) {
                    SelMenuItem("Paste layer", Icons.Default.ContentPaste, "sel_menu_paste_layer") { menuOpen = false; onPasteLayer() }
                }
                // The displaced build-276 controls-bar items.
                SelMenuItem("Fullscreen", Icons.Default.Fullscreen, "sel_menu_fullscreen") { menuOpen = false; onFullscreenClick() }
                SelMenuItem(
                    if (gridOn) "Grid: On" else "Grid: Off",
                    Icons.Default.GridView, "sel_menu_grid"
                ) { menuOpen = false; onToggleGrid() }
                SelMenuItem("Add keyframe", Icons.Default.Add, "sel_menu_add_keyframe") { menuOpen = false; onAddKeyframeClick() }
                SelMenuItem("Reset transform", Icons.Default.RestartAlt, "sel_menu_reset_transform") { menuOpen = false; onResetTransform() }
                SelMenuItem("Reset blending", Icons.Default.RestartAlt, "sel_menu_reset_blend") { menuOpen = false; onResetBlend() }
                SelMenuItem("Reset colour", Icons.Default.RestartAlt, "sel_menu_reset_color") { menuOpen = false; onResetColor() }
            }
        }
        SelHeaderTouchBox(
            tag = "sel_header_search", description = "Search tools",
            interaction = searchInteraction, onClick = onSearchClick,
            modifier = Modifier
                .offset(
                    x = (sg.searchLeftPx(slotWidthPx, entries.res?.advance ?: 0f, entries.nextW, density) / density).dp,
                    y = (sg.boxTopPx(slotHeightPx, sg.SEARCH_BOX_DP, density) / density).dp
                )
                .size(sg.SEARCH_BOX_DP.dp)
        )
        Box(
            modifier = Modifier
                .offset(
                    x = (sg.resLeftPx(slotWidthPx, entries.res?.advance ?: 0f, entries.nextW, density) / density).dp
                )
                .width(((entries.res?.advance ?: 0f) / density).dp)
                .height(maxHeight)
        ) {
            SelHeaderTouchBox(
                tag = "sel_header_resolution", description = "Export resolution",
                interaction = resInteraction, onClick = { resMenuOpen = true },
                modifier = Modifier.fillMaxSize()
            )
            DropdownMenu(
                expanded = resMenuOpen,
                onDismissRequest = { resMenuOpen = false },
                modifier = Modifier
                    .background(RefPopoverBg, RoundedCornerShape(11.dp))
                    .border(1.dp, RefPopoverBorder, RoundedCornerShape(11.dp))
            ) {
                resolutionOptions.forEach { option ->
                    val isCurrent = option == currentResolution
                    DropdownMenuItem(
                        text = {
                            Text(
                                option.substringBefore(' ').uppercase(),
                                color = if (isCurrent) RefLime else RefPopoverText,
                                fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1
                            )
                        },
                        onClick = {
                            resMenuOpen = false
                            onResolutionPick(option)
                        },
                        modifier = if (isCurrent) Modifier.background(
                            RefLime.copy(alpha = 0.14f), RoundedCornerShape(7.dp)
                        ) else Modifier,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
        SelHeaderTouchBox(
            tag = "sel_header_next", description = "Export",
            interaction = nextInteraction, onClick = onExportClick,
            modifier = Modifier
                .offset(
                    x = (sg.nextLeftPx(slotWidthPx, entries.nextW, density) / density).dp,
                    y = (sg.nextTopPx(slotHeightPx, density) / density).dp
                )
                .width((entries.nextW / density).dp)
                .height(sg.NEXT_H_DP.dp)
                .clip(RoundedCornerShape(sg.NEXT_CORNER_DP.dp))
        )
    }
}

private data class SelHeader278Entries(
    val name: UiLabelAtlas.Entry?,
    val shownName: String,
    val shownAdvance: Float,
    val close: UiLabelAtlas.Entry?,
    val search: UiLabelAtlas.Entry?,
    val res: UiLabelAtlas.Entry?,
    val next: UiLabelAtlas.Entry?,
    val nextW: Float
)

/** One invisible tap target of the selected header (pressed state feeds the GL draw). */
@Composable
private fun SelHeaderTouchBox(
    tag: String,
    description: String?,
    interaction: MutableInteractionSource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .then(
                if (description != null) Modifier.semantics {
                    contentDescription = description
                } else Modifier
            )
            .testTag(tag)
    )
}

/** One entry of the selected header's layer menu. */
@Composable
private fun SelMenuItem(label: String, icon: ImageVector, tag: String, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(label, fontSize = 12.5.sp) },
        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(17.dp)) },
        onClick = onClick,
        modifier = Modifier.testTag(tag)
    )
}
