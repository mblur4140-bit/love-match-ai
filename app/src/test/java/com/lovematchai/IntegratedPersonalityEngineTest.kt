package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IntegratedPersonalityEngineTest {

    private fun coreReport(depth: Int = 1): LoveDnaReport {
        val questions = LoveDnaEngine.questionsForDepth(depth)
        val answers = questions.map { LoveAnswer(it.id, 4) }
        return LoveDnaEngine.buildReport(depth, answers, questions)
    }

    private fun contextReport(
        context: RelationshipContext,
        valueByAxis: Map<String, Int>
    ): ContextNbtiProfile {
        val questions = RelationshipNbtiQuestionBank.questionsFor(context)
        val answers = questions.associate { question ->
            question.id to (valueByAxis[question.axis] ?: 3)
        }
        return ContextNbtiProfile(
            context,
            MbtiNuanceEngine.analyze(answers, questions)
        )
    }

    @Test
    fun differentContextResponsesCreateExploratoryDynamics() {
        val report = IntegratedPersonalityEngine.analyze(
            coreReport(),
            listOf(
                contextReport(RelationshipContext.ROMANTIC, mapOf("EI" to 1, "SN" to 2, "TF" to 2, "JP" to 2)),
                contextReport(RelationshipContext.WORKPLACE, mapOf("EI" to 5, "SN" to 4, "TF" to 4, "JP" to 4))
            )
        )

        assertEquals(2, report.contextCount)
        assertTrue(report.dynamics.any { it.axisCode == "EI" && it.scoreRange >= 20 })
        assertTrue(report.contextualPatterns.any { it.axisCode == "EI" })
        assertTrue(report.discoveryCandidates.isNotEmpty())
        assertTrue(report.hypotheses.isNotEmpty())
        assertTrue(report.limitations.contains("탐색적 가설"))
    }

    @Test
    fun oneContextIsNotEnoughToInferContextualTendencies() {
        val report = IntegratedPersonalityEngine.analyze(
            coreReport(),
            listOf(
                contextReport(RelationshipContext.ROMANTIC, mapOf("EI" to 1, "SN" to 2, "TF" to 2, "JP" to 2))
            )
        )

        assertEquals(1, report.contextCount)
        assertTrue(report.dynamics.isEmpty())
        assertTrue(report.stablePatterns.isEmpty())
        assertTrue(report.contextualPatterns.isEmpty())
        assertEquals("관계별 비교 자료 부족", report.dataReadinessLabel)
        assertTrue(report.hypotheses.isEmpty())
    }

    @Test
    fun similarContextProfilesDoNotProduceArtificialFindings() {
        val report = IntegratedPersonalityEngine.analyze(
            coreReport(),
            listOf(
                contextReport(RelationshipContext.ROMANTIC, mapOf("EI" to 2, "SN" to 2, "TF" to 2, "JP" to 2)),
                contextReport(RelationshipContext.FAMILY, mapOf("EI" to 2, "SN" to 2, "TF" to 2, "JP" to 2))
            )
        )

        assertFalse(report.dynamics.any { it.scoreRange >= 20 })
    }

    @Test
    fun oneItemPerCoreDimensionIsNotLabeledAsValidatedReliability() {
        val report = IntegratedPersonalityEngine.analyze(
            coreReport(depth = 0),
            emptyList()
        )

        assertEquals("초기 참고 단계", report.coreEvidence.label)
        assertTrue(report.coreEvidence.medianObservedItemsPerDimension <= 1)
    }
}
