package com.example

import com.example.model.PanelGeometry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Build 277 — pins the selected-state tools surface's layout law
 * ([PanelGeometry.SelTools]) against fixtures hand-derived from
 * Sarowar's HTML reference (ai_studio_code__98.html, "Video Editor
 * UI - Quick Strip & Tools"): the surface fills the selected
 * footer slot exactly (170 dp — the canvas budget never moves),
 * the quick strip's button widths / pitch / content width, the
 * divider and list viewport placement, the tools list's row pitch
 * and content height, and the badge placement. Fixtures use
 * density 2 so every expected value is exact in float arithmetic.
 */
class SelToolsGeometryTest {

    private val g = PanelGeometry.SelTools
    private val d = 2f

    @Test
    fun surfaceFillsTheSelectedFooterSlotExactly() {
        // 8 pad + 76 strip zone + 1 divider + 85 list viewport = 170.
        assertEquals(170f, g.TOTAL_H_DP, 0f)
        assertEquals(76f, g.stripZoneHeightDp(), 0f)
        assertEquals(85f, g.listViewportHeightDp(), 0f)
        assertEquals(
            g.TOTAL_H_DP,
            g.PAD_TOP_DP + g.stripZoneHeightDp() + g.DIVIDER_H_DP + g.listViewportHeightDp(),
            0f
        )
        // (The screen budgets the slot with SELECTED_PAGER_HEIGHT_DP,
        // the same 170 — a source-level constant in SelectedChrome219.)
    }

    @Test
    fun searchRowKeepsTheSlotHeight() {
        // Build 278: the search row replaces the strip zone at the same
        // height — the surface (and the canvas budget) never moves.
        assertEquals(
            g.PAD_TOP_DP + g.stripZoneHeightDp(),
            g.searchRowHeightDp(),
            0f
        )
        assertEquals(
            g.TOTAL_H_DP,
            g.searchRowHeightDp() + g.DIVIDER_H_DP + g.listViewportHeightDp(),
            0f
        )
    }

    @Test
    fun stripZonePlacement() {
        // Button top = (8 + 2) dp; divider top = (8 + 76) dp; list top = 85 dp.
        assertEquals(20f, g.stripButtonTopPx(d), 0f)
        assertEquals(168f, g.dividerTopPx(d), 0f)
        assertEquals(170f, g.listTopPx(d), 0f)
    }

    @Test
    fun stripButtonWidthIsFloorOrLabelPlusPadding() {
        // A short label ("Split", advance 40 px) takes the 66 dp floor.
        assertEquals(132f, g.stripButtonWidthPx(40f, d), 0f)
        // A wide label ("Trim Right", advance 130 px) grows past the floor: 130 + 2*16.
        assertEquals(162f, g.stripButtonWidthPx(130f, d), 0f)
    }

    @Test
    fun stripPitchAndContentWidth() {
        val widths = listOf(132f, 132f, 162f)
        // Lefts: 15 dp pad, then width + 8 dp gap steps.
        assertEquals(30f, g.stripButtonLeftPx(0, widths, d), 0f)
        assertEquals(178f, g.stripButtonLeftPx(1, widths, d), 0f)
        assertEquals(326f, g.stripButtonLeftPx(2, widths, d), 0f)
        // Content: 2*15 pad + widths + 2 gaps of 8 dp (all at density 2).
        assertEquals(60f + 132f + 132f + 162f + 32f, g.stripContentWidthPx(widths, d), 0f)
        // Empty strip = just the horizontal padding.
        assertEquals(60f, g.stripContentWidthPx(emptyList(), d), 0f)
    }

    @Test
    fun stripStackIsCentredInTheButton() {
        // Label line 30 px: stack = 36 + 10 + 30 = 76 px in a 108 px button.
        val top = g.stripStackTopPx(20f, 30f, d)
        assertEquals(20f + (108f - 76f) / 2f, top, 0f)
    }

    @Test
    fun listRowsPitchAndContentHeight() {
        // Row pitch = 46 + 13 = 59 dp.
        assertEquals(0f, g.rowTopPx(0, d), 0f)
        assertEquals(118f, g.rowTopPx(1, d), 0f)
        assertEquals(59f * 19f * d / d, g.rowTopPx(19, d) / d, 0f)
        // 20 rows: 20*46 + 19*13 + 22 bottom pad = 1189 dp.
        assertEquals(1189f * d, g.listContentHeightPx(20, d), 0f)
        // No rows: only the bottom pad remains.
        assertEquals(22f * d, g.listContentHeightPx(0, d), 0f)
        // The content is taller than the 85 dp viewport — it scrolls.
        assertTrue(g.listContentHeightPx(20, d) > g.listViewportHeightDp() * d)
    }

    @Test
    fun rowChromePlacement() {
        // Icon box at the 15 dp list pad; icon centred in the 46 dp box.
        assertEquals(30f, g.rowBoxLeftPx(d), 0f)
        assertEquals((15f + 12.5f) * d, g.rowIconLeftPx(d), 0f)
        assertEquals(25f, g.rowIconTopPx(0f, d), 0f)
        // Label at 15 + 46 + 15 = 76 dp.
        assertEquals(152f, g.rowLabelLeftPx(d), 0f)
    }

    @Test
    fun badgePlacement() {
        // "NEW" at advance 34 px: width = 34 + 2*12 = 58 px; height = 20 + 2*4 = 28 px.
        assertEquals(58f, g.badgeWidthPx(34f, d), 0f)
        assertEquals(28f, g.badgeHeightPx(20f, d), 0f)
        // After a 120 px label: 76 dp label left + 120 + 8 dp gap.
        assertEquals(152f + 120f + 16f, g.badgeLeftPx(120f, d), 0f)
        // Centred on the row's 46 dp box: (92 - 28) / 2 = 32 px.
        assertEquals(32f, g.badgeTopPx(0f, 28f, d), 0f)
    }

    @Test
    fun referenceColoursAreTheLaw() {
        assertEquals(0xFF1B1B1B.toInt(), g.BTN_FILL_ARGB)
        assertEquals(0xFF282828.toInt(), g.BTN_BORDER_ARGB)
        assertEquals(0xFFDB9A2B.toInt(), g.GOLD_ARGB)
        assertEquals(0xFF22C55E.toInt(), g.BADGE_NEW_BG_ARGB)
        assertEquals(0xFF052E16.toInt(), g.BADGE_NEW_TEXT_ARGB)
        assertEquals(0xFF8B5CF6.toInt(), g.BADGE_AI_FROM_ARGB)
        assertEquals(0xFF3B82F6.toInt(), g.BADGE_AI_TO_ARGB)
    }
}
