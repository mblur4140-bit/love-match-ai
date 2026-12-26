// App page: N/A — ACTIVE 21개 검사 공통 개인 응답 패턴 분석
package com.lovematchai

internal enum class AssessmentFacetPatternState {
    INSUFFICIENT_EVIDENCE,
    SINGLE_RESPONSE,
    LIMITED_CONSISTENT_RESPONSES,
    LIMITED_VARIABLE_RESPONSES,
    LIMITED_OPPOSING_RESPONSES,
    CONSISTENT_RESPONSES,
    VARIABLE_RESPONSES,
    OPPOSING_RESPONSES
}

internal enum class AssessmentSignalBand {
    LOWER_SIGNAL,
    MIDDLE_SIGNAL,
    HIGHER_SIGNAL,
    NEGATIVE_PREFERENCE,
    BALANCED_PREFERENCE,
    POSITIVE_PREFERENCE,
    UNAVAILABLE
}

internal data class AssessmentFacetPattern(
    val facetId: String,
    val facetLabel: String,
    val meaning: String,
    val metric: EvidenceMetric,
    val state: AssessmentFacetPatternState,
    val signalBand: AssessmentSignalBand,
    val scoredEvidenceCount: Int,
    val totalQuestionCount: Int,
    val meanSignal: Double?,
    val signalRange: Double?,
    val hasOpposingResponses: Boolean
)

internal data class AssessmentPatternAnalysis(
    val assessmentId: String,
    val facets: List<AssessmentFacetPattern>,
    val totalQuestions: Int,
    val answeredQuestions: Int,
    val answerCoverage: Double
)

/**
 * Describes response consistency and spread without turning spread into a
 * situational explanation. Situation-specific interpretation requires explicit
 * item metadata and is handled by a later analysis layer.
 */
internal object AssessmentPatternAnalyzer {
    private const val MINIMUM_EVIDENCE = 3
    private const val VARIABLE_RANGE = 2.0

    fun analyze(profile: AssessmentEvidenceProfile): AssessmentPatternAnalysis {
        val patterns = profile.facets.map { facet ->
            val signals = if (facet.meaning in setOf(
                    DraftSignalMeaning.CONTEXT_ONLY.name,
                    DraftSignalMeaning.SAFETY_CHECK.name
                )
            ) emptyList()
            else facet.evidence.filter { !it.isContextOnly && !it.isSafetySignal }.mapNotNull { it.interpretedSignal }
            val count = signals.size
            val mean = signals.takeIf { it.isNotEmpty() }?.average()
            val range = signals.takeIf { it.size >= 2 }?.let {
                it.maxOrNull()!! - it.minOrNull()!!
            }
            val opposing = hasOpposingResponses(facet.metric, signals)
            val state = when {
                count == 0 -> AssessmentFacetPatternState.INSUFFICIENT_EVIDENCE
                count == 1 -> AssessmentFacetPatternState.SINGLE_RESPONSE
                count < MINIMUM_EVIDENCE && range != null && range < VARIABLE_RANGE ->
                    AssessmentFacetPatternState.LIMITED_CONSISTENT_RESPONSES
                count < MINIMUM_EVIDENCE && opposing ->
                    AssessmentFacetPatternState.LIMITED_OPPOSING_RESPONSES
                count < MINIMUM_EVIDENCE ->
                    AssessmentFacetPatternState.LIMITED_VARIABLE_RESPONSES
                range == null || range < VARIABLE_RANGE -> AssessmentFacetPatternState.CONSISTENT_RESPONSES
                opposing -> AssessmentFacetPatternState.OPPOSING_RESPONSES
                else -> AssessmentFacetPatternState.VARIABLE_RESPONSES
            }
            AssessmentFacetPattern(
                facetId = facet.facetId,
                facetLabel = facet.facetLabel,
                meaning = facet.meaning,
                metric = facet.metric,
                state = state,
                signalBand = signalBand(facet.metric, mean),
                scoredEvidenceCount = count,
                totalQuestionCount = facet.totalQuestions,
                meanSignal = mean,
                signalRange = range,
                hasOpposingResponses = opposing
            )
        }
        return AssessmentPatternAnalysis(
            assessmentId = profile.assessmentId,
            facets = patterns,
            totalQuestions = profile.totalQuestions,
            answeredQuestions = profile.answeredQuestions,
            answerCoverage = profile.answerCoverage
        )
    }

    private fun hasOpposingResponses(metric: EvidenceMetric, signals: List<Double>): Boolean {
        if (signals.size < 2) return false
        val minimum = signals.minOrNull() ?: return false
        val maximum = signals.maxOrNull() ?: return false
        return if (metric == EvidenceMetric.DIRECTIONAL_PREFERENCE) {
            minimum < 0.0 && maximum > 0.0
        } else {
            minimum <= 0.5 && maximum >= 3.5
        }
    }

    private fun signalBand(metric: EvidenceMetric, mean: Double?): AssessmentSignalBand {
        if (mean == null) return AssessmentSignalBand.UNAVAILABLE
        if (metric == EvidenceMetric.DIRECTIONAL_PREFERENCE) {
            return when {
                mean < -0.25 -> AssessmentSignalBand.NEGATIVE_PREFERENCE
                mean > 0.25 -> AssessmentSignalBand.POSITIVE_PREFERENCE
                else -> AssessmentSignalBand.BALANCED_PREFERENCE
            }
        }
        return when {
            mean < 1.5 -> AssessmentSignalBand.LOWER_SIGNAL
            mean < 2.5 -> AssessmentSignalBand.MIDDLE_SIGNAL
            else -> AssessmentSignalBand.HIGHER_SIGNAL
        }
    }
}
