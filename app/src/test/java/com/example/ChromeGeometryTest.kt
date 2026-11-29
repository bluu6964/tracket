package com.example

import com.example.model.ChromeGeometry
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Build 250 (UI migration stage 3) — pins the editor chrome's layout
 * law ([ChromeGeometry]) against fixtures hand-derived from the
 * build-249 Compose layouts: the controls bar's groups and badge, the
 * app header's right group, the layer header's zones and name column,
 * the selected header's 167 dp fixed sum and 180 dp name cap, the
 * multi-select bar's panel/tiles/SpaceEvenly boolean row, the shared
 * text placement and the ellipsis rule. Fixtures use density 2 so
 * every expected value is exact in float arithmetic.
 */
class ChromeGeometryTest {

    private val d = 2f

    // ── Shared text law ─────────────────────────────────────────────

    @Test
    fun baselineIsBoxTopMinusAscent() {
        assertEquals(130f, ChromeGeometry.baselinePx(100f, -30f), 0f)
        assertEquals(85f, ChromeGeometry.centeredBoxTopPx(100f, 30f), 0f)
    }

    @Test
    fun ellipsizeKeepsFittingText() {
        val measure = { s: String -> s.length * 10f }
        assertEquals("Layers", ChromeGeometry.ellipsize("Layers", 100f, measure))
        assertEquals("", ChromeGeometry.ellipsize("", 0f, measure))
    }

    @Test
    fun ellipsizeTruncatesToLongestFittingPrefix() {
        val measure = { s: String -> s.length * 10f }
        // cap 60: "…" costs 10, so 5 chars fit ("Layer…"), 6 do not.
        assertEquals("Layer…", ChromeGeometry.ellipsize("Layer name", 60f, measure))
        // cap below the ellipsis itself: the ellipsis is still returned.
        assertEquals("…", ChromeGeometry.ellipsize("Layer name", 5f, measure))
    }

    @Test
    fun ellipsizeNeverSplitsACombiningSequence() {
        // "a" + combining acute (U+0301) + "bcdef": the cut must not
        // strand the combining mark — prefixes are "a" + mark or longer.
        val text = "ábcdef"
        val measure = { s: String -> s.length * 10f }
        // cap 40: "…" (10) + 3 UTF-16 units = 40 — "a"+mark+"b" is a
        // valid cut (3 units); cutting after "a" alone (1 unit) would
        // also fit but is shorter, so the search lands on the longer.
        assertEquals("áb…", ChromeGeometry.ellipsize(text, 40f, measure))
    }

    // ── Controls bar ────────────────────────────────────────────────

    @Test
    fun controlsBarHeightIsTheCanvasDelta() {
        // Build 260 item 6: the editor screen's playControlsH and the
        // exact amount the canvas zone grows by — one constant, 34 dp.
        assertEquals(34f, ChromeGeometry.Controls.BAR_H_DP, 0f)
    }

    @Test
    fun controlsGroupsMirrorBuild249() {
        val c = ChromeGeometry.Controls
        // Bar 800x56 px: buttons (56 dp) centred → top 0.
        assertEquals(0f, c.btnTopPx(56f, d), 0f)
        assertEquals(24f, c.undoLeftPx(d), 0f)
        assertEquals(100f, c.redoLeftPx(d), 0f)
        assertEquals(176f, c.badgeLeftPx(d), 0f)
        assertEquals(372f, c.playLeftPx(800f, d), 0f) // (800 - 56) / 2
        assertEquals(568f, c.rightLeftPx(800f, d, 0), 0f) // 800 - 232
        assertEquals(644f, c.rightLeftPx(800f, d, 1), 0f)
        assertEquals(720f, c.rightLeftPx(800f, d, 2), 0f)
    }

    @Test
    fun controlsGlyphBoxesAreCentred() {
        val c = ChromeGeometry.Controls
        // 19 dp play glyph in a 28 dp button at density 2: inset 9 px.
        assertEquals(381f, c.glyphLeftPx(372f, 19f, d), 0f)
        assertEquals(9f, c.glyphTopPx(0f, 19f, d), 0f)
        // 17 dp glyph: inset 11 px.
        assertEquals(579f, c.glyphLeftPx(568f, 17f, d), 0f)
    }

