package com.example.core

/**
 * Game-map rules: stages (units) and their lessons open one after another.
 * "Next" is the first lesson not completed yet, in unit then lesson order.
 */
object LevelMap {

    /** A lesson is locked when it is not done and comes after the next lesson to play. */
    fun isLessonLocked(unit: Int, lesson: Int, done: Boolean, nextUnit: Int, nextLesson: Int): Boolean =
        !done && (unit > nextUnit || (unit == nextUnit && lesson > nextLesson))

    /** A stage is locked when it is not complete and comes after the stage holding the next lesson. */
    fun isStageLocked(unit: Int, stageComplete: Boolean, nextUnit: Int): Boolean =
        !stageComplete && unit > nextUnit

    /** Horizontal position (0..1) of a node on the zigzag path. */
    fun pathX(index: Int): Float {
        val steps = floatArrayOf(0.5f, 0.74f, 0.5f, 0.26f)
        return steps[index % steps.size]
    }
}
