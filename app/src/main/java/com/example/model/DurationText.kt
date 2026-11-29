package com.example.model

/**
 * Build 278 — the selected state's two clock formats (Sarowar's HTML
 * reference ai_studio_code__98.html supplies the FORMATS; the values
 * are always the app's real durations / playhead).
 */
object DurationText {

    /**
     * The selected bar's duration pill: minutes, ":", two-digit
     * seconds, ".", tenths — the reference's "1:08.3". Minutes are not
     * capped at 59 (a 75-minute clip reads "75:00.0").
     */
    fun formatClipDuration(ms: Long): String {
        val t = if (ms < 0) 0 else ms
        val m = t / 60_000
        val s = (t % 60_000) / 1_000
        val tenth = (t % 1_000) / 100
        return "%d:%02d.%d".format(m, s, tenth)
    }

    /**
     * The selected controls bar's stacked timestamp lines: "MM:SS"
     * (minutes zero-padded to two digits, growing past 59).
     */
    fun formatBarClock(ms: Long): String {
        val t = if (ms < 0) 0 else ms
        val m = t / 60_000
        val s = (t % 60_000) / 1_000
        return "%02d:%02d".format(m, s)
    }
}