    @Test
    fun controlsBadgeSizesFromTheLabel() {
        val c = ChromeGeometry.Controls
        // advance 40 px, text height 24 px at density 2.
        assertEquals(56f, c.badgeWidthPx(40f, d), 0f) // 40 + 8*2
        assertEquals(28f, c.badgeHeightPx(24f, d), 0f) // 24 + 2*2
        // Visual centred in the 56 px touch box at left 176.
        assertEquals(176f, c.badgeVisualLeftPx(40f, d), 0f) // 176 + (56-56)/2
        assertEquals(14f, c.badgeVisualTopPx(56f, 24f, d), 0f) // (56-28)/2
        assertEquals(16f, c.badgeTextTopPx(56f, 24f, d), 0f) // 14 + 1*2
    }

    @Test
    fun controlsDotSitsAtGlyphBottomEnd() {
        val c = ChromeGeometry.Controls
        // Keyframe glyph box: left 731, top 11, size 34 (17 dp at d=2) →
        // right 765, bottom 45; dot centre inset 5.5 px.
        assertEquals(759.5f, c.dotCenterXPx(765f, d), 0f)
        assertEquals(39.5f, c.dotCenterYPx(45f, d), 0f)
        assertEquals(5.5f, c.dotRadiusPx(d), 0f)
        assertEquals(4.5f, c.dotRingRadiusPx(d), 0f)
        assertEquals(54f, c.hairlineTopPx(56f, d), 0f)
    }

    // ── App header ──────────────────────────────────────────────────

    @Test
    fun headerRightGroupMirrorsBuild249() {
        val h = ChromeGeometry.Header
        // Build 260: buttons ×1.2 (38.4 dp). Bar 800x88 px (the 44 dp
        // header slot at d=2): button top = (88 - 76.8) / 2 = 5.6.
        assertEquals(5.6f, h.btnTopPx(88f, d), 0.001f)
        assertEquals(20f, h.closeLeftPx(d), 0f)
        // Build 276: Export is a pill — label advance 60 px → width
        // 60 + (12+19.2+5+12)*2 = 156.4; left = 800 - 20 - 156.4.
        assertEquals(156.4f, h.exportPillWidthPx(60f, d), 0.001f)
        assertEquals(623.6f, h.exportLeftPx(800f, 156.4f, d), 0.001f)
        assertEquals(647.6f, h.exportGlyphLeftPx(623.6f, d), 0.001f) // + 12*2
        assertEquals(696f, h.exportTextLeftPx(623.6f, d), 0.001f) // + (12+19.2+5)*2 = 72.4
        // Pill: advance 50 px → width 50 + 32.6*2 = 115.2.
        assertEquals(115.2f, h.pillWidthPx(50f, d), 0.001f)
        assertEquals(494.4f, h.pillLeftPx(800f, 115.2f, 156.4f, d), 0.001f) // 623.6 - 14 - 115.2
        assertEquals(403.6f, h.ratioLeftPx(494.4f, d), 0.001f) // 494.4 - 45.4*2
        assertEquals(514.4f, h.pillTextLeftPx(494.4f, d), 0f)
        assertEquals(572.4f, h.triLeftPx(494.4f, 50f, d), 0.001f) // 494.4 + 28 + 50
        assertEquals(34.4f, h.triTopPx(88f, d), 0.001f) // 5.6 + (38.4-9.6)
    }

    @Test
    fun headerFaceAndGlyphInsets() {
        val h = ChromeGeometry.Header
        assertEquals(74.8f, h.faceSizePx(d), 0.001f) // (38.4-1) * 2
        assertEquals(20.6f, h.faceRadiusPx(d), 0.001f) // (10.8-0.5) * 2
        // 16 dp glyph in a 38.4 dp button: inset 22.4 px at d=2.
        assertEquals(534.4f, h.glyphLeftPx(512f, 16f, d), 0.001f)
        assertEquals(28f, h.glyphTopPx(88f, 16f, d), 0.001f) // 5.6 + 22.4
        // 12 dp glyph: inset 26.4 px.
        assertEquals(46.4f, h.glyphLeftPx(20f, 12f, d), 0.001f)
    }

    // ── Layer header ────────────────────────────────────────────────

