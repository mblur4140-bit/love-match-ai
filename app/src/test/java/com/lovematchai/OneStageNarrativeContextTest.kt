// App page: 검사 허브·NBTI·ADHD·사이코패스 단일검사 리포트 회귀 테스트
package com.lovematchai

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OneStageNarrativeContextTest {
    @Test
    fun lowAdhdSignalsDoNotAssertThatTheUserHasDifficulty() {
        val questions = (1..3).map { index ->
            OneStageQuestion(
                id = "ADHD-CONTEXT-$index",
                domain = "주의 유지",
                prompt = "일상에서 집중을 유지해야 할 때 어떤 경험을 하나요?",
                choices = listOf(
                    OneStageChoice("A", "집중을 비교적 편안하게 이어 간다.", 0),
                    OneStageChoice("B", "집중을 이어 가는 데 자주 어려움을 느낀다.", 4)
                )
            )
        }

        val result = OneStageScoring.analyze(OneStageTestId.ADHD, questions, listOf(0, 0, 0))

        assertTrue(result.generalText.contains("주변 자극을 줄이거나 과제를 짧게 나누는 방법을 고려할 수 있습니다."))
        assertFalse(result.generalText.contains("집중을 다시 붙잡는 일이 더 큰 에너지를 요구합니다."))
        assertTrue(result.professionalText.contains("주변 자극을 줄이거나 과제를 짧게 나누는 방법을 고려할 수 있습니다."))
    }

    @Test
    fun psychopathyContextDescribesAProcessWithoutAssigningAStableTrait() {
        val questions = (1..3).map { index ->
            OneStageQuestion(
                id = "PSY-CONTEXT-$index",
                domain = "냉담성",
                prompt = "상대의 감정이 말과 표정에 드러날 때 어떻게 반응하나요?",
                choices = listOf(
                    OneStageChoice("A", "상대의 감정을 살피고 반응한다.", 0),
                    OneStageChoice("B", "상대의 감정에 반응하기 어렵다.", 4)
                )
            )
        }

        val result = OneStageScoring.analyze(
            OneStageTestId.PSYCHOPATHY, questions, listOf(0, 0, 0)
        )

        assertTrue(result.generalText.contains("상대의 감정을 알아차리는 일과 그 감정에 반응하는 일은 별개의 과정일 수 있습니다."))
        assertFalse(result.generalText.contains("늘 같은 속도로 움직이지 않습니다."))
    }
}
