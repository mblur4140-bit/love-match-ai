// App page: 검사 허브·21개 검사 질문·일반/전문 리포트
package com.lovematchai

internal enum class EvidencePolarity { POSITIVE, NEGATIVE, MIXED, UNASSESSED }

internal enum class EvidenceMetric {
    FREQUENCY, OCCURRENCE_COUNT, OBSERVATION_COUNT, AGREEMENT, IMPACT, DURATION, EXPERIENCE_INTENSITY, QUANTITY, DIRECTIONAL_PREFERENCE, ENDORSED_BEHAVIOR
}

internal data class AssessmentQuestionTags(
    val assessmentId: String,
    val facetId: String,
    val facetLabel: String,
    val contextTags: Set<String>,
    val polarity: EvidencePolarity,
    val timeframe: String,
    val reportSection: String,
    val evidenceWeight: Double = 1.0,
    val semanticTags: Set<String> = emptySet()
)

internal data class AssessmentChoiceTags(
    val metric: EvidenceMetric,
    val scalePosition: Int?,
    val rawSignal: Int?,
    val signalDirection: String,
    val interpretationNote: String,
    val semanticTags: Set<String> = emptySet()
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
        ).copy(polarity = polarity, semanticTags = draftSemanticTags(question.id))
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
        ).copy(
            // NBTI uses a bipolar preference axis, not a positive/negative trait score.
            // ADHD and the behavioral-pattern assessment use forward 0–4 endorsement signals.
            polarity = if (test == OneStageTestId.NBTI) {
                EvidencePolarity.UNASSESSED
            } else {
                EvidencePolarity.POSITIVE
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
        "lower_endorsement_signal" -> "낮은 자기보고 행동 신호"
        "higher_endorsement_signal" -> "높은 자기보고 행동 신호"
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
            "${rule.interpretation} 해당 맥락 항목은 점수 산출에서 제외합니다."
        } else rule.interpretation
        return AssessmentChoiceTags(
            metric = rule.metric,
            scalePosition = choiceIndex.takeIf { choice != null },
            rawSignal = choice?.score?.takeIf { rule.polarity != DraftScorePolarity.NONE },
            signalDirection = signalDirection,
            interpretationNote = note,
            semanticTags = forDraft(test, question).semanticTags + responseSemanticTags(rule, choice)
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
                choice.signal <= 0 -> "lower_endorsement_signal"
                else -> "higher_endorsement_signal"
            },
            interpretationNote = if (isPreference)
                "축의 선호 방향 신호이며 우열이나 고정된 성격을 뜻하지 않습니다."
            else
                "기존 문항의 자기보고 신호입니다. 진단, 위험도 또는 임상적 중증도로 해석하지 않습니다."
        )
    }

    private fun draftSemanticTags(questionId: String): Set<String> = when (questionId) {
        "EMP-01", "EMP-03", "EMP-13" -> setOf("empathy.cognitive_perspective")
        "EMP-02", "EMP-14" -> setOf("empathy.cognitive_perspective", "empathy.context_inquiry")
        "EMP-04" -> setOf("empathy.cognitive_perspective", "empathy.perspective_gap")
        "EMP-05", "EMP-15" -> setOf("empathy.emotional_resonance")
        "EMP-06" -> setOf("empathy.compassion_motivation")
        "EMP-07" -> setOf("empathy.emotion_cue_detection")
        "EMP-08" -> setOf("empathy.solution_first_preference")
        "EMP-09", "EMP-10" -> setOf("empathy.emotional_distress")
        "EMP-11", "EMP-19" -> setOf("empathy.support_preference_check")
        "EMP-12", "EMP-20" -> setOf("empathy.boundary_resource")
        "EMP-16" -> setOf("empathy.response_adjustment")
        "EMP-17" -> setOf("empathy.self_other_differentiation")
        "EMP-18" -> setOf("empathy.help_scope_judgment")
        "EMO-01", "EMO-02", "EMO-03", "EMO-04", "EMO-13", "EMO-14" ->
            setOf("emotion.awareness")
        "EMO-05", "EMO-06", "EMO-07", "EMO-08", "EMO-15", "EMO-16" ->
            setOf("emotion.labeling")
        "EMO-09", "EMO-10", "EMO-17", "EMO-18" ->
            setOf("emotion.expression")
        "EMO-11", "EMO-12", "EMO-19", "EMO-20" ->
            setOf("emotion.regulation")
        "ATT-A01", "ATT-A02", "ATT-A03", "ATT-A04", "ATT-A05", "ATT-A06",
        "ATT-A07", "ATT-A08", "ATT-A09", "ATT-A10", "ATT-A11", "ATT-A12" ->
            setOf("attachment.anxiety")
        "ATT-V01", "ATT-V02", "ATT-V03", "ATT-V04", "ATT-V05", "ATT-V06",
        "ATT-V07", "ATT-V08", "ATT-V09", "ATT-V10", "ATT-V11", "ATT-V12" ->
            setOf("attachment.avoidance")
        "EMP-21" -> setOf("empathy.post_empathy_emotion_awareness")
        "EMP-22" -> setOf("empathy.emotion_regulation")
        "EMP-23" -> setOf("empathy.recovery_time_protection")
        "BPD-25" -> setOf("emotion.recovery_resource_context")
        else -> emptySet()
    }

    private fun responseSemanticTags(rule: DraftQuestionRule, choice: DraftAnswerOption?): Set<String> {
        val score = choice?.score ?: return setOf("response.not_scored")
        if (rule.meaning in setOf(DraftSignalMeaning.CONTEXT_ONLY, DraftSignalMeaning.SAFETY_CHECK) ||
            rule.polarity == DraftScorePolarity.NONE
        ) return setOf("response.not_scored")
        val interpreted = if (rule.polarity == DraftScorePolarity.REVERSE) 4 - score else score
        return setOf(when {
            interpreted <= 1 -> "response.low_endorsement"
            interpreted >= 3 -> "response.high_endorsement"
            else -> "response.middle_endorsement"
        })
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
        val standaloneTimeCue = Regex("(?<=\\s)때(?!문)").containsMatchIn(prompt) ||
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


/**
 * Report-only evidence passed to the narrative layer. It never changes scoring.
 */
internal data class AssessmentNarrativeEvidence(
    val domain: String,
    val prompt: String,
    val selectedText: String,
    val score: Double?,
    val meaning: String,
    val metric: EvidenceMetric,
    val contextTags: Set<String>,
    val comparisonGroup: String?,
    val comparisonValue: Double?
)

/**
 * Converts the whole response profile into readable observations.
 * It compares only evidence with the same meaning and metric and avoids
 * treating question wording or tags as a diagnosis or causal explanation.
 */
internal object AssessmentNarrativeEngine {


    fun domainStory(evidence: List<AssessmentNarrativeEvidence>, professional: Boolean): String? {
        val scored = evidence.filter { it.score != null }
            .groupBy { it.meaning to it.metric }
            .values
            .filter { it.size >= 3 }
            .maxByOrNull { group ->
                val values = group.mapNotNull { it.score }
                val spread = (values.maxOrNull() ?: 0.0) - (values.minOrNull() ?: 0.0)
                group.size * 10.0 + spread
            } ?: return null
        val scores = scored.mapNotNull { it.score }
        val range = (scores.maxOrNull() ?: 0.0) - (scores.minOrNull() ?: 0.0)
        // General reports already describe the overall level before this point.
        // Add a second paragraph only when the response spread contributes a
        // genuinely different observation; professional reports retain the numbers.
        if (!professional && range < 1.5) return null
        val meaning = scored.first().meaning
        val minimum = scores.minOrNull() ?: 0.0
        val maximum = scores.maxOrNull() ?: 0.0
        val opposingResponses = if (scored.first().metric == EvidenceMetric.DIRECTIONAL_PREFERENCE) {
            minimum < 0.0 && maximum > 0.0
        } else {
            minimum <= 0.5 && maximum >= 3.5
        }
        val pattern = when {
            meaning == "PERSONAL_RESOURCE" && range >= 3.0 ->
                "필요한 순간에는 이 자원을 자연스럽게 꺼내 쓰지만, 모든 상황에서 같은 힘으로 이어지지는 않아요."
            meaning == "PERSONAL_RESOURCE" && range >= 1.5 ->
                "이 자원은 대체로 활용되고 있어요. 다만 상황에 따라 꺼내 쓰기 쉬운 정도가 달라져요."
            meaning == "PERSONAL_RESOURCE" ->
                "여러 장면에서 이 자원을 비교적 꾸준히 활용하는 모습이 보여요."
            range >= 3.0 -> when (scored.first().metric) {
                EvidenceMetric.FREQUENCY -> "경험이 거의 없는 때와 자주 나타나는 때가 함께 있어요."
                EvidenceMetric.OCCURRENCE_COUNT -> "변화가 드물게 나타난 시기와 여러 차례 반복된 시기가 함께 있어요."
                EvidenceMetric.OBSERVATION_COUNT -> "주변에서 변화를 알아차리는 일이 드문 경우와 여러 차례 포착되는 경우가 함께 있어요."
                EvidenceMetric.AGREEMENT -> "마음이 가는 설명과 그렇지 않은 설명이 뚜렷하게 갈려요."
                EvidenceMetric.IMPACT -> "일상에 미치는 무게가 가벼운 때와 크게 느껴지는 때로 나뉘어요."
                EvidenceMetric.DURATION -> "짧게 지나가는 때와 오래 이어지는 때의 차이가 커요."
                EvidenceMetric.EXPERIENCE_INTENSITY -> "가볍게 스치는 경험과 강하게 다가오는 경험이 함께 보여요."
                EvidenceMetric.QUANTITY -> "술을 마신 날의 음주량이 적은 경우와 많은 경우가 함께 보여요."
                EvidenceMetric.DIRECTIONAL_PREFERENCE -> "선호가 한 방향으로 고정되기보다 상황에 따라 달라져요."
                EvidenceMetric.ENDORSED_BEHAVIOR -> "익숙하게 해내는 때와 실행이 쉽지 않은 때의 차이가 커요."
            }
            range >= 1.5 -> when (scored.first().metric) {
                EvidenceMetric.FREQUENCY -> "대체로 비슷한 빈도로 나타나지만, 상황에 따라 잦아지는 때도 있어요."
                EvidenceMetric.OCCURRENCE_COUNT -> "변화가 나타나는 횟수는 대체로 비슷하지만, 일부 차이가 있어요."
                EvidenceMetric.OBSERVATION_COUNT -> "주변에서 변화를 알아차리는 일은 대체로 비슷하지만, 일부 차이가 있어요."
                EvidenceMetric.AGREEMENT -> "전반적으로 비슷한 설명에 공감하지만, 일부 주제에서는 생각이 달라져요."
                EvidenceMetric.IMPACT -> "생활에 미치는 영향은 대체로 비슷하지만, 상황에 따라 무게가 달라져요."
                EvidenceMetric.DURATION -> "대체로 비슷한 시간 이어지지만, 때로는 길어지거나 짧아져요."
                EvidenceMetric.EXPERIENCE_INTENSITY -> "대체로 비슷한 강도로 다가오지만, 때로는 체감이 달라져요."
                EvidenceMetric.QUANTITY -> "술을 마신 날의 음주량은 대체로 비슷하지만, 세부 주제에 따라 차이가 있어요."
                EvidenceMetric.DIRECTIONAL_PREFERENCE -> "선호의 큰 방향은 유지되지만, 상황에 따라 선택이 달라져요."
                EvidenceMetric.ENDORSED_BEHAVIOR -> "익숙한 행동 방식은 대체로 유지되지만, 상황에 따라 실행 정도가 달라져요."
            }
            else -> when (scored.first().metric) {
                EvidenceMetric.FREQUENCY -> "이런 경험은 여러 장면에서 비슷한 빈도로 나타나요."
                EvidenceMetric.OCCURRENCE_COUNT -> "변화가 나타나는 횟수는 여러 세부 주제에서 비교적 일정해요."
                EvidenceMetric.OBSERVATION_COUNT -> "주변에서 변화를 알아차리는 일은 여러 세부 주제에서 비교적 일정해요."
                EvidenceMetric.AGREEMENT -> "이 설명에 대한 생각은 여러 주제에서 한결같은 편이에요."
                EvidenceMetric.IMPACT -> "생활에 미치는 영향은 여러 장면에서 비교적 일정해요."
                EvidenceMetric.DURATION -> "이 경험이 이어지는 시간은 비교적 일정한 편이에요."
                EvidenceMetric.EXPERIENCE_INTENSITY -> "경험이 다가오는 강도는 비교적 일정한 편이에요."
                EvidenceMetric.QUANTITY -> "술을 마신 날의 음주량은 비교적 일정한 편이에요."
                EvidenceMetric.DIRECTIONAL_PREFERENCE -> "선호 방향이 비교적 한결같아요."
                EvidenceMetric.ENDORSED_BEHAVIOR -> "행동 방식은 여러 장면에서 비교적 꾸준히 이어져요."
            }
        }
        val distributionBase = "같은 기준으로 산출한 점수화 지표 ${scored.size}개는 ${"%.2f".format(minimum)}~${"%.2f".format(maximum)} 범위에 분포하며, 평균은 ${"%.2f".format(scores.average())}입니다."
        val distribution = if (opposingResponses) {
            "$distributionBase 낮은 측정값과 높은 측정값이 함께 있어 평균만으로 하나의 양상으로 묶기 어렵습니다."
        } else distributionBase
        return if (professional) distribution else pattern
    }

    fun profileStory(evidence: List<AssessmentNarrativeEvidence>, professional: Boolean): String? {
        val comparable = evidence.filter { it.comparisonGroup != null && it.comparisonValue != null }
            .groupBy { Triple(it.comparisonGroup, it.meaning, it.metric) }
            .values.mapNotNull { group ->
                val domains = group.groupBy { it.domain }.mapNotNull { (domain, items) ->
                    val values = items.mapNotNull { it.comparisonValue }
                    if (values.size < 3) null else domain to values.average()
                }
                if (domains.size < 2) null else {
                    val low = domains.minByOrNull { it.second }!!
                    val high = domains.maxByOrNull { it.second }!!
                    Triple(low, high, high.second - low.second)
                }
            }
        val contrast = comparable.maxByOrNull { it.third } ?: return null
        if (contrast.third < 0.75 || contrast.first.first == contrast.second.first) return null
        val summary = "영역 간 비교에서 ${contrast.second.first}의 측정 신호는 상대적으로 높고, ${contrast.first.first}는 낮게 나타납니다. 두 영역은 동일한 강도로 작동하기보다 주제에 따라 두드러지는 양상이 다릅니다."
        return if (professional) {
            "같은 측정 기준으로 산출한 두 영역의 평균 차이는 ${"%.2f".format(contrast.third)}점입니다. 이 차이는 측정값 분포의 상대적 위치를 설명하며, 원인이나 기능의 우열을 뜻하지 않습니다."
        } else summary
    }

    private fun dominantScene(evidence: List<AssessmentNarrativeEvidence>): String? {
        val scenes = listOf(
            "interpersonal" to "사람들과 주고받는 장면을 떠올려 보면,",
            "daily_function" to "해야 할 일을 이어 가는 일상의 장면에서는,",
            "body_or_sensory" to "몸의 상태나 주변 자극을 마주하는 장면에서는,",
            "situational_context" to "예상과 조건이 달라지는 순간에는,"
        )
        return scenes.mapNotNull { (tag, label) ->
            val count = evidence.count { tag in it.contextTags }
            if (count >= 3) count to label else null
        }.maxByOrNull { it.first }?.second ?: "일상의 여러 장면을 따라가 보면,"
    }
}
