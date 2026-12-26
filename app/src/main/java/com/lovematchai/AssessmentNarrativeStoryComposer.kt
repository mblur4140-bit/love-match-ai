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
                    contrastLabels.takeIf { it.isNotEmpty() }?.let {
                        "${it.joinToString("·")}에서 부담이 쌓이거나 일상에 영향을 준 경험도 자주 나타났어요."
                    }
                AssessmentStoryContrastKind.LESS_ESTABLISHED_RESOURCE ->
                    contrastLabels.takeIf { it.isNotEmpty() }?.let {
                        "${it.joinToString("·")}에서는 ${resourceContrastGeneral(match.contrastMetric ?: match.metric)}"
                    }
                null -> null
            }
            val professionalChallenge = when (match.contrastKind) {
                AssessmentStoryContrastKind.HIGHER_BURDEN_SIGNAL ->
                    contrastLabels.takeIf { it.isNotEmpty() }?.let {
                        "동시에 확인된 응답: ${it.joinToString("·")}에서 부담 누적 또는 일상 기능 영향에 해당하는 응답이 높은 빈도로 확인됐습니다. 회복 자원이 부담을 일으켰거나 줄였다는 인과관계는 이 응답만으로 확인할 수 없습니다."
                    }
                AssessmentStoryContrastKind.LESS_ESTABLISHED_RESOURCE ->
                    contrastLabels.takeIf { it.isNotEmpty() }?.let {
                        "영역별 차이: ${it.joinToString("·")}에서 ${resourceContrastProfessional(match.contrastMetric ?: match.metric)} 이는 해당 영역의 응답 차이이며 능력이나 개인의 가치를 판정하지 않습니다."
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
                    append("전환 조건: $activation. 근거: ${facet.facetLabel}에서 점수화된 자원 응답 ${evidence.size}개가 확인됐습니다. 이 조건에서 기대해 볼 수 있는 추가 긍정적 변화의 예시는 다음과 같습니다. $benefit")
                } else {
                    append("다른 적용 장면: $activation. 이때 활용할 수 있는 자원은 ${facet.facetLabel}이며, 점수화된 응답 ${evidence.size}개가 이를 뒷받침합니다. 이 조건에서 기대해 볼 수 있는 추가 긍정적 변화의 예시는 다음과 같습니다. $benefit")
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
                    append(" 이 긍정적 변화는 이번 응답에서 직접 측정된 결과가 아니라, 해당 자원을 활용했을 때의 가능성을 설명한 예시입니다.")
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
                EvidenceMetric.OCCURRENCE_COUNT -> "변화 시기의 발생 횟수 신호는 이번 응답에서 상대적으로 낮게 나타났어요."
        EvidenceMetric.OBSERVATION_COUNT -> "주변에서 변화를 알아차렸다는 보고 횟수는 이번 응답에서 상대적으로 낮게 나타났어요."
EvidenceMetric.FREQUENCY -> "자원 활용 빈도는 이번 응답에서 상대적으로 낮게 나타났어요."
        EvidenceMetric.AGREEMENT -> "자원에 관한 설명과 자신의 모습이 맞닿는 정도가 이번 검사에서 상대적으로 낮았어요."
        EvidenceMetric.IMPACT -> "자원이 일상에 보탬이 된 정도가 이번 검사에서 상대적으로 낮았어요."
        EvidenceMetric.DURATION -> "자원 활용 기간이 이번 검사에서 상대적으로 짧았어요."
        EvidenceMetric.EXPERIENCE_INTENSITY -> "자원이 도움이 된 체감 강도가 이번 검사에서 상대적으로 낮았어요."
        EvidenceMetric.QUANTITY -> "자원 활용량은 이번 응답에서 상대적으로 낮게 나타났어요."
        EvidenceMetric.DIRECTIONAL_PREFERENCE -> "해당 방식에 대한 선호가 이번 검사에서 상대적으로 약했어요."
        EvidenceMetric.ENDORSED_BEHAVIOR -> "자원을 행동으로 옮긴 정도는 이번 응답에서 상대적으로 낮게 나타났어요."
    }

    private fun resourceContrastProfessional(metric: EvidenceMetric): String = when (metric) {
                EvidenceMetric.OCCURRENCE_COUNT -> "변화 시기의 발생 횟수 응답은 상대적으로 낮은 편이었습니다."
        EvidenceMetric.OBSERVATION_COUNT -> "주변에서 변화를 알아차렸다는 보고 횟수는 상대적으로 낮은 편이었습니다."
EvidenceMetric.FREQUENCY -> "자원 활용 빈도 응답은 상대적으로 낮은 편이었습니다."
        EvidenceMetric.AGREEMENT -> "자원에 관한 설명과 자신의 모습이 맞닿는 정도는 상대적으로 낮은 편이었습니다."
        EvidenceMetric.IMPACT -> "자원이 일상에 보탬이 된 정도에 관한 응답은 상대적으로 낮은 편이었습니다."
        EvidenceMetric.DURATION -> "자원 활용 기간은 상대적으로 짧은 편이었습니다."
        EvidenceMetric.EXPERIENCE_INTENSITY -> "자원이 도움이 된 체감 강도는 상대적으로 낮은 편이었습니다."
        EvidenceMetric.QUANTITY -> "자원 활용량 응답은 상대적으로 낮은 편이었습니다."
        EvidenceMetric.DIRECTIONAL_PREFERENCE -> "해당 방식에 대한 선호 응답은 상대적으로 약한 편이었습니다."
        EvidenceMetric.ENDORSED_BEHAVIOR -> "자원 관련 행동 실행 정도에 관한 응답 수준은 상대적으로 낮은 편이었습니다."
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
        else -> "${story.reference}${objectParticle(story.reference)} 떠올려 볼 수 있어요."
    }

    private fun objectParticle(phrase: String): String {
        val last = phrase.lastOrNull() ?: return "를"
        val code = last.code
        return if (code in 0xAC00..0xD7A3 && (code - 0xAC00) % 28 != 0) "을" else "를"
    }
}
