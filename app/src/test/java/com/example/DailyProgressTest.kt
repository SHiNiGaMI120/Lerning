package com.example

import com.example.core.DailyProgress
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.TimeZone

class DailyProgressTest {
    private val cairo = TimeZone.getTimeZone("Africa/Cairo")
    private fun ms(y: Int, m: Int, d: Int, h: Int): Long =
        java.util.Calendar.getInstance(cairo).apply { clear(); set(y, m - 1, d, h, 0, 0) }.timeInMillis

    @Test fun sameLocalDayKeepsStreak() =
        assertEquals(5L, DailyProgress.nextStreak(ms(2026, 11, 28, 9), 5, ms(2026, 11, 28, 23), cairo))

    @Test fun nextLocalDayAddsOne() =
        assertEquals(6L, DailyProgress.nextStreak(ms(2026, 11, 28, 23), 5, ms(2026, 11, 29, 0), cairo))

    @Test fun before2amCairoIsStillSameLocalDay() =
        assertEquals(5L, DailyProgress.nextStreak(ms(2026, 11, 28, 20), 5, ms(2026, 11, 29, 1) - 3_600_000L, cairo))

    @Test fun gapResetsToOne() =
        assertEquals(1L, DailyProgress.nextStreak(ms(2026, 11, 20, 12), 9, ms(2026, 11, 28, 12), cairo))
}
