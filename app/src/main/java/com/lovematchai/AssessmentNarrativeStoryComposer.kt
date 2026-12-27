// App page: N/A — ACTIVE 21개 검사 공통 리포트 이야기 서술 조립 계층
package com.lovematchai

/**
 * Converts a reviewed story match into report prose.
 * A story is an analogy, never a new measurement or a claim about the person.
 */
internal data class AssessmentNarrativeStorySections(
    val storyId: String,
    val generalText: String,
    val professionalText: String
)

internal object AssessmentNarrativeStoryComposer {
    fun compose(
        profile: AssessmentEvidenceProfile,
        matches: List<AssessmentNarrativeStoryMatch>
    ): List<AssessmentNarrativeStorySections> {
        val seenReferenceKinds = mutableSetOf<AssessmentStoryReferenceKind>()
        var benefitDisclaimerAdded = false
        return matches.distinctBy { it.storyId }.take(2).mapIndexedNotNull { index, match ->
            val story = AssessmentNarrativeStoryCatalog.findById(match.storyId) ?: return@mapIndexedNotNull null
            val facet = profile.facets.firstOrNull {
                it.facetId == match.facetId &&
                    it.meaning == DraftSignalMeaning.PERSONAL_RESOURCE.name &&
                    it.metric == match.metric
            } ?: return@mapIndexedNotNull null
            val evidence = facet.evidence.filter { it.questionId in match.evidenceQuestionIds }
                .filter {
                    it.meaning == DraftSignalMeaning.PERSONAL_RESOURCE.name &&
                        it.interpretedSignal != null && !it.isContextOnly && !it.isSafetySignal
                }
            if (evidence.size < 3 || evidence.map { it.questionId }.distinct().size < 3) {
                return@mapIndexedNotNull null
            }

            val activation = story.activationCondition
            val benefit = story.additionalBenefit
            val analogy = story.reference
            val contrastLabels = profile.facets
                .filter {
                    it.facetId in match.contrastFacetIds &&
                        it.meaning == match.contrastMeaning &&
                        it.metric == match.contrastMetric
                }
                .map { it.facetLabel }
                .distinct()
            val generalChallenge = when (match.contrastKind) {
                AssessmentStoryContrastKind.HIGHER_BURDEN_SIGNAL ->
                    contrastLabels.takeIf { it.isNotEmpty() }?.let { higherBurdenGeneralText(it) }
                AssessmentStoryContrastKind.LESS_ESTABLISHED_RESOURCE ->
                    contrastLabels.takeIf { it.isNotEmpty() }?.let {
                        "${it.joinToString("·")}에서는 ${resourceContrastGeneral(match.contrastMetric ?: match.metric)}"
                    }
                AssessmentStoryContrastKind.EMPATHY_DISTRESS_WITH_RECOVERY ->
                    contrastLabels.takeIf { it.isNotEmpty() }?.let {
                        "${it.joinToString("·")}에서 감정적 부담 신호도 함께 나타났어요. 부담을 느끼는 것과 대화 뒤 회복 자원을 활용하는 것은 서로 다른 특성이어서 함께 나타날 수 있어요."
                    }
                null -> null
            }
            val professionalChallenge = when (match.contrastKind) {
                AssessmentStoryContrastKind.HIGHER_BURDEN_SIGNAL ->
                    contrastLabels.takeIf { it.isNotEmpty() }?.let { higherBurdenProfessionalText(it) }
                AssessmentStoryContrastKind.LESS_ESTABLISHED_RESOURCE ->
                    contrastLabels.takeIf { it.isNotEmpty() }?.let {
                        "영역별 차이: ${it.joinToString("·")}에서 ${resourceContrastProfessional(match.contrastMetric ?: match.metric)} 이는 해당 영역에서 자원을 활용하는 정도의 차이이며, 능력이나 개인의 가치를 판정하지 않습니다."
                    }
                AssessmentStoryContrastKind.EMPATHY_DISTRESS_WITH_RECOVERY ->
                    contrastLabels.takeIf { it.isNotEmpty() }?.let {
                        "${it.joinToString("·")}에서는 높은 동의 수준의 정서적 부담 신호 2개가 함께 확인됩니다. 이는 공감 후 정서 회복 자원과는 다른 측정 영역이며, 두 신호의 공존만으로 회복 자원이 부담을 줄였거나 객관적 회복 속도가 빠르다고 단정할 수 없습니다."
                    }
                null -> null
            }
            val general = buildString {
                if (index == 0) {
                    generalChallenge?.let { append("$it ") }
                    append("예를 들어, ${activation}에는 ${facet.facetLabel} 자원이 대응의 실마리가 될 수 있어요. ")
                } else {
                    append("또 하나의 활용 장면은 ${activation}입니다. 이때 ${facet.facetLabel}${objectParticle(facet.facetLabel)} 적절히 활용해 볼 수 있어요. ")
                }
                append(generalApplication(story))
            }
            val professional = buildString {
                if (index == 0) {
                    professionalChallenge?.let { append("$it ") }
                    append("전환 조건: $activation. 근거: ${facet.facetLabel}에서 점수화된 자원 항목 ${evidence.size}개가 이 해석을 뒷받침합니다. 이 조건에서 기대해 볼 수 있는 추가 긍정적 변화의 예시는 다음과 같습니다. $benefit")
                } else {
                    append("다른 적용 장면: $activation. 이때 활용할 수 있는 자원은 ${facet.facetLabel}이며, 점수화된 항목 ${evidence.size}개가 이를 뒷받침합니다. 이 조건에서 기대해 볼 수 있는 추가 긍정적 변화의 예시는 다음과 같습니다. $benefit")
                }
                val referenceLabel = when (story.referenceKind) {
                    AssessmentStoryReferenceKind.PERSON -> "인물 예시로는"
                    AssessmentStoryReferenceKind.SCENE -> "일상 장면의 예로는"
                }
                append(" $referenceLabel ${analogy}${objectParticle(analogy)} 들 수 있습니다.")
                val analogyCaveat = if (seenReferenceKinds.add(story.referenceKind)) {
                    when (story.referenceKind) {
                        AssessmentStoryReferenceKind.PERSON ->
                            "이는 실제 인물의 일화나 개인의 성과를 입증하는 자료가 아니라, 이해를 돕기 위한 비유입니다."
                        AssessmentStoryReferenceKind.SCENE ->
                            "이는 특정 개인의 실제 경험을 재현한 이야기가 아니라, 선택의 조건을 이해하기 위한 장면 비유입니다."
                    }
                } else null
                analogyCaveat?.let { append(" $it") }
                append(" ${story.caution}")
                if (!benefitDisclaimerAdded) {
                    append(" 이는 직접 측정된 결과가 아니라, 해당 자원을 활용할 때 기대할 수 있는 가능성의 예시입니다.")
                    benefitDisclaimerAdded = true
                }
            }
            AssessmentNarrativeStorySections(
                storyId = story.id,
                generalText = general,
                professionalText = professional
            )
        }
    }

