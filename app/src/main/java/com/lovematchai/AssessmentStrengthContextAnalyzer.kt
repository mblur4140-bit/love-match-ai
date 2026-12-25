// App page: N/A — ACTIVE 21개 검사 공통 자원·선호 근거 분석
package com.lovematchai

internal enum class AssessmentResourceEvidenceState {
    INSUFFICIENT_EVIDENCE,
    LIMITED_RESOURCE_SIGNAL,
    LIMITED_MIXED_RESOURCE_SIGNAL,
    RESOURCE_SIGNAL_SUPPORTED,
    MIXED_RESOURCE_SIGNAL,
    MODERATE_RESOURCE_SIGNAL,
    RESOURCE_SIGNAL_NOT_ESTABLISHED
}

internal data class AssessmentResourceFinding(
    val facetId: String,
    val facetLabel: String,
    val metric: EvidenceMetric,
    val state: AssessmentResourceEvidenceState,
    val scoredEvidenceCount: Int,
    val meanSignal: Double?,
    val signalRange: Double?
)

internal data class AssessmentPreferenceFinding(
    val facetId: String,
    val facetLabel: String,
    val direction: AssessmentSignalBand,
    val meanSignal: Double?,
    val scoredEvidenceCount: Int
)

internal data class AssessmentStrengthContextAnalysis(
    val resourceFindings: List<AssessmentResourceFinding>,
    val preferenceFindings: List<AssessmentPreferenceFinding>
)

/**
 * Only explicitly classified PERSONAL_RESOURCE evidence can support a resource
 * finding. Symptom and safety signals are never converted into strengths.
 * Preference profiles are described separately from demonstrated resources.
 */
internal object AssessmentStrengthContextAnalyzer {
    private const val MINIMUM_RESOURCE_EVIDENCE = 3

    fun analyze(
        profile: AssessmentEvidenceProfile,
        patterns: AssessmentPatternAnalysis = AssessmentPatternAnalyzer.analyze(profile)
    ): AssessmentStrengthContextAnalysis {
        val patternByKey = patterns.facets.associateBy {
            Triple(it.facetId, it.meaning, it.metric)
        }
        val resources = profile.facets
            .filter { it.meaning == DraftSignalMeaning.PERSONAL_RESOURCE.name }
            .map { facet ->
                val pattern = patternByKey[Triple(facet.facetId, facet.meaning, facet.metric)]
                val count = pattern?.scoredEvidenceCount ?: facet.scoredResponses
                val mean = pattern?.meanSignal ?: facet.meanSignal
                val range = pattern?.signalRange ?: facet.signalRange
                val state = when {
                    count == 0 -> AssessmentResourceEvidenceState.INSUFFICIENT_EVIDENCE
                    count < MINIMUM_RESOURCE_EVIDENCE &&
                        (pattern?.state == AssessmentFacetPatternState.LIMITED_OPPOSING_RESPONSES ||
                            pattern?.state == AssessmentFacetPatternState.LIMITED_VARIABLE_RESPONSES) ->
                        AssessmentResourceEvidenceState.LIMITED_MIXED_RESOURCE_SIGNAL
                    count < MINIMUM_RESOURCE_EVIDENCE ->
                        AssessmentResourceEvidenceState.LIMITED_RESOURCE_SIGNAL
                    pattern?.state == AssessmentFacetPatternState.OPPOSING_RESPONSES ||
                        pattern?.state == AssessmentFacetPatternState.VARIABLE_RESPONSES ->
                        AssessmentResourceEvidenceState.MIXED_RESOURCE_SIGNAL
                    mean != null && mean >= 2.5 ->
                        AssessmentResourceEvidenceState.RESOURCE_SIGNAL_SUPPORTED
                    mean != null && mean < 1.5 ->
                        AssessmentResourceEvidenceState.RESOURCE_SIGNAL_NOT_ESTABLISHED
                    else -> AssessmentResourceEvidenceState.MODERATE_RESOURCE_SIGNAL
                }
                AssessmentResourceFinding(
                    facetId = facet.facetId,
                    facetLabel = facet.facetLabel,
                    metric = facet.metric,
                    state = state,
                    scoredEvidenceCount = count,
                    meanSignal = mean,
                    signalRange = range
                )
            }
        val preferences = profile.facets
            .filter { it.metric == EvidenceMetric.DIRECTIONAL_PREFERENCE }
            .map { facet ->
                val pattern = patternByKey[Triple(facet.facetId, facet.meaning, facet.metric)]
                AssessmentPreferenceFinding(
                    facetId = facet.facetId,
                    facetLabel = facet.facetLabel,
                    direction = pattern?.signalBand ?: AssessmentSignalBand.UNAVAILABLE,
                    meanSignal = pattern?.meanSignal ?: facet.meanSignal,
                    scoredEvidenceCount = pattern?.scoredEvidenceCount ?: facet.scoredResponses
                )
            }
        return AssessmentStrengthContextAnalysis(
            resourceFindings = resources,
            preferenceFindings = preferences
        )
    }
}
