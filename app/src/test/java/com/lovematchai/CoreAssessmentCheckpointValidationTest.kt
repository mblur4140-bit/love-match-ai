package com.lovematchai

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreAssessmentCheckpointValidationTest {
    private val ids = (1..16).map { "q$it" }
    private val answers = ids.take(7).associateWith { 3 }

    @Test
    fun acceptsValidPartialAndCompleteCheckpoints() {
        assertTrue(isValidCoreAssessmentCheckpoint(ids, answers, 0, true))
        assertTrue(isValidCoreAssessmentCheckpoint(ids, ids.associateWith { 4 }, 0, true))
    }

    @Test
    fun rejectsWrongDepthCountAndDuplicateQuestionIds() {
        assertFalse(isValidCoreAssessmentCheckpoint(ids.take(15), emptyMap(), 0, true))
        assertFalse(isValidCoreAssessmentCheckpoint(ids + ids.first(), emptyMap(), 0, true))
        assertFalse(isValidCoreAssessmentCheckpoint(ids, emptyMap(), 9, true))
    }

    @Test
    fun rejectsAnswersOutsideQuestionSetOrOutsideScale() {
        assertFalse(isValidCoreAssessmentCheckpoint(ids, mapOf("unknown" to 3), 0, true))
        assertFalse(isValidCoreAssessmentCheckpoint(ids, mapOf("q1" to 6), 0, true))
    }

    @Test
    fun rejectsUnstartedCheckpoint() {
        assertFalse(isValidCoreAssessmentCheckpoint(ids, emptyMap(), 0, false))
    }
}
