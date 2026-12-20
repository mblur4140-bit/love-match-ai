package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Test

class RelationshipNbtiCompletionTest {
    private fun progress(level: Int, complete: Boolean = true) =
        RelationshipNbtiProgressStore.Progress(
            questionIds = (1..(level + 1) * 2).map { "q$it" },
            answers = if (complete) (1..(level + 1) * 2).associate { "q$it" to 3 } else emptyMap(),
            completedLevel = 0,
            showResult = complete
        )

    @Test
    fun countsOnlyConsecutiveCompletedLevels() {
        assertEquals(2, completedRelationshipNbtiLevels(mapOf(0 to progress(0), 1 to progress(1))) { (it + 1) * 2 })
        assertEquals(0, completedRelationshipNbtiLevels(mapOf(1 to progress(1))) { (it + 1) * 2 })
    }

    @Test
    fun incompleteOrUnshownResultDoesNotUnlockNextLevel() {
        val incomplete = progress(0, complete = false)
        val noResult = progress(0).copy(showResult = false)
        assertEquals(0, completedRelationshipNbtiLevels(mapOf(0 to incomplete)) { 2 })
        assertEquals(0, completedRelationshipNbtiLevels(mapOf(0 to noResult)) { 2 })
    }

    @Test
    fun rejectsMissingDuplicateOrInvalidAnswers() {
        val valid = progress(0)
        val duplicateIds = valid.copy(questionIds = listOf("q1", "q1"), answers = mapOf("q1" to 3))
        val missingAnswer = valid.copy(answers = mapOf("q1" to 3))
        val invalidAnswer = valid.copy(answers = mapOf("q1" to 9, "q2" to 3))
        assertEquals(0, completedRelationshipNbtiLevels(mapOf(0 to duplicateIds)) { 2 })
        assertEquals(0, completedRelationshipNbtiLevels(mapOf(0 to missingAnswer)) { 2 })
        assertEquals(0, completedRelationshipNbtiLevels(mapOf(0 to invalidAnswer)) { 2 })
    }
}
