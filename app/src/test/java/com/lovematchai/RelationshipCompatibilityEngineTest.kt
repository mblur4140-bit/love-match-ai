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
        assertTrue(report.summary.contains("초기 참고값"))
        assertTrue(report.alignmentIndex in 0..100)
    }

    @Test
    fun conversationPromptsReflectTheSelectedRelationshipContext() {
        val contexts = RelationshipContext.values()
        val prompts = contexts.map { context ->
            val questions = LoveDnaEngine.questionsForDepth(2)
            val report = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 3) })
            RelationshipCompatibilityEngine.analyze(report, report, context)
                .dimensions.associate { it.dimensionId to it.conversationPrompt }
        }
        listOf("conflict", "communication", "trust", "care", "independence").forEach { dimension ->
            assertEquals(
                "관계 맥락별 대화 질문은 구분되어야 합니다: $dimension",
                4,
                prompts.mapNotNull { it[dimension] }.distinct().size
            )
        }
    }
}
