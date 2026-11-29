package com.example

import com.example.model.DurationText
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Build 278 — the selected state's two clock formats: the duration
 * pill's "1:08.3" and the controls bar's stacked "MM:SS".
 */
class DurationTextTest {

    @Test
    fun clipDurationFormat() {
        assertEquals("0:00.0", DurationText.formatClipDuration(0))
        assertEquals("0:09.0", DurationText.formatClipDuration(9_000))
        assertEquals("0:59.9", DurationText.formatClipDuration(59_999))
        assertEquals("1:08.3", DurationText.formatClipDuration(68_300))
        assertEquals("1:08.3", DurationText.formatClipDuration(68_399))
        assertEquals("10:00.0", DurationText.formatClipDuration(600_000))
        assertEquals("75:00.0", DurationText.formatClipDuration(4_500_000))
        assertEquals("0:00.0", DurationText.formatClipDuration(-5))
    }

    @Test
    fun barClockFormat() {
        assertEquals("00:00", DurationText.formatBarClock(0))
        assertEquals("00:09", DurationText.formatBarClock(9_000))
        assertEquals("00:09", DurationText.formatBarClock(9_999))
        assertEquals("00:52", DurationText.formatBarClock(52_000))
        assertEquals("01:00", DurationText.formatBarClock(60_000))
        assertEquals("62:05", DurationText.formatBarClock(3_725_000))
        assertEquals("00:00", DurationText.formatBarClock(-1))
    }
}
