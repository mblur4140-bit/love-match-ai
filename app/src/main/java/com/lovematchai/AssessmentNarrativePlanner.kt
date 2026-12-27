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

        // The three OneStage reports already state each domain's mean separately.
        // A shared measurement boundary is more useful than repeating the same
        // qualification after every distribution paragraph.
        val oneStageSharedBoundary = if (professional && candidates.size > 1) {
            when (profile.assessmentId) {
                "assessment-nbti" -> "분포 해석 범위: 각 선호 축의 값은 선택 경향을 보여 줍니다. 실제 선택이 늘 같거나 관계의 결과를 예측한다는 뜻은 아닙니다."
                "assessment-adhd" -> "분포 해석 범위: 자기보고 실행 경험의 값이 좁게 모여도 실제 행동 전반이 늘 같다는 뜻은 아닙니다. 특정 상황의 원인이나 고정된 특성, 진단을 단정하지 않습니다."
                "assessment-psychopathy" -> "분포 해석 범위: 행동 선택에 관한 자기보고 값으로 실제 행동 전반을 확정하지 않습니다. 특정 상황의 원인이나 고정된 특성, 위험도를 단정하지 않습니다."
                else -> null
            }
        } else null

        val narratives = candidates.map { candidate ->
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
                val ordinalAgreement = profile.assessmentId == "assessment-route-${Theme2Routes.BPD_TEST}" &&
                    metric == EvidenceMetric.AGREEMENT &&
                    candidate.facet.meaning == DraftSignalMeaning.PATTERN_ENDORSEMENT.name
                val ordinalCompositeImpact = profile.assessmentId in setOf("assessment-route-120", "assessment-route-121", "assessment-route-130") &&
                    metric == EvidenceMetric.IMPACT &&
                    candidate.facet.meaning == DraftSignalMeaning.SYMPTOM_EXPERIENCE.name
                val ordinalFrequency = profile.assessmentId in setOf("assessment-route-118", "assessment-route-119", "assessment-route-125", "assessment-route-126", "assessment-route-127", "assessment-route-128", "assessment-route-129") &&
                    metric == EvidenceMetric.FREQUENCY &&
                    candidate.facet.meaning == DraftSignalMeaning.SYMPTOM_EXPERIENCE.name
                val ordinalCategories = ordinalAgreement || ordinalCompositeImpact || ordinalFrequency
                val categoryLabel = when {
                    ordinalAgreement -> "동의"
                    ordinalCompositeImpact -> "복합 영향"
                    else -> "경험 빈도"
                }
                val sortedSignals = candidate.signals.sorted()
                val medianCategory = sortedSignals[(sortedSignals.size - 1) / 2].toInt()
                // Identical values have no width. Report the measured value and
                // count directly instead of restating a zero-width range, mean,
                // cluster, and consistency as four nearly identical sentences.
                if (oneStageSharedBoundary != null && minimum == maximum) {
                    val concise = when (profile.assessmentId) {
                        "assessment-nbti" -> "${candidate.signals.size}개 선호 지표가 모두 ${meanText}에 모였습니다."
                        "assessment-adhd" -> "${candidate.signals.size}개 자기보고 지표가 모두 ${meanText}로 일치합니다."
                        else -> "${candidate.signals.size}개 행동 선택 지표가 모두 ${meanText}입니다."
                    }
                    return@map "${candidate.insight.title}: $concise" +
                        (contextContrast?.professionalText?.let { " $it" } ?: "")
                }
                val distribution = if (ordinalCategories) {
                    "동일한 5단계 ${categoryLabel} 범주에서 ${candidate.signals.size}개 응답은 ${minimum.toInt()}~${maximum.toInt()} 범위에 분포하며, 중앙 응답 범주는 ${medianCategory}입니다."
                } else {
                    "같은 기준으로 산출한 ${candidate.signals.size}개 지표는 ${minimumText}~${maximumText} 범위에 분포하며, 평균은 ${meanText}입니다."
                }
                val shapeText = if (ordinalCategories) when (shape) {
                    ResponseDistributionShape.POLARIZED -> "낮은 ${categoryLabel} 범주와 높은 ${categoryLabel} 범주가 함께 나타나 중간 범주는 드문 분포입니다."
                    ResponseDistributionShape.CENTERED -> "중간 ${categoryLabel} 범주가 절반 이상을 차지하는 분포입니다."
                    ResponseDistributionShape.LOWER_CLUSTERED -> "낮은 ${categoryLabel} 범주에 상대적으로 많이 모인 분포입니다."
                    ResponseDistributionShape.UPPER_CLUSTERED -> "높은 ${categoryLabel} 범주에 상대적으로 많이 모인 분포입니다."
                    ResponseDistributionShape.MIXED -> "응답이 여러 ${categoryLabel} 범주에 나뉘어 분포합니다."
                } else when {
                    metric == EvidenceMetric.DIRECTIONAL_PREFERENCE &&
                        shape == ResponseDistributionShape.POLARIZED ->
                        "음의 방향과 양의 방향 선호가 함께 나타나고 중간 선택은 드문 양끝 집중형입니다."
                    metric == EvidenceMetric.DIRECTIONAL_PREFERENCE &&
                        shape == ResponseDistributionShape.LOWER_CLUSTERED ->
                        "음의 방향 선호가 중심을 이루는 분포입니다."
                    metric == EvidenceMetric.DIRECTIONAL_PREFERENCE &&
                        shape == ResponseDistributionShape.UPPER_CLUSTERED ->
                        "양의 방향 선호가 중심을 이루는 분포입니다."
                    else -> when (shape) {
                        ResponseDistributionShape.POLARIZED -> "측정값은 낮은 구간과 높은 구간에 몰리고 중간 구간은 드문 양끝 집중형입니다."
                        ResponseDistributionShape.CENTERED -> "중간 수준의 값이 절반 이상을 차지하는 분포입니다."
                        ResponseDistributionShape.LOWER_CLUSTERED -> "측정값이 낮은 구간에 상대적으로 많이 모인 분포입니다."
                        ResponseDistributionShape.UPPER_CLUSTERED -> "측정값이 높은 구간에 상대적으로 많이 모인 분포입니다."
                        ResponseDistributionShape.MIXED -> "측정값은 여러 구간에 나뉘어 분포합니다."
                    }
                }
                val interpretation = if (ordinalCategories) {
                    when (state) {
                        AssessmentFacetPatternState.OPPOSING_RESPONSES ->
                            "낮은 범주와 높은 범주가 함께 나타나, 중앙 범주 하나로 세부 양상을 대표하기 어렵습니다."
                        AssessmentFacetPatternState.CONSISTENT_RESPONSES -> when {
                            ordinalAgreement ->
                                "동의 범주가 좁게 모여 제시된 설명 사이의 반응 차이는 크지 않습니다. 실제 행동 전반이 일정하다는 뜻은 아닙니다."
                            ordinalCompositeImpact ->
                                "영향 범주가 좁게 모여 이 영역에서 다룬 생활 부담의 차이는 크지 않습니다. 원인이나 다른 생활 영역까지 같다고 볼 수는 없습니다."
                            else ->
                                "경험 빈도 범주가 좁게 모여 이 영역의 장면 사이에 큰 차이는 없습니다. 다른 시기나 상황까지 같다고 볼 수는 없습니다."
                        }
                        else ->
                            "세부 주제 사이에 ${categoryLabel} 범주 차이가 있습니다. 범주 사이 간격을 동일하게 보지 말고 상황별 차이도 함께 살펴야 합니다."
                    }
                } else when (state) {
                    AssessmentFacetPatternState.OPPOSING_RESPONSES ->
                        "낮은 측정값과 높은 측정값이 함께 나타나 평균만으로 세부 양상의 차이를 대표하기 어렵습니다."
                    AssessmentFacetPatternState.CONSISTENT_RESPONSES -> when (metric) {
                        EvidenceMetric.FREQUENCY ->
                            "경험 빈도 값이 좁은 범위에 모여, 이 영역에서 다룬 장면 사이에 큰 차이는 없습니다. 다른 시기나 상황까지 같다고 볼 수는 없습니다."
                        EvidenceMetric.IMPACT ->
                            "생활 영향 값이 좁은 범위에 모여, 이번 영역 안의 부담 수준은 비교적 고른 편입니다. 원인이나 다른 생활 영역까지 같다고 볼 수는 없습니다."
                        EvidenceMetric.DIRECTIONAL_PREFERENCE ->
                            "선호 방향 값이 좁은 범위에 모여, 이 영역에서 다룬 선택 기준은 비교적 일정합니다. 실제 선택이 늘 같다는 뜻은 아닙니다."
                        EvidenceMetric.ENDORSED_BEHAVIOR ->
                            "행동 경험 값이 좁은 범위에 모여, 이번 영역 안에서 선택 경향은 비교적 일정합니다. 실제 행동 전반이 늘 같다는 뜻은 아닙니다."
                        else ->
                            "측정값이 좁은 범위에 모여, 이번 영역 안에서는 비교적 일정한 양상이 나타납니다. 다른 상황까지 같다고 볼 수는 없습니다."
                    }
                    else ->
                        "세부 주제 사이에 ${metricText} 차이가 있습니다. 평균은 중심 경향을 보여 주므로, 세부 차이도 함께 살펴야 합니다."
                }
                val interpretationLimit = when {
                    ordinalAgreement ->
                        "${candidate.insight.title}의 동의 차이는 진술에 대한 반응을 보여 줄 뿐, 실제 행동이나 성격을 확정하지 않습니다."
                    ordinalCompositeImpact ->
                        "${candidate.insight.title}의 영향 차이는 생활에서 느끼는 부담의 상대적 차이를 보여 주며, 원인이나 임상적 심각도를 판정하지 않습니다."
                    ordinalFrequency ->
                        "${candidate.insight.title}의 빈도 차이는 경험이 나타난 정도를 보여 줄 뿐, 그 원인이나 진단을 설명하지 않습니다."
                    metric == EvidenceMetric.DIRECTIONAL_PREFERENCE ->
                        "${candidate.insight.title}의 선호 방향은 선택 경향을 보여 주며, 실제 행동이나 관계의 결과를 예측하지 않습니다."
                    else ->
                        "${candidate.insight.title}에서 나타난 측정 차이만으로 특정 상황의 원인이나 고정된 특성을 단정할 수 없습니다."
                }
                val facetInterpretation = if (oneStageSharedBoundary != null &&
                    state == AssessmentFacetPatternState.CONSISTENT_RESPONSES
                ) interpretation.substringBefore(" 실제 ") else interpretation
                "${candidate.insight.title}: $distribution $shapeText $facetInterpretation" +
                    (contextContrast?.professionalText?.let { " $it" } ?: "") +
                    (if (oneStageSharedBoundary == null) " $interpretationLimit" else "")
            }
        }
        return narratives + listOfNotNull(
            oneStageSharedBoundary,
            attachmentAxisNarrative(profile, professional),
            emotionSkillGapNarrative(profile, professional),
            autismTraitImpactDivergence(profile, professional),
            reviewedSymptomFrequencyFacetContrast(profile, professional),
            reviewedPanicFrequencyFacetContrast(profile, professional),
            reviewedBurnoutFrequencyFacetContrast(profile, professional),
            reviewedSleepFrequencyFacetContrast(profile, professional),
            reviewedSocialAnxietyImpactFacetContrast(profile, professional),
            reviewedSelfEsteemResourceFacetContrast(profile, professional),
            reviewedTraumaImpactFacetContrast(profile, professional),
            reviewedBorderlineAgreementFacetContrast(profile, professional),
            reviewedOcdImpactFacetContrast(profile, professional),
            reviewedAlcoholFrequencyFacetContrast(profile, professional),
            reviewedEatingFrequencyFacetContrast(profile, professional)
        )
    }

    private data class ReviewedOrdinalFacetSummary(
        val facet: AssessmentFacetProfile,
        val signals: List<Double>,
        val median: Double
    )

    /**
     * Compare only explicitly reviewed facets that share the same meaning, metric,
     * timeframe, and ordered response scale. Use medians, reject polarized facets,
     * require three scored answers per facet, and suppress tied or unclear endpoints.
     */
    private fun reviewedOrdinalFacetEndpoints(
        profile: AssessmentEvidenceProfile,
        assessmentId: String,
        timeframe: String,
        meaning: DraftSignalMeaning,
        metric: EvidenceMetric,
        specs: List<Pair<String, Int>>
    ): Pair<ReviewedOrdinalFacetSummary, ReviewedOrdinalFacetSummary>? {
        if (profile.assessmentId != assessmentId || profile.timeframe != timeframe) return null
        val patterns = AssessmentPatternAnalyzer.analyze(profile).facets
        val summaries = specs.map { (label, expectedQuestions) ->
            val facet = profile.facets.singleOrNull {
                it.facetLabel == label &&
                    it.meaning == meaning.name &&
                    it.metric == metric &&
                    it.totalQuestions == expectedQuestions
            } ?: return null
            val signals = facet.evidence.asSequence()
                .filter {
                    it.meaning == facet.meaning &&
                        it.metric == facet.metric &&
                        it.interpretedSignal != null &&
                        !it.isContextOnly &&
                        !it.isSafetySignal
                }
                .distinctBy { it.questionId }
                .mapNotNull { it.interpretedSignal }
                .toList()
            if (signals.size < 3 || signals.any { it !in 0.0..4.0 || it % 1.0 != 0.0 }) return null
            val pattern = patterns.singleOrNull {
                it.facetId == facet.facetId &&
                    it.meaning == facet.meaning &&
                    it.metric == facet.metric
            } ?: return null
            if (pattern.hasOpposingResponses) return null
            val sorted = signals.sorted()
            ReviewedOrdinalFacetSummary(facet, signals, sorted[(sorted.size - 1) / 2])
        }
        val higher = summaries.maxByOrNull { it.median } ?: return null
        val lower = summaries.minByOrNull { it.median } ?: return null
        if (summaries.count { it.median == higher.median } != 1 ||
            summaries.count { it.median == lower.median } != 1
        ) return null
        if (higher.median - lower.median < 1.0) return null
        return higher to lower
    }

    /**
     * Route 120 uses one shared five-category impact scale across four facets.
     * OCD-13 is a separate duration metric and never enters this comparison.
     */
    private fun reviewedOcdImpactFacetContrast(
        profile: AssessmentEvidenceProfile,
        professional: Boolean
    ): String? {
        val endpoints = reviewedOrdinalFacetEndpoints(
            profile, "assessment-route-120", "최근 한 달 동안의 생활 영향",
            DraftSignalMeaning.SYMPTOM_EXPERIENCE, EvidenceMetric.IMPACT,
            listOf(
                "오염·청결 관련 부담" to 5,
                "책임감·확인 관련 부담" to 5,
                "원치 않는 생각의 침투" to 4,
                "대칭·정돈 관련 부담" to 5
            )
        ) ?: return null
        val (higher, lower) = endpoints
        if (!professional) {
            return "영역별 일상 영향 범주 대비: 최근 한 달 동안 ${higher.facet.facetLabel}의 중앙 응답 범주가 ${lower.facet.facetLabel}보다 한 범주 이상 높게 나타났어요. 이는 네 영역의 상대적 불편·생활 영향 범주 차이이며 강박장애 진단이나 원인을 뜻하지 않아요."
        }
        return "강박 관련 영역의 순서형 영향 프로필: ${higher.facet.facetLabel}의 중앙 응답 범주는 ${higher.median.toInt()}, ${lower.facet.facetLabel}은 ${lower.median.toInt()}입니다. 점수화 근거는 각각 ${higher.signals.size}/${higher.facet.totalQuestions}개와 ${lower.signals.size}/${lower.facet.totalQuestions}개입니다. 네 영역은 동일한 5단계 IMPACT 범주를 사용하고 각 영역에 3개 이상의 유효 응답이 있을 때만 비교합니다. 짝수 개 응답에서는 낮은 쪽 중앙 범주를 사용하며, 범주 간 간격이 같다고 가정하지 않습니다. OCD-13의 하루 시간 부담은 별도 DURATION 지표이므로 이 영향 범주 비교에서 제외합니다. 한 범주 차이는 내부 표시 기준일 뿐 임상 절단점이 아니며, 강박장애 진단·원인·인과를 뜻하지 않습니다."
    }

    /**
     * Route 127 compares only the three facets whose items share the same
     * three-month monthly-frequency categories. Quantity, context, safety, and
     * the next-day event-count items are intentionally excluded.
     */
    private fun reviewedAlcoholFrequencyFacetContrast(
        profile: AssessmentEvidenceProfile,
        professional: Boolean
    ): String? {
        val endpoints = reviewedOrdinalFacetEndpoints(
            profile, "assessment-route-127",
            "최근 3개월 동안의 음주 경험과 최근 12개월의 안전 관련 경험",
            DraftSignalMeaning.SYMPTOM_EXPERIENCE, EvidenceMetric.FREQUENCY,
            listOf(
                "음주 빈도와 양상" to 4,
                "음주 동기와 상황" to 4,
                "조절 경험과 반복 패턴" to 4
            )
        ) ?: return null
        val (higher, lower) = endpoints
        if (!professional) {
            return "음주 경험의 세부 빈도 대비: 최근 3개월 동안 ${higher.facet.facetLabel}의 중앙 빈도 범주가 ${lower.facet.facetLabel}보다 한 범주 이상 높게 나타났어요. 이는 같은 5단계 빈도 범주를 쓰는 세 영역의 상대적 순서이며, 음주량이나 위험도·진단·원인을 뜻하지 않아요."
        }
        return "음주 경험의 순서형 빈도 프로필: ${higher.facet.facetLabel}의 중앙 응답 범주는 ${higher.median.toInt()}, ${lower.facet.facetLabel}은 ${lower.median.toInt()}입니다. 점수화 근거는 각각 ${higher.signals.size}/4개와 ${lower.signals.size}/4개입니다. 세 영역은 최근 3개월의 동일한 5단계 월간 빈도 범주를 사용하며, 각 영역에 3개 이상의 유효 응답이 있고 최고·최저 중앙 범주가 유일하며 한 단계 이상 차이 날 때만 비교합니다. ALC-02의 음주량, ALC-04·ALC-07의 상황·조절 맥락, ALC-11·ALC-20의 발생 횟수, ALC-12의 안전 확인은 이 비교에 합산하지 않습니다. 다음 날 영향 영역은 서로 다른 빈도·발생 횟수 척도가 함께 있어 비교 대상에서 제외했습니다. 이는 검사 내부의 상대적 자기보고 차이이며 음주장애 진단·위험도·원인·인과를 뜻하지 않습니다."
    }

    /**
     * Route 128 compares three symptom-experience facets with the same four-week
     * frequency scale. Body-cue pattern endorsement, personal resources, and
     * the safety item remain separate evidence types.
     */
    private fun reviewedEatingFrequencyFacetContrast(
        profile: AssessmentEvidenceProfile,
        professional: Boolean
    ): String? {
        val endpoints = reviewedOrdinalFacetEndpoints(
            profile, "assessment-route-128", "최근 4주 동안의 식사 리듬·감정·생활 경험",
            DraftSignalMeaning.SYMPTOM_EXPERIENCE, EvidenceMetric.FREQUENCY,
            listOf(
                "감정과 식사의 관계" to 4,
                "외부·사회적 단서의 영향" to 4,
                "제한·조절 경험과 생활 영향" to 4
            )
        ) ?: return null
        val (higher, lower) = endpoints
        if (!professional) {
            return "식사 경험의 세부 빈도 대비: 최근 4주 동안 ${higher.facet.facetLabel}의 중앙 응답 범주가 ${lower.facet.facetLabel}보다 한 범주 이상 높게 나타났어요. 이는 감정·외부 단서·제한 경험 사이의 상대적 차이이며 섭식장애 진단이나 원인을 뜻하지 않아요."
        }
        return "식사 관련 세부 경험의 순서형 빈도 프로필: ${higher.facet.facetLabel}의 중앙 응답 범주는 ${higher.median.toInt()}, ${lower.facet.facetLabel}은 ${lower.median.toInt()}입니다. 점수화 근거는 각각 ${higher.signals.size}/4개와 ${lower.signals.size}/4개입니다. 세 영역은 최근 4주의 동일한 5단계 FREQUENCY 범주를 사용하며, 각 영역에 3개 이상의 유효 응답이 있을 때만 비교합니다. 짝수 개 응답에서는 낮은 쪽 중앙 범주를 사용하고 범주 간 간격이 같다고 가정하지 않습니다. '식사 리듬과 몸의 신호'는 PATTERN_ENDORSEMENT로 별도 해석하며 이 비교에 합산하지 않습니다. ATE-17·ATE-18·ATE-19의 자원 신호와 ATE-16의 안전 확인도 제외합니다. 이는 검사 내부의 상대적 자기보고 차이이며 섭식장애 진단·원인·인과를 뜻하지 않습니다."
    }

    private enum class AttachmentAxisBand { LOW, MIDDLE, HIGH }

    private data class AttachmentAxisEvidence(
        val answered: Int,
        val total: Int,
        val mean: Double,
        val band: AttachmentAxisBand
    )

    /**
     * The attachment check is intentionally interpreted as two reviewed, independent
     * axes. It is not a generic cross-domain comparison or a diagnostic attachment label.
     */
    private fun attachmentAxisNarrative(profile: AssessmentEvidenceProfile, professional: Boolean): String? {
        if (profile.assessmentId != "assessment-route-122") return null
        fun axis(facetId: String): AttachmentAxisEvidence? {
            val facet = profile.facets.singleOrNull {
                it.facetId == facetId &&
                    it.meaning == DraftSignalMeaning.PATTERN_ENDORSEMENT.name &&
                    it.metric == EvidenceMetric.AGREEMENT &&
                    it.totalQuestions == 12
            } ?: return null
            val signals = facet.evidence.filter {
                it.meaning == facet.meaning && it.metric == facet.metric &&
                    it.interpretedSignal != null && !it.isContextOnly && !it.isSafetySignal
            }.mapNotNull { it.interpretedSignal }
            if (signals.size < 6) return null
            val mean = signals.average()
            val band = when {
                mean >= 3.0 -> AttachmentAxisBand.HIGH
                mean <= 1.5 -> AttachmentAxisBand.LOW
                else -> AttachmentAxisBand.MIDDLE
            }
            return AttachmentAxisEvidence(signals.size, facet.totalQuestions, mean, band)
        }

        val anxiety = axis("관계-불안") ?: return null
        val avoidance = axis("친밀감-회피") ?: return null
        if (anxiety.band == AttachmentAxisBand.MIDDLE || avoidance.band == AttachmentAxisBand.MIDDLE) return null
        val interpretation = when (anxiety.band to avoidance.band) {
            AttachmentAxisBand.HIGH to AttachmentAxisBand.HIGH ->
                "가까워지고 싶은 마음과 거리를 두고 싶은 반응이 함께 높게 나타나요. 관계가 멀어질까 확인하고 싶으면서도 감정적으로 깊이 기대는 순간에는 거리를 확보하려는 반응이 동시에 나타날 수 있어요."
            AttachmentAxisBand.HIGH to AttachmentAxisBand.LOW ->
                "관계가 멀어질까 하는 걱정과 연결·확인을 찾는 반응은 높은 편이지만, 친밀감 자체를 피하려는 반응은 낮은 편이에요."
            AttachmentAxisBand.LOW to AttachmentAxisBand.HIGH ->
                "관계가 멀어질까 하는 걱정은 낮은 편이지만, 속마음을 드러내거나 도움을 받는 상황에서는 거리를 확보하려는 반응이 더 뚜렷해요."
            AttachmentAxisBand.LOW to AttachmentAxisBand.LOW ->
                "관계가 멀어질까 하는 걱정과 친밀감 회피 신호가 모두 낮은 편이에요. 가까워짐과 개인 공간을 비교적 유연하게 조율할 여지가 있어요."
            else -> return null
        }
        if (!professional) {
            return "관계 불안과 친밀감 회피의 조합: $interpretation 두 축은 서로 다른 관계 반응을 나타내며, 고정된 애착 유형이나 진단을 뜻하지 않아요."
        }
        val anxietyMean = String.format(java.util.Locale.US, "%.2f", anxiety.mean)
        val avoidanceMean = String.format(java.util.Locale.US, "%.2f", avoidance.mean)
        return "두 축의 분리 해석: 관계 불안은 ${anxiety.answered}/${anxiety.total}개 점수화 항목, 평균 ${anxietyMean}이고 친밀감 회피는 ${avoidance.answered}/${avoidance.total}개 점수화 항목, 평균 ${avoidanceMean}입니다. 각 축에 6개 이상의 점수화 응답이 있을 때만 조합을 해석하며, 평균 3.00 이상은 높은 신호, 1.50 이하는 낮은 신호로 구분합니다. $interpretation 이는 가까운 관계 맥락의 자기보고 경향이며, 고정된 애착 유형·진단·관계 결과를 예측하지 않습니다."
    }

    private data class EmotionSkillFacetMean(val answered: Int, val mean: Double)

    /**
     * Emotion understanding and interpersonal expression are separate resource stages.
     * A large gap is described only when all four facets have repeated scored evidence.
     */
    private fun emotionSkillGapNarrative(profile: AssessmentEvidenceProfile, professional: Boolean): String? {
        if (profile.assessmentId != "assessment-route-" + Theme2Routes.EMOTION_TEST) return null
        fun facetMean(facetId: String, expectedTotal: Int): EmotionSkillFacetMean? {
            val facet = profile.facets.singleOrNull {
                it.facetId == facetId &&
                    it.meaning == DraftSignalMeaning.PERSONAL_RESOURCE.name &&
                    it.metric == EvidenceMetric.AGREEMENT &&
                    it.totalQuestions == expectedTotal
            } ?: return null
            val signals = facet.evidence.filter {
                it.interpretedSignal != null && !it.isContextOnly && !it.isSafetySignal
            }.mapNotNull { it.interpretedSignal }
            if (signals.size < 3) return null
            return EmotionSkillFacetMean(signals.size, signals.average())
        }
        val awareness = facetMean("감정-알아차림", 6) ?: return null
        val labeling = facetMean("감정에-이름-붙이기", 6) ?: return null
        val expression = facetMean("타인에게-표현하기", 4) ?: return null
        val regulation = facetMean("표현-조절", 4) ?: return null
        val innerUnderstanding = (awareness.mean + labeling.mean) / 2.0
        val interpersonalExpression = (expression.mean + regulation.mean) / 2.0
        val interpretation = when {
            innerUnderstanding >= 3.0 && interpersonalExpression <= 1.5 ->
                "감정을 알아차리고 구체적인 말로 정리하는 내면의 이해 자원은 높은 편이지만, 그 마음을 상대에게 전하고 상황에 맞게 조절하는 대인 전달 자원은 상대적으로 낮게 나타나요. 내 감정을 이해하는 일과 관계 안에서 표현하는 일은 서로 다른 기술일 수 있어요."
            interpersonalExpression >= 3.0 && innerUnderstanding <= 1.5 ->
                "감정을 상대에게 전하고 표현을 조절하는 대인 전달 자원은 높은 편이지만, 그 전에 내 감정을 세밀하게 알아차리고 이름 붙이는 내면의 이해 과정은 상대적으로 더 많은 노력이 필요할 수 있어요."
            else -> return null
        }
        if (!professional) return "감정 이해와 전달의 간격: $interpretation"
        val inner = String.format(java.util.Locale.US, "%.2f", innerUnderstanding)
        val outer = String.format(java.util.Locale.US, "%.2f", interpersonalExpression)
        return "감정 기술 단계의 분리 해석: 내면 이해(감정 알아차림 ${awareness.answered}/6, 감정에 이름 붙이기 ${labeling.answered}/6)의 두 영역 평균은 ${inner}, 대인 전달(타인에게 표현하기 ${expression.answered}/4, 표현 조절 ${regulation.answered}/4)의 두 영역 평균은 ${outer}입니다. 각 영역에 3개 이상의 점수화 응답이 있을 때만 비교하며, 평균 3.00 이상은 높은 신호, 1.50 이하는 낮은 신호로 구분합니다. 두 합성값은 동일한 자기보고 척도의 영역 평균을 동일 가중으로 묶은 탐색적 해석이며, 정서 지능이나 고정된 능력을 측정하지 않습니다."
    }

    /**
     * Autism-related self-reported traits and current functional impact are separate constructs.
     * Highlight a high-endorsement/low-impact split only when both facets have repeated,
     * non-polarized ordinal evidence; never compare or combine their numeric categories.
     */
    private fun autismTraitImpactDivergence(
        profile: AssessmentEvidenceProfile,
        professional: Boolean
    ): String? {
        if (profile.assessmentId != "assessment-route-" + Theme2Routes.AUTISM_TEST ||
            profile.timeframe != "어린 시절부터 현재까지 여러 환경에서 반복된 경험을 떠올리며 답하기"
        ) return null

        fun facetSignals(
            label: String,
            meaning: DraftSignalMeaning,
            metric: EvidenceMetric,
            expectedQuestions: Int
        ): Pair<AssessmentFacetProfile, List<Double>>? {
            val facet = profile.facets.singleOrNull {
                it.facetLabel == label &&
                    it.meaning == meaning.name &&
                    it.metric == metric &&
                    it.totalQuestions == expectedQuestions
            } ?: return null
            val signals = facet.evidence.asSequence()
                .filter {
                    it.interpretedSignal != null &&
                        it.meaning == facet.meaning &&
                        it.metric == facet.metric &&
                        !it.isContextOnly &&
                        !it.isSafetySignal
                }
                .distinctBy { it.questionId }
                .mapNotNull { it.interpretedSignal }
                .toList()
            if (signals.size < 3 || signals.any { it !in 0.0..4.0 || it % 1.0 != 0.0 }) return null
            val pattern = AssessmentPatternAnalyzer.analyze(profile).facets.singleOrNull {
                it.facetId == facet.facetId &&
                    it.meaning == facet.meaning &&
                    it.metric == facet.metric
            } ?: return null
            if (pattern.hasOpposingResponses) return null
            return facet to signals
        }

        val trait = facetSignals(
            "사회적 의사소통",
            DraftSignalMeaning.PATTERN_ENDORSEMENT,
            EvidenceMetric.AGREEMENT,
            5
        ) ?: return null
        val impact = facetSignals(
            "생활 기능 영향",
            DraftSignalMeaning.SYMPTOM_EXPERIENCE,
            EvidenceMetric.IMPACT,
            3
        ) ?: return null
        val traitMedian = trait.second.sorted()[(trait.second.size - 1) / 2]
        val impactMedian = impact.second.sorted()[(impact.second.size - 1) / 2]
        if (traitMedian < 3.0 || impactMedian > 1.0) return null

        return if (professional) {
            "특성 자기보고와 기능 영향의 분리: 사회적 의사소통 특성은 높은 동의 범주(${trait.second.size}/${trait.first.totalQuestions}개 점수화 근거), 생활 기능 영향은 낮은 영향 범주(${impact.second.size}/${impact.first.totalQuestions}개 점수화 근거)로 나타났습니다. 두 지표는 서로 다른 구성개념과 응답 기준을 사용하므로 수치 차이를 직접 비교하거나 합산하지 않습니다. 특성에 대한 자기보고와 현재 기능 영향은 별도 정보이며, 이 차이만으로 진단 여부나 지원 필요성을 단정하지 않습니다."
        } else {
            "특성과 생활 영향의 간격: 사회적 의사소통 특성에 대한 동의는 높은 편이지만, 현재 생활 기능에 미치는 영향은 낮은 편으로 나타났어요. 특성을 느끼는 정도와 일상에서 필요한 조정은 서로 다른 측면이므로, 두 결과를 하나의 점수처럼 합쳐 읽지 않는 편이 정확해요."
        }
    }

    /**
     * Routes 118 and 119 use unequal-width day-count bins (0, 1–2, 3–6,
     * 7–11, 12–14 days). Treat them as ordered categories: compare lower
     * medians, never arithmetic means or equal-interval category steps.
     */
    private fun reviewedSymptomFrequencyFacetContrast(
        profile: AssessmentEvidenceProfile,
        professional: Boolean
    ): String? {
        val specs = when (profile.assessmentId) {
            "assessment-route-118" -> listOf(
                "기분과 흥미" to 5,
                "몸과 생활 리듬" to 5,
                "생각과 자기평가" to 4,
                "관계와 일상 기능" to 4
            )
            "assessment-route-119" -> listOf(
                "걱정의 확장과 지속" to 5,
                "긴장과 경계" to 5,
                "초조와 감정 반응" to 5,
                "회피와 일상 영향" to 4
            )
            else -> return null
        }
        val endpoints = reviewedOrdinalFacetEndpoints(
            profile,
            profile.assessmentId,
            "최근 2주 동안의 경험",
            DraftSignalMeaning.SYMPTOM_EXPERIENCE,
            EvidenceMetric.FREQUENCY,
            specs
        ) ?: return null
        val (higher, lower) = endpoints

        if (!professional) {
            return "영역별 빈도 범주 대비: 최근 2주 동안 ${higher.facet.facetLabel}의 중앙 응답 범주가 ${lower.facet.facetLabel}보다 한 범주 이상 높게 나타났어요. 이는 같은 검사 안의 순서형 빈도 범주 차이이며, 임상적 심각도나 원인을 뜻하지 않아요."
        }

        return "영역 간 빈도 범주 대비: ${higher.facet.facetLabel}의 중앙 응답 범주는 ${higher.median.toInt()}, ${lower.facet.facetLabel}은 ${lower.median.toInt()}입니다. 점수화 근거는 각각 ${higher.signals.size}/${higher.facet.totalQuestions}개와 ${lower.signals.size}/${lower.facet.totalQuestions}개입니다. 네 영역은 최근 2주의 동일한 5단계 빈도 범주를 사용하며, 각 영역에 3개 이상의 유효 응답이 있고 상충 신호가 없을 때만 비교합니다. 짝수 개 응답에서는 낮은 쪽 중앙 범주를 사용하고, 범주 간 간격이 같다고 가정하지 않습니다. 한 범주 차이는 검사 내부의 상대적 차이를 표시하는 기준이며 임상적 절단점이 아닙니다. 이 비교는 표준화된 하위척도 점수나 임상적 심각도·진단·원인·인과를 뜻하지 않습니다."
    }

    /**
     * Route 129 uses unequal-width monthly-frequency categories. Compare ordinal
     * median categories rather than means, and describe only category ordering.
     * PAN-16/17 are context-only and must never enter the scored facet evidence.
     */
    private fun reviewedPanicFrequencyFacetContrast(
        profile: AssessmentEvidenceProfile,
        professional: Boolean
    ): String? {
        if (profile.assessmentId != "assessment-route-129" ||
            profile.timeframe != "최근 한 달 동안의 갑작스러운 불안 반응과 이후 영향"
        ) return null

        val specs = listOf(
            "갑작스러운 신체·감정 반응" to 6,
            "신체감각 해석과 재발 걱정" to 6,
            "회피와 안전 행동" to 6,
            "회복과 일상 영향" to 4
        )
        val patterns = AssessmentPatternAnalyzer.analyze(profile).facets
        data class OrdinalFacet(
            val facet: AssessmentFacetProfile,
            val signals: List<Double>,
            val median: Double
        )
        val summaries = specs.map { (label, expectedQuestions) ->
            val facet = profile.facets.singleOrNull {
                it.facetLabel == label &&
                    it.meaning == DraftSignalMeaning.SYMPTOM_EXPERIENCE.name &&
                    it.metric == EvidenceMetric.FREQUENCY &&
                    it.totalQuestions == expectedQuestions
            } ?: return null
            val signals = facet.evidence.asSequence()
                .filter {
                    it.meaning == facet.meaning &&
                        it.metric == facet.metric &&
                        it.interpretedSignal != null &&
                        !it.isContextOnly &&
                        !it.isSafetySignal
                }
                .distinctBy { it.questionId }
                .mapNotNull { it.interpretedSignal }
                .toList()
            if (signals.size < 3 || signals.any { it !in 0.0..4.0 }) return null
            val pattern = patterns.singleOrNull {
                it.facetId == facet.facetId &&
                    it.meaning == facet.meaning &&
                    it.metric == facet.metric
            } ?: return null
            if (pattern.hasOpposingResponses) return null
            val sorted = signals.sorted()
            // Use the lower median category; averaging ordinal category codes
            // would imply equal distances between unequal monthly-frequency bands.
            val median = sorted[(sorted.size - 1) / 2]
            OrdinalFacet(facet, signals, median)
        }

        val higher = summaries.maxByOrNull { it.median } ?: return null
        val lower = summaries.minByOrNull { it.median } ?: return null
        if (summaries.count { it.median == higher.median } != 1 ||
            summaries.count { it.median == lower.median } != 1
        ) return null
        if (higher.median - lower.median < 1.0) return null

        if (!professional) {
            return "영역별 월간 빈도 범주 대비: 최근 한 달의 중앙 응답 범주는 ${higher.facet.facetLabel}에서 ${lower.facet.facetLabel}보다 한 범주 이상 높게 나타났어요. 이는 이 검사 안에서 경험 빈도 범주의 상대적 순서를 비교한 것이며, 실제 발생 횟수의 차이나 임상적 심각도·원인을 뜻하지 않아요."
        }
        return "영역 간 월간 빈도 범주 대비: ${higher.facet.facetLabel}의 중앙 응답 범주는 ${higher.median.toInt()}, ${lower.facet.facetLabel}은 ${lower.median.toInt()}입니다. 점수화 근거는 각각 ${higher.signals.size}/${higher.facet.totalQuestions}개와 ${lower.signals.size}/${lower.facet.totalQuestions}개이며, 맥락 문항 PAN-16·PAN-17은 비교에서 제외했습니다. 각 영역에 3개 이상의 점수화 응답이 있고 최고·최저 범주가 각각 유일하며, 중앙 범주가 한 단계 이상 벌어질 때만 표시합니다. 짝수 개 응답에서는 낮은 쪽 중앙 범주를 사용했습니다. 응답 범주는 월간 빈도의 순서형 구간으로 구간 사이의 실제 횟수 간격이 같다고 볼 수 없으므로 중앙 범주만 비교했습니다. 이는 검사 내부의 상대적 자기보고 차이이며 표준화된 하위척도 점수·진단·임상적 심각도·원인·인과를 뜻하지 않습니다."
    }

    /**
     * Route 125 compares ordinal frequency categories only inside a declared
     * primary-role context. The selected role is context metadata, not score evidence.
     */
    private fun reviewedBurnoutFrequencyFacetContrast(
        profile: AssessmentEvidenceProfile,
        professional: Boolean
    ): String? {
        val validRoles = setOf(
            "직장·일", "학업·훈련", "돌봄·가족 책임",
            "가사·일상 운영", "기타 지속적으로 맡고 있는 역할"
        )
        if (profile.assessmentId != "assessment-route-125" ||
            profile.timeframe != "지난 한 달 동안 선택한 주된 역할" ||
            profile.selectedContext?.let { it in validRoles } != true
        ) return null

        val specs = listOf(
            "에너지 고갈과 회복 지연",
            "심리적 거리와 참여 저하",
            "집중과 사고 조절의 어려움",
            "정서 조절의 어려움"
        )
        val patterns = AssessmentPatternAnalyzer.analyze(profile).facets
        data class OrdinalFacet(
            val facet: AssessmentFacetProfile,
            val signals: List<Double>,
            val median: Double
        )
        val summaries = specs.map { label ->
            val facet = profile.facets.singleOrNull {
                it.facetLabel == label &&
                    it.meaning == DraftSignalMeaning.SYMPTOM_EXPERIENCE.name &&
                    it.metric == EvidenceMetric.FREQUENCY &&
                    it.totalQuestions == 5
            } ?: return null
            val signals = facet.evidence.asSequence()
                .filter {
                    it.meaning == facet.meaning &&
                        it.metric == facet.metric &&
                        it.interpretedSignal != null &&
                        !it.isContextOnly &&
                        !it.isSafetySignal
                }
                .distinctBy { it.questionId }
                .mapNotNull { it.interpretedSignal }
                .toList()
            if (signals.size < 3 || signals.any { it !in 0.0..4.0 || it % 1.0 != 0.0 }) return null
            val pattern = patterns.singleOrNull {
                it.facetId == facet.facetId &&
                    it.meaning == facet.meaning &&
                    it.metric == facet.metric
            } ?: return null
            if (pattern.hasOpposingResponses) return null
            val sorted = signals.sorted()
            // The response options are ordered frequency categories, not equal-interval units.
            val median = sorted[(sorted.size - 1) / 2]
            OrdinalFacet(facet, signals, median)
        }

        val higher = summaries.maxByOrNull { it.median } ?: return null
        val lower = summaries.minByOrNull { it.median } ?: return null
        if (summaries.count { it.median == higher.median } != 1 ||
            summaries.count { it.median == lower.median } != 1
        ) return null
        if (higher.median - lower.median < 1.0) return null

        if (!professional) {
            return "역할 내 경험 빈도 범주 대비: 해당 역할을 수행하는 동안 ${higher.facet.facetLabel}의 중앙 응답 범주가 ${lower.facet.facetLabel}보다 한 범주 이상 높게 나타났어요. 이는 네 영역의 자기보고 빈도 범주를 비교한 것으로, 소진의 심각도나 역할 수행 능력, 원인을 뜻하지 않아요."
        }
        return "주된 역할 맥락 내 빈도 범주 대비: ${higher.facet.facetLabel}의 중앙 응답 범주는 ${higher.median.toInt()}, ${lower.facet.facetLabel}은 ${lower.median.toInt()}입니다. 점수화 근거는 각각 ${higher.signals.size}/5개와 ${lower.signals.size}/5개입니다. 네 영역은 지난 한 달 동일한 5단계 빈도 응답 범주를 사용하며, 각 영역에 3개 이상의 유효 응답이 있을 때만 비교합니다. 짝수 개 응답에서는 낮은 쪽 중앙 범주를 사용합니다. 응답 범주는 순서형이므로 범주 간 실제 빈도 간격이 같다고 가정하지 않습니다. 역할 맥락은 점수에 합산하지 않으며, 이 비교는 해당 역할에 관한 자기보고 경험의 상대적 순서일 뿐 소진의 임상적 심각도·직업 적합성·수행 능력·원인·인과를 뜻하지 않습니다."
    }

    /**
     * Route 126 compares the reported frequency of four distinct sleep experiences.
     * Schedule/environment constraints remain context experiences, not inferred causes.
     */
    private fun reviewedSleepFrequencyFacetContrast(
        profile: AssessmentEvidenceProfile,
        professional: Boolean
    ): String? {
        if (profile.assessmentId != "assessment-route-126" ||
            profile.timeframe != "지난 한 달 동안의 경험"
        ) return null

        val specs = listOf(
            "잠들기와 수면 유지",
            "수면 리듬과 환경",
            "주관적 수면의 질과 회복감",
            "낮 시간 기능과 졸림"
        )
        val patterns = AssessmentPatternAnalyzer.analyze(profile).facets
        data class OrdinalFacet(
            val facet: AssessmentFacetProfile,
            val signals: List<Double>,
            val median: Double
        )
        val summaries = specs.map { label ->
            val facet = profile.facets.singleOrNull {
                it.facetLabel == label &&
                    it.meaning == DraftSignalMeaning.SYMPTOM_EXPERIENCE.name &&
                    it.metric == EvidenceMetric.FREQUENCY &&
                    it.totalQuestions == 5
            } ?: return null
            val signals = facet.evidence.asSequence()
                .filter {
                    it.meaning == facet.meaning &&
                        it.metric == facet.metric &&
                        it.interpretedSignal != null &&
                        !it.isContextOnly &&
                        !it.isSafetySignal
                }
                .distinctBy { it.questionId }
                .mapNotNull { it.interpretedSignal }
                .toList()
            if (signals.size < 3 || signals.any { it !in 0.0..4.0 || it % 1.0 != 0.0 }) return null
            val pattern = patterns.singleOrNull {
                it.facetId == facet.facetId &&
                    it.meaning == facet.meaning &&
                    it.metric == facet.metric
            } ?: return null
            if (pattern.hasOpposingResponses) return null
            val sorted = signals.sorted()
            // The five response options are ordered frequency bands, not equal-interval units.
            val median = sorted[(sorted.size - 1) / 2]
            OrdinalFacet(facet, signals, median)
        }

        val higher = summaries.maxByOrNull { it.median } ?: return null
        val lower = summaries.minByOrNull { it.median } ?: return null
        if (summaries.count { it.median == higher.median } != 1 ||
            summaries.count { it.median == lower.median } != 1
        ) return null
        if (higher.median - lower.median < 1.0) return null

        if (!professional) {
            return "세부 수면 경험의 빈도 대비: 최근 한 달 동안 ${higher.facet.facetLabel}의 중앙 응답 범주가 ${lower.facet.facetLabel}보다 한 범주 이상 높게 나타났어요. 이는 서로 다른 수면 경험의 상대적 보고 빈도이며, 수면 문제의 원인이나 수면장애 진단을 뜻하지 않아요."
        }
        return "세부 수면 경험의 순서형 빈도 대비: ${higher.facet.facetLabel}의 중앙 응답 범주는 ${higher.median.toInt()}, ${lower.facet.facetLabel}은 ${lower.median.toInt()}입니다. 점수화 근거는 각각 ${higher.signals.size}/5개와 ${lower.signals.size}/5개입니다. 네 영역 모두 지난 한 달의 동일한 5단계 빈도 범주를 사용하고 각 영역에 3개 이상의 유효 응답이 있을 때만 비교합니다. 짝수 개 응답에서는 낮은 쪽 중앙 범주를 사용하며, 범주 간 실제 횟수 간격이 같다고 가정하지 않습니다. 특히 수면 리듬과 환경 영역은 일정·공간·소음 등 외부 여건에 관한 경험을 포함하므로, 다른 영역과의 차이를 수면 증상의 원인이나 개인의 수면 능력으로 해석하지 않습니다. 이 결과는 검사 내부의 상대적 자기보고 빈도 차이이며 표준화된 하위척도·수면장애 진단·임상적 심각도를 뜻하지 않습니다."
    }

    /**
     * Route 130 compares the combined discomfort-and-daily-impact response category.
     * It requires both the assessment context gate and an affirmative trauma-context
     * item; it never separates discomfort from functional impact.
     */
    /**
     * Route 123 compares four related self-regard resources using normalized,
     * ordered agreement categories. It does not infer a global worth score.
     */
    private fun reviewedSelfEsteemResourceFacetContrast(
        profile: AssessmentEvidenceProfile,
        professional: Boolean
    ): String? {
        if (profile.assessmentId != "assessment-route-123" ||
            profile.timeframe != "평소 자신을 떠올리며 답하기"
        ) return null

        val specs = listOf(
            "자기 수용과 기본 가치감" to 5,
            "자기 신뢰와 유능감 인식" to 5,
            "실수 후 자기 대우" to 5,
            "비교와 외부 평가의 영향" to 5
        )
        val patterns = AssessmentPatternAnalyzer.analyze(profile).facets
        data class OrdinalFacet(
            val facet: AssessmentFacetProfile,
            val signals: List<Double>,
            val median: Double
        )
        val summaries = specs.map { (label, expectedQuestions) ->
            val facet = profile.facets.singleOrNull {
                it.facetLabel == label &&
                    it.meaning == DraftSignalMeaning.PERSONAL_RESOURCE.name &&
                    it.metric == EvidenceMetric.AGREEMENT &&
                    it.totalQuestions == expectedQuestions
            } ?: return null
            val signals = facet.evidence.asSequence()
                .filter {
                    it.meaning == facet.meaning &&
                        it.metric == facet.metric &&
                        it.interpretedSignal != null &&
                        !it.isContextOnly &&
                        !it.isSafetySignal
                }
                .distinctBy { it.questionId }
                .mapNotNull { it.interpretedSignal }
                .toList()
            if (signals.size < 3 || signals.any { it !in 0.0..4.0 || it % 1.0 != 0.0 }) return null
            val pattern = patterns.singleOrNull {
                it.facetId == facet.facetId &&
                    it.meaning == facet.meaning &&
                    it.metric == facet.metric
            } ?: return null
            if (pattern.hasOpposingResponses) return null
            val sorted = signals.sorted()
            OrdinalFacet(facet, signals, sorted[(sorted.size - 1) / 2])
        }

        val higher = summaries.maxByOrNull { it.median } ?: return null
        val lower = summaries.minByOrNull { it.median } ?: return null
        if (summaries.count { it.median == higher.median } != 1 ||
            summaries.count { it.median == lower.median } != 1
        ) return null
        if (higher.median - lower.median < 1.0) return null

        if (!professional) {
            return "자기존중 자원 영역의 상대 차이: ${higher.facet.facetLabel}의 중앙 동의 범주가 ${lower.facet.facetLabel}보다 한 범주 이상 높게 나타났어요. 이는 서로 다른 자기존중 자원에 대한 자기서술의 상대적 가까움을 보여줄 뿐, 사람의 전체 가치나 고정된 성격을 평가하지 않아요."
        }
        return "자기존중 자원 프로필: ${higher.facet.facetLabel}의 중앙 동의 범주는 ${higher.median.toInt()}, ${lower.facet.facetLabel}은 ${lower.median.toInt()}입니다. 점수화 근거는 각각 ${higher.signals.size}/${higher.facet.totalQuestions}개와 ${lower.signals.size}/${lower.facet.totalQuestions}개입니다. 네 영역은 동일한 5단계 AGREEMENT/PERSONAL_RESOURCE 범주를 사용하며, 각 영역에 3개 이상의 유효 응답이 있을 때만 비교합니다. 한 범주 차이는 이 리포트의 표시 기준일 뿐 임상 절단점이 아닙니다. 역문항은 자기존중 자원 방향으로 환산하고, 짝수 개 응답에서는 낮은 쪽 중앙 범주를 사용합니다. 중간 응답은 중립 동의가 아니라 상황·맥락에 따라 달라짐을 뜻하며 범주 간 간격을 같다고 가정하지 않습니다. 이는 네 가지 자기존중 자원에 관한 검사 내부의 상대적 자기보고 프로필이며 전체 자존감의 단일 점수·임상적 판단·개인의 가치 평가가 아닙니다."
    }

    /**
     * Route 121 uses the same ordered composite impact categories across four
     * social-situation facets. Compare only the ordinal category profile.
     */
    private fun reviewedSocialAnxietyImpactFacetContrast(
        profile: AssessmentEvidenceProfile,
        professional: Boolean
    ): String? {
        if (profile.assessmentId != "assessment-route-121" ||
            profile.timeframe != "최근 한 달 동안 실제 경험한 상황"
        ) return null

        val specs = listOf(
            "부정적 평가와 시선에 대한 걱정" to 5,
            "대화와 관계 상황의 긴장" to 5,
            "발표·주목 상황의 부담" to 5,
            "회피와 신체 반응" to 5
        )
        val patterns = AssessmentPatternAnalyzer.analyze(profile).facets
        data class OrdinalFacet(
            val facet: AssessmentFacetProfile,
            val signals: List<Double>,
            val median: Double
        )
        val summaries = specs.map { (label, expectedQuestions) ->
            val facet = profile.facets.singleOrNull {
                it.facetLabel == label &&
                    it.meaning == DraftSignalMeaning.SYMPTOM_EXPERIENCE.name &&
                    it.metric == EvidenceMetric.IMPACT &&
                    it.totalQuestions == expectedQuestions
            } ?: return null
            val signals = facet.evidence.asSequence()
                .filter {
                    it.meaning == facet.meaning &&
                        it.metric == facet.metric &&
                        it.interpretedSignal != null &&
                        !it.isContextOnly &&
                        !it.isSafetySignal
                }
                .distinctBy { it.questionId }
                .mapNotNull { it.interpretedSignal }
                .toList()
            if (signals.size < 3 || signals.any { it !in 0.0..4.0 || it % 1.0 != 0.0 }) return null
            val pattern = patterns.singleOrNull {
                it.facetId == facet.facetId &&
                    it.meaning == facet.meaning &&
                    it.metric == facet.metric
            } ?: return null
            if (pattern.hasOpposingResponses) return null
            val sorted = signals.sorted()
            val median = sorted[(sorted.size - 1) / 2]
            OrdinalFacet(facet, signals, median)
        }

        val higher = summaries.maxByOrNull { it.median } ?: return null
        val lower = summaries.minByOrNull { it.median } ?: return null
        if (summaries.count { it.median == higher.median } != 1 ||
            summaries.count { it.median == lower.median } != 1
        ) return null
        if (higher.median - lower.median < 1.0) return null

        if (!professional) {
            return "사회적 상황별 복합 불편·참여 영향 대비: 최근 한 달 동안 ${higher.facet.facetLabel}의 중앙 응답 범주가 ${lower.facet.facetLabel}보다 한 범주 이상 높게 나타났어요. 이 범주는 긴장·불편과 행동·참여 영향을 함께 반영하며, 두 요소를 따로 분리한 값이나 진단을 뜻하지 않아요."
        }
        return "사회적 상황의 복합 영향 프로필: ${higher.facet.facetLabel}의 중앙 응답 범주는 ${higher.median.toInt()}, ${lower.facet.facetLabel}은 ${lower.median.toInt()}입니다. 점수화 근거는 각각 ${higher.signals.size}/${higher.facet.totalQuestions}개와 ${lower.signals.size}/${lower.facet.totalQuestions}개입니다. 네 영역은 최근 한 달 동안의 동일한 5단계 IMPACT 응답 범주를 사용하며 각 영역에 3개 이상의 유효 응답이 있을 때만 비교합니다. 한 범주 차이는 이 리포트의 표시 기준일 뿐 임상 절단점이 아닙니다. 짝수 개 응답에서는 낮은 쪽 중앙 범주를 사용하고 범주 간 간격이 같다고 가정하지 않습니다. 각 응답 범주는 긴장·불편과 행동·참여 영향이 결합된 값이므로 두 요소를 각각의 점수로 분리하거나 순수 증상 강도·기능 손상으로 해석하지 않습니다. 이 비교는 검사 내부의 상대적 자기보고 차이이며 사회불안장애 진단·임상적 심각도·원인·인과를 뜻하지 않습니다."
    }

    private fun reviewedTraumaImpactFacetContrast(
        profile: AssessmentEvidenceProfile,
        professional: Boolean
    ): String? {
        if (profile.assessmentId != "assessment-route-130" ||
            profile.timeframe != "최근 한 달 동안의 반응" ||
            profile.selectedContext != "떠올릴 수 있는 힘들었던 경험이 있음"
        ) return null
        val traumaContext = profile.evidence.singleOrNull {
            it.questionId == "TR-00" &&
                it.isContextOnly &&
                it.selectedResponses.size == 1
        } ?: return null
        if (traumaContext.selectedResponses.singleOrNull() != "예") return null

        val specs = listOf(
            "원치 않는 기억과 재경험" to 6,
            "회피와 거리두기" to 6,
            "감정·생각과 관계의 변화" to 6,
            "경계·각성과 일상 영향" to 5
        )
        val patterns = AssessmentPatternAnalyzer.analyze(profile).facets
        data class OrdinalFacet(
            val facet: AssessmentFacetProfile,
            val signals: List<Double>,
            val median: Double
        )
        val summaries = specs.map { (label, expectedQuestions) ->
            val facet = profile.facets.singleOrNull {
                it.facetLabel == label &&
                    it.meaning == DraftSignalMeaning.SYMPTOM_EXPERIENCE.name &&
                    it.metric == EvidenceMetric.IMPACT &&
                    it.totalQuestions == expectedQuestions
            } ?: return null
            val signals = facet.evidence.asSequence()
                .filter {
                    it.meaning == facet.meaning &&
                        it.metric == facet.metric &&
                        it.interpretedSignal != null &&
                        !it.isContextOnly &&
                        !it.isSafetySignal
                }
                .distinctBy { it.questionId }
                .mapNotNull { it.interpretedSignal }
                .toList()
            if (signals.size < 3 || signals.any { it !in 0.0..4.0 || it % 1.0 != 0.0 }) return null
            val pattern = patterns.singleOrNull {
                it.facetId == facet.facetId &&
                    it.meaning == facet.meaning &&
                    it.metric == facet.metric
            } ?: return null
            if (pattern.hasOpposingResponses) return null
            val sorted = signals.sorted()
            // Impact options are ordered composite categories, not separate distress/function scales.
            val median = sorted[(sorted.size - 1) / 2]
            OrdinalFacet(facet, signals, median)
        }

        val higher = summaries.maxByOrNull { it.median } ?: return null
        val lower = summaries.minByOrNull { it.median } ?: return null
        if (summaries.count { it.median == higher.median } != 1 ||
            summaries.count { it.median == lower.median } != 1
        ) return null
        if (higher.median - lower.median < 1.0) return null

        if (!professional) {
            return "영역별 복합 불편·일상 영향 범주 대비: 최근 한 달 동안 ${higher.facet.facetLabel}의 중앙 응답 범주가 ${lower.facet.facetLabel}보다 한 범주 이상 높게 나타났어요. 이 범주는 경험으로 인한 불편과 일상 영향을 함께 반영하며, 둘 중 하나만을 분리해 측정한 값이나 외상 후 스트레스 장애 진단을 뜻하지 않아요."
        }
        return "외상 관련 복합 영향 프로필: 관련 경험 맥락이 확인된 경우에 한해, ${higher.facet.facetLabel}의 중앙 응답 범주는 ${higher.median.toInt()}, ${lower.facet.facetLabel}은 ${lower.median.toInt()}입니다. 점수화 근거는 각각 ${higher.signals.size}/${higher.facet.totalQuestions}개와 ${lower.signals.size}/${lower.facet.totalQuestions}개입니다. 네 영역은 최근 한 달 동안의 동일한 5단계 IMPACT 응답 범주를 사용하며, 각 영역에 3개 이상의 유효 응답이 있을 때만 비교합니다. 한 범주 차이는 이 리포트의 표시 기준일 뿐 임상 절단점이 아닙니다. 짝수 개 응답에서는 낮은 쪽 중앙 범주를 사용하고, 범주 간 간격이 같다고 가정하지 않습니다. 각 응답 범주는 불편감과 일상 영향이 결합된 값이므로 두 요소를 각각의 점수로 분리하거나 순수 증상 강도·기능 손상으로 해석하지 않습니다. 이 비교는 검사 내부의 상대적 자기보고 차이이며 외상 사건 기준 충족·PTSD 진단·임상적 심각도·원인·인과를 뜻하지 않습니다."
    }

    /**
     * Route 132 compares ordered self-description agreement categories, not trait
     * severity. The context-dependent middle option is not treated as neutral agreement.
     */
    private fun reviewedBorderlineAgreementFacetContrast(
        profile: AssessmentEvidenceProfile,
        professional: Boolean
    ): String? {
        if (profile.assessmentId != "assessment-route-${Theme2Routes.BPD_TEST}" ||
            profile.timeframe != "최근 3개월 동안 여러 관계와 일상에서 반복된 경험을 떠올리며 답하기"
        ) return null

        val specs = listOf(
            "감정의 강도와 회복" to 7,
            "관계의 안정감과 거리" to 7,
            "자기 이미지와 정체감" to 5,
            "충동과 행동 조절" to 5
        )
        val patterns = AssessmentPatternAnalyzer.analyze(profile).facets
        data class OrdinalFacet(
            val facet: AssessmentFacetProfile,
            val signals: List<Double>,
            val median: Double
        )
        val summaries = specs.map { (label, expectedQuestions) ->
            val facet = profile.facets.singleOrNull {
                it.facetLabel == label &&
                    it.meaning == DraftSignalMeaning.PATTERN_ENDORSEMENT.name &&
                    it.metric == EvidenceMetric.AGREEMENT &&
                    it.totalQuestions == expectedQuestions
            } ?: return null
            val signals = facet.evidence.asSequence()
                .filter {
                    it.meaning == facet.meaning &&
                        it.metric == facet.metric &&
                        it.interpretedSignal != null &&
                        !it.isContextOnly &&
                        !it.isSafetySignal
                }
                .distinctBy { it.questionId }
                .mapNotNull { it.interpretedSignal }
                .toList()
            if (signals.size < 3 || signals.any { it !in 0.0..4.0 || it % 1.0 != 0.0 }) return null
            val pattern = patterns.singleOrNull {
                it.facetId == facet.facetId &&
                    it.meaning == facet.meaning &&
                    it.metric == facet.metric
            } ?: return null
            if (pattern.hasOpposingResponses) return null
            val sorted = signals.sorted()
            val median = sorted[(sorted.size - 1) / 2]
            OrdinalFacet(facet, signals, median)
        }

        val higher = summaries.maxByOrNull { it.median } ?: return null
        val lower = summaries.minByOrNull { it.median } ?: return null
        if (summaries.count { it.median == higher.median } != 1 ||
            summaries.count { it.median == lower.median } != 1
        ) return null
        if (higher.median - lower.median < 1.0) return null

        if (!professional) {
            return "영역별 자기서술 동의 범주 대비: 최근 3개월의 반복된 경험 가운데 ${higher.facet.facetLabel}의 중앙 응답 범주가 ${lower.facet.facetLabel}보다 한 범주 이상 높게 나타났어요. 이는 각 설명에 대한 자기보고 동의의 상대 차이이며, 고정된 성격 유형이나 진단을 뜻하지 않아요."
        }
        return "영역 간 자기서술 동의 프로필: ${higher.facet.facetLabel}의 중앙 응답 범주는 ${higher.median.toInt()}, ${lower.facet.facetLabel}은 ${lower.median.toInt()}입니다. 점수화 근거는 각각 ${higher.signals.size}/${higher.facet.totalQuestions}개와 ${lower.signals.size}/${lower.facet.totalQuestions}개입니다. 네 영역 모두 최근 3개월, 동일한 5단계 AGREEMENT/PATTERN_ENDORSEMENT 범주를 사용하며 각 영역에 3개 이상의 유효 응답이 있을 때만 비교합니다. 한 범주 차이는 이 리포트의 표시 기준일 뿐 임상 절단점이 아닙니다. 짝수 개 응답에서는 낮은 쪽 중앙 범주를 사용합니다. 중간 응답 범주는 단순한 중립 동의가 아니라 상황과 맥락에 따른 차이를 나타낼 수 있으므로, 이를 등간격 점수나 고정된 특성 강도로 해석하지 않습니다. 이 비교는 자기서술에 대한 검사 내부의 상대적 동의 프로필이며 성격 유형 확정·진단·임상적 심각도·대인관계 결과를 예측하지 않습니다."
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
                        "서로 구분되는 변화 시기가 더 자주 나타났고" to "변화 시기는 상대적으로 적었어요"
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
                    "세부 주제에 따라 선호 방향과 강도에도 차이가 나타나요."
                } else {
                    "세부 주제에 따라 차이도 보여요."
                }
                return "$intro ${higher.label}에서는 $higherDescription, ${lower.label}에서는 $lowerDescription. 이는 측정 주제 사이의 차이이며 실제 상황의 원인이나 모든 행동을 단정하지 않아요."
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
                return "${lower.label}으로 분류된 ${lower.count}개 세부 주제의 평균 측정값은 $lowerMean, ${higher.label}으로 분류된 ${higher.count}개 세부 주제는 ${higherMean}이며 차이는 ${difference}점입니다. 이 비교는 세부 주제에 부여된 맥락 태그를 기준으로 한 것으로, 실제 상황의 원인이나 행동을 직접 입증하지 않습니다."
            }
    }
    private val contextGroupLabels = listOf(
        "interpersonal" to "대인관계 장면",
        "daily_function" to "일상 기능 장면",
        "body_or_sensory" to "몸·감각 경험",
        "developmental_history" to "성장 과정 관련 주제",
        "situational_context" to "가정 상황 관련 주제"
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
                if (lowerClustered) "변화가 여러 차례 나타나는 모습이" else "변화가 드물게 나타나는 모습이"
            EvidenceMetric.OBSERVATION_COUNT ->
                if (lowerClustered) "주변에서 변화를 알아차리는 일이 잦은 경우가" else "주변에서 변화를 알아차리는 일이 드문 경우가"
            EvidenceMetric.FREQUENCY ->
                if (lowerClustered) "자주 경험하는 모습이" else "드물게 경험하는 모습이"
            EvidenceMetric.AGREEMENT ->
                if (lowerClustered) "해당 내용이 자신의 모습과 잘 맞닿는 경우가" else "해당 내용이 자신의 모습과 거리가 있는 경우가"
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
        return "다만 ${count}개 세부 주제에서는 $detail 나타나요."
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
                    "변화가 거의 없었던 때와 여러 차례 나타난 때가 함께 있어요."
                EvidenceMetric.OBSERVATION_COUNT ->
                    "주변에서 변화를 알아차리는 일이 드문 경우와 여러 차례 포착되는 경우가 함께 있어요."
                EvidenceMetric.FREQUENCY ->
                    "세부 주제에 따라 경험 빈도 차이가 뚜렷해요. 일부 경험은 드물지만 다른 경험은 자주 나타나요. 중간 정도의 빈도는 드문 편이에요."
                EvidenceMetric.AGREEMENT ->
                    "마음에 와닿는 내용과 그렇지 않은 내용이 뚜렷하게 갈려요. 중간 입장은 드물어요."
                EvidenceMetric.IMPACT ->
                    "일상에서 거의 걸림돌이 되지 않는 때와 꽤 큰 영향을 주는 때가 함께 있어요."
                EvidenceMetric.DURATION ->
                    "짧게 지나가는 경험과 오래 이어지는 경험이 함께 보여요."
                EvidenceMetric.EXPERIENCE_INTENSITY ->
                    "가볍게 스치는 경험과 강하게 다가오는 경험이 함께 보여요."
                EvidenceMetric.QUANTITY ->
                    "술을 마신 날의 음주량이 적은 경우와 많은 경우가 함께 나타나요."
                EvidenceMetric.ENDORSED_BEHAVIOR -> if (assessmentId == "assessment-psychopathy") {
                    "낮은 선택 경향과 높은 선택 경향이 함께 나타나며, 중간 수준은 드물어요."
                } else {
                    "익숙하게 해내는 때와 실행이 쉽지 않은 때가 뚜렷하게 갈리고, 중간 정도의 양상은 드물어요."
                }
                EvidenceMetric.DIRECTIONAL_PREFERENCE ->
                    "서로 반대되는 선호가 뚜렷하게 나타나며, 중간 선택은 드문 편이에요."
            }
            ResponseDistributionShape.CENTERED -> when {
                assessmentId == "assessment-psychopathy" && range >= 3.0 ->
                    "중간 수준의 선택 경향이 중심이지만, 일부 세부 주제에서는 차이가 크게 나타나요."
                assessmentId == "assessment-psychopathy" ->
                    "중간 수준의 선택 경향이 중심이에요."
                metric == EvidenceMetric.DIRECTIONAL_PREFERENCE && range >= 3.0 ->
                    "중간 선택이 중심이지만, 일부 세부 주제에서는 선호 방향이 크게 달라져요."
                metric == EvidenceMetric.DIRECTIONAL_PREFERENCE ->
                    "중간 선택이 중심을 이루고 양쪽 선호의 차이는 비교적 완만해요."
                range >= 3.0 -> when (metric) {
                    EvidenceMetric.OCCURRENCE_COUNT ->
                        "변화 시기의 발생 횟수는 중간 범위가 중심이지만, 세부 주제에 따라 차이가 있어요."
                    EvidenceMetric.OBSERVATION_COUNT ->
                        "주변에서 변화를 알아차리는 일은 중간 범위가 중심이지만, 세부 주제에 따라 차이가 있어요."
                    EvidenceMetric.FREQUENCY ->
                        "경험 빈도는 중간 수준이 중심이지만, 일부 세부 주제에서는 발생 빈도가 크게 달라져요."
                    EvidenceMetric.AGREEMENT ->
                        "동의 수준은 중간에 모여 있지만, 일부 세부 주제에서는 받아들이는 정도가 크게 달라져요."
                    EvidenceMetric.IMPACT ->
                        "일상에 미치는 영향은 중간 수준이 중심이지만, 일부 세부 주제에서는 영향의 크기가 크게 달라져요."
                    EvidenceMetric.DURATION ->
                        "경험이 이어지는 시간은 중간 수준이 중심이지만, 일부 세부 주제에서는 지속 시간이 크게 달라져요."
                    EvidenceMetric.EXPERIENCE_INTENSITY ->
                        "체감 강도는 중간 수준이 중심이지만, 일부 세부 주제에서는 강도가 크게 달라져요."
                    EvidenceMetric.QUANTITY ->
                        "술을 마신 날의 음주량은 중간 수준이 중심이지만, 세부 주제에 따라 차이가 있어요."
                    EvidenceMetric.ENDORSED_BEHAVIOR ->
                        "실행의 수월함은 중간 수준이 중심이지만, 일부 세부 주제에서는 어려움의 크기가 달라져요."
                    EvidenceMetric.DIRECTIONAL_PREFERENCE ->
                        "중간 선택이 중심이지만, 일부 세부 주제에서는 선호 방향이 크게 달라져요."
                }
                else -> "중간 수준이 중심을 이루고 있어요."
            }
            ResponseDistributionShape.LOWER_CLUSTERED -> when (metric) {
                EvidenceMetric.OCCURRENCE_COUNT -> "변화가 나타나는 시기는 드문 편이에요."
                EvidenceMetric.OBSERVATION_COUNT -> "주변에서 변화를 알아차리는 일은 드문 편이에요."
                EvidenceMetric.FREQUENCY -> "이런 경험은 드물게 나타나는 편이에요."
                EvidenceMetric.AGREEMENT -> "이 설명은 자신의 모습과 맞닿는 정도가 낮아요."
                EvidenceMetric.IMPACT -> "일상에 미치는 영향은 크지 않은 편이에요."
                EvidenceMetric.DURATION -> "경험은 비교적 짧게 이어지는 편이에요."
                EvidenceMetric.EXPERIENCE_INTENSITY -> "경험이 강하게 다가오는 순간은 많지 않아요."
                EvidenceMetric.QUANTITY -> "술을 마신 날의 음주량은 적은 편이에요."
                EvidenceMetric.ENDORSED_BEHAVIOR -> if (assessmentId == "assessment-psychopathy") {
                    "해당 행동이나 선택 경향은 낮은 편이에요."
                } else {
                    "실행 부담은 낮은 편이에요."
                }
                EvidenceMetric.DIRECTIONAL_PREFERENCE -> "한쪽 방향의 선호가 여러 세부 주제에서 더 자주 나타나요."
            }
            ResponseDistributionShape.UPPER_CLUSTERED -> when (metric) {
                EvidenceMetric.OCCURRENCE_COUNT -> "변화가 여러 차례 나타나는 편이에요."
                EvidenceMetric.OBSERVATION_COUNT -> "주변에서 변화를 알아차리는 일이 잦은 편이에요."
                EvidenceMetric.FREQUENCY -> "이런 경험은 자주 나타나는 편이에요."
                EvidenceMetric.AGREEMENT -> "이 설명은 자신의 모습과 잘 맞닿아 있어요."
                EvidenceMetric.IMPACT -> "일상에 미치는 영향이 큰 편이에요."
                EvidenceMetric.DURATION -> "경험이 오래 이어지는 편이에요."
                EvidenceMetric.EXPERIENCE_INTENSITY -> "경험이 강하게 다가오는 순간이 많은 편이에요."
                EvidenceMetric.QUANTITY -> "술을 마신 날의 음주량은 많은 편이에요."
                EvidenceMetric.ENDORSED_BEHAVIOR -> if (assessmentId == "assessment-psychopathy") {
                    "해당 행동이나 선택 경향은 높은 편이에요."
                } else {
                    "해당 행동을 실행하는 데 어려움이 큰 편이에요."
                }
                EvidenceMetric.DIRECTIONAL_PREFERENCE -> "한쪽 방향의 선호가 여러 세부 주제에서 더 자주 나타나요."
            }
            ResponseDistributionShape.MIXED -> when (metric) {
                EvidenceMetric.OCCURRENCE_COUNT -> when {
                    state == AssessmentFacetPatternState.CONSISTENT_RESPONSES ->
                        "변화가 나타나는 횟수는 여러 세부 주제에서 비교적 일정해요."
                    state == AssessmentFacetPatternState.OPPOSING_RESPONSES || range >= 3.0 ->
                        "변화가 거의 없었던 때와 여러 차례 나타난 때가 함께 있어요."
                    else -> "변화가 나타나는 횟수는 대체로 비슷하지만, 세부 주제에 따라 차이가 있어요."
                }
                EvidenceMetric.OBSERVATION_COUNT -> when {
                    state == AssessmentFacetPatternState.CONSISTENT_RESPONSES ->
                        "주변에서 변화를 알아차리는 일은 여러 세부 주제에서 비교적 일정해요."
                    state == AssessmentFacetPatternState.OPPOSING_RESPONSES || range >= 3.0 ->
                        "주변에서 변화를 알아차리는 일이 드문 경우와 잦은 경우가 함께 있어요."
                    else -> "주변에서 변화를 알아차리는 일은 대체로 비슷하지만, 세부 주제에 따라 차이가 있어요."
                }
                EvidenceMetric.FREQUENCY -> when {
                    state == AssessmentFacetPatternState.CONSISTENT_RESPONSES ->
                        "이런 경험은 일상에서 비슷한 빈도로 나타나는 편이에요."
                    state == AssessmentFacetPatternState.OPPOSING_RESPONSES || range >= 3.0 ->
                        "경험이 거의 없는 때와 자주 나타나는 때가 함께 있어요."
                    else -> "경험 빈도는 대체로 비슷하지만, 일부 세부 주제에서는 더 자주 나타나요."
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
                    else -> "일상에 미치는 영향은 대체로 비슷하지만, 세부 주제에 따라 무게가 달라져요."
                }
                EvidenceMetric.DURATION -> when {
                    state == AssessmentFacetPatternState.CONSISTENT_RESPONSES ->
                        "경험이 이어지는 시간은 대체로 비슷한 편이에요."
                    state == AssessmentFacetPatternState.OPPOSING_RESPONSES || range >= 3.0 ->
                        "짧게 지나가는 경험과 오래 이어지는 경험이 함께 보여요."
                    else -> "경험이 이어지는 시간은 대체로 비슷하지만, 세부 주제에 따라 지속 시간이 달라져요."
                }
                EvidenceMetric.EXPERIENCE_INTENSITY -> when {
                    state == AssessmentFacetPatternState.CONSISTENT_RESPONSES ->
                        "경험이 다가오는 강도는 비교적 일정해요."
                    state == AssessmentFacetPatternState.OPPOSING_RESPONSES || range >= 3.0 ->
                        "가볍게 스치는 경험과 강하게 다가오는 경험이 함께 보여요."
                    else -> "경험이 다가오는 강도는 대체로 비슷하지만, 세부 주제에 따라 체감 강도가 달라요."
                }
                EvidenceMetric.QUANTITY -> when {
                    state == AssessmentFacetPatternState.CONSISTENT_RESPONSES ->
                        "술을 마신 날의 음주량은 비교적 일정해요."
                    state == AssessmentFacetPatternState.OPPOSING_RESPONSES || range >= 3.0 ->
                        "술을 마신 날의 음주량이 적은 경우와 많은 경우가 함께 나타나요."
                    else -> "술을 마신 날의 음주량은 대체로 비슷하지만, 세부 주제에 따라 차이가 있어요."
                }
                EvidenceMetric.ENDORSED_BEHAVIOR -> when {
                    assessmentId == "assessment-psychopathy" &&
                        state == AssessmentFacetPatternState.CONSISTENT_RESPONSES ->
                        "해당 행동이나 선택 경향은 세부 주제 전반에서 비슷하게 나타나요."
                    assessmentId == "assessment-psychopathy" &&
                        (state == AssessmentFacetPatternState.OPPOSING_RESPONSES || range >= 3.0) ->
                        "세부 주제에 따라 해당 행동이나 선택 경향의 강도가 크게 달라져요."
                    assessmentId == "assessment-psychopathy" ->
                        "세부 주제에 따라 해당 행동이나 선택 경향의 응답 수준이 달라져요."
                    assessmentId == "assessment-adhd" &&
                        state == AssessmentFacetPatternState.CONSISTENT_RESPONSES ->
                        "실행 부담은 세부 주제 전반에서 비슷하게 나타나요."
                    assessmentId == "assessment-adhd" &&
                        (state == AssessmentFacetPatternState.OPPOSING_RESPONSES || range >= 3.0) ->
                        "실행이 수월한 때와 부담이 큰 때가 함께 나타나요."
                    assessmentId == "assessment-adhd" ->
                        "실행의 수월함은 대체로 비슷하지만, 세부 주제에 따라 차이가 있어요."
                    state == AssessmentFacetPatternState.CONSISTENT_RESPONSES ->
                        "해당 행동 경험은 세부 주제 전반에서 비슷하게 나타나요."
                    state == AssessmentFacetPatternState.OPPOSING_RESPONSES || range >= 3.0 ->
                        "해당 행동 경험은 드물게 나타나는 때와 자주 나타나는 때가 함께 있어요."
                    else -> "세부 주제에 따라 해당 행동 경험의 강도가 달라져요."
                }
                EvidenceMetric.DIRECTIONAL_PREFERENCE -> when {
                    state == AssessmentFacetPatternState.CONSISTENT_RESPONSES ->
                        "선호 방향과 그 강도가 비교적 한결같아요."
                    state == AssessmentFacetPatternState.OPPOSING_RESPONSES && range >= 3.0 ->
                        "서로 반대되는 선호가 큰 폭으로 나타나며, 선택의 무게가 뚜렷하게 달라져요."
                    state == AssessmentFacetPatternState.OPPOSING_RESPONSES ->
                        "서로 다른 방향의 선호가 함께 나타나지만, 강도 차이는 비교적 완만해요."
                    range >= 3.0 -> "한쪽 선호 안에서도 선택 강도가 큰 폭으로 달라져요."
                    else -> "선호 방향이 한쪽으로 뚜렷하게 모이지 않고, 세부 주제에 따라 선택의 무게가 달라져요."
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