    @Test
    fun layerHeaderZonesAndColumn() {
        val l = ChromeGeometry.LayerHeader
        // Build 260: zone ×1.2 = 43.2 dp. Slot 96 px tall (48 dp) →
        // zone = 43.2 dp = 86.4 px, top = 4.8.
        assertEquals(43.2f, l.zoneDp(48f), 0.001f)
        assertEquals(4.8f, l.zoneTopPx(96f, d), 0.001f)
        assertEquals(8f, l.backLeftPx(d), 0f)
        assertEquals(94.4f, l.slotLeftPx(d, 96f), 0.001f) // (4+43.2)*2
        // W=800, 3 icon zones: slot = 800 - 16 - 86.4*4 = 438.4.
        assertEquals(438.4f, l.slotWidthPx(800f, 96f, d, 3), 0.001f)
        assertEquals(98.4f, l.contentLeftPx(d, 96f), 0.001f)
        assertEquals(418.4f, l.contentWidthPx(800f, 96f, d, 3), 0.001f) // 438.4 - 20
        // Trailing zones start right after the slot.
        assertEquals(532.8f, l.zoneLeftPx(800f, 96f, d, 3, 0), 0.001f)
        assertEquals(619.2f, l.zoneLeftPx(800f, 96f, d, 3, 1), 0.001f)
        assertEquals(705.6f, l.zoneLeftPx(800f, 96f, d, 3, 2), 0.001f)
    }

    @Test
    fun layerHeaderColumnAndUnderline() {
        val l = ChromeGeometry.LayerHeader
        // Text height 40 px: renameable column = 40 + 3*2 = 46, top = 25.
        assertEquals(46f, l.columnHeightPx(40f, d, true), 0f)
        assertEquals(40f, l.columnHeightPx(40f, d, false), 0f)
        assertEquals(25f, l.columnTopPx(96f, 40f, d, true), 0f)
        assertEquals(69f, l.underlineTopPx(96f, 40f, d), 0f) // 25 + 40 + 4
        // Tools circle: (26.4 - 1.2) / 2 * 2 = 25.2 px radius.
        assertEquals(25.2f, l.toolsCircleRadiusPx(d), 0.001f)
    }

    @Test
    fun layerHeaderZoneShrinksToShortSlots() {
        val l = ChromeGeometry.LayerHeader
        assertEquals(30f, l.zoneDp(30f), 0f)
        assertEquals(0f, l.zoneTopPx(60f, d), 0f)
    }

    // ── Selected header (278) ───────────────────────────────────────

    @Test
    fun selHeaderLeftGroupAndNameCap() {
        val s = ChromeGeometry.SelHeader
        assertEquals(30f, s.closeLeftPx(d), 0f) // 15 dp start pad
        assertEquals(106f, s.nameLeftPx(d), 0f) // (15 + 34 + 4) * 2
        // A glyph centred in its 34 dp box: 30 + (34 - 19) = 45.
        assertEquals(45f, s.boxGlyphLeftPx(30f, 34f, 19f, d), 0f)
        assertEquals(10f, s.boxTopPx(88f, 34f, d), 0f) // (88 - 68) / 2
        assertEquals(25f, s.glyphTopPx(88f, 19f, d), 0f) // (88 - 38) / 2
        // W=800, resolution advance 46, Next advance 50:
        // nextW = 37*2 + 50 = 124; the right group = 68+20+46+20+124 = 278.
        assertEquals(124f, s.nextWidthPx(50f, d), 0f)
        assertEquals(648f, s.nextLeftPx(800f, 124f, d), 0f) // 800 - 28 - 124
        assertEquals(278f, s.rightGroupWidthPx(46f, 124f, d), 0f)
        assertEquals(494f, s.searchLeftPx(800f, 46f, 124f, d), 0f) // 800 - 28 - 278
        assertEquals(582f, s.resLeftPx(800f, 46f, 124f, d), 0f) // 648 - 20 - 46
        // Name cap: 494 - 20 (group gap) - 36 (chevron box) - 106 (name left).
        assertEquals(332f, s.nameCapPx(800f, 46f, 124f, d), 0f)
        assertEquals(310f, s.chevLeftPx(200f, d), 0f) // 106 + 200 + 4
        assertEquals(672f, s.nextTextLeftPx(648f, d), 0f) // 648 + 24
        assertEquals(726f, s.nextChevLeftPx(648f, 50f, d), 0f) // 648 + 24 + 50 + 4
        assertEquals(8f, s.nextTopPx(88f, d), 0f) // (88 - 72) / 2
    }

    @Test
    fun selHeaderNameCapNeverNegative() {
        val s = ChromeGeometry.SelHeader
        assertEquals(0f, s.nameCapPx(200f, 46f, 124f, d), 0f)
    }

    // ── Selected controls bar (278) ─────────────────────────────────

