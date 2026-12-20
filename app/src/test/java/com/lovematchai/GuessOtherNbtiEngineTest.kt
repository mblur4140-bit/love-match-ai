package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GuessOtherNbtiEngineTest {
    @Test
    fun questionSelectionHasThreeQuestionsPerAxisAndVariesByContext() {
        val questions = GuessOtherNbtiEngine.selectQuestions(GuessRelationship.FRIEND, emptySet())
        assertEquals(12, questions.size)
        assertEquals(4, questions.map { it.axis }.distinct().size)
        assertTrue((0..3).all { axis -> questions.count { it.axis == axis } == 3 })
        assertTrue(questions.all { it.prompt.contains("친구") || it.prompt.contains("모임") || it.prompt.contains("여행") || it.prompt.contains("일상") || it.prompt.contains("혼자") })
    }

    @Test
    fun previouslySeenQuestionsAreAvoidedUntilFreshPoolIsExhausted() {
        val first = GuessOtherNbtiEngine.selectQuestions(GuessRelationship.ROMANTIC, emptySet())
        val second = GuessOtherNbtiEngine.selectQuestions(GuessRelationship.ROMANTIC, first.map { it.id }.toSet())
        assertFalse(second.map { it.id }.toSet().intersect(first.map { it.id }.toSet()).size > 4)
    }

    @Test(expected = IllegalArgumentException::class)
    fun inferenceRequiresAtLeastEightObservedAnswers() {
        val questions = GuessOtherNbtiEngine.allQuestions.take(7).associate { it.id to 2 }
        GuessOtherNbtiEngine.infer(questions)
    }

    @Test
    fun inferenceReturnsFourAxesAndExplicitlyNonDefinitiveInterpretation() {
        val answers = GuessOtherNbtiEngine.allQuestions
            .filter { it.id.substringAfter('_').toInt() < 3 }
            .associate { it.id to if (it.axis % 2 == 0) 3 else 0 }
        val result = GuessOtherNbtiEngine.infer(answers)
        assertEquals(12, result.answeredCount)
        assertEquals(4, result.axes.size)
        assertEquals("I S F J", result.likelyType.toCharArray().joinToString(" "))
        assertTrue(result.summary.contains("임시 가설"))
        assertTrue(result.coverage.contains("관찰"))
        assertEquals(3, result.conversationPrompts.size)
    }

    @Test
    fun unknownObservationsAreRecordedSeparatelyFromScoredAnswers() {
        val answers = GuessOtherNbtiEngine.allQuestions
            .filter { it.id.substringAfter("_").toInt() < 2 }
            .associate { it.id to 2 }
        val result = GuessOtherNbtiEngine.infer(answers, unknownCount = 4)
        assertEquals(8, result.answeredCount)
        assertEquals(4, result.unknownCount)
    }

    @Test
    fun balancedObservationsAreReportedAsAmbiguous() {
        val answers = GuessOtherNbtiEngine.allQuestions
            .filter { it.id.substringAfter('_').toInt() < 3 }
             .associate { question -> question.id to when (question.id.substringAfter("_").toInt()) { 0 -> 0; 1 -> 1; else -> 3 } }
        val result = GuessOtherNbtiEngine.infer(answers)
        assertTrue(result.axes.all { it.rightPercent in 41..59 })
        assertTrue(result.summary.contains("여러 성향이 함께 보여요"))
    }
}