    private fun resourceContrastGeneral(metric: EvidenceMetric): String = when (metric) {
                EvidenceMetric.OCCURRENCE_COUNT -> "변화가 나타나는 횟수가 상대적으로 적어요."
        EvidenceMetric.OBSERVATION_COUNT -> "주변에서 변화를 알아차리는 일은 상대적으로 드물어요."
EvidenceMetric.FREQUENCY -> "자원 활용 빈도가 상대적으로 낮아요."
        EvidenceMetric.AGREEMENT -> "자원에 관한 설명과 자신의 모습이 맞닿는 정도가 상대적으로 낮아요."
        EvidenceMetric.IMPACT -> "자원이 일상에 보탬이 되는 정도가 상대적으로 낮아요."
        EvidenceMetric.DURATION -> "자원을 활용하는 기간이 상대적으로 짧아요."
        EvidenceMetric.EXPERIENCE_INTENSITY -> "자원이 도움이 된다고 체감하는 정도가 상대적으로 낮아요."
        EvidenceMetric.QUANTITY -> "자원 활용량이 상대적으로 적어요."
        EvidenceMetric.DIRECTIONAL_PREFERENCE -> "해당 방식에 대한 선호가 상대적으로 약해요."
        EvidenceMetric.ENDORSED_BEHAVIOR -> "자원을 행동으로 옮기는 정도가 상대적으로 낮아요."
    }

