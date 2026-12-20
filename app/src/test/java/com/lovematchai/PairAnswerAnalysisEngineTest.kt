package com.lovematchai

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertTrue
import org.junit.Test

class PairAnswerAnalysisEngineTest {
    @Test
    fun jointReportUsesBothQuestionAnswerSetsAsEvidence() {
        val own = listOf(
            SharedNbtiAnswer("a1", "EI", "고민이 생기면 혼자 정리하나요?", "혼자 생각", "대화하며 정리", 1),
            SharedNbtiAnswer("a2", "SN", "계획을 세울 때 구체적 일정이 중요하나요?", "세부 일정", "큰 방향", 2),
            SharedNbtiAnswer("a3", "TF", "갈등에서 기준과 감정 중 무엇을 먼저 보나요?", "원칙", "감정", 1),
            SharedNbtiAnswer("a4", "JP", "약속을 미리 확정하는 편인가요?", "미리 확정", "유연하게", 2)
        )
        val other = JSONArray().put(JSONObject()
            .put("question_id", "b1").put("axis", "EI").put("prompt", "서운하면 바로 이야기하나요?")
            .put("left_label", "혼자 생각").put("right_label", "바로 대화").put("value", 5))
            .put(JSONObject().put("question_id", "b2").put("axis", "SN").put("prompt", "새로운 가능성을 먼저 보나요?")
                .put("left_label", "사실").put("right_label", "가능성").put("value", 4))
            .put(JSONObject().put("question_id", "b3").put("axis", "TF").put("prompt", "먼저 공감하나요?")
                .put("left_label", "논리").put("right_label", "공감").put("value", 5))
            .put(JSONObject().put("question_id", "b4").put("axis", "JP").put("prompt", "계획 변경이 편한가요?")
                .put("left_label", "정해진 계획").put("right_label", "유연한 변경").put("value", 4))
        val report = PairAnswerAnalysisEngine.analyze(RelationshipContext.ROMANTIC, own, other)
        assertTrue(report.summary.contains("실제 답안"))
        assertTrue(report.sections.any { it.evidence.contains("고민이 생기면 혼자 정리하나요?") })
        assertTrue(report.sections.any { it.evidence.contains("서운하면 바로 이야기하나요?") })
        assertTrue(report.sections.any { it.finding.contains("다르게 나타났어요") })
        assertTrue(report.conversationPlan.isNotEmpty())
    }
}
