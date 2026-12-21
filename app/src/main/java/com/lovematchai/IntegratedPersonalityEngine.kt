package com.lovematchai

import kotlin.math.abs

/** A context-specific NBTI result supplied to the integrated profile. */
data class ContextNbtiProfile(
    val context: RelationshipContext,
    val report: MbtiNuanceReport
)

data class CoreDnaEvidenceQuality(
    val completionPercent: Int,
    val observedDimensionCount: Int,
    val medianObservedItemsPerDimension: Int,
    val label: String,
    val explanation: String
)

data class CoreDnaAnchor(
    val dimensionId: String,
    val title: String,
    val tendency: String,
    val observedItemCount: Int,
    val rightPercent: Int
)

data class ContextAxisObservation(
    val context: RelationshipContext,
    val preferredCode: Char,
    val rightPercent: Int,
    val answeredCount: Int,
    val consistencyPercent: Int,
    val pattern: String
)

data class ContextDynamicsFinding(
    val axisCode: String,
    val title: String,
    val observations: List<ContextAxisObservation>,
    val scoreRange: Int,
    val interpretation: String,
    val confidenceLabel: String,
    val evidenceSummary: String
)

enum class CrossContextPatternType { STABLE_ACROSS_CONTEXTS, CONTEXT_SENSITIVE }

data class CrossContextPatternFinding(
    val axisCode: String,
    val title: String,
    val type: CrossContextPatternType,
    val observations: List<ContextAxisObservation>,
    val scoreRange: Int,
    val confidenceLabel: String,
    val evidenceSummary: String,
    val interpretation: String,
    val reflectionQuestion: String
)

data class IntegratedPersonalityReport(
    val coreEvidence: CoreDnaEvidenceQuality,
    val coreAnchors: List<CoreDnaAnchor>,
    val contextCount: Int,
    val dynamics: List<ContextDynamicsFinding>,
    val hypotheses: List<String>,
    val limitations: String,
    val stablePatterns: List<CrossContextPatternFinding> = emptyList(),
    val contextualPatterns: List<CrossContextPatternFinding> = emptyList(),
    val discoveryCandidates: List<String> = emptyList(),
    val dataReadinessLabel: String = "초기 참고 단계",
    val innerMindIndicator: InnerMindAuxiliaryIndicator? = null,
    val innerMindCrossReferences: List<String> = emptyList(),
    val behavioralPsychology: BehavioralPsychologyReport? = null
)

/**
 * Integrates the existing CORE DNA report with independently scored contextual NBTI
 * profiles. It does not average the tests or claim that NBTI axes are identical to
 * CORE DNA dimensions. Cross-context hypotheses are emitted only when the same axis
 * has sufficient observations in at least two contexts.
 *
 * This is an exploratory self-reflection model, not a validated psychometric scale,
 * clinical assessment, or detector of unconscious motives.
 */
object IntegratedPersonalityEngine {
    private data class AxisDefinition(val code: String, val title: String)

    private val axisDefinitions = listOf(
        AxisDefinition("EI", "에너지와 교류 방식"),
        AxisDefinition("SN", "정보를 이해하는 방식"),
        AxisDefinition("TF", "판단과 의사결정 기준"),
        AxisDefinition("JP", "계획과 유연성")
    )

