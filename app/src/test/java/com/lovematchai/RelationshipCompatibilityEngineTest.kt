package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RelationshipCompatibilityEngineTest {
    private fun completeReport(value: Int): LoveDnaReport {
        val questions = LoveDnaEngine.questionsForDepth(2)
        return LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, value) })
    }

    @Test
    fun identicalCompletedProfilesProduceFullSimilarityAndCoverage() {
        val report = RelationshipCompatibilityEngine.analyze(
            completeReport(3), completeReport(3), RelationshipContext.FRIENDSHIP
        )

        assertEquals(100, report.alignmentIndex)
        assertEquals(100, report.observedCoveragePercent)
        assertEquals(LoveDnaEngine.dimensions.size, report.dimensions.size)
        assertFalse(report.summary.isBlank())
    }

    @Test
    fun oneSharedFacetIsNotEnoughToPublishAHeadlineScoreOrFinding() {
        val sparseQuestions = LoveDnaEngine.questionsForDepth(2)
            .groupBy { it.dimensionId }
            .values.mapNotNull { it.firstOrNull() }
        val first = LoveDnaEngine.buildReport(
            2, sparseQuestions.map { LoveAnswer(it.id, 2) }, sparseQuestions
        )
        val second = LoveDnaEngine.buildReport(
            2, sparseQuestions.map { LoveAnswer(it.id, 4) }, sparseQuestions
        )

        val report = RelationshipCompatibilityEngine.analyze(
            first, second, RelationshipContext.ROMANTIC
        )

        assertEquals(0, report.alignmentIndex)
        assertTrue(report.strongestAlignment.isEmpty())
        assertTrue(report.areasToDiscuss.isEmpty())
        assertTrue(report.summary.contains("최소 기준"))
    }

    @Test
    fun narrowCoverageDoesNotPublishAnOverallIndexEvenWhenSomeDimensionsHaveTwoFacets() {
        val sparseQuestions = LoveDnaEngine.questionsForDepth(2)
            .groupBy { it.dimensionId }
            .values.flatMap { it.take(2) }
        val first = LoveDnaEngine.buildReport(
            2, sparseQuestions.map { LoveAnswer(it.id, 2) }, sparseQuestions
        )
        val second = LoveDnaEngine.buildReport(
            2, sparseQuestions.map { LoveAnswer(it.id, 4) }, sparseQuestions
        )

        val report = RelationshipCompatibilityEngine.analyze(
            first, second, RelationshipContext.ROMANTIC
        )

        assertTrue(report.observedCoveragePercent < 35)
        assertEquals(0, report.alignmentIndex)
        assertTrue(report.strongestAlignment.isEmpty())
        assertTrue(report.areasToDiscuss.isEmpty())
        assertTrue(report.confidenceLabel.contains("종합 지수 미산출"))
    }

    @Test
    fun everyRelationshipContextReturnsContextualConversationGuidance() {
        val first = completeReport(1)
        val second = completeReport(5)

        RelationshipContext.values().forEach { context ->
            val report = RelationshipCompatibilityEngine.analyze(first, second, context)

            assertTrue(report.alignmentIndex in 0..100)
            assertTrue(report.observedCoveragePercent in 0..100)
            assertEquals(LoveDnaEngine.dimensions.size, report.dimensions.size)
            assertTrue(report.dimensions.all { it.conversationPrompt.isNotBlank() })
            assertTrue(report.dimensions.all { it.explanation.isNotBlank() })
            assertFalse(report.interpretationNote.isBlank())
        }
    }

    @Test
    fun estimatedOrMissingResponsesDoNotClaimFullObservedCoverage() {
        val empty = LoveDnaEngine.buildReport(0, emptyList())
        val complete = completeReport(4)
        val report = RelationshipCompatibilityEngine.analyze(
            empty, complete, RelationshipContext.WORKPLACE
        )

        assertTrue(report.observedCoveragePercent < 100)
        assertTrue(report.confidenceLabel.isNotBlank())
        assertTrue(report.summary.contains("최소 기준"))
        assertEquals(0, report.alignmentIndex)
        assertTrue(report.strongestAlignment.isEmpty())
        assertTrue(report.areasToDiscuss.isEmpty())
        assertTrue(report.alignmentIndex in 0..100)
    }
}
