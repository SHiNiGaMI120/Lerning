package com.example

import com.example.core.LevelMap
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelMapTest {
    @Test fun lessonsOpenOneAfterAnother() {
        assertFalse(LevelMap.isLessonLocked(1, 3, false, nextUnit = 1, nextLesson = 3))
        assertTrue(LevelMap.isLessonLocked(1, 4, false, 1, 3))
        assertTrue(LevelMap.isLessonLocked(2, 1, false, 1, 3))
        assertFalse(LevelMap.isLessonLocked(1, 1, true, 1, 3))
    }

    @Test fun stagesOpenOneAfterAnother() {
        assertFalse(LevelMap.isStageLocked(3, false, nextUnit = 3))
        assertTrue(LevelMap.isStageLocked(4, false, 3))
        assertFalse(LevelMap.isStageLocked(5, true, 3))
    }

    @Test fun pathZigzags() {
        assertEquals(0.5f, LevelMap.pathX(0), 0f)
        assertEquals(0.74f, LevelMap.pathX(1), 0f)
        assertEquals(0.26f, LevelMap.pathX(3), 0f)
        assertEquals(0.5f, LevelMap.pathX(4), 0f)
    }
}