    fun analyze(
        coreDna: LoveDnaReport,
        contextProfiles: List<ContextNbtiProfile>,
        innerMindAnswers: List<InnerMindAnswer> = emptyList()
    ): IntegratedPersonalityReport {
        // Choose the most complete profile when duplicate assessments exist for a context.
        // This is a completeness rule, not a claim that the selected profile is the newest.
        val uniqueProfiles = contextProfiles.groupBy { it.context }.mapNotNull { (_, profiles) ->
            profiles.maxByOrNull { profileQuality(it.report) }
        }
        val coreEvidence = assessCoreEvidence(coreDna)
        val anchors = coreDna.dimensions.mapNotNull { result ->
            val measuredFacets = result.facets.filterNot { it.isEstimated }
            val observed = measuredFacets.size
            val measuredPercent = measuredFacets.map { it.rightPercent }.average()
                .takeIf { it.isFinite() }?.toInt() ?: return@mapNotNull null
            if (observed < MIN_CORE_ANCHOR_ITEMS || abs(measuredPercent - 50) < MIN_CORE_ANCHOR_TILT) null
            else CoreDnaAnchor(
                dimensionId = result.dimension.id,
                title = result.dimension.title,
                tendency = if (measuredPercent < 50) result.dimension.leftPole else result.dimension.rightPole,
                observedItemCount = observed,
                rightPercent = measuredPercent
            )
        }
            .sortedByDescending { abs(it.rightPercent - 50) }
            .take(3)

        val stablePatterns = mutableListOf<CrossContextPatternFinding>()
        val contextualPatterns = mutableListOf<CrossContextPatternFinding>()

        val dynamics = axisDefinitions.mapNotNull { axis ->
            val observations = uniqueProfiles.mapNotNull { profile ->
                val result = profile.report.axes.firstOrNull {
                    it.axisLabel == axis.code || axisCodeFromLabel(it.axisLabel) == axis.code
                } ?: return@mapNotNull null
                if (result.answeredCount < MIN_AXIS_ANSWERS ||
                    result.pattern == "응답 더 필요" ||
                    result.directionalConsistencyPercent < MIN_DIRECTIONAL_CONSISTENCY
                ) return@mapNotNull null
                ContextAxisObservation(
                    context = profile.context,
                    preferredCode = result.preferredCode,
                    rightPercent = result.rightPercent.coerceIn(0, 100),
                    answeredCount = result.answeredCount,
                    consistencyPercent = result.directionalConsistencyPercent.coerceIn(0, 100),
                    pattern = result.pattern
                )
            }
            if (observations.size < 2) return@mapNotNull null
            val range = observations.maxOf { it.rightPercent } - observations.minOf { it.rightPercent }
            val directions = observations.map { it.preferredCode }.distinct()
            val averageConsistency = observations.map { it.consistencyPercent }.average().toInt()
            val minAnswers = observations.minOf { it.answeredCount }
            // Conservative product heuristics, not validated psychometric cut-offs.
            val isStable = range <= STABLE_RANGE_MAX && directions.size == 1 &&
                averageConsistency >= STABLE_MIN_CONSISTENCY
            val isContextSensitive = range >= CONTEXT_RANGE_MIN ||
                (directions.size > 1 && range >= DIRECTION_CHANGE_RANGE_MIN)
            if (!isStable && !isContextSensitive) return@mapNotNull null

            val confidence = when {
                observations.size >= 4 && minAnswers >= 16 && averageConsistency >= 85 -> "다양한 관계에서 반복된 탐색 근거"
                observations.size >= 3 && minAnswers >= 8 && averageConsistency >= 75 -> "비교적 충분한 탐색 근거"
                else -> "초기 탐색 단서 · 추가 확인 필요"
            }
            val contexts = observations.joinToString("·") { it.context.label }
            val interpretation = if (isStable) stableInterpretation(axis.code) else contextualInterpretation(axis.code)
            val evidence = observations.joinToString(" · ") { "${it.context.label}: ${it.rightPercent}% (${it.answeredCount}개 응답, 일관성 ${it.consistencyPercent}%)" } + " / 관계 간 점수 범위 ${range}%p. 최소 응답 수와 일관성 기준을 충족한 자료만 패턴 판별에 포함했습니다."
            val finding = CrossContextPatternFinding(
                axisCode = axis.code,
                title = axis.title,
                type = if (isStable) CrossContextPatternType.STABLE_ACROSS_CONTEXTS else CrossContextPatternType.CONTEXT_SENSITIVE,
                observations = observations,
                scoreRange = range,
                confidenceLabel = confidence,
                evidenceSummary = evidence,
                interpretation = interpretation,
                reflectionQuestion = if (isStable)
                    "서로 다른 관계에서도 이 경향이 나타나는지, 예외가 있었던 상황은 무엇인지 떠올려 보세요."
                else
                    "점수가 달라진 관계에서 상대, 역할, 기대, 갈등 상황 중 무엇이 달랐는지 실제 경험과 비교해 보세요."
            )
            if (isStable) stablePatterns += finding else contextualPatterns += finding
            if (!isContextSensitive) return@mapNotNull null
            ContextDynamicsFinding(
                axisCode = axis.code,
                title = axis.title,
                observations = observations,
                scoreRange = range,
                interpretation = interpretation,
                confidenceLabel = confidence,
                evidenceSummary = evidence
            )
        }

        val hypotheses = dynamics.map { finding ->
            when (finding.axisCode) {
                "EI" -> "관계에 따라 혼자 정리하는 시간과 타인과 교류하며 정리하는 방식의 필요가 달라질 수 있습니다. 어떤 사람·목표·환경에서 차이가 나타나는지 실제 경험으로 확인해 보세요."
                "SN" -> "관계에 따라 구체적인 사실을 먼저 확인하거나 가능성과 전체 맥락을 먼저 살피는 방식이 달라질 수 있습니다. 이는 숨겨진 성격의 확정이 아니라 상황별 주의 초점에 대한 가설입니다."
                "TF" -> "관계에 따라 공정한 기준과 논리적 일관성, 상대의 감정과 관계에 미치는 영향 사이에서 판단의 우선순위가 달라질 수 있습니다. 갈등 장면의 실제 선택으로 추가 확인이 필요합니다."
                else -> "관계에 따라 미리 정한 계획을 선호하는 정도와 상황에 맞춰 조정하는 정도가 달라질 수 있습니다. 계획 변경이 필요한 실제 장면에서 반복되는지 살펴보세요."
            }
        }

        val innerMindIndicator = InnerMindAuxiliaryIndicatorEngine.analyze(innerMindAnswers)
        val innerMindCrossReferences = innerMindIndicator.domains
            .filter { it.answerCount > 0 }
            .flatMap { domain ->
                val relatedAxes = when (domain.domain) {
                    InnerMindDomain.EMOTIONAL_ROOTS -> setOf("TF")
                    InnerMindDomain.ATTACHMENT_SECURITY -> setOf("EI")
                    InnerMindDomain.RELATIONSHIP_REPETITION -> setOf("EI", "TF", "JP")
                    InnerMindDomain.LOVE_NEEDS -> setOf("TF", "EI")
                    InnerMindDomain.PROTECTIVE_PATTERNS -> setOf("EI", "TF")
                    InnerMindDomain.INNER_CONFLICT -> setOf("EI", "TF", "JP")
                }
                (stablePatterns + contextualPatterns)
                    .filter { it.axisCode in relatedAxes }
                    .map { finding ->
                        "${domain.domain.title} 보조지표와 ${finding.title}의 관계별 응답 차이를 함께 참고합니다. 심층분석은 사용자의 자기보고 맥락이며, 두 결과 사이의 인과관계를 뜻하지 않습니다."
                    }
            }
            .distinct()

        return IntegratedPersonalityReport(
            coreEvidence = coreEvidence,
            coreAnchors = anchors,
            contextCount = uniqueProfiles.size,
            dynamics = dynamics,
            hypotheses = hypotheses,
            limitations = "CORE DNA와 관계별 NBTI는 서로 다른 문항 체계이므로 점수를 직접 합산하지 않습니다. 분석은 관계별 자기보고 응답에 근거한 탐색적 가설이며, 무의식적 동기나 정신질환을 판정하지 않습니다. 실제 행동과 반복 검사로 확인하기 전에는 확정적 성격 특성으로 해석하지 않습니다.",
            stablePatterns = stablePatterns,
            contextualPatterns = contextualPatterns,
            discoveryCandidates = (stablePatterns + contextualPatterns).map { "${it.title}: ${it.interpretation}" },
            innerMindIndicator = innerMindIndicator,
            innerMindCrossReferences = innerMindCrossReferences,
            behavioralPsychology = BehavioralPsychologyReportEngine.analyze(coreDna, innerMindAnswers, uniqueProfiles, IntegratedPersonalityReport(coreEvidence, anchors, uniqueProfiles.size, dynamics, hypotheses, "", stablePatterns, contextualPatterns)),
            dataReadinessLabel = when {
                uniqueProfiles.size < 2 -> "관계별 비교 자료 부족"
                dynamics.isEmpty() && stablePatterns.isEmpty() -> "비교 가능한 관계별 응답 부족"
                uniqueProfiles.size >= 4 && stablePatterns.size + contextualPatterns.size >= 2 ->
                    "다양한 관계의 비교 단서 확보 · 실제 경험으로 추가 확인 필요"
                else -> "초기 관계별 비교 단서 · 추가 응답 권장"
            }
        )
    }

