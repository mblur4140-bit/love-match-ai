package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RelationshipEngineTest {
    @Test
    fun assessmentDepthsProvideExpectedQuestionCounts() {
        assertEquals(16, LoveDnaEngine.questionsForDepth(0).size)
        assertEquals(48, LoveDnaEngine.questionsForDepth(1).size)
        assertEquals(96, LoveDnaEngine.questionsForDepth(2).size)
    }

    @Test
    fun completedReportsCompareAll128Facets() {
        val questions = LoveDnaEngine.questionsForDepth(2)
        val first = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 1) })
        val second = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 5) })
        val comparison = LoveDnaEngine.compareReports(first, second)

        assertEquals(128, comparison.facets.size)
        assertEquals(8, comparison.strongestHarmony.size)
        assertEquals(8, comparison.biggestDifferences.size)
        assertTrue(comparison.facets.all { it.similarityPercent in 0..100 })
    }

    @Test
    fun relationshipCoachUsesBothReportsAndCreatesWeeklyPractices() {
        val questions = LoveDnaEngine.questionsForDepth(2)
        val first = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 1) })
        val second = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 5) })
        val plan = RelationshipCoachEngine.create(first, second)

        assertFalse(plan.focusTitle.isBlank())
        assertFalse(plan.sharedUnderstanding.isBlank())
        assertEquals(3, plan.weeklyPractice.size)
        assertTrue(plan.firstLetter.contains("당신"))
        assertTrue(plan.secondLetter.contains("당신"))
    }

    @Test
    fun romanticMbtiQuestionnaireAndScoringAreStable() {
        assertEquals(20, RomanticMbtiEngine.questions.size)
        val answers = RomanticMbtiEngine.questions.associate { it.id to 5 }
        val result = RomanticMbtiEngine.score(answers)
        assertEquals("ESTJ", result.type)
        assertEquals(20, result.answeredCount)
    }

    @Test
    fun compatibilityRejectsInvalidMbtiCodes() {
        val result = runCatching { RomanticMbtiEngine.analyzeCompatibility("XXXX", "ENFP") }
        assertTrue(result.isFailure)
    }
}
