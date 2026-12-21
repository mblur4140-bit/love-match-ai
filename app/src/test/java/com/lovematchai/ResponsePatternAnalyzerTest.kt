package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ResponsePatternAnalyzerTest {
    @Test
    fun comparesEachCategoryToPersonalMedianRatherThanGlobalLabels() {
        val observations = (1..6).map {
            ResponseTimingObservation("fast-$it", "익숙한 주제", 1_000)
        } + (1..3).map {
            ResponseTimingObservation("slow-$it", "고민되는 주제", 2_500)
        }

        val report = ResponsePatternAnalyzer.analyze(observations)

        assertEquals(9, report.eligibleAnswerCount)
        assertEquals(1_000L, report.personalMedianMillis)
        val byCategory = report.categories.associateBy { it.category }
        assertEquals(ResponseTempoPattern.TYPICAL_FOR_PERSON, byCategory.getValue("익숙한 주제").tempo)
        assertEquals(ResponseTempoPattern.SLOWER_THAN_PERSONAL_BASELINE, byCategory.getValue("고민되는 주제").tempo)
        assertTrue(report.isSupplementaryOnly)
    }

    @Test
    fun excludesInterruptedAndImplausibleDurations() {
        val observations = listOf(
            ResponseTimingObservation("a", "A", 100),
            ResponseTimingObservation("b", "A", 121_000),
            ResponseTimingObservation("c", "A", 1_000, interrupted = true),
            ResponseTimingObservation("d", "A", 1_000),
            ResponseTimingObservation("e", "A", 1_000)
        )

        val report = ResponsePatternAnalyzer.analyze(observations)

        assertEquals(2, report.eligibleAnswerCount)
        assertNull(report.personalMedianMillis)
        assertEquals(ResponseTempoPattern.INSUFFICIENT_DATA, report.overallTempo)
    }

    @Test
    fun recordsConfidenceAndAnswerChangesWithoutChangingPersonalityScores() {
        val observations = (1..5).map {
            ResponseTimingObservation(
                questionId = "q$it",
                category = "관계",
                elapsedMillis = 2_000,
                confidencePercent = 80,
                answerChanged = it <= 2
            )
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
}
