package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ObservedNbtiCompatibilityEngineTest {
    private val observed = GuessNbtiResult(
        likelyType = "ENFP",
        alternatives = listOf("ENFP"),
        axes = emptyList(),
        answeredCount = 10,
        unknownCount = 2,
        coverage = "중간 정도의 관찰 범위",
        summary = "관찰을 바탕으로 한 임시 가설입니다.",
        conversationPrompts = emptyList()
    )

    @Test
    fun identicalDirectionsAreComparedWithoutCreatingACompatibilityScore() {
        val report = ObservedNbtiCompatibilityEngine.analyze(
            selfType = "ENFP",
            observed = observed,
            context = RelationshipContext.FRIENDSHIP
        )

        assertEquals(4, report.sharedAxisCount)
        assertTrue(report.axes.all { it.sameDirection })
        assertTrue(report.summary.contains("점수가 아니라"))
        assertTrue(report.evidenceNote.contains("2개는 계산에서 제외했습니다"))
        assertFalse(report.evidenceNote.contains("상대방이 직접 응시한 결과입니다"))
    }

    @Test
    fun oppositeDirectionsAreShownAsDifferences() {
        val report = ObservedNbtiCompatibilityEngine.analyze(
            selfType = "ISTJ",
            observed = observed,
            context = RelationshipContext.WORKPLACE
        )

        assertEquals(0, report.sharedAxisCount)
        assertTrue(report.axes.all { !it.sameDirection })
        assertTrue(report.axes.any { it.conversationPrompt.contains("업무") || it.conversationPrompt.contains("협업") })
    }

    @Test
    fun eachRelationshipUsesItsOwnContextAndProfessionalReportLabelsObservation() {
        RelationshipContext.values().forEach { context ->
            val report = ObservedNbtiCompatibilityEngine.analyze("ENFP", observed, context)
            val professional = ObservedNbtiCompatibilityEngine.professionalReport(report, observed)

            assertEquals(context, professional.context)
            assertTrue(professional.isPairReport)
            assertTrue(professional.isObservationBased)
            assertTrue(professional.headline.contains("관찰 추측"))
            assertTrue(professional.limitations.contains("직접 응시하지 않았습니다"))
            assertTrue(professional.sections.size == 4)
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidSelfTypeIsRejected() {
        ObservedNbtiCompatibilityEngine.analyze("INVALID", observed, RelationshipContext.FAMILY)
    }
}