    private fun resourceContrastProfessional(metric: EvidenceMetric): String = when (metric) {
                EvidenceMetric.OCCURRENCE_COUNT -> "변화가 나타나는 횟수는 상대적으로 적었습니다."
        EvidenceMetric.OBSERVATION_COUNT -> "주변에서 변화를 알아차리는 일은 상대적으로 드물었습니다."
EvidenceMetric.FREQUENCY -> "자원 활용 빈도는 상대적으로 낮았습니다."
        EvidenceMetric.AGREEMENT -> "자원에 관한 설명과 자신의 모습이 맞닿는 정도는 상대적으로 낮았습니다."
        EvidenceMetric.IMPACT -> "자원이 일상에 보탬이 되는 정도는 상대적으로 낮았습니다."
        EvidenceMetric.DURATION -> "자원을 활용하는 기간은 상대적으로 짧았습니다."
        EvidenceMetric.EXPERIENCE_INTENSITY -> "자원이 도움이 된다고 체감하는 정도는 상대적으로 낮았습니다."
        EvidenceMetric.QUANTITY -> "자원 활용량은 상대적으로 적었습니다."
        EvidenceMetric.DIRECTIONAL_PREFERENCE -> "해당 방식에 대한 선호는 상대적으로 약했습니다."
        EvidenceMetric.ENDORSED_BEHAVIOR -> "자원을 행동으로 옮기는 정도는 상대적으로 낮았습니다."
    }

    /**
     * Concrete, optional applications for the nine reviewed resource mappings.
     * These are suggested actions, not descriptions of measured past events or
     * guarantees of future outcomes. The professional section handles evidence
     * quantity, limitations and the separate illustrative benefit.
     */
    private fun generalApplication(story: AssessmentNarrativeStory): String = when (story.id) {
        "self-acceptance" -> "기대와 다른 결과를 마주한다면 바꿀 수 있는 행동과 나라는 사람의 가치를 따로 생각해 보세요. 실수 하나가 자기 가치 전체로 번지는 일을 줄이는 데 도움이 될 수 있어요."
        "self-trust" -> "처음부터 정답을 알아야 하는 과제라고 생각하기보다, 시도해 볼 첫 단계 하나를 정하고 그 결과를 보고 다음 단계를 선택해 보세요. 결정을 시작하기 쉬워지고 작은 성공 경험을 쌓을 수 있어요."
        "self-kindness" -> "실수한 날에는 자신을 비난하는 대신 수정할 행동 하나와 다시 시도할 기회를 떠올려 보세요. 자책에 머무는 시간을 줄이고 다음 시도를 준비하기 쉬워질 수 있어요."
        "inner-standard" -> "서로 다른 평가를 받았을 때 확인할 수 있는 피드백 하나를 고르고, 내 기준에서 받아들일 부분을 따로 판단해 보세요. 외부 평가에 휩쓸리지 않으면서 필요한 배움은 가져올 수 있어요."
        "recovery-rhythm" -> "요구가 몰리는 날에는 해야 할 일 사이에 잠시 쉬는 구간을 두거나, 다른 사람에게 도움을 요청할 수 있는 일부터 살펴보세요. 회복할 여지를 확보해 다음 일을 이어가기 쉬워질 수 있어요."
        "emotion-noticing" -> "마음이 달라졌다고 느낄 때 잠시 멈추고 몸의 긴장이나 필요한 것이 무엇인지 살펴보는 방법을 시도해 보세요. 감정이 커지기 전에 상태를 알아차리고 대응할 여지가 생길 수 있어요."
        "emotion-labeling" -> "말로 표현하기 어려운 순간에는 '지금 느끼는 감정'과 '상대에게 전하고 싶은 요청'을 나누어 짧게 메모해 보세요. 막연한 불편함을 상대에게 전달할 수 있는 구체적인 말로 바꾸는 데 도움이 될 수 있어요."
        "perspective-taking" -> "의견이 엇갈린 대화에서는 상대의 이유를 먼저 물어보고 내 생각도 설명한 다음, 서로 동의할 수 있는 부분을 찾아보세요. 대립을 줄이고 함께 선택할 수 있는 방법을 넓힐 수 있어요."
        "attuned-support" -> "힘들어하는 사람이 있다면 바로 해결책을 말하기 전에 지금은 이야기를 들어주는 편이 좋은지, 함께 해결책을 찾고 싶은지 물어볼 수 있어요. 상대에게 맞는 지원을 골라 성급한 해결책보다 필요한 도움을 건넬 수 있어요."
        "empathy-recovery" -> "감정적으로 무거운 대화가 끝난 뒤 잠시 자신의 상태를 확인하고, 기록·휴식·산책처럼 자신에게 맞는 회복 방법을 선택해 보세요. 감정을 외면하지 않으면서도 다음 일상으로 돌아갈 여지를 만드는 데 도움이 될 수 있어요."
        "empathy-boundary" -> "상대가 원하는 도움을 먼저 확인하고, 내가 지속해서 맡을 수 있는 시간과 에너지의 범위도 함께 전해 보세요. 상대의 선택을 존중하면서도 지원을 무리 없이 이어갈 여지를 만들 수 있어요."
        else -> "${story.reference}${objectParticle(story.reference)} 떠올려 볼 수 있어요."
    }

