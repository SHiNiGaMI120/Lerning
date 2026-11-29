package com.example.core

import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/** Local-day helpers for the streak and the daily goal. Free, no backend change needed. */
object DailyProgress {

    /** yyyy-MM-dd in the phone's own time zone. */
    fun dayKey(nowMs: Long, tz: TimeZone = TimeZone.getDefault()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tz }.format(nowMs)

    /** Whole local days between two instants (calendar days, not 24h blocks). */
    fun localDayDiff(fromMs: Long, toMs: Long, tz: TimeZone = TimeZone.getDefault()): Long {
        val offFrom = tz.getOffset(fromMs).toLong()
        val offTo = tz.getOffset(toMs).toLong()
        val dayMs = 86_400_000L
        return Math.floorDiv(toMs + offTo, dayMs) - Math.floorDiv(fromMs + offFrom, dayMs)
    }

    /**
     * Streak after activity now. Same day keeps it, the next local day adds one,
     * a longer gap restarts at 1. Uses the phone's local day (the old code used UTC,
     * which rolled the day at 2 AM in Cairo).
     */
    fun nextStreak(lastActiveMs: Long?, current: Long, nowMs: Long, tz: TimeZone = TimeZone.getDefault()): Long {
        val base = current.coerceAtLeast(1L)
        val last = lastActiveMs ?: return base
        val diff = localDayDiff(last, nowMs, tz)
        return when {
            diff <= 0L -> base
            diff == 1L -> (base + 1L).coerceAtMost(10_000L)
            else -> 1L
        }
    }

    /**
     * Minutes done today. The profile only stores a lifetime total, so the first time
     * we see it each local day we remember it as that day's starting point.
     */
    fun todayMinutes(prefs: SharedPreferences, uid: String, lifetimeMinutes: Long, nowMs: Long): Long {
        val day = dayKey(nowMs)
        val dayK = "dp_day_$uid"
        val baseK = "dp_base_$uid"
        var base = prefs.getLong(baseK, -1L)
        if (prefs.getString(dayK, null) != day || base < 0L || base > lifetimeMinutes) {
            base = lifetimeMinutes
            prefs.edit().putString(dayK, day).putLong(baseK, base).apply()
        }
        return (lifetimeMinutes - base).coerceAtLeast(0L)
    }
}
