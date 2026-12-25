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
    val comparisonGroup: String,
    val comparisonValue: Double?
)

/**
 * Converts the whole response profile into readable observations.
 * It compares only evidence with the same meaning and metric and avoids
 * treating question wording or tags as a diagnosis or causal explanation.
 */
internal object AssessmentNarrativeEngine {
    private data class ThemeRule(val keywords: List<String>, val sentence: String)

    private val themes = listOf(
        ThemeRule(listOf("대화", "연락", "상대", "표정", "친구", "가족", "사람들과"),
            "사람들과 주고받는 반응을 살피는 선택도 여러 답변에서 함께 나타나요."),
        ThemeRule(listOf("메모", "순서", "계획", "확인", "준비", "목록", "정리"),
            "눈에 보이는 순서나 단서를 만들어 흐름을 잡는 방식도 중요한 실마리예요."),
        ThemeRule(listOf("혼자", "휴식", "멈추", "쉬", "회복", "진정"),
            "잠시 멈추거나 혼자 정리하는 시간이 선택의 일부로 나타나요."),
        ThemeRule(listOf("소리", "빛", "자극", "환경", "공간", "감각"),
            "주변 환경이 어떻게 구성되는지도 이 경험을 이해하는 데 중요한 조건이에요.")
    )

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
        val scene = dominantScene(scored)
        val contextualContrast = contextContrast(scored)
        val pattern = when {
            range >= 3.0 ->
                "이 주제에서는 선택 폭이 넓게 나타나요. 한 방향으로만 모이지 않고 서로 다른 대응이 함께 보여, 여러 모습을 함께 보는 편이 정확해요."
            range >= 1.5 ->
                "기본적인 방향은 있지만 세부 장면에서는 다른 선택도 보여요. 익숙한 방식이 중심에 있으면서도 상황에 따라 조절할 여지가 있어요."
            else ->
                "서로 다른 장면에서도 선택 방향이 비슷하게 모입니다. 이 영역에서는 비교적 안정된 선택 기준이 드러납니다."
        }
        val theme = themes.mapNotNull { rule ->
            val hits = scored.count { item ->
                val text = item.selectedText.lowercase()
                rule.keywords.any(text::contains)
            }
            rule.sentence.takeIf { hits >= 2 }?.let { hits to it }
        }.maxByOrNull { it.first }?.second.orEmpty()
        val opening = if (scene == null) "" else "$scene "
        val contextDetail = contextualContrast?.let { "$it " }.orEmpty()
        val distribution = "동일한 측정 기준의 점수화 응답 ${scored.size}개는 ${"%.2f".format(scores.minOrNull() ?: 0.0)}~${"%.2f".format(scores.maxOrNull() ?: 0.0)} 범위에 있으며, 평균은 ${"%.2f".format(scores.average())}입니다."
        return if (professional) {
            "$opening$contextDetail$distribution"
        } else {
            "$opening$contextDetail$pattern $theme"
        }.trim()
    }

    fun profileStory(evidence: List<AssessmentNarrativeEvidence>, professional: Boolean): String? {
        val comparable = evidence.filter { it.comparisonValue != null }
            .groupBy { it.comparisonGroup to it.metric }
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
        val summary = "전체 답변을 함께 보면 ${contrast.second.first}에서는 응답 신호가 상대적으로 높고, ${contrast.first.first}에서는 낮게 나타나요. 모든 상황에서 같은 강도로 반응하는 것이 아니라 주제에 따라 두드러지는 모습이 다르다는 점이 이 결과의 특징이에요."
        return if (professional) {
            "동일한 측정 기준을 적용한 두 영역의 평균 차이는 ${"%.2f".format(contrast.third)}점입니다. 이 차이는 응답 분포의 상대적 위치를 설명하며, 원인이나 기능의 우열을 뜻하지 않습니다."
        } else summary
    }

    private fun contextContrast(evidence: List<AssessmentNarrativeEvidence>): String? {
        val buckets = listOf(
            "interpersonal" to "사람들과 주고받는 장면",
            "body_or_sensory" to "몸의 상태나 주변 자극을 마주하는 장면",
            "daily_function" to "해야 할 일을 이어 가는 일상의 장면",
            "situational_context" to "예상과 조건이 달라지는 순간"
        )
        val grouped = evidence.mapNotNull { item ->
            val score = item.score ?: return@mapNotNull null
            val bucket = buckets.firstOrNull { it.first in item.contextTags } ?: return@mapNotNull null
            bucket.second to score
        }.groupBy({ it.first }, { it.second })
            .mapNotNull { (scene, scores) -> if (scores.size >= 2) scene to scores.average() else null }
        if (grouped.size < 2) return null
        val low = grouped.minByOrNull { it.second }!!
        val high = grouped.maxByOrNull { it.second }!!
        if (high.second - low.second < 0.75) return null
        val lowCount = grouped.first { it.first == low.first }.second
        val highCount = grouped.first { it.first == high.first }.second
        return "현재 확인된 응답에서 ${high.first}(${highCount}개)는 상대적으로 높고, ${low.first}(${lowCount}개)는 낮게 나타나요. 장면별 응답 수가 제한적이므로 확정적인 상황 차이라기보다 더 살펴볼 만한 단서로 읽는 것이 정확해요."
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