    /**
     * Closes the analysis-to-question feedback loop. The integrated analysis
     * identifies weak or divergent axes and asks the adaptive question layer
     * for the next targeted prompts instead of restarting a generic questionnaire.
     */
    fun planFollowUpQuestions(
        contextProfiles: List<ContextNbtiProfile>,
        alreadyAskedIds: Set<String> = emptySet(),
        maxQuestions: Int = 3,
        completedFollowUpGaps: Set<String> = emptySet()
    ): AdaptiveQuestionPlan {
        val uniqueProfiles = contextProfiles.groupBy { it.context }
            .mapNotNull { (_, profiles) -> profiles.maxByOrNull { profileQuality(it.report) } }
        val snapshots = axisDefinitions.mapNotNull { axis ->
            val observations = uniqueProfiles.mapNotNull { profile ->
                profile.report.axes.firstOrNull {
                    it.axisLabel == axis.code || axisCodeFromLabel(it.axisLabel) == axis.code
                }?.let { axisResult ->
                    axisResult.takeIf { it.answeredCount > 0 }
                }
            }
            if (observations.isEmpty()) return@mapNotNull null
            val scores = observations.map { it.rightPercent.coerceIn(0, 100) }
            QuestionEvidenceSnapshot(
                axisCode = axis.code,
                answeredCount = observations.minOf { it.answeredCount },
                consistencyPercent = observations.map { it.directionalConsistencyPercent }.average().toInt(),
                contextCount = observations.size,
                contextScoreRange = scores.max() - scores.min(),
                hasContradictorySignals = observations.map { it.preferredCode }.distinct().size > 1,
                hasBehaviorExample = "${axis.code}:BEHAVIORAL_VALIDATION" in completedFollowUpGaps,
                hasMeaningExploration = "${axis.code}:MOTIVATION_AND_MEANING" in completedFollowUpGaps
            )
        }
        return AdaptiveQuestionEngine.plan(snapshots, alreadyAskedIds, maxQuestions)
    }

