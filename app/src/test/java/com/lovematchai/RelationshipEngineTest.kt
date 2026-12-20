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
        assertEquals(128, LoveDnaEngine.questionsForDepth(2).size)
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
        assertEquals("ENFP", result.type)
        assertEquals(20, result.answeredCount)
    }

    @Test
    fun mbtiResultRanksThreeClosestTypesFromObservedAxisScores() {
        val answers = RomanticMbtiEngine.questions.associate { it.id to 5 }
        val result = RomanticMbtiEngine.score(answers)
        val topThree = RomanticMbtiEngine.topThreeTypes(result)
        assertEquals(3, topThree.size)
        assertEquals("ENFP", topThree.first().type)
        assertTrue(topThree.zipWithNext().all { (a, b) -> a.similarityPercent >= b.similarityPercent })
        assertTrue(topThree.all { it.similarityPercent in 0..100 })
    }

    @Test
    fun relationshipReportIncludesAnswerSpecificFacetClues() {
        val questions = LoveDnaEngine.questionsForDepth(2)
        val answers = questions.mapIndexed { index, question -> LoveAnswer(question.id, if (index % 3 == 0) 5 else 4) }
        val report = LoveDnaEngine.buildReport(2, answers)
        assertTrue(report.dimensions.any { it.insight.contains("이번 답변에서 특히") })
        assertTrue(report.dimensions.all { it.facets.count { facet -> !facet.isEstimated } == 8 })
    }

    @Test
    fun compatibilityRejectsInvalidMbtiCodes() {
        val result = runCatching { RomanticMbtiEngine.analyzeCompatibility("XXXX", "ENFP") }
        assertTrue(result.isFailure)
    }

    @Test
    fun mbtiNuanceExplainsMixedAnswersWithoutFixingIdentity() {
        val answers = RomanticMbtiEngine.questions.associate { it.id to 4 }.toMutableMap()
        answers["ei1"] = 5
        answers["ei2"] = 5
        answers["ei3"] = 1
        answers["ei4"] = 1
        answers["ei5"] = 4

        val report = MbtiNuanceEngine.analyze(answers)
        val energyAxis = report.axes.first()

        assertEquals("상황에 따라 달라짐", energyAxis.pattern)
        assertTrue(energyAxis.explanation.contains("상황"))
        assertTrue(report.typeHeading.contains("이번 응답"))
        assertTrue(report.overallExplanation.contains("유연함") || report.overallExplanation.contains("출발점"))
    }

    @Test
    fun mbtiNuanceSeparatesConsistentPreferenceFromIdentity() {
        val answers = RomanticMbtiEngine.questions.associate { it.id to 4 }
        val report = MbtiNuanceEngine.analyze(answers)

        assertTrue(report.axes.all { it.pattern == "비교적 일관된 경향" })
        assertTrue(report.axes.all { it.directionalConsistencyPercent == 100 })
        assertTrue(report.reflectionPrompt.contains("실제 나"))
    }

    @Test
    fun mbtiNuanceMarksInsufficientAnswersAsProvisional() {
        val report = MbtiNuanceEngine.analyze(mapOf("ei1" to 5))
        assertEquals("응답 더 필요", report.axes.first().pattern)
        assertTrue(report.overallExplanation.contains("임시 참고값"))
    }

    @Test
    fun offlineKnowledgeCardsIncludeReferencesAndAreDeterministic() {
        val answers = RomanticMbtiEngine.questions.associate { it.id to 4 }
        val report = MbtiNuanceEngine.analyze(answers)
        val cards = report.knowledgeCards

        assertTrue(cards.isNotEmpty())
        assertTrue(cards.size <= 8)
        assertTrue(cards.all { it.title.isNotBlank() && it.explanation.isNotBlank() && it.practice.isNotBlank() })
        assertTrue(cards.all { it.sourceNotes.isNotEmpty() })
        assertEquals(cards.map { it.title }, RelationshipKnowledgeLibrary.select(report.axes).map { it.title })
    }

    @Test
    fun contextCompatibilityUsesAllDimensionsAndExplainsItsMeaning() {
        val questions = LoveDnaEngine.questionsForDepth(2)
        val first = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 1) })
        val second = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 5) })

        val romantic = RelationshipCompatibilityEngine.analyze(first, second, RelationshipContext.ROMANTIC)
        val workplace = RelationshipCompatibilityEngine.analyze(first, second, RelationshipContext.WORKPLACE)

        assertEquals(16, romantic.dimensions.size)
        assertEquals(0, romantic.alignmentIndex)
        assertEquals(100, romantic.observedCoveragePercent)
        assertEquals("응답 범위가 충분한 편", romantic.confidenceLabel)
        assertTrue(romantic.areasToDiscuss.isNotEmpty())
        assertTrue(romantic.interpretationNote.contains("관계 성공 가능성"))
        assertTrue(workplace.context == RelationshipContext.WORKPLACE)
    }

    @Test
    fun contextCompatibilityMarksPartialResultsAsProvisional() {
        val first = LoveDnaEngine.buildReport(0, LoveDnaEngine.questionsForDepth(0).map { LoveAnswer(it.id, 2) })
        val second = LoveDnaEngine.buildReport(0, LoveDnaEngine.questionsForDepth(0).map { LoveAnswer(it.id, 4) })

        val report = RelationshipCompatibilityEngine.analyze(first, second, RelationshipContext.FRIENDSHIP)

        assertTrue(report.observedCoveragePercent < 35)
        assertTrue(report.confidenceLabel.contains("초기 참고"))
        assertTrue(report.alignmentIndex in 0..100)
    }
}
