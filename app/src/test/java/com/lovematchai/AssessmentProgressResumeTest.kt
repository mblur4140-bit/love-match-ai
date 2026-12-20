package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Test

class AssessmentProgressResumeTest {
    @Test
    fun keepsPreferredIndexWhenItIsStillUnanswered() {
        val ids = listOf("q1", "q2", "q3")
        val answers = mapOf("q1" to 3)
        assertEquals(1, resumeQuestionIndex(ids, answers, 1))
    }

    @Test
    fun movesToFirstUnansweredWhenSavedIndexWasAlreadyAnswered() {
        val ids = listOf("q1", "q2", "q3", "q4")
        val answers = mapOf("q1" to 3, "q2" to 4, "q3" to 2)
        assertEquals(3, resumeQuestionIndex(ids, answers, 2))
    }

    @Test
    fun preservesPreferredIndexWhenAllQuestionsAreAnswered() {
        val ids = listOf("q1", "q2")
        val answers = mapOf("q1" to 3, "q2" to 4)
        assertEquals(1, resumeQuestionIndex(ids, answers, 1))
    }

    @Test
    fun handlesEmptyAndOutOfRangeProgressSafely() {
        assertEquals(0, resumeQuestionIndex(emptyList(), emptyMap(), 9))
        assertEquals(0, resumeQuestionIndex(listOf("q1", "q2"), emptyMap(), -5))
    }
}
