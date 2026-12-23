package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ResponsePatternAnalyzerTest {
    @Test
    fun comparesEachCategoryToPersonalMedianRatherThanGlobalLabels() {
        val observations = (1..6).map { ResponseTimingObservation("fast-$it", "EI", 1_000) } +
            (1..3).map { ResponseTimingObservation("slow-$it", "TF", 2_500) }
        val report = ResponsePatternAnalyzer.analyze(observations)
        val byCategory = report.categories.associateBy { it.category }
        assertEquals(9, report.eligibleAnswerCount)
        assertEquals(1_000L, report.personalMedianMillis)
        assertEquals(ResponseTempoPattern.TYPICAL_FOR_PERSON, byCategory.getValue("EI").tempo)
        assertEquals(ResponseTempoPattern.SLOWER_THAN_PERSONAL_BASELINE, byCategory.getValue("TF").tempo)
        assertTrue(report.isSupplementaryOnly)
    }

    @Test
    fun excludesInterruptedAndImplausibleDurations() {
        val observations = listOf(
            ResponseTimingObservation("a", "EI", 100),
            ResponseTimingObservation("b", "EI", 121_000),
            ResponseTimingObservation("c", "EI", 1_000, interrupted = true),
            ResponseTimingObservation("d", "EI", 1_000),
            ResponseTimingObservation("e", "EI", 1_000)
        )
        val report = ResponsePatternAnalyzer.analyze(observations)
        assertEquals(2, report.eligibleAnswerCount)
        assertNull(report.personalMedianMillis)
        assertEquals(ResponseTempoPattern.INSUFFICIENT_DATA, report.overallTempo)
    }

    @Test
    fun recordsConfidenceAndAnswerChangesWithoutChangingPersonalityScores() {
        val observations = (1..5).map {
            ResponseTimingObservation("q$it", "관계", 2_000, 80, answerChanged = it <= 2)
        }
        val insight = ResponsePatternAnalyzer.analyze(observations).categories.single()
        assertEquals(80, insight.averageConfidencePercent)
        assertEquals(40, insight.answerChangeRatePercent)
        assertEquals(ResponseTempoPattern.TYPICAL_FOR_PERSON, insight.tempo)
    }

    @Test
    fun insufficientDataNeverProducesPersonalityInterpretation() {
        val report = ResponsePatternAnalyzer.analyze(
            listOf(ResponseTimingObservation("q1", "EI", 1_000))
        )
        assertEquals(ResponseTempoPattern.INSUFFICIENT_DATA, report.overallTempo)
        assertFalse(report.interpretation.contains("확신이 강한"))
    }

    @Test
    fun slowPatternsCreateAxisSpecificNonLeadingFollowUpsOnlyWithEnoughEvidence() {
        val report = ResponsePatternAnalyzer.analyze(
            (1..6).map { ResponseTimingObservation("ei$it", "EI", 1_000) } +
                (1..3).map { ResponseTimingObservation("tf$it", "TF", 2_500) } +
                listOf(ResponseTimingObservation("sn1", "SN", 2_500))
        )
        val prompts = ResponsePatternAnalyzer.followUpCandidates(report.categories)
        assertEquals(1, prompts.size)
        assertEquals("TF", prompts.single().axisCode)
        assertEquals(QuestionEvidenceGap.RESPONSE_REFLECTION, prompts.single().gap)
        assertTrue(prompts.single().prompt.contains("꼭 특별한 이유가 있었던 것은 아닐 수"))
    }

    @Test
    fun responseFollowUpsRespectAskedIdsAndQuestionLimit() {
        val report = ResponsePatternAnalyzer.analyze(
            (1..10).map { ResponseTimingObservation("ei$it", "EI", 1_000) } +
                (1..3).map { ResponseTimingObservation("tf$it", "TF", 2_500) } +
                (1..3).map { ResponseTimingObservation("jp$it", "JP", 2_500) }
        )
        val prompts = ResponsePatternAnalyzer.followUpCandidates(
            report.categories,
            alreadyAskedIds = setOf("response_dna_tf_reflection"),
            maxQuestions = 1
        )
        assertEquals(1, prompts.size)
        assertEquals("JP", prompts.single().axisCode)
    }
}
