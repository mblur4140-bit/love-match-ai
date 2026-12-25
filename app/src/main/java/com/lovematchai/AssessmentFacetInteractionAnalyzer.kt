// App page: N/A — ACTIVE 21개 검사 공통 비교 가능 영역 간 상호작용 분석
package com.lovematchai

internal enum class AssessmentFacetInteractionState {
    INSUFFICIENT_EVIDENCE,
    LIMITED_SIMILAR_SIGNAL,
    LIMITED_DIFFERENT_SIGNAL,
    SIMILAR_SIGNAL,
    DIFFERENT_SIGNAL
}

internal data class AssessmentFacetInteraction(
    val comparisonGroup: String,
    val firstFacetId: String,
    val firstFacetLabel: String,
    val secondFacetId: String,
    val secondFacetLabel: String,
    val meaning: String,
    val metric: EvidenceMetric,
    val firstMeanSignal: Double,
    val secondMeanSignal: Double,
    val absoluteDifference: Double,
    val firstEvidenceCount: Int,
    val secondEvidenceCount: Int,
    val state: AssessmentFacetInteractionState
)

internal data class AssessmentFacetInteractionAnalysis(
    val assessmentId: String,
    val interactions: List<AssessmentFacetInteraction>
)

/**
 * Compares facets only when their metadata explicitly assigns the same reviewed
 * construct group, meaning, and metric. A shared metric alone is not proof that
 * two different psychological constructs are comparable.
 *
 * One- and two-response facets remain available as limited signals. They are
 * never upgraded to a confirmed cross-facet pattern.
 */
internal object AssessmentFacetInteractionAnalyzer {
    private const val MINIMUM_PATTERN_EVIDENCE = 3
    private const val DIFFERENCE_THRESHOLD = 1.5

    fun analyze(profile: AssessmentEvidenceProfile): AssessmentFacetInteractionAnalysis {
        val eligible = profile.facets.filter {
            !it.comparisonGroup.isNullOrBlank() &&
                it.meanSignal != null &&
                it.scoredResponses > 0
        }
        val interactions = eligible
            .groupBy { Triple(it.comparisonGroup!!, it.meaning, it.metric) }
            .flatMap { (key, group) ->
                val ordered = group.sortedBy { it.facetId }
                buildList {
                    for (firstIndex in 0 until ordered.size) {
                        for (secondIndex in firstIndex + 1 until ordered.size) {
                            val first = ordered[firstIndex]
                            val second = ordered[secondIndex]
                            val firstMean = first.meanSignal ?: continue
                            val secondMean = second.meanSignal ?: continue
                            val difference = kotlin.math.abs(firstMean - secondMean)
                            val limited = first.scoredResponses < MINIMUM_PATTERN_EVIDENCE ||
                                second.scoredResponses < MINIMUM_PATTERN_EVIDENCE
                            val different = difference >= DIFFERENCE_THRESHOLD
                            val state = when {
                                limited && different -> AssessmentFacetInteractionState.LIMITED_DIFFERENT_SIGNAL
                                limited -> AssessmentFacetInteractionState.LIMITED_SIMILAR_SIGNAL
                                different -> AssessmentFacetInteractionState.DIFFERENT_SIGNAL
                                else -> AssessmentFacetInteractionState.SIMILAR_SIGNAL
                            }
                            add(
                                AssessmentFacetInteraction(
                                    comparisonGroup = key.first,
                                    firstFacetId = first.facetId,
                                    firstFacetLabel = first.facetLabel,
                                    secondFacetId = second.facetId,
                                    secondFacetLabel = second.facetLabel,
                                    meaning = key.second,
                                    metric = key.third,
                                    firstMeanSignal = firstMean,
                                    secondMeanSignal = secondMean,
                                    absoluteDifference = difference,
                                    firstEvidenceCount = first.scoredResponses,
                                    secondEvidenceCount = second.scoredResponses,
                                    state = state
                                )
                            )
                        }
                    }
                }
            }
            .sortedWith(compareBy<AssessmentFacetInteraction>(
                { it.comparisonGroup }, { it.firstFacetId }, { it.secondFacetId }
            ))
        return AssessmentFacetInteractionAnalysis(profile.assessmentId, interactions)
    }
}
