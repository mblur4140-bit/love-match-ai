package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InnerMindPortfolioEngineTest {
    @Test
    fun emptyReflectionAnswersProduceUnavailableAuxiliaryIndicator() {
        val indicator = InnerMindAuxiliaryIndicatorEngine.analyze(emptyList())
        assertFalse(indicator.hasEvidence)
        assertEquals(0, indicator.totalAnswerCount)
        assertEquals("보조지표 자료 없음", indicator.evidenceLevel)
        assertTrue(indicator.summary.contains("사용하지 않았습니다"))
    }

    @Test
    fun existingReflectionAnswersBecomeAuxiliaryEvidence() {
        val answers = listOf(
            InnerMindAnswer(
                "im_emotion_1",
                InnerMindDomain.EMOTIONAL_ROOTS,
                "최근 실제 상황에서 상대의 말이 오래 마음에 남았고 당시 서운함을 느꼈던 경험을 구체적으로 돌아보았습니다."
            ),
            InnerMindAnswer(
                "im_attachment_1",
                InnerMindDomain.ATTACHMENT_SECURITY,
                "가까워질수록 편안함과 걱정이 함께 나타났던 최근 경험을 설명하고 당시 확인받고 싶었던 점을 적었습니다."
            )
        )
        val indicator = InnerMindAuxiliaryIndicatorEngine.analyze(answers)
        assertTrue(indicator.hasEvidence)
        assertEquals(2, indicator.answeredDomainCount)
        assertEquals(2, indicator.totalAnswerCount)
        assertTrue(indicator.domains.any {
            it.domain == InnerMindDomain.EMOTIONAL_ROOTS && it.answerCount == 1
        })
    }

    @Test
    fun missingDomainsAreNotInferred() {
        val indicator = InnerMindAuxiliaryIndicatorEngine.analyze(
            listOf(InnerMindAnswer(
                "im_needs_1",
                InnerMindDomain.LOVE_NEEDS,
                "관계에서 관심과 존중을 중요하게 생각합니다."
            ))
        )
        assertEquals(1, indicator.answeredDomainCount)
        assertEquals(0, indicator.domains.first {
            it.domain == InnerMindDomain.INNER_CONFLICT
        }.answerCount)
        assertEquals("자료 없음", indicator.domains.first {
            it.domain == InnerMindDomain.INNER_CONFLICT
        }.evidenceLevel)
    }

    @Test
    fun auxiliaryIndicatorDoesNotDiagnoseOrAlterAssessmentScores() {
        val indicator = InnerMindAuxiliaryIndicatorEngine.analyze(emptyList())
        assertTrue(indicator.limitations.contains("진단하지"))
        assertTrue(indicator.limitations.contains("점수를 변경"))
    }
}
