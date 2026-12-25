// App page: N/A — ACTIVE 21개 검사 공통 리포트 서술 계획 계층
package com.lovematchai

internal enum class AssessmentNarrativeInsightKind { CORE_PATTERN, PERSONAL_RESOURCE, CROSS_FACET_INTERACTION, RESPONSE_DISTRIBUTION, LIMITED_EVIDENCE }
internal enum class AssessmentNarrativeEvidenceLevel { SINGLE_RESPONSE, LIMITED_RESPONSES, REPEATED_RESPONSES }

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
    val signalRange: Double? = null,
    val generalEligible: Boolean,
    val professionalEligible: Boolean
)

internal data class AssessmentNarrativePlan(
    val assessmentId: String,
    val generalInsights: List<AssessmentNarrativeInsight>,
    val professionalInsights: List<AssessmentNarrativeInsight>,
    val safetyReviewQuestionIds: List<String>
)

/** Selects grounded topics for later prose generation; does not generate claims or sentences. */
internal object AssessmentNarrativePlanner {
    private const val MINIMUM_REPEATED_EVIDENCE = 3

    fun plan(
        profile: AssessmentEvidenceProfile,
        patterns: AssessmentPatternAnalysis = AssessmentPatternAnalyzer.analyze(profile),
        strengths: AssessmentStrengthContextAnalysis = AssessmentStrengthContextAnalyzer.analyze(profile, patterns),
        interactions: AssessmentFacetInteractionAnalysis = AssessmentFacetInteractionAnalyzer.analyze(profile)
    ): AssessmentNarrativePlan {
        val facets = profile.facets.groupBy { it.facetId }
        val insights = mutableListOf<AssessmentNarrativeInsight>()

        patterns.facets.forEach { pattern ->
            if (pattern.scoredEvidenceCount == 0 || pattern.meaning == DraftSignalMeaning.PERSONAL_RESOURCE.name) return@forEach
            val facet = facets[pattern.facetId]?.firstOrNull {
                it.meaning == pattern.meaning && it.metric == pattern.metric
            } ?: return@forEach
            val ids = facet.evidence.filter {
                it.interpretedSignal != null && !it.isContextOnly && !it.isSafetySignal
            }.map { it.questionId }.distinct().sorted()
            if (ids.isEmpty()) return@forEach
            val repeated = pattern.scoredEvidenceCount >= MINIMUM_REPEATED_EVIDENCE
            if (repeated) {
                insights += AssessmentNarrativeInsight(
                    id = "pattern:${pattern.facetId}:${pattern.meaning}:${pattern.metric.name}",
                    kind = AssessmentNarrativeInsightKind.CORE_PATTERN,
                    title = pattern.facetLabel,
                    facetIds = listOf(pattern.facetId),
                    evidenceQuestionIds = ids,
                    evidenceCount = pattern.scoredEvidenceCount,
                    evidenceLevel = evidenceLevel(pattern.scoredEvidenceCount),
                    analysisState = pattern.state.name,
                    meanSignal = pattern.meanSignal,
                    signalRange = pattern.signalRange,
                    generalEligible = pattern.state != AssessmentFacetPatternState.INSUFFICIENT_EVIDENCE,
                    professionalEligible = false
                )
                insights += AssessmentNarrativeInsight(
                    id = "distribution:${pattern.facetId}:${pattern.meaning}:${pattern.metric.name}",
                    kind = AssessmentNarrativeInsightKind.RESPONSE_DISTRIBUTION,
                    title = pattern.facetLabel,
                    facetIds = listOf(pattern.facetId),
                    evidenceQuestionIds = ids,
                    evidenceCount = pattern.scoredEvidenceCount,
                    evidenceLevel = evidenceLevel(pattern.scoredEvidenceCount),
                    analysisState = pattern.state.name,
                    meanSignal = pattern.meanSignal,
                    signalRange = pattern.signalRange,
                    generalEligible = false,
                    professionalEligible = true
                )
            } else {
                insights += AssessmentNarrativeInsight(
                    id = "pattern:${pattern.facetId}:${pattern.meaning}:${pattern.metric.name}",
                    kind = AssessmentNarrativeInsightKind.LIMITED_EVIDENCE,
                    title = pattern.facetLabel,
                    facetIds = listOf(pattern.facetId),
                    evidenceQuestionIds = ids,
                    evidenceCount = pattern.scoredEvidenceCount,
                    evidenceLevel = evidenceLevel(pattern.scoredEvidenceCount),
                    analysisState = pattern.state.name,
                    meanSignal = pattern.meanSignal,
                    signalRange = pattern.signalRange,
                    generalEligible = false,
                    professionalEligible = true
                )
            }
        }

        strengths.resourceFindings.forEach { finding ->
            if (finding.scoredEvidenceCount == 0) return@forEach
            val facet = facets[finding.facetId]?.firstOrNull {
                it.meaning == DraftSignalMeaning.PERSONAL_RESOURCE.name && it.metric == finding.metric
            } ?: return@forEach
            val ids = facet.evidence.filter {
                it.interpretedSignal != null && !it.isContextOnly && !it.isSafetySignal
            }.map { it.questionId }.distinct().sorted()
            if (ids.isEmpty()) return@forEach
            val confirmed = finding.state == AssessmentResourceEvidenceState.RESOURCE_SIGNAL_SUPPORTED ||
                finding.state == AssessmentResourceEvidenceState.MODERATE_RESOURCE_SIGNAL
            val repeated = finding.scoredEvidenceCount >= MINIMUM_REPEATED_EVIDENCE
            insights += AssessmentNarrativeInsight(
                id = "resource:${finding.facetId}:${finding.metric.name}",
                kind = if (repeated) AssessmentNarrativeInsightKind.PERSONAL_RESOURCE
                    else AssessmentNarrativeInsightKind.LIMITED_EVIDENCE,
                title = finding.facetLabel,
                facetIds = listOf(finding.facetId),
                evidenceQuestionIds = ids,
                evidenceCount = finding.scoredEvidenceCount,
                evidenceLevel = evidenceLevel(finding.scoredEvidenceCount),
                analysisState = finding.state.name,
                meanSignal = finding.meanSignal,
                signalRange = finding.signalRange,
                generalEligible = confirmed && repeated,
                professionalEligible = !repeated
            )
            if (repeated) {
                insights += AssessmentNarrativeInsight(
                    id = "resource-distribution:${finding.facetId}:${finding.metric.name}",
                    kind = AssessmentNarrativeInsightKind.RESPONSE_DISTRIBUTION,
                    title = finding.facetLabel,
                    facetIds = listOf(finding.facetId),
                    evidenceQuestionIds = ids,
                    evidenceCount = finding.scoredEvidenceCount,
                    evidenceLevel = evidenceLevel(finding.scoredEvidenceCount),
                    analysisState = finding.state.name,
                    meanSignal = finding.meanSignal,
                    signalRange = finding.signalRange,
                    generalEligible = false,
                    professionalEligible = true
                )
            }
        }

        interactions.interactions.forEach { interaction ->
            val first = facets[interaction.firstFacetId]?.firstOrNull {
                it.meaning == interaction.meaning && it.metric == interaction.metric
            } ?: return@forEach
            val second = facets[interaction.secondFacetId]?.firstOrNull {
                it.meaning == interaction.meaning && it.metric == interaction.metric
            } ?: return@forEach
            val ids = (first.evidence + second.evidence)
                .filter { it.interpretedSignal != null && !it.isContextOnly && !it.isSafetySignal }
                .map { it.questionId }.distinct().sorted()
            if (ids.isEmpty()) return@forEach
            val repeated = interaction.state == AssessmentFacetInteractionState.SIMILAR_SIGNAL ||
                interaction.state == AssessmentFacetInteractionState.DIFFERENT_SIGNAL
            val count = interaction.firstEvidenceCount + interaction.secondEvidenceCount
            insights += AssessmentNarrativeInsight(
                id = "interaction:${interaction.comparisonGroup}:${interaction.firstFacetId}:${interaction.secondFacetId}",
                kind = if (repeated) AssessmentNarrativeInsightKind.CROSS_FACET_INTERACTION
                    else AssessmentNarrativeInsightKind.LIMITED_EVIDENCE,
                title = "${interaction.firstFacetLabel} · ${interaction.secondFacetLabel}",
                facetIds = listOf(interaction.firstFacetId, interaction.secondFacetId),
                evidenceQuestionIds = ids,
                evidenceCount = count,
                evidenceLevel = if (interaction.firstEvidenceCount < MINIMUM_REPEATED_EVIDENCE ||
                    interaction.secondEvidenceCount < MINIMUM_REPEATED_EVIDENCE)
                    AssessmentNarrativeEvidenceLevel.LIMITED_RESPONSES
                else AssessmentNarrativeEvidenceLevel.REPEATED_RESPONSES,
                analysisState = interaction.state.name,
                generalEligible = false,
                professionalEligible = true
            )
        }

        val ordered = insights.distinctBy { it.id }.sortedWith(
            compareBy<AssessmentNarrativeInsight>({ kindOrder(it.kind) }, { it.title }, { it.id })
        )
        return AssessmentNarrativePlan(
            assessmentId = profile.assessmentId,
            generalInsights = ordered.filter { it.generalEligible },
            professionalInsights = ordered.filter { it.professionalEligible },
            safetyReviewQuestionIds = profile.safetyEvidence.map { it.questionId }.distinct().sorted()
        )
    }

    private fun evidenceLevel(count: Int) = when {
        count == 1 -> AssessmentNarrativeEvidenceLevel.SINGLE_RESPONSE
        count < MINIMUM_REPEATED_EVIDENCE -> AssessmentNarrativeEvidenceLevel.LIMITED_RESPONSES
        else -> AssessmentNarrativeEvidenceLevel.REPEATED_RESPONSES
    }

    private fun kindOrder(kind: AssessmentNarrativeInsightKind) = when (kind) {
        AssessmentNarrativeInsightKind.CORE_PATTERN -> 0
        AssessmentNarrativeInsightKind.PERSONAL_RESOURCE -> 1
        AssessmentNarrativeInsightKind.CROSS_FACET_INTERACTION -> 2
        AssessmentNarrativeInsightKind.RESPONSE_DISTRIBUTION -> 3
        AssessmentNarrativeInsightKind.LIMITED_EVIDENCE -> 4
    }
}