    @Test
    fun selControlsLayout() {
        val c = ChromeGeometry.SelControls
        assertEquals(24f, c.playLeftPx(d), 0f) // 12 dp pad
        assertEquals(96f, c.dividerLeftPx(d), 0f) // (12 + 28 + 8) * 2
        assertEquals(114f, c.selectLeftPx(d), 0f) // 96 + (1 + 8) * 2
        assertEquals(720f, c.redoLeftPx(800f, d), 0f) // 800 - 24 - 56
        assertEquals(644f, c.undoLeftPx(800f, d), 0f) // 720 - (28 + 10) * 2
        assertEquals(6f, c.btnTopPx(68f, d), 0f) // (68 - 56) / 2
        assertEquals(33f, c.glyphLeftPx(24f, 19f, d), 0f) // 24 + (28 - 19)
        assertEquals(15f, c.glyphTopPx(68f, 19f, d), 0f) // (68 - 38) / 2
        assertEquals(12f, c.dividerTopPx(68f, d), 0f) // (68 - 44) / 2
        // The timestamp stack: two lines of 30 + 29 px centred in 68.
        assertEquals(4.5f, c.stackTopPx(68f, 30f, 29f), 0f)
        assertEquals(350f, c.lineLeftPx(800f, 100f), 0f)
    }

    // ── Multi-select bar ────────────────────────────────────────────

    @Test
    fun multiPanelAndRows() {
        val m = ChromeGeometry.Multi
        assertEquals(44f, m.totalHeightDp(false), 0f)
        assertEquals(80f, m.totalHeightDp(true), 0f)
        assertEquals(12f, m.panelLeftPx(d), 0f)
        assertEquals(8f, m.panelTopPx(d), 0f)
        assertEquals(776f, m.panelWidthPx(800f, d), 0f)
        assertEquals(72f, m.panelHeightPx(false, d), 0f) // 88 - 16
        assertEquals(774f, m.panelFaceWidthPx(800f, d), 0f)
        assertEquals(31f, m.panelFaceRadiusPx(d), 0f) // (16 - 0.5) * 2
        assertEquals(32f, m.contentLeftPx(d), 0f)
        assertEquals(736f, m.contentWidthPx(800f, d), 0f)
        assertEquals(44f, m.row1CenterYPx(d), 0f)
        assertEquals(112f, m.boolRowCenterYPx(d), 0f)
    }

    @Test
    fun multiTilesAndLabels() {
        val m = ChromeGeometry.Multi
        // Label height 19 px (7.5 sp at d=2, rounded): tile = 40 + 19 = 59.
        assertEquals(59f, m.tileHeightPx(19f, d), 0f)
        assertEquals(14.5f, m.tileTopPx(44f, 19f, d), 0f)
        // Build 260: Done hugs the right edge: 32 + 736 - 64 = 704;
        // Delete at 704 - 76 = 628; All at 628 - 76 = 552.
        assertEquals(704f, m.doneTileLeftPx(800f, d), 0f)
        assertEquals(628f, m.deleteTileLeftPx(800f, d), 0f)
        assertEquals(552f, m.allTileLeftPx(800f, d), 0f)
        // Mini glyph (20 dp) centred in the 32 dp tile: +6 dp = 12 px.
        assertEquals(716f, m.glyphLeftPx(704f, 32f, 20f, d), 0f)
        assertEquals(18.5f, m.glyphTopPx(14.5f, d), 0f)
        assertEquals(50.5f, m.labelTopPx(14.5f, d), 0f)
        // Label advance 30 px in a 64 px tile: box left = tile + 17.
        assertEquals(721f, m.labelBoxLeftPx(704f, 32f, 30f, d), 0f)
    }

    @Test
    fun multiBooleanRowIsSpaceEvenly() {
        val m = ChromeGeometry.Multi
        // Content 736 px, tiles 4 * 96 = 384 → gap = (736-384)/5 = 70.4.
        assertEquals(70.4f, m.boolGapPx(800f, d), 0.001f)
        assertEquals(102.4f, m.boolTileLeftPx(800f, d, 0), 0.001f)
        assertEquals(268.8f, m.boolTileLeftPx(800f, d, 1), 0.001f)
        // Boolean glyph (22 dp) centred in the 48 dp tile: +13 dp = 26 px.
        assertEquals(128.4f, m.glyphLeftPx(102.4f, 48f, 22f, d), 0.001f)
    }
}
