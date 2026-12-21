package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InnerMindPortfolioEngineTest {
    @Test
    fun missingAssessmentsRemainVisibleAndAreNotInvented() {
        val report = InnerMindPortfolioEngine.analyze(
            listOf(
                InnerMindAssessmentEvidence(
                    InnerMindAssessmentSource.CORE_DNA,
                    100,
                    mapOf(InnerMindDomain.EMOTIONAL_ROOTS to listOf("CORE에서 관찰된 응답 근거"))
                )
            )
        )

        assertEquals(1, report.completedSourceCount)
        assertEquals(4, report.missingSources.size)
        assertEquals(0, report.sources.first { it.source == InnerMindAssessmentSource.LOVE_DNA }.completionPercent)
        assertFalse(report.isReadyForIntegratedReview)
    }

    @Test
    fun evidenceIsLinkedAcrossSourcesWithoutAveragingScores() {
        val report = InnerMindPortfolioEngine.analyze(
            listOf(
                InnerMindAssessmentEvidence(
                    InnerMindAssessmentSource.CORE_DNA, 100,
                    mapOf(InnerMindDomain.EMOTIONAL_ROOTS to listOf("CORE 응답 단서"))
                ),
                InnerMindAssessmentEvidence(
                    InnerMindAssessmentSource.LOVE_DNA, 75,
                    mapOf(InnerMindDomain.EMOTIONAL_ROOTS to listOf("LOVE 응답 단서"))
                )
            )
        )

        val domain = report.domains.first { it.domain == InnerMindDomain.EMOTIONAL_ROOTS }
        assertEquals(2, domain.sourceCount)
        assertEquals(2, domain.evidenceCount)
        assertEquals(setOf("CORE DNA", "LOVE DNA"), domain.sourceLabels.toSet())
        assertEquals(2, report.totalEvidenceCount)
    }

    @Test
    fun followUpTargetsEvidenceGapsAndAvoidsPreviouslyAskedQuestions() {
        val report = InnerMindPortfolioEngine.analyze(emptyList())
        val first = InnerMindPortfolioEngine.nextQuestions(report, maxQuestions = 3)
        val second = InnerMindPortfolioEngine.nextQuestions(
            report,
            alreadyAskedIds = first.questions.map { it.id }.toSet(),
            maxQuestions = 3
        )

        assertEquals(3, first.questions.size)
        assertEquals(3, second.questions.size)
        assertTrue(second.questions.none { candidate -> first.questions.any { it.id == candidate.id } })
    }

    @Test
    fun reportStatesThatDifferentAssessmentScoresAreNotCombined() {
        val report = InnerMindPortfolioEngine.analyze(emptyList())
        assertTrue(report.limitations.contains("점수를 합산"))
        assertTrue(report.missingSources.containsAll(InnerMindAssessmentSource.values().toList()))
    }
}
