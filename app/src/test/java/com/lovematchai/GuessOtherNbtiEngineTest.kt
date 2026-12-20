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
    fun unknownAnswersAreExcludedFromScoringAndCoverage() {
        val questions = GuessOtherNbtiEngine.allQuestions
            .filter { it.id.substringAfter('_').toInt() < 3 }
        val observed = questions.associate { question ->
            question.id to when (question.axis) { 0 -> 0; 1 -> 1; 2 -> 2; else -> 3 }
        }
        val withUnknowns = observed.toMutableMap().apply {
            questions.filter { it.id.substringAfter('_').toInt() == 2 }
                .forEach { put(it.id, GuessOtherNbtiEngine.UNKNOWN_ANSWER) }
        }

        val baseline = GuessOtherNbtiEngine.infer(observed)
        val result = GuessOtherNbtiEngine.infer(withUnknowns)

        assertEquals(8, result.answeredCount)
        assertEquals(baseline.axes.map { it.label }, result.axes.map { it.label })
        assertEquals(baseline.axes.map { it.rightPercent }, result.axes.map { it.rightPercent })
        assertEquals(8, result.axes.sumOf { it.observedCount })
        assertTrue(result.coverage.contains("초기 추측") || result.coverage.contains("관찰"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun unknownAnswersDoNotCountTowardMinimumObservedAnswers() {
        val answers = GuessOtherNbtiEngine.allQuestions
            .take(12)
            .associate { it.id to GuessOtherNbtiEngine.UNKNOWN_ANSWER }
        GuessOtherNbtiEngine.infer(answers)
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
    fun balancedObservationsAreReportedAsAmbiguous() {
        val answers = GuessOtherNbtiEngine.allQuestions
            .filter { it.id.substringAfter('_').toInt() < 3 }
             .associate { question -> question.id to when (question.id.substringAfter("_").toInt()) { 0 -> 0; 1 -> 1; else -> 3 } }
        val result = GuessOtherNbtiEngine.infer(answers)
        assertTrue(result.axes.all { it.rightPercent in 41..59 })
        assertTrue(result.summary.contains("여러 성향이 함께 보여요"))
    }

    @Test
    fun observedGuessReportsKeepEachRelationshipContextAndUnlockScopeSeparate() {
        val answers = GuessOtherNbtiEngine.allQuestions
            .filter { it.id.substringAfter('_').toInt() < 3 }
            .associate { question -> question.id to if (question.axis % 2 == 0) 3 else 0 }

        val cases = listOf(
            GuessRelationship.CRUSH to "romantic",
            GuessRelationship.ROMANTIC to "romantic",
            GuessRelationship.FRIEND to "friendship",
            GuessRelationship.WORKPLACE to "workplace",
            GuessRelationship.FAMILY to "family"
        )
        val reports = cases.map { (relationship, expectedScope) ->
            val result = GuessOtherNbtiEngine.infer(answers, relationship)
            val report = ProfessionalAssessmentReportEngine.createObservedGuess(result)
            assertEquals(expectedScope, report.unlockScope)
            assertEquals(4, report.sections.size)
            assertTrue(report.overview.contains("직접 응시한 검사가 아니"))
            assertTrue(report.limitations.contains("관찰"))
            assertEquals(3, report.conversationPlan.size)
            assertTrue(report.sections.all { it.evidence.contains("관찰자가 답한 문항") })
            report
        }
        assertEquals(reports.size, reports.map(::reportUnlockFingerprint).distinct().size)
        assertEquals(reportUnlockFingerprint(reports[0]), reportUnlockFingerprint(
            ProfessionalAssessmentReportEngine.createObservedGuess(
                GuessOtherNbtiEngine.infer(answers, GuessRelationship.CRUSH)
            )
        ))
        assertTrue(GuessOtherNbtiEngine.infer(answers, GuessRelationship.WORKPLACE)
            .conversationPrompts.first().contains("업무"))
        assertTrue(GuessOtherNbtiEngine.infer(answers, GuessRelationship.FAMILY)
            .conversationPrompts.first().contains("가족"))
    }


}