    private fun higherBurdenGeneralText(labels: List<String>): String {
        val hasAccumulatedBurden = "요구와 부담의 누적" in labels
        val hasDailyImpact = "일상 기능과 긴장의 영향" in labels
        return when {
            hasAccumulatedBurden && hasDailyImpact ->
                "${labels.joinToString("·")}에서 부담이 쌓이거나 일상에 영향을 준 경험도 자주 나타났어요."
            hasAccumulatedBurden ->
                "요구와 부담의 누적에서 부담이 쌓이는 경험도 자주 나타났어요."
            hasDailyImpact ->
                "일상 기능과 긴장의 영향에서 일상에 영향을 받은 경험도 자주 나타났어요."
            else -> "${labels.joinToString("·")}에서 부담 관련 경험도 자주 나타났어요."
        }
    }

    private fun higherBurdenProfessionalText(labels: List<String>): String {
        val hasAccumulatedBurden = "요구와 부담의 누적" in labels
        val hasDailyImpact = "일상 기능과 긴장의 영향" in labels
        val observation = when {
            hasAccumulatedBurden && hasDailyImpact ->
                "${labels.joinToString("·")}에서는 부담 누적과 일상 기능의 제약이 상대적으로 두드러집니다."
            hasAccumulatedBurden ->
                "요구와 부담의 누적에서는 부담 신호가 상대적으로 두드러집니다."
            hasDailyImpact ->
                "일상 기능과 긴장의 영향에서는 일상 기능 영향 신호가 상대적으로 두드러집니다."
            else -> "${labels.joinToString("·")}에서는 부담 관련 신호가 상대적으로 두드러집니다."
        }
        return "$observation 회복 자원이 이러한 부담을 일으키거나 줄였다는 인과관계를 단정할 근거는 없으므로 두 영역은 별개의 특성으로 이해해야 합니다."
    }

    private fun objectParticle(phrase: String): String {
        val last = phrase.lastOrNull() ?: return "를"
        val code = last.code
        return if (code in 0xAC00..0xD7A3 && (code - 0xAC00) % 28 != 0) "을" else "를"
    }
}
