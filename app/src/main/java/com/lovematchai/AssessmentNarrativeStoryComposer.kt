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
    ): List<AssessmentNarrativeStorySections> = matches.mapNotNull { match ->
        val story = AssessmentNarrativeStoryCatalog.findById(match.storyId) ?: return@mapNotNull null
        val facet = profile.facets.firstOrNull {
            it.facetId == match.facetId &&
                it.meaning == DraftSignalMeaning.PERSONAL_RESOURCE.name
        } ?: return@mapNotNull null
        val evidence = facet.evidence.filter { it.questionId in match.evidenceQuestionIds }
            .filter {
                it.meaning == DraftSignalMeaning.PERSONAL_RESOURCE.name &&
                    it.interpretedSignal != null && !it.isContextOnly && !it.isSafetySignal
            }
        if (evidence.size < 3 || evidence.map { it.questionId }.distinct().size < 3) {
            return@mapNotNull null
        }

        val difficulty = story.difficulty
        val activation = story.activationCondition
        val benefit = story.additionalBenefit
        val analogy = story.reference
        AssessmentNarrativeStorySections(
            storyId = story.id,
            generalText = "${difficulty}에서는 이 특성이 부담으로 이어질 수 있어요. 하지만 $activation, 이미 확인된 ${facet.facetLabel} 자원을 함께 활용하면 대응 방식이 달라집니다. 그러면 $benefit 예를 들어, $analogy 같은 장면을 떠올릴 수 있어요.",
            professionalText = "전환 조건: $activation. 근거: ${facet.facetLabel}의 자원 응답 ${evidence.size}개가 확인됐습니다. 이 조건에서 기대할 수 있는 추가 이점은 $benefit 사례 비유는 ${analogy}이며, 실제 인물의 일화나 개인의 성과를 입증하는 자료는 아닙니다. ${story.caution}"
        )
    }.distinctBy { it.storyId }.take(2)
}
