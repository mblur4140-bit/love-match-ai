package com.lovematchai

/**
 * Adaptive question planning shared by the assessment and analysis layers.
 *
 * The planner does not infer hidden motives or generate diagnoses. It uses
 * explicit evidence-quality signals from completed answers to choose the next
 * useful line of inquiry. The caller remains responsible for persisting asked
 * question IDs and collecting the user's answer.
 */
enum class QuestionEvidenceGap {
    INSUFFICIENT_RESPONSES,
    LOW_CONSISTENCY,
    CROSS_CONTEXT_DIFFERENCE,
    POSSIBLE_CONTRADICTION,
    BEHAVIORAL_VALIDATION,
    MOTIVATION_AND_MEANING,
    RESPONSE_REFLECTION,
    NONE
}

data class QuestionEvidenceSnapshot(
    val axisCode: String,
    val answeredCount: Int,
    val consistencyPercent: Int,
    val contextCount: Int = 1,
    val contextScoreRange: Int = 0,
    val hasContradictorySignals: Boolean = false,
    val hasBehaviorExample: Boolean = false,
    val hasMeaningExploration: Boolean = false
)

data class AdaptiveQuestionCandidate(
    val id: String,
    val axisCode: String,
    val gap: QuestionEvidenceGap,
    val prompt: String,
    val rationale: String,
    val priority: Int
)

data class AdaptiveQuestionPlan(
    val candidates: List<AdaptiveQuestionCandidate>,
    val primaryGap: QuestionEvidenceGap?,
    val explanation: String
)

/**
 * Converts analysis feedback into targeted follow-up questions.
 * Thresholds are product heuristics and must be calibrated with real usage data.
 */
object AdaptiveQuestionEngine {
    private val axisTitles = mapOf(
        "EI" to "교류와 에너지 사용",
        "SN" to "정보를 이해하는 방식",
        "TF" to "판단과 의사결정",
        "JP" to "계획과 유연성"
    )

    fun plan(
        evidence: List<QuestionEvidenceSnapshot>,
        alreadyAskedIds: Set<String> = emptySet(),
        maxQuestions: Int = 3
    ): AdaptiveQuestionPlan {
        require(maxQuestions > 0) { "maxQuestions must be positive" }

        val candidates = evidence.flatMap { item ->
            val axis = item.axisCode.uppercase()
            if (axis !in axisTitles) return@flatMap emptyList()
            buildCandidates(item.copy(axisCode = axis))
        }
            .filterNot { it.id in alreadyAskedIds }
            .distinctBy { it.id }
            .sortedWith(compareByDescending<AdaptiveQuestionCandidate> { it.priority }.thenBy { it.id })
            .take(maxQuestions)

        val primaryGap = candidates.firstOrNull()?.gap
        val explanation = when (primaryGap) {
            QuestionEvidenceGap.INSUFFICIENT_RESPONSES -> "응답 근거가 부족한 영역을 먼저 보완합니다."
            QuestionEvidenceGap.LOW_CONSISTENCY -> "답변의 일관성이 낮아 상황에 따른 차이를 확인합니다."
            QuestionEvidenceGap.CROSS_CONTEXT_DIFFERENCE -> "관계 맥락에 따른 차이가 실제 경험에서도 나타나는지 확인합니다."
            QuestionEvidenceGap.POSSIBLE_CONTRADICTION -> "서로 다르게 나타난 응답을 단정하지 않고 구체적인 장면으로 확인합니다."
            QuestionEvidenceGap.BEHAVIORAL_VALIDATION -> "자기평가를 구체적인 실제 행동 사례와 대조합니다."
            QuestionEvidenceGap.MOTIVATION_AND_MEANING -> "선택의 배경과 사용자에게 중요한 의미를 더 깊이 탐색합니다."
            QuestionEvidenceGap.RESPONSE_REFLECTION -> "평소보다 시간이 더 걸린 응답에서 사용자가 고려한 기준을 직접 확인합니다."
            else -> "현재 제공된 근거에서 우선 확인할 추가 질문이 없습니다."
        }
        return AdaptiveQuestionPlan(candidates, primaryGap, explanation)
    }

    private fun buildCandidates(item: QuestionEvidenceSnapshot): List<AdaptiveQuestionCandidate> {
        val axis = item.axisCode
        val title = axisTitles.getValue(axis)
        val result = mutableListOf<AdaptiveQuestionCandidate>()

        if (item.hasContradictorySignals) {
            result += candidate(axis, QuestionEvidenceGap.POSSIBLE_CONTRADICTION, 100,
                "어떤 상황에서는 ${title}에 대해 한쪽 방식으로 행동하고, 다른 상황에서는 다르게 행동한다고 느끼나요? 최근 실제 사례 두 가지를 비교해 주세요.",
                "서로 다른 응답을 오류로 취급하지 않고 상황 차이인지 확인합니다.")
        }
        if (item.consistencyPercent < 65 && item.answeredCount >= 4) {
            result += candidate(axis, QuestionEvidenceGap.LOW_CONSISTENCY, 95,
                "최근 ${title}와 관련해 평소와 다르게 행동했던 상황이 있었나요? 그때 주변 상황과 달라진 행동을 설명해 주세요.",
                "응답의 흔들림이 상황 영향인지 추가로 확인합니다.")
        }
        if (item.contextCount >= 2 && item.contextScoreRange >= 12) {
            result += candidate(axis, QuestionEvidenceGap.CROSS_CONTEXT_DIFFERENCE, 90,
                "연애·가족·직장·우정 중 어떤 관계에서 ${title}가 가장 다르게 나타나나요? 상대와 역할, 기대 중 무엇이 달랐나요?",
                "관계별 점수 차이를 구체적인 맥락과 연결합니다.")
        }
        if (item.answeredCount < 4) {
            result += candidate(axis, QuestionEvidenceGap.INSUFFICIENT_RESPONSES, 85,
                "${title}와 관련해 최근 반복해서 나타난 행동은 무엇인가요? 한 가지 구체적인 장면을 떠올려 설명해 주세요.",
                "판단에 필요한 최소한의 추가 사례를 확보합니다.")
        }
        if (!item.hasBehaviorExample) {
            result += candidate(axis, QuestionEvidenceGap.BEHAVIORAL_VALIDATION, 70,
                "${title}와 관련해 최근 실제로 선택하거나 행동했던 일을 하나 떠올려 주세요. 당시 무엇을 했고 결과는 어땠나요?",
                "추상적인 자기평가를 관찰 가능한 경험으로 보완합니다.")
        }
        if (!item.hasMeaningExploration && item.answeredCount >= 4) {
            result += candidate(axis, QuestionEvidenceGap.MOTIVATION_AND_MEANING, 55,
                "그 상황에서 그렇게 선택한 이유는 무엇이었나요? 가장 중요하게 지키고 싶었던 것은 무엇인가요?",
                "행동의 이유와 개인적 의미를 사용자의 설명으로 확인합니다.")
        }
        return result
    }

    private fun candidate(
        axis: String,
        gap: QuestionEvidenceGap,
        priority: Int,
        prompt: String,
        rationale: String
    ) = AdaptiveQuestionCandidate(
        id = "adaptive_${axis.lowercase()}_${gap.name.lowercase()}",
        axisCode = axis,
        gap = gap,
        prompt = prompt,
        rationale = rationale,
        priority = priority
    )
}
