// App page: 검사 허브·21개 검사 질문·일반/전문 리포트
package com.lovematchai

internal enum class EvidencePolarity { POSITIVE, NEGATIVE, MIXED, UNASSESSED }

internal enum class EvidenceMetric {
    FREQUENCY, AGREEMENT, IMPACT, DURATION, EXPERIENCE_INTENSITY, DIRECTIONAL_PREFERENCE, ENDORSED_BEHAVIOR
}

internal data class AssessmentQuestionTags(
    val assessmentId: String,
    val facetId: String,
    val facetLabel: String,
    val contextTags: Set<String>,
    val polarity: EvidencePolarity,
    val timeframe: String,
    val reportSection: String,
    val evidenceWeight: Double = 1.0
)

internal data class AssessmentChoiceTags(
    val metric: EvidenceMetric,
    val scalePosition: Int?,
    val rawSignal: Int?,
    val signalDirection: String,
    val interpretationNote: String
)

/**
 * Tags preserve what an item and a selected answer can safely tell the report layer.
 * Unknown item polarity is deliberately left UNASSESSED; wording alone is not enough
 * to decide reverse scoring. These tags are metadata, not validated psychometric weights.
 */
internal object AssessmentEvidenceTagger {
    fun forDraft(test: DraftTest, question: DraftQuestion): AssessmentQuestionTags {
        val rule = DraftAssessmentEngine.ruleFor(test, question)
        val polarity = when (rule.polarity) {
            DraftScorePolarity.FORWARD -> EvidencePolarity.POSITIVE
            DraftScorePolarity.REVERSE -> EvidencePolarity.NEGATIVE
            DraftScorePolarity.NONE -> EvidencePolarity.MIXED
        }
        return questionTags(
            assessmentId = "assessment-route-${test.route}",
            domain = question.domain,
            prompt = question.prompt,
            timeframe = test.instructions
        ).copy(polarity = polarity)
    }

    fun forOneStage(test: OneStageTestId, question: OneStageQuestion): AssessmentQuestionTags =
        questionTags(
            assessmentId = "assessment-${test.name.lowercase()}",
            domain = question.domain,
            prompt = question.prompt,
            timeframe = when (test) {
                OneStageTestId.NBTI -> "평소의 선호와 일상 선택"
                OneStageTestId.ADHD -> "최근 생활에서의 주의·실행 경험"
                OneStageTestId.PSYCHOPATHY -> "평소 대인관계와 행동 선택"
            }
        )

    fun polarityLabel(polarity: EvidencePolarity): String = when (polarity) {
        EvidencePolarity.POSITIVE -> "정방향 채점"
        EvidencePolarity.NEGATIVE -> "역방향 채점"
        EvidencePolarity.MIXED -> "맥락·비합산 신호"
        EvidencePolarity.UNASSESSED -> "채점 방향 미평가"
    }

    fun signalDirectionLabel(direction: String): String = when (direction) {
        "forward_scored_for_construct" -> "정방향 채점 신호"
        "reverse_scored_for_construct" -> "역방향 채점 신호"
        "context_only_not_scored" -> "맥락 전용·점수 제외"
        "separate_safety_signal" -> "안전 확인·점수 제외"
        "uncertain_response_not_scored" -> "불확실 응답·점수 제외"
        "unavailable_choice" -> "유효하지 않은 선택"
        "positive_axis_preference" -> "양의 방향 선호 신호"
        "negative_axis_preference" -> "음의 방향 선호 신호"
        "balanced_or_contextual_preference" -> "균형·상황 의존 선호 신호"
        "higher_or_lower_endorsement_signal" -> "자기보고 행동 경험 신호"
        else -> "해석 방향 미분류"
    }

