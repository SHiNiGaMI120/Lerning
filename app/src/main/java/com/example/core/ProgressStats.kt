package com.example.core

/** Simple progress numbers computed from data the app already stores. */
object ProgressStats {

    data class ReviewSummary(val total: Int, val due: Int, val mastered: Int, val learning: Int, val avgMastery: Int)

    /** mastered = mastery 80 or more; learning = the rest. */
    fun reviewSummary(masteryScores: List<Long>, nextReviewMs: List<Long>, nowMs: Long): ReviewSummary {
        val total = masteryScores.size
        val mastered = masteryScores.count { it >= 80L }
        val due = nextReviewMs.count { it <= nowMs }
        val avg = if (total == 0) 0 else (masteryScores.sum() / total).toInt()
        return ReviewSummary(total, due, mastered, total - mastered, avg)
    }

    /** How many of the last 7 local days (today included) have at least one activity time. */
    fun activeDaysLast7(activityMs: List<Long>, nowMs: Long): Int =
        activityMs
            .filter { DailyProgress.localDayDiff(it, nowMs) in 0L..6L }
            .map { DailyProgress.dayKey(it) }
            .toSet()
            .size
}
