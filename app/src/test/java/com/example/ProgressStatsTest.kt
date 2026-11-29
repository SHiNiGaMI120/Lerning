package com.example

import com.example.core.ProgressStats
import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressStatsTest {
    @Test fun reviewSummaryCounts() {
        val s = ProgressStats.reviewSummary(listOf(20L, 80L, 100L), listOf(0L, 5_000L, 10_000L), 5_000L)
        assertEquals(3, s.total); assertEquals(2, s.due); assertEquals(2, s.mastered)
        assertEquals(1, s.learning); assertEquals(66, s.avgMastery)
    }

    @Test fun emptyDeckIsZero() {
        val s = ProgressStats.reviewSummary(emptyList(), emptyList(), 1L)
        assertEquals(0, s.total); assertEquals(0, s.avgMastery)
    }

    @Test fun activeDaysCountsDistinctDaysInWindow() {
        val now = 1_800_000_000_000L
        val day = 86_400_000L
        assertEquals(2, ProgressStats.activeDaysLast7(listOf(now, now - 1000, now - 2 * day, now - 20 * day), now))
    }
}
