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
                pattern.meaning in setOf(
                    DraftSignalMeaning.PERSONAL_RESOURCE.name,
                    DraftSignalMeaning.CONTEXT_ONLY.name,
                    DraftSignalMeaning.SAFETY_CHECK.name
                )
            ) return@forEach
            val facet = facets[pattern.facetId]?.firstOrNull {
                it.meaning == pattern.meaning && it.metric == pattern.metric
            } ?: return@forEach
            val ids = facet.evidence.filter {
                it.meaning == pattern.meaning &&
                    it.metric == pattern.metric &&
                    it.interpretedSignal != null &&
                    !it.isContextOnly &&
                    !it.isSafetySignal
            }.map { it.questionId }.distinct().sorted()
            if (ids.size < MINIMUM_REPEATED_EVIDENCE) return@forEach
            insights += AssessmentNarrativeInsight(
                id = "pattern:${pattern.facetId}:${pattern.meaning}:${pattern.metric.name}",
                kind = AssessmentNarrativeInsightKind.CORE_PATTERN,
                title = pattern.facetLabel,
                facetIds = listOf(pattern.facetId),
                evidenceQuestionIds = ids,
                evidenceCount = ids.size,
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

/**
 * Turns repeated response differences into report prose.
 * It never infers why answers differ or converts burden/symptom signals into strengths.
 */
internal object AssessmentNarrativeInsightComposer {
    private data class Candidate(val insight: AssessmentNarrativeInsight, val facet: AssessmentFacetProfile, val pattern: AssessmentFacetPattern, val signals: List<Double>)

    fun compose(profile: AssessmentEvidenceProfile, professional: Boolean): List<String> {
        val plan = AssessmentNarrativePlanner.plan(profile)
        val patterns = AssessmentPatternAnalyzer.analyze(profile).facets.associateBy { Triple(it.facetId, it.meaning, it.metric) }
        val candidates = plan.generalInsights.filter { it.kind == AssessmentNarrativeInsightKind.CORE_PATTERN }.mapNotNull { insight ->
            val allowedIds = insight.evidenceQuestionIds.toSet()
            val facet = profile.facets.singleOrNull {
                it.facetId in insight.facetIds &&
                    it.meaning != DraftSignalMeaning.PERSONAL_RESOURCE.name &&
                    it.evidence.any { evidence -> evidence.questionId in allowedIds }
            } ?: return@mapNotNull null
            val pattern = patterns[Triple(facet.facetId, facet.meaning, facet.metric)] ?: return@mapNotNull null
            if (pattern.state !in setOf(
                    AssessmentFacetPatternState.CONSISTENT_RESPONSES,
                    AssessmentFacetPatternState.VARIABLE_RESPONSES,
                    AssessmentFacetPatternState.OPPOSING_RESPONSES
                )
            ) return@mapNotNull null
            if (!professional && pattern.state == AssessmentFacetPatternState.CONSISTENT_RESPONSES) return@mapNotNull null
            val signals = facet.evidence.filter { it.questionId in allowedIds && it.meaning == facet.meaning && it.metric == facet.metric && it.interpretedSignal != null && !it.isContextOnly && !it.isSafetySignal }.mapNotNull { it.interpretedSignal }
            if (signals.size < 3) return@mapNotNull null
            Candidate(insight, facet, pattern, signals)
        }.sortedByDescending { it.pattern.signalRange ?: 0.0 }.take(if (professional) profile.facets.size else 3)

        return candidates.map { candidate ->
            val metric = candidate.facet.metric
            val state = candidate.pattern.state
            val minimum = candidate.signals.minOrNull() ?: 0.0
            val maximum = candidate.signals.maxOrNull() ?: 0.0
            val mean = candidate.signals.average()
            val observation = generalObservation(metric, state)
            if (!professional) "${candidate.insight.title}: $observation" else {
                val minimumText = String.format(java.util.Locale.US, "%.1f", minimum)
                val maximumText = String.format(java.util.Locale.US, "%.1f", maximum)
                val meanText = String.format(java.util.Locale.US, "%.2f", mean)
                val metricText = metricLabel(metric)
                val distribution = "동일한 측정 기준의 ${candidate.signals.size}개 응답은 ${minimumText}~${maximumText} 범위에 있으며, 평균은 ${meanText}입니다."
                val interpretation = when (state) {
                    AssessmentFacetPatternState.OPPOSING_RESPONSES ->
                        "낮은 신호와 높은 신호가 함께 확인되어 평균만으로 문항별 차이를 대표하기 어렵습니다."
                    AssessmentFacetPatternState.CONSISTENT_RESPONSES ->
                        "응답 범위가 좁아 문항별 신호가 비교적 일정하게 모였습니다. 이 일관성은 해당 영역의 측정 문항 안에서 확인된 것이며 다른 생활 장면까지 일반화하지 않습니다."
                    else ->
                        "문항 간 ${metricText} 차이가 확인됩니다. 평균은 중심 경향을 보여 주지만 각 문항의 응답 차이도 함께 살펴야 합니다."
                }
                "${candidate.insight.title}: $distribution $interpretation 응답 차이만으로 특정 상황의 원인이나 고정된 특성을 단정하지 않습니다."
            }
        }
    }

    private fun generalObservation(metric: EvidenceMetric, state: AssessmentFacetPatternState): String {
        if (metric == EvidenceMetric.DIRECTIONAL_PREFERENCE) return if (state == AssessmentFacetPatternState.OPPOSING_RESPONSES) "서로 다른 방향의 선택이 함께 나타났어요. 한 가지 방식만 늘 편안하다기보다 질문에서 다룬 장면에 따라 선택의 무게가 달라질 수 있어요." else if (state == AssessmentFacetPatternState.CONSISTENT_RESPONSES) "선호의 방향과 강도가 여러 문항에서 비슷하게 나타났어요." else "선호의 방향과 강도가 문항마다 달랐어요. 한쪽 선택으로만 설명하기보다 각 장면에서 편안했던 방식을 함께 보는 편이 정확해요."
        if (state == AssessmentFacetPatternState.CONSISTENT_RESPONSES) return when (metric) {
            EvidenceMetric.FREQUENCY -> "여러 문항에서 비슷한 빈도의 경험이 반복됐어요."
            EvidenceMetric.AGREEMENT -> "여러 설명에 동의하는 정도가 비슷하게 나타났어요."
            EvidenceMetric.IMPACT -> "여러 문항에서 일상에 미치는 영향의 크기가 비슷했어요."
            EvidenceMetric.DURATION -> "경험이 이어지는 기간이 여러 문항에서 비슷하게 나타났어요."
            EvidenceMetric.EXPERIENCE_INTENSITY -> "경험의 강도가 여러 문항에서 비슷하게 나타났어요."
            EvidenceMetric.ENDORSED_BEHAVIOR -> "여러 문항에서 행동 경험을 보고한 정도가 비슷했어요."
            EvidenceMetric.DIRECTIONAL_PREFERENCE -> "선호 방향이 여러 문항에서 비슷하게 나타났어요."
        }
        if (state == AssessmentFacetPatternState.OPPOSING_RESPONSES) return when (metric) {
            EvidenceMetric.FREQUENCY -> "거의 신경 쓰이지 않는 때와 자주 의식되는 때가 함께 나타나요."
            EvidenceMetric.AGREEMENT -> "마음이 가는 설명과 그렇지 않은 설명이 뚜렷하게 갈려요."
            EvidenceMetric.IMPACT -> "일상에 미치는 무게가 가벼운 때와 크게 느껴지는 때로 나뉘어요."
            EvidenceMetric.DURATION -> "짧게 지나가는 경험과 오래 이어지는 경험이 함께 나타나요."
            EvidenceMetric.EXPERIENCE_INTENSITY -> "가볍게 스치는 경험과 강하게 다가오는 경험이 함께 보여요."
            EvidenceMetric.ENDORSED_BEHAVIOR -> "문항에 따라 행동 신호의 높낮이가 뚜렷하게 달라요."
            EvidenceMetric.DIRECTIONAL_PREFERENCE -> "서로 다른 방향의 선택이 함께 나타나요."
        }
        return when (metric) {
            EvidenceMetric.FREQUENCY -> "경험이 나타나는 빈도가 문항마다 달랐어요."
            EvidenceMetric.AGREEMENT -> "설명에 동의하는 정도가 문항마다 달랐어요."
            EvidenceMetric.IMPACT -> "일상에 미치는 영향의 크기가 문항마다 달랐어요."
            EvidenceMetric.DURATION -> "경험이 이어지는 기간이 문항마다 달랐어요."
            EvidenceMetric.EXPERIENCE_INTENSITY -> "경험의 강도가 문항마다 달랐어요."
            EvidenceMetric.ENDORSED_BEHAVIOR -> "행동 경험을 보고한 정도가 문항마다 달랐어요."
            EvidenceMetric.DIRECTIONAL_PREFERENCE -> "선호의 방향이 문항마다 달랐어요."
        }
    }

    private fun metricLabel(metric: EvidenceMetric): String = when (metric) {
        EvidenceMetric.FREQUENCY -> "경험 빈도"
        EvidenceMetric.AGREEMENT -> "동의 정도"
        EvidenceMetric.IMPACT -> "생활 영향"
        EvidenceMetric.DURATION -> "지속 기간"
        EvidenceMetric.EXPERIENCE_INTENSITY -> "경험 강도"
        EvidenceMetric.DIRECTIONAL_PREFERENCE -> "선호 방향"
        EvidenceMetric.ENDORSED_BEHAVIOR -> "행동 경험"
    }
}
