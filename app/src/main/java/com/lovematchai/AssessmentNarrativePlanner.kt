// App page: N/A — ACTIVE 추가 18개 검사 공통 근거 기반 강점 서사 선별
package com.lovematchai

internal enum class AssessmentNarrativeInsightKind { CORE_PATTERN, PERSONAL_RESOURCE }
internal enum class AssessmentNarrativeEvidenceLevel { REPEATED_RESPONSES }

internal data class AssessmentNarrativeInsight(
    val id: String,
    val kind: AssessmentNarrativeInsightKind,
    val title: String,
    val facetIds: List<String>,
    val evidenceQuestionIds: List<String>,
    val evidenceCount: Int,
    val evidenceLevel: AssessmentNarrativeEvidenceLevel,
    val analysisState: String,
    val meanSignal: Double? = null,
    val signalRange: Double? = null
)

internal data class AssessmentNarrativePlan(
    val assessmentId: String,
    val generalInsights: List<AssessmentNarrativeInsight>,
    val safetyReviewQuestionIds: List<String>
)

/** Selects repeated, grounded resource topics for the existing story matcher. */
internal object AssessmentNarrativePlanner {
    private const val MINIMUM_REPEATED_EVIDENCE = 3

    fun plan(
        profile: AssessmentEvidenceProfile,
        patterns: AssessmentPatternAnalysis = AssessmentPatternAnalyzer.analyze(profile),
        strengths: AssessmentStrengthContextAnalysis = AssessmentStrengthContextAnalyzer.analyze(profile, patterns)
    ): AssessmentNarrativePlan {
        val facets = profile.facets.groupBy { it.facetId }
        val insights = mutableListOf<AssessmentNarrativeInsight>()

        patterns.facets.forEach { pattern ->
            if (pattern.scoredEvidenceCount < MINIMUM_REPEATED_EVIDENCE ||
                pattern.meaning == DraftSignalMeaning.PERSONAL_RESOURCE.name
            ) return@forEach
            val facet = facets[pattern.facetId]?.firstOrNull {
                it.meaning == pattern.meaning && it.metric == pattern.metric
            } ?: return@forEach
            val ids = facet.evidence.filter {
                it.interpretedSignal != null && !it.isContextOnly && !it.isSafetySignal
            }.map { it.questionId }.distinct().sorted()
            if (ids.isEmpty()) return@forEach
            insights += AssessmentNarrativeInsight(
                id = "pattern:${pattern.facetId}:${pattern.meaning}:${pattern.metric.name}",
                kind = AssessmentNarrativeInsightKind.CORE_PATTERN,
                title = pattern.facetLabel,
                facetIds = listOf(pattern.facetId),
                evidenceQuestionIds = ids,
                evidenceCount = pattern.scoredEvidenceCount,
                evidenceLevel = AssessmentNarrativeEvidenceLevel.REPEATED_RESPONSES,
                analysisState = pattern.state.name,
                meanSignal = pattern.meanSignal,
                signalRange = pattern.signalRange
            )
        }

        strengths.resourceFindings.forEach { finding ->
            if (finding.scoredEvidenceCount < MINIMUM_REPEATED_EVIDENCE) return@forEach
            if (finding.state !in setOf(
                    AssessmentResourceEvidenceState.RESOURCE_SIGNAL_SUPPORTED,
                    AssessmentResourceEvidenceState.MODERATE_RESOURCE_SIGNAL
                )
            ) return@forEach
            val facet = facets[finding.facetId]?.firstOrNull {
                it.meaning == DraftSignalMeaning.PERSONAL_RESOURCE.name && it.metric == finding.metric
            } ?: return@forEach
            val ids = facet.evidence.filter {
                it.interpretedSignal != null && !it.isContextOnly && !it.isSafetySignal
            }.map { it.questionId }.distinct().sorted()
            if (ids.isEmpty()) return@forEach
            insights += AssessmentNarrativeInsight(
                id = "resource:${finding.facetId}:${finding.metric.name}",
                kind = AssessmentNarrativeInsightKind.PERSONAL_RESOURCE,
                title = finding.facetLabel,
                facetIds = listOf(finding.facetId),
                evidenceQuestionIds = ids,
                evidenceCount = finding.scoredEvidenceCount,
                evidenceLevel = AssessmentNarrativeEvidenceLevel.REPEATED_RESPONSES,
                analysisState = finding.state.name,
                meanSignal = finding.meanSignal,
                signalRange = finding.signalRange
            )
        }

        val ordered = insights.distinctBy { it.id }.sortedWith(
            compareBy<AssessmentNarrativeInsight>({ kindOrder(it.kind) }, { it.title }, { it.id })
        )
        return AssessmentNarrativePlan(
            assessmentId = profile.assessmentId,
            generalInsights = ordered,
            safetyReviewQuestionIds = profile.safetyEvidence.map { it.questionId }.distinct().sorted()
        )
    }

    private fun kindOrder(kind: AssessmentNarrativeInsightKind) = when (kind) {
        AssessmentNarrativeInsightKind.CORE_PATTERN -> 0
        AssessmentNarrativeInsightKind.PERSONAL_RESOURCE -> 1
    }
}
