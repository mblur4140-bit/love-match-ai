// App page: N/A — ACTIVE 추가 검사 일반·전문 리포트 이야기 연결 단위 테스트
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class AssessmentNarrativeStoryIntegrationTest {
    @Test fun supportedSelfViewResourcesProduceDistinctGeneralAndProfessionalStorySections() {
        val test = DraftAssessmentBank.byRoute(123)!!
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            rule.options.indices.maxByOrNull { index ->
                val raw = rule.options[index].score ?: Int.MIN_VALUE
                if (raw == Int.MIN_VALUE) raw
                else if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
            } ?: -1
        }

        val result = DraftAssessmentEngine.analyze(test, answers)

        assertTrue(result.generalText.contains("예를 들어"))
        assertTrue(result.generalText.contains("대응 방식이 달라집니다"))
        assertFalse(result.generalText.contains("부담으로 이어질 수 있어요"))
        assertTrue(result.professionalText.contains("자원 응답"))
        assertTrue(result.professionalText.contains("실제 인물의 일화"))
        assertNotEquals(result.generalText, result.professionalText)
    }

    @Test fun stressReportConnectsRepeatedBurdenWithSeparateRecoveryResources() {
        val test = DraftAssessmentBank.byRoute(124)!!
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            rule.options.indices.maxByOrNull { index ->
                val raw = rule.options[index].score ?: Int.MIN_VALUE
                if (raw == Int.MIN_VALUE) raw
                else if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
            } ?: -1
        }

        val result = DraftAssessmentEngine.analyze(test, answers)

        assertTrue(result.generalText.contains("반복된 부담 신호"))
        assertTrue(result.generalText.contains("대처 자원과 회복 여지"))
        assertTrue(result.professionalText.contains("전환 조건"))
    }

    @Test fun symptomOnlyAssessmentDoesNotReceiveAResourceStory() {
        val test = DraftAssessmentBank.byRoute(118)!!
        val answers = test.questions.map { 0 }

        val result = DraftAssessmentEngine.analyze(test, answers)

        assertFalse(result.generalText.contains("전환 조건:"))
        assertFalse(result.professionalText.contains("자원 응답"))
    }
}
