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

            val difficulty = story.difficulty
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
            val challenge = when (match.contrastKind) {
                AssessmentStoryContrastKind.HIGHER_BURDEN_SIGNAL ->
                    contrastLabels.takeIf { it.isNotEmpty() }?.let {
                        "${it.joinToString("·")} 영역에서 반복된 부담 신호가 확인됐어요. ${difficulty}에서는 그 부담이 커질 수 있어요."
                    }
                AssessmentStoryContrastKind.LESS_ESTABLISHED_RESOURCE ->
                    contrastLabels.takeIf { it.isNotEmpty() }?.let {
                        "${it.joinToString("·")} 자원은 아직 충분히 확인되지 않았어요. ${difficulty}에서는 활용할 대응을 찾는 데 시간이 더 필요할 수 있어요."
                    }
                null -> null
            }
            val general = buildString {
                if (index == 0) {
                    challenge?.let { append("$it ") }
                    append("예를 들어, ${activation}에는 ${facet.facetLabel} 자원이 대응의 실마리가 될 수 있어요. 이 자원을 살리면 ${benefit} ${analogy}${objectParticle(analogy)} 떠올려 볼 수 있어요.")
                } else {
                    append("또 하나의 활용 장면은 ${activation}입니다. 이때 ${facet.facetLabel}${objectParticle(facet.facetLabel)} 적절히 꺼내 쓰면 ${benefit} ${analogy}${objectParticle(analogy)} 통해 생각해 볼 수 있어요.")
                }
            }
            val professional = buildString {
                if (index == 0) {
                    challenge?.let { append("함께 확인된 맥락: $it ") }
                    append("전환 조건: $activation. 근거: ${facet.facetLabel}에서 점수화된 자원 응답 ${evidence.size}개가 확인됐습니다. 이 조건에서 기대되는 추가 이점은 다음과 같습니다. $benefit")
                } else {
                    append("다른 적용 장면: $activation. 이때 활용할 수 있는 자원은 ${facet.facetLabel}이며, 점수화된 응답 ${evidence.size}개가 이를 뒷받침합니다. 이 조건에서 기대되는 추가 이점은 다음과 같습니다. $benefit")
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
            }
            AssessmentNarrativeStorySections(
                storyId = story.id,
                generalText = general,
                professionalText = professional
            )
        }
    }

    private fun objectParticle(phrase: String): String {
        val last = phrase.lastOrNull() ?: return "를"
        val code = last.code
        return if (code in 0xAC00..0xD7A3 && (code - 0xAC00) % 28 != 0) "을" else "를"
    }
}
