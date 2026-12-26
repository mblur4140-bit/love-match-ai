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
            val shape = responseDistributionShape(metric, candidate.signals)
            val observation = generalObservation(
                profile.assessmentId, metric, state, candidate.pattern.signalRange ?: 0.0, shape
            )
            val contextContrast = contextContrast(profile.assessmentId, candidate)
            if (!professional) {
                "${candidate.insight.title}: $observation" +
                    (minorityObservation(profile.assessmentId, metric, candidate.signals, shape)?.let { " $it" } ?: "") +
                    (contextContrast?.generalText?.let { " $it" } ?: "")
            } else {
                val minimumText = String.format(java.util.Locale.US, "%.2f", minimum)
                val maximumText = String.format(java.util.Locale.US, "%.2f", maximum)
                val meanText = String.format(java.util.Locale.US, "%.2f", mean)
                val metricText = metricLabel(metric)
                val distribution = "동일한 측정 기준의 ${candidate.signals.size}개 응답은 ${minimumText}~${maximumText} 범위에 있으며, 평균은 ${meanText}입니다."
                val shapeText = when {
                    metric == EvidenceMetric.DIRECTIONAL_PREFERENCE &&
                        shape == ResponseDistributionShape.POLARIZED ->
                        "음의 방향과 양의 방향 선호가 함께 나타나고 중간 선택은 드문 양끝 집중형입니다."
                    metric == EvidenceMetric.DIRECTIONAL_PREFERENCE &&
                        shape == ResponseDistributionShape.LOWER_CLUSTERED ->
                        "음의 방향 선호 응답이 더 많이 나타난 분포입니다."
                    metric == EvidenceMetric.DIRECTIONAL_PREFERENCE &&
                        shape == ResponseDistributionShape.UPPER_CLUSTERED ->
                        "양의 방향 선호 응답이 더 많이 나타난 분포입니다."
                    else -> when (shape) {
                        ResponseDistributionShape.POLARIZED -> "응답은 낮은 쪽과 높은 쪽에 몰리고 중간 응답은 드문 양끝 집중형입니다."
                        ResponseDistributionShape.CENTERED -> "중간 수준의 응답이 절반 이상을 차지하는 분포입니다."
                        ResponseDistributionShape.LOWER_CLUSTERED -> "응답이 낮은 구간에 상대적으로 많이 모인 분포입니다."
                        ResponseDistributionShape.UPPER_CLUSTERED -> "응답이 높은 구간에 상대적으로 많이 모인 분포입니다."
                        ResponseDistributionShape.MIXED -> "응답은 여러 구간에 나뉘어 분포합니다."
                    }
                }
                val interpretation = when (state) {
                    AssessmentFacetPatternState.OPPOSING_RESPONSES ->
                        "낮은 신호와 높은 신호가 함께 확인되어 평균만으로 문항별 차이를 대표하기 어렵습니다."
                    AssessmentFacetPatternState.CONSISTENT_RESPONSES ->
                        "응답 범위가 좁아 문항별 신호가 비교적 일정하게 모였습니다. 이 일관성은 해당 영역의 측정 문항 안에서 확인된 것이며 다른 생활 장면까지 일반화하지 않습니다."
                    else ->
                        "문항 간 ${metricText} 차이가 확인됩니다. 평균은 중심 경향을 보여 주지만 각 문항의 응답 차이도 함께 살펴야 합니다."
                }
                "${candidate.insight.title}: $distribution $shapeText $interpretation" +
                    (contextContrast?.professionalText?.let { " $it" } ?: "") +
                    " 응답 차이만으로 특정 상황의 원인이나 고정된 특성을 단정하지 않습니다."
            }
        }
    }

    private data class ContextGroupSummary(
        val tag: String,
        val label: String,
        val count: Int,
        val mean: Double
    )

    private data class ContextContrast(
        val lower: ContextGroupSummary,
        val higher: ContextGroupSummary,
        val metric: EvidenceMetric,
        val assessmentId: String
    ) {
        val generalText: String
            get() {
                val (higherDescription, lowerDescription) = when (metric) {
                                        EvidenceMetric.OCCURRENCE_COUNT ->
                        "서로 구분되는 변화 시기가 더 많이 보고됐고" to "보고된 변화 시기는 상대적으로 적었어요"
                    EvidenceMetric.OBSERVATION_COUNT ->
                        "주변에서 변화를 알아차렸다고 언급한 횟수가 더 많았고" to "그런 언급은 상대적으로 적었어요"
                    EvidenceMetric.FREQUENCY ->
                        "이런 경험이 더 자주 나타났고" to "상대적으로 덜 자주 나타났어요"
                    EvidenceMetric.AGREEMENT ->
                        "이 설명에 더 동의하는 반응이 많았고" to "상대적으로 동의가 적은 반응이 많았어요"
                    EvidenceMetric.IMPACT ->
                        "일상에 미치는 영향이 더 크게 느껴졌고" to "상대적으로 덜 크게 느껴졌어요"
                    EvidenceMetric.DURATION ->
                        "경험이 더 오래 이어졌고" to "더 짧게 이어졌어요"
                    EvidenceMetric.EXPERIENCE_INTENSITY ->
                        "경험이 더 강하게 다가왔고" to "상대적으로 덜 강하게 느껴졌어요"
                    EvidenceMetric.QUANTITY ->
                        "술을 마신 날의 음주량이 더 많았고" to "상대적으로 더 적게 마셨어요"
                    EvidenceMetric.DIRECTIONAL_PREFERENCE -> {
                        val higherSide = preferenceSide(higher.mean)
                        val lowerSide = preferenceSide(lower.mean)
                        when {
                            higherSide == "양의 방향" && lowerSide == "양의 방향" ->
                                "같은 방향의 선호가 더 뚜렷했고" to "같은 방향의 선호가 상대적으로 완만했어요"
                            higherSide == "음의 방향" && lowerSide == "음의 방향" ->
                                "같은 방향의 선호가 상대적으로 완만했고" to "같은 방향의 선호가 더 뚜렷했어요"
                            higherSide != "균형" && lowerSide != "균형" ->
                                "한쪽 방향의 선호가 나타났고" to "반대 방향의 선호가 나타났어요"
                            else ->
                                preferenceSideDescription(higherSide, ending = false) to
                                    preferenceSideDescription(lowerSide, ending = true)
                        }
                    }
                    EvidenceMetric.ENDORSED_BEHAVIOR -> if (assessmentId == "assessment-psychopathy") {
                        "해당 행동이나 선택 경향이 더 뚜렷하게 나타났고" to
                            "그 경향은 상대적으로 덜 두드러졌어요"
                    } else {
                        "실행의 어려움이 더 크게 나타났고" to
                            "그 어려움은 상대적으로 덜 두드러졌어요"
                    }
                }
                val intro = if (metric == EvidenceMetric.DIRECTIONAL_PREFERENCE) {
                    "문항이 다룬 장면에 따라 선호 방향과 강도에도 차이가 나타나요."
                } else {
                    "문항이 다룬 장면에 따라 차이도 보여요."
                }
                return "$intro ${higher.label}에서는 $higherDescription, ${lower.label}에서는 $lowerDescription. 이는 문항 주제 사이의 차이이며 실제 상황의 원인이나 모든 행동을 단정하지 않아요."
            }

        private fun preferenceSide(mean: Double): String = when {
            mean > 0.25 -> "양의 방향"
            mean < -0.25 -> "음의 방향"
            else -> "균형"
        }

        private fun preferenceSideDescription(side: String, ending: Boolean): String = when (side) {
            "양의 방향", "음의 방향" ->
                if (ending) "한쪽 방향의 선호가 나타났어요" else "한쪽 방향의 선호가 나타났고"
            else -> if (ending) "양쪽 선택이 균형에 가까웠어요" else "양쪽 선택이 균형에 가까웠고"
        }

        val professionalText: String
            get() {
                val lowerMean = String.format(java.util.Locale.US, "%.2f", lower.mean)
                val higherMean = String.format(java.util.Locale.US, "%.2f", higher.mean)
                val difference = String.format(java.util.Locale.US, "%.2f", higher.mean - lower.mean)
                return "${lower.label}으로 분류된 ${lower.count}개 문항의 평균 응답값은 $lowerMean, ${higher.label}으로 분류된 ${higher.count}개 문항은 ${higherMean}이며 차이는 ${difference}점입니다. 이 비교는 문항에 부여된 맥락 태그를 기준으로 한 것으로, 실제 상황의 원인이나 행동을 직접 입증하지 않습니다."
            }
    }
    private val contextGroupLabels = listOf(
        "interpersonal" to "대인관계 장면",
        "daily_function" to "일상 기능 장면",
        "body_or_sensory" to "몸·감각 경험",
        "developmental_history" to "성장 과정 관련 문항",
        "situational_context" to "상황을 가정한 문항"
    )

    /**
     * Uses context tags only when an item belongs to exactly one explicit context group.
     * Overlapping tags are excluded so the same answer cannot be counted in two scenes.
     */
    private fun contextContrast(assessmentId: String, candidate: Candidate): ContextContrast? {
        val allowedIds = candidate.insight.evidenceQuestionIds.toSet()
        val summaries = candidate.facet.evidence.asSequence()
            .filter {
                it.questionId in allowedIds &&
                    it.meaning == candidate.facet.meaning &&
                    it.metric == candidate.facet.metric &&
                    it.interpretedSignal != null &&
                    !it.isContextOnly &&
                    !it.isSafetySignal
            }
            .distinctBy { it.questionId }
            .mapNotNull { evidence ->
                val matchingGroups = contextGroupLabels.filter { (tag, _) -> tag in evidence.contextTags }
                if (matchingGroups.size != 1) null
                else matchingGroups.single().first to evidence.interpretedSignal!!
            }
            .groupBy({ it.first }, { it.second })
            .mapNotNull { (tag, signals) ->
                if (signals.size < 3) null
                else {
                    val label = contextGroupLabels.single { it.first == tag }.second
                    ContextGroupSummary(tag, label, signals.size, signals.average())
                }
            }
        if (summaries.size < 2) return null
        val lower = summaries.minByOrNull { it.mean } ?: return null
        val higher = summaries.maxByOrNull { it.mean } ?: return null
        val minimumDifference = if (candidate.facet.metric == EvidenceMetric.DIRECTIONAL_PREFERENCE) 0.75 else 1.0
        if (higher.mean - lower.mean < minimumDifference) return null
        return ContextContrast(lower, higher, candidate.facet.metric, assessmentId)
    }

    private enum class ResponseDistributionShape {
        POLARIZED, CENTERED, LOWER_CLUSTERED, UPPER_CLUSTERED, MIXED
    }

    private fun responseDistributionShape(
        metric: EvidenceMetric,
        signals: List<Double>
    ): ResponseDistributionShape {
        if (signals.size < 3) return ResponseDistributionShape.MIXED
        val lowerBoundary = if (metric == EvidenceMetric.DIRECTIONAL_PREFERENCE) -1.0 else 1.0
        val upperBoundary = if (metric == EvidenceMetric.DIRECTIONAL_PREFERENCE) 1.0 else 3.0
        val lower = signals.count { it <= lowerBoundary }
        val upper = signals.count { it >= upperBoundary }
        val middle = signals.size - lower - upper
        val total = signals.size.toDouble()
        return when {
            // A single opposite-end answer is not a second concentration of responses.
            // Require repeated evidence on both sides and a meaningful share of each.
            lower >= 2 && upper >= 2 && lower / total >= 0.25 && upper / total >= 0.25 &&
                (lower + upper) / total >= 0.75 && middle / total <= 0.25 ->
                ResponseDistributionShape.POLARIZED
            middle / total >= 0.5 -> ResponseDistributionShape.CENTERED
            lower / total >= 0.6 -> ResponseDistributionShape.LOWER_CLUSTERED
            upper / total >= 0.6 -> ResponseDistributionShape.UPPER_CLUSTERED
            else -> ResponseDistributionShape.MIXED
        }
    }

    private fun minorityObservation(
        assessmentId: String,
        metric: EvidenceMetric,
        signals: List<Double>,
        shape: ResponseDistributionShape
    ): String? {
        val lowerClustered = shape == ResponseDistributionShape.LOWER_CLUSTERED
        if (!lowerClustered && shape != ResponseDistributionShape.UPPER_CLUSTERED) return null
        val lower = if (metric == EvidenceMetric.DIRECTIONAL_PREFERENCE) -1.0 else 1.0
        val upper = if (metric == EvidenceMetric.DIRECTIONAL_PREFERENCE) 1.0 else 3.0
        val count = signals.count { if (lowerClustered) it >= upper else it <= lower }
        if (count == 0) return null
        val detail = when (metric) {
                        EvidenceMetric.OCCURRENCE_COUNT ->
                if (lowerClustered) "변화 시기가 여러 차례 보고된 모습이" else "변화 시기가 적게 보고된 모습이"
            EvidenceMetric.OBSERVATION_COUNT ->
                if (lowerClustered) "주변에서 변화를 알아차렸다는 언급이 많은 경우가" else "그런 언급이 적은 경우가"
            EvidenceMetric.FREQUENCY ->
                if (lowerClustered) "자주 경험하는 모습이" else "드물게 경험하는 모습이"
            EvidenceMetric.AGREEMENT ->
                if (lowerClustered) "해당 내용에 더 가까운 반응이" else "해당 내용과 거리가 있는 반응이"
            EvidenceMetric.IMPACT ->
                if (lowerClustered) "생활 영향이 큰 모습이" else "생활 영향이 크지 않은 모습이"
            EvidenceMetric.DURATION ->
                if (lowerClustered) "경험이 오래 이어지는 경우가" else "경험이 짧게 이어지는 경우가"
            EvidenceMetric.EXPERIENCE_INTENSITY ->
                if (lowerClustered) "경험을 강하게 느끼는 경우가" else "경험을 강하게 느끼지 않는 경우가"
            EvidenceMetric.QUANTITY ->
                if (lowerClustered) "술을 마신 날의 음주량이 많은 경우가" else "술을 마신 날의 음주량이 적은 경우가"
            EvidenceMetric.DIRECTIONAL_PREFERENCE ->
                "반대 방향의 선호가"
            EvidenceMetric.ENDORSED_BEHAVIOR ->
                if (assessmentId == "assessment-psychopathy") {
                    if (lowerClustered) "해당 선택 경향이 뚜렷한 모습이" else "해당 선택 경향이 약한 모습이"
                } else {
                    if (lowerClustered) "실행 부담이 큰 모습이" else "실행 부담이 적은 모습이"
                }
        }
        return "다만 ${count}개 문항에서는 $detail 나타나요."
    }

    private fun generalObservation(
        assessmentId: String,
        metric: EvidenceMetric,
        state: AssessmentFacetPatternState,
        range: Double,
        shape: ResponseDistributionShape
    ): String {
        // Describe the measured experience first, then let the distribution shape
        // refine it. A generic "low/high answers" sentence hides what the test measures.
        return when (shape) {
            ResponseDistributionShape.POLARIZED -> when (metric) {
                                EvidenceMetric.OCCURRENCE_COUNT ->
                    "변화 시기가 거의 없었다는 응답과 여러 차례 있었다는 응답이 함께 있어요."
                EvidenceMetric.OBSERVATION_COUNT ->
                    "주변에서 변화를 알아차렸다는 언급이 적은 응답과 여러 차례 있었다는 응답이 함께 있어요."
                EvidenceMetric.FREQUENCY ->
                    "거의 나타나지 않는 응답과 자주 나타나는 응답이 함께 있어요. 중간 정도의 빈도 응답은 드물어요."
                EvidenceMetric.AGREEMENT ->
                    "마음에 와닿는 내용과 그렇지 않은 내용이 뚜렷하게 갈려요. 중간 입장은 드물어요."
                EvidenceMetric.IMPACT ->
                    "일상에서 거의 걸림돌이 되지 않는 때와 꽤 큰 영향을 주는 때가 함께 있어요."
                EvidenceMetric.DURATION ->
                    "짧게 지나가는 경험과 오래 이어지는 경험이 함께 보여요."
                EvidenceMetric.EXPERIENCE_INTENSITY ->
                    "가볍게 스치는 경험과 강하게 다가오는 경험이 함께 보여요."
                EvidenceMetric.QUANTITY ->
                    "적은 양을 마신 응답과 많은 양을 마신 응답이 함께 있어요."
                EvidenceMetric.ENDORSED_BEHAVIOR -> if (assessmentId == "assessment-psychopathy") {
                    "낮은 선택 경향과 높은 선택 경향이 함께 나타나며, 중간 응답은 드물어요."
                } else {
                    "익숙하게 해내는 때와 실행이 쉽지 않은 때가 뚜렷하게 갈리고, 중간 정도의 응답은 드물어요."
                }
                EvidenceMetric.DIRECTIONAL_PREFERENCE ->
                    "서로 반대되는 선호가 뚜렷하게 나타나며, 중간 선택은 드문 편이에요."
            }
            ResponseDistributionShape.CENTERED -> when {
                assessmentId == "assessment-psychopathy" && range >= 3.0 ->
                    "중간 수준의 선택 경향 응답이 중심이지만, 일부 문항에서는 차이가 크게 나타나요."
                assessmentId == "assessment-psychopathy" ->
                    "중간 수준의 선택 경향 응답이 중심이에요."
                metric == EvidenceMetric.DIRECTIONAL_PREFERENCE && range >= 3.0 ->
                    "중간 선택이 중심이지만, 일부 질문에서는 선호 방향이 크게 달라져요."
                metric == EvidenceMetric.DIRECTIONAL_PREFERENCE ->
                    "중간 선택이 중심을 이루고 양쪽 선호의 차이는 비교적 완만해요."
                range >= 3.0 -> when (metric) {
                                        EvidenceMetric.OCCURRENCE_COUNT ->
                        "변화 시기의 발생 횟수는 중간 범위가 중심이지만, 문항에 따라 차이가 있어요."
                    EvidenceMetric.OBSERVATION_COUNT ->
                        "주변에서 변화를 알아차렸다고 언급한 횟수는 중간 범위가 중심이지만, 문항에 따라 차이가 있어요."
                    EvidenceMetric.FREQUENCY ->
                        "경험 빈도는 중간 수준이 중심이지만, 일부 문항에서는 발생 빈도가 크게 달라져요."
                    EvidenceMetric.AGREEMENT ->
                        "동의 수준은 중간에 모여 있지만, 일부 문항에서는 받아들이는 정도가 크게 달라져요."
                    EvidenceMetric.IMPACT ->
                        "일상에 미치는 영향은 중간 수준이 중심이지만, 일부 문항에서는 영향의 크기가 크게 달라져요."
                    EvidenceMetric.DURATION ->
                        "경험이 이어지는 시간은 중간 수준이 중심이지만, 일부 문항에서는 지속 시간이 크게 달라져요."
                    EvidenceMetric.EXPERIENCE_INTENSITY ->
                        "체감 강도는 중간 수준이 중심이지만, 일부 문항에서는 강도가 크게 달라져요."
                    EvidenceMetric.QUANTITY ->
                        "술을 마신 날의 음주량은 중간 수준이 중심이지만, 일부 응답에서는 차이가 있어요."
                    EvidenceMetric.ENDORSED_BEHAVIOR ->
                        "실행의 수월함은 중간 수준을 중심으로 나타나지만, 일부 문항에서는 실행의 어려움이 크게 달라져요."
                    EvidenceMetric.DIRECTIONAL_PREFERENCE ->
                        "중간 선택이 중심이지만, 일부 질문에서는 선호 방향이 크게 달라져요."
                }
                else -> "중간 수준의 응답이 중심을 이루고 있어요."
            }
            ResponseDistributionShape.LOWER_CLUSTERED -> when (metric) {
                EvidenceMetric.OCCURRENCE_COUNT -> "변화 시기가 적게 보고됐다는 응답이 더 많아요."
                EvidenceMetric.OBSERVATION_COUNT -> "주변에서 변화를 알아차렸다는 언급이 적은 응답이 더 많아요."
                EvidenceMetric.FREQUENCY -> "이런 경험이 드물게 나타난다는 응답이 더 많아요."
                EvidenceMetric.AGREEMENT -> "이 설명에 쉽게 동의하기 어렵다는 응답이 더 많아요."
                EvidenceMetric.IMPACT -> "일상에 미치는 영향이 크지 않다는 응답이 더 많아요."
                EvidenceMetric.DURATION -> "경험이 비교적 짧게 이어진다는 응답이 더 많아요."
                EvidenceMetric.EXPERIENCE_INTENSITY -> "경험이 강하게 다가오지는 않는다는 응답이 더 많아요."
                EvidenceMetric.QUANTITY -> "술을 마신 날의 음주량이 적다는 응답이 더 많아요."
                EvidenceMetric.ENDORSED_BEHAVIOR -> if (assessmentId == "assessment-psychopathy") {
                    "해당 행동이나 선택 경향은 낮은 쪽 응답이 더 많아요."
                } else {
                    "실행 부담은 낮은 쪽 응답이 더 많아요."
                }
                EvidenceMetric.DIRECTIONAL_PREFERENCE -> "한쪽 방향의 선호가 여러 질문에서 더 자주 나타나요."
            }
            ResponseDistributionShape.UPPER_CLUSTERED -> when (metric) {
                EvidenceMetric.OCCURRENCE_COUNT -> "변화 시기가 여러 차례 보고됐다는 응답이 더 많아요."
                EvidenceMetric.OBSERVATION_COUNT -> "주변에서 변화를 알아차렸다는 언급이 많다는 응답이 더 많아요."
                EvidenceMetric.FREQUENCY -> "이런 경험이 자주 나타난다는 응답이 더 많아요."
                EvidenceMetric.AGREEMENT -> "이 설명이 마음에 와닿는다는 응답이 더 많아요."
                EvidenceMetric.IMPACT -> "일상에 미치는 영향이 크다는 응답이 더 많아요."
                EvidenceMetric.DURATION -> "경험이 오래 이어진다는 응답이 더 많아요."
                EvidenceMetric.EXPERIENCE_INTENSITY -> "경험이 강하게 다가온다는 응답이 더 많아요."
                EvidenceMetric.QUANTITY -> "술을 마신 날의 음주량이 많다는 응답이 더 많아요."
                EvidenceMetric.ENDORSED_BEHAVIOR -> if (assessmentId == "assessment-psychopathy") {
                    "해당 행동이나 선택 경향은 높은 쪽 응답이 더 많아요."
                } else {
                    "해당 행동을 실행하기 어렵다는 응답이 더 많아요."
                }
                EvidenceMetric.DIRECTIONAL_PREFERENCE -> "한쪽 방향의 선호가 여러 질문에서 더 자주 나타나요."
            }
            ResponseDistributionShape.MIXED -> when (metric) {
                                EvidenceMetric.OCCURRENCE_COUNT -> when {
                    state == AssessmentFacetPatternState.CONSISTENT_RESPONSES ->
                        "변화 시기의 발생 횟수는 문항 전반에서 비슷하게 보고돼요."
                    state == AssessmentFacetPatternState.OPPOSING_RESPONSES || range >= 3.0 ->
                        "변화 시기가 거의 없었다는 응답과 여러 차례 있었다는 응답이 함께 있어요."
                    else -> "변화 시기의 발생 횟수는 대체로 비슷하지만, 문항에 따라 차이가 있어요."
                }
                EvidenceMetric.OBSERVATION_COUNT -> when {
                    state == AssessmentFacetPatternState.CONSISTENT_RESPONSES ->
                        "주변에서 변화를 알아차렸다고 언급한 횟수는 문항 전반에서 비슷해요."
                    state == AssessmentFacetPatternState.OPPOSING_RESPONSES || range >= 3.0 ->
                        "주변에서 변화를 알아차렸다는 언급이 적은 응답과 많은 응답이 함께 있어요."
                    else -> "주변에서 변화를 알아차렸다고 언급한 횟수는 대체로 비슷하지만, 문항에 따라 차이가 있어요."
                }
                EvidenceMetric.FREQUENCY -> when {
                    state == AssessmentFacetPatternState.CONSISTENT_RESPONSES ->
                        "이런 경험은 일상에서 비슷한 빈도로 나타나는 편이에요."
                    state == AssessmentFacetPatternState.OPPOSING_RESPONSES || range >= 3.0 ->
                        "거의 나타나지 않는 응답과 자주 나타나는 응답이 함께 있어요."
                    else -> "경험 빈도는 대체로 비슷하지만, 일부 문항에서는 더 자주 나타나요."
                }
                EvidenceMetric.AGREEMENT -> when {
                    state == AssessmentFacetPatternState.CONSISTENT_RESPONSES ->
                        "이 영역에 대한 생각은 대체로 한 방향으로 모여 있어요."
                    state == AssessmentFacetPatternState.OPPOSING_RESPONSES || range >= 3.0 ->
                        "마음에 와닿는 내용과 그렇지 않은 내용이 뚜렷하게 갈려요."
                    else -> "전반적인 생각은 유지되지만, 일부 주제에서는 판단이 달라져요."
                }
                EvidenceMetric.IMPACT -> when {
                    state == AssessmentFacetPatternState.CONSISTENT_RESPONSES ->
                        "일상에 미치는 영향은 전반적으로 비슷한 무게로 느껴져요."
                    state == AssessmentFacetPatternState.OPPOSING_RESPONSES || range >= 3.0 ->
                        "일상에서 거의 걸림돌이 되지 않는 때와 꽤 큰 영향을 주는 때가 함께 있어요."
                    else -> "일상에 미치는 영향은 대체로 비슷하지만, 문항에 따라 무게가 달라졌어요."
                }
                EvidenceMetric.DURATION -> when {
                    state == AssessmentFacetPatternState.CONSISTENT_RESPONSES ->
                        "경험이 이어지는 시간은 대체로 비슷한 편이에요."
                    state == AssessmentFacetPatternState.OPPOSING_RESPONSES || range >= 3.0 ->
                        "짧게 지나가는 경험과 오래 이어지는 경험이 함께 보여요."
                    else -> "경험이 이어지는 시간은 대체로 비슷하지만, 문항에 따라 지속 시간이 달라졌어요."
                }
                EvidenceMetric.EXPERIENCE_INTENSITY -> when {
                    state == AssessmentFacetPatternState.CONSISTENT_RESPONSES ->
                        "경험이 다가오는 강도는 비교적 일정해요."
                    state == AssessmentFacetPatternState.OPPOSING_RESPONSES || range >= 3.0 ->
                        "가볍게 스치는 경험과 강하게 다가오는 경험이 함께 보여요."
                    else -> "경험이 다가오는 강도는 대체로 비슷하지만, 문항에 따라 체감 강도가 달랐어요."
                }
                EvidenceMetric.QUANTITY -> when {
                    state == AssessmentFacetPatternState.CONSISTENT_RESPONSES ->
                        "술을 마신 날의 음주량은 비교적 일정해요."
                    state == AssessmentFacetPatternState.OPPOSING_RESPONSES || range >= 3.0 ->
                        "적은 양을 마신 응답과 많은 양을 마신 응답이 함께 있어요."
                    else -> "술을 마신 날의 음주량은 대체로 비슷하지만, 응답에 따라 차이가 있어요."
                }
                EvidenceMetric.ENDORSED_BEHAVIOR -> when {
                    assessmentId == "assessment-psychopathy" &&
                        state == AssessmentFacetPatternState.CONSISTENT_RESPONSES ->
                        "해당 행동이나 선택 경향은 문항 전반에서 비슷하게 나타나요."
                    assessmentId == "assessment-psychopathy" &&
                        (state == AssessmentFacetPatternState.OPPOSING_RESPONSES || range >= 3.0) ->
                        "문항에 따라 해당 행동이나 선택 경향의 응답 수준이 큰 폭으로 달라져요."
                    assessmentId == "assessment-psychopathy" ->
                        "문항에 따라 해당 행동이나 선택 경향의 응답 수준이 달라져요."
                    assessmentId == "assessment-adhd" &&
                        state == AssessmentFacetPatternState.CONSISTENT_RESPONSES ->
                        "실행 부담은 문항 전반에서 비슷하게 나타나요."
                    assessmentId == "assessment-adhd" &&
                        (state == AssessmentFacetPatternState.OPPOSING_RESPONSES || range >= 3.0) ->
                        "실행 부담이 낮은 쪽 응답과 높은 쪽 응답이 함께 나타나요."
                    assessmentId == "assessment-adhd" ->
                        "실행의 수월함은 대체로 비슷하지만, 문항에 따라 차이가 있어요."
                    state == AssessmentFacetPatternState.CONSISTENT_RESPONSES ->
                        "해당 행동 경험은 문항 전반에서 비슷하게 나타나요."
                    state == AssessmentFacetPatternState.OPPOSING_RESPONSES || range >= 3.0 ->
                        "해당 행동 경험이 낮은 쪽 응답과 높은 쪽 응답이 함께 나타나요."
                    else -> "문항에 따라 해당 행동 경험의 응답 수준이 달라져요."
                }
                EvidenceMetric.DIRECTIONAL_PREFERENCE -> when {
                    state == AssessmentFacetPatternState.CONSISTENT_RESPONSES ->
                        "선호 방향과 그 강도가 비교적 한결같아요."
                    state == AssessmentFacetPatternState.OPPOSING_RESPONSES && range >= 3.0 ->
                        "서로 반대되는 선호가 큰 폭으로 나타나며, 선택의 무게가 뚜렷하게 달라져요."
                    state == AssessmentFacetPatternState.OPPOSING_RESPONSES ->
                        "서로 다른 방향의 선호가 함께 나타나지만, 강도 차이는 비교적 완만해요."
                    range >= 3.0 -> "한쪽 선호 안에서도 선택 강도가 큰 폭으로 달라져요."
                    else -> "선호 방향이 한쪽으로 뚜렷하게 모이지 않고, 문항에 따라 선택의 무게가 달라져요."
                }
            }
        }
    }

    private fun metricLabel(metric: EvidenceMetric): String = when (metric) {
        EvidenceMetric.OCCURRENCE_COUNT -> "발생 횟수"
        EvidenceMetric.OBSERVATION_COUNT -> "주변 관찰 횟수"
        EvidenceMetric.FREQUENCY -> "경험 빈도"
        EvidenceMetric.AGREEMENT -> "동의 정도"
        EvidenceMetric.IMPACT -> "생활 영향"
        EvidenceMetric.DURATION -> "지속 기간"
        EvidenceMetric.EXPERIENCE_INTENSITY -> "경험 강도"
        EvidenceMetric.QUANTITY -> "음주량"
        EvidenceMetric.DIRECTIONAL_PREFERENCE -> "선호 방향"
        EvidenceMetric.ENDORSED_BEHAVIOR -> "행동 경험"
    }
}