    private fun stableInterpretation(code: String): String = when (code) {
        "EI" -> "교류와 혼자만의 시간에 대한 선호가 비교한 관계들에서 비슷하게 나타납니다."
        "SN" -> "구체적 사실과 큰 흐름 중 주목하는 방식이 비교한 관계들에서 비슷하게 나타납니다."
        "TF" -> "판단할 때 원칙·논리와 감정·관계 영향을 고려하는 경향이 비교한 관계들에서 비슷하게 나타납니다."
        else -> "계획과 유연성에 대한 선호가 비교한 관계들에서 비슷하게 나타납니다."
    }

    private fun contextualInterpretation(code: String): String = when (code) {
        "EI" -> "교류와 에너지 사용 방식이 관계 맥락에 따라 달라질 가능성이 있습니다."
        "SN" -> "구체적 사실과 큰 흐름 중 무엇에 주목하는지가 관계 맥락에 따라 달라질 가능성이 있습니다."
        "TF" -> "판단할 때 원칙·논리와 감정·관계 영향을 고려하는 비중이 관계 맥락에 따라 달라질 가능성이 있습니다."
        else -> "계획을 세우는 방식과 유연하게 조정하는 방식의 선호가 관계 맥락에 따라 달라질 가능성이 있습니다."
    }

    private fun profileQuality(report: MbtiNuanceReport): Int {
        return report.axes
            .filter { it.answeredCount >= MIN_AXIS_ANSWERS }
            .sumOf { it.answeredCount * it.directionalConsistencyPercent }
    }

    private const val MIN_AXIS_ANSWERS = 4
    private const val MIN_DIRECTIONAL_CONSISTENCY = 65
    private const val STABLE_MIN_CONSISTENCY = 70
    private const val STABLE_RANGE_MAX = 12
    private const val CONTEXT_RANGE_MIN = 20
    private const val DIRECTION_CHANGE_RANGE_MIN = 12
    private const val MIN_CORE_ANCHOR_ITEMS = 3
    private const val MIN_CORE_ANCHOR_TILT = 15

    private fun assessCoreEvidence(report: LoveDnaReport): CoreDnaEvidenceQuality {
        val observedPerDimension = report.dimensions.map { dimension ->
            dimension.facets.count { !it.isEstimated }
        }
        val observedDimensions = observedPerDimension.count { it > 0 }
        val medianObserved = observedPerDimension.sorted()
            .let { values -> if (values.isEmpty()) 0 else values[values.size / 2] }
        val label: String
        val explanation: String
        when {
            report.completionPercent < 35 || observedDimensions < 8 || medianObserved <= 1 -> {
                label = "초기 참고 단계"
                explanation = "응답이 완료되었더라도 차원별 반복 관찰 문항이 아직 적습니다. 현재 결과는 잠정적인 자기이해 자료로 보는 것이 적절합니다."
            }
            medianObserved >= 3 && observedDimensions >= 12 -> {
                label = "다각도 응답 근거 확보"
                explanation = "여러 차원에서 서로 다른 세부 측면에 대한 응답이 확보되어 단일 질문보다 풍부한 단서를 제공합니다. 다만 이것만으로 심리측정학적 신뢰도가 검증된 것은 아닙니다."
            }
            else -> {
                label = "중간 참고 단계"
                explanation = "기본 성향의 윤곽은 볼 수 있지만 차원별 반복 응답이 충분하지 않을 수 있습니다. 심층 해석에는 추가 문항 응답이 필요합니다."
            }
        }
        return CoreDnaEvidenceQuality(
            completionPercent = report.completionPercent,
            observedDimensionCount = observedDimensions,
            medianObservedItemsPerDimension = medianObserved,
            label = label,
            explanation = explanation
        )
    }

    private fun axisCodeFromLabel(label: String): String = when {
        label.contains("에너지") -> "EI"
        label.contains("정보") -> "SN"
        label.contains("판단") -> "TF"
        label.contains("생활") -> "JP"
        else -> ""
    }
}