    fun forDraftChoice(test: DraftTest, question: DraftQuestion, choiceIndex: Int): AssessmentChoiceTags {
        val rule = DraftAssessmentEngine.ruleFor(test, question)
        val choice = rule.options.getOrNull(choiceIndex)
        val signalDirection = when {
            choice == null -> "unavailable_choice"
            rule.meaning == DraftSignalMeaning.SAFETY_CHECK -> "separate_safety_signal"
            rule.meaning == DraftSignalMeaning.CONTEXT_ONLY -> "context_only_not_scored"
            choice.score == null -> "uncertain_response_not_scored"
            rule.polarity == DraftScorePolarity.REVERSE -> "reverse_scored_for_construct"
            rule.polarity == DraftScorePolarity.FORWARD -> "forward_scored_for_construct"
            else -> "context_only_not_scored"
        }
        val note = if (choice?.score == null && rule.meaning != DraftSignalMeaning.CONTEXT_ONLY &&
            rule.meaning != DraftSignalMeaning.SAFETY_CHECK) {
            "${rule.interpretation} 선택한 응답은 점수 산출에서 제외합니다."
        } else rule.interpretation
        return AssessmentChoiceTags(
            metric = rule.metric,
            scalePosition = choiceIndex.takeIf { choice != null },
            rawSignal = choice?.score?.takeIf { rule.polarity != DraftScorePolarity.NONE },
            signalDirection = signalDirection,
            interpretationNote = note
        )
    }

    fun forOneStageChoice(test: OneStageTestId, choice: OneStageChoice): AssessmentChoiceTags {
        val isPreference = test == OneStageTestId.NBTI
        return AssessmentChoiceTags(
            metric = if (isPreference) EvidenceMetric.DIRECTIONAL_PREFERENCE else EvidenceMetric.ENDORSED_BEHAVIOR,
            scalePosition = null,
            rawSignal = choice.signal,
            signalDirection = when {
                isPreference && choice.signal > 0 -> "positive_axis_preference"
                isPreference && choice.signal < 0 -> "negative_axis_preference"
                isPreference -> "balanced_or_contextual_preference"
                else -> "higher_or_lower_endorsement_signal"
            },
            interpretationNote = if (isPreference)
                "축의 선호 방향 신호이며 우열이나 고정된 성격을 뜻하지 않습니다."
            else
                "기존 문항의 자기보고 신호입니다. 진단, 위험도 또는 임상적 중증도로 해석하지 않습니다."
        )
    }

    private fun questionTags(
        assessmentId: String,
        domain: String,
        prompt: String,
        timeframe: String
    ): AssessmentQuestionTags {
        val context = linkedSetOf("self_report")
        if (listOf("상대", "타인", "사람", "관계", "대화", "친구", "가족").any(prompt::contains)) {
            context += "interpersonal"
        }
        if (listOf("일상", "생활", "업무", "학교", "출근", "활동", "기능").any(prompt::contains)) {
            context += "daily_function"
        }
        if (listOf("몸", "잠", "수면", "감각", "소리", "빛", "냄새", "촉감").any(prompt::contains)) {
            context += "body_or_sensory"
        }
        if (listOf("어린 시절", "어린시절", "성장 과정", "발달").any(prompt::contains)) {
            context += "developmental_history"
        }
        val explicitSituationCue = listOf("상황", "경우", "만약", "예상하지 못한").any(prompt::contains)
        // Match "때" as a temporal noun (e.g. "어려울 때"), not the causal suffix "때문에".
        val standaloneTimeCue = Regex("(?<![가-힣])때(?!문)").containsMatchIn(prompt) ||
            listOf("그때", "이때", "당시").any(prompt::contains)
        if (explicitSituationCue || standaloneTimeCue) {
            context += "situational_context"
        }
        if (context.size == 1) context += "general_experience"

        return AssessmentQuestionTags(
            assessmentId = assessmentId,
            facetId = domain.trim().lowercase()
                .replace(Regex("[^a-z0-9가-힣]+"), "-").trim('-'),
            facetLabel = domain,
            contextTags = context,
            polarity = EvidencePolarity.UNASSESSED,
            timeframe = timeframe,
            reportSection = domain,
            evidenceWeight = 1.0
        )
    }


}
