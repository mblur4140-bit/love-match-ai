package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GuessAssessmentProgressPolicyTest {
    @Test
    fun levelQuestionCountsIncreaseSequentially() {
        assertEquals(3, GuessAssessmentProgressPolicy.questionsPerAxis(1))
        assertEquals(4, GuessAssessmentProgressPolicy.questionsPerAxis(2))
        assertEquals(5, GuessAssessmentProgressPolicy.questionsPerAxis(3))
    }

    @Test
    fun onlyTheNextUncompletedLevelIsUnlocked() {
        (0..3).forEach { completed ->
            (1..3).forEach { level ->
                assertEquals(level <= completed + 1, GuessAssessmentProgressPolicy.isUnlocked(level, completed))
            }
        }
        assertFalse(GuessAssessmentProgressPolicy.isUnlocked(0, 0))
        assertFalse(GuessAssessmentProgressPolicy.isUnlocked(4, 3))
    }

    @Test
    fun nextLevelStopsAfterLevelThree() {
        assertEquals(1, GuessAssessmentProgressPolicy.nextLevel(0))
        assertEquals(2, GuessAssessmentProgressPolicy.nextLevel(1))
        assertEquals(3, GuessAssessmentProgressPolicy.nextLevel(2))
        assertEquals(null, GuessAssessmentProgressPolicy.nextLevel(3))
    }
}
