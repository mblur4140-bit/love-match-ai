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

data class IntegratedPersonalityReport(
    val coreEvidence: CoreDnaEvidenceQuality,
    val coreAnchors: List<CoreDnaAnchor>,
    val contextCount: Int,
    val dynamics: List<ContextDynamicsFinding>,
    val hypotheses: List<String>,
    val limitations: String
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
        contextProfiles: List<ContextNbtiProfile>
    ): IntegratedPersonalityReport {
        val uniqueProfiles = contextProfiles.distinctBy { it.context }
        val coreEvidence = assessCoreEvidence(coreDna)
        val anchors = coreDna.dimensions
            .mapNotNull { result ->
                val observed = result.facets.count { !it.isEstimated }
                if (observed < 3 || abs(result.rightPercent - 50) < 15) null
                else CoreDnaAnchor(
                    dimensionId = result.dimension.id,
                    title = result.dimension.title,
                    tendency = result.tendency,
                    observedItemCount = observed,
                    rightPercent = result.rightPercent
                )
            }
            .sortedByDescending { abs(it.rightPercent - 50) }
            .take(3)

        val dynamics = axisDefinitions.mapNotNull { axis ->
            val observations = uniqueProfiles.mapNotNull { profile ->
                val result = profile.report.axes.firstOrNull {
                    it.axisLabel == axis.code || axisCodeFromLabel(it.axisLabel) == axis.code
                } ?: return@mapNotNull null
                if (result.answeredCount < 4 || result.pattern == "응답 더 필요") return@mapNotNull null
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
            if (range < 20) return@mapNotNull null

            val averageConsistency = observations.map { it.consistencyPercent }.average().toInt()
            val minAnswers = observations.minOf { it.answeredCount }
            val confidence = when {
                observations.size >= 4 && minAnswers >= 12 && averageConsistency >= 80 -> "여러 관계에서 반복 확인"
                observations.size >= 3 && minAnswers >= 8 && averageConsistency >= 70 -> "비교적 충분한 탐색 근거"
                else -> "탐색적 단서"
            }
            val contexts = observations.joinToString("·") { it.context.label }
            val interpretation = when (axis.code) {
                "EI" -> "교류와 에너지 사용 방식이 관계 맥락에 따라 달라질 가능성이 있습니다."
                "SN" -> "구체적 사실과 큰 흐름 중 무엇에 주목하는지가 관계 맥락에 따라 달라질 가능성이 있습니다."
                "TF" -> "판단할 때 원칙·논리와 감정·관계 영향을 고려하는 비중이 관계 맥락에 따라 달라질 가능성이 있습니다."
                else -> "계획을 세우는 방식과 유연하게 조정하는 방식의 선호가 관계 맥락에 따라 달라질 가능성이 있습니다."
            }
            ContextDynamicsFinding(
                axisCode = axis.code,
                title = axis.title,
                observations = observations,
                scoreRange = range,
                interpretation = interpretation,
                confidenceLabel = confidence,
                evidenceSummary = "${contexts}에서 동일 축의 응답 점수 범위가 ${range}점이었고, 축별 유효 응답은 각 4개 이상입니다."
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

        return IntegratedPersonalityReport(
            coreEvidence = coreEvidence,
            coreAnchors = anchors,
            contextCount = uniqueProfiles.size,
            dynamics = dynamics,
            hypotheses = hypotheses,
            limitations = "CORE DNA와 관계별 NBTI는 서로 다른 문항 체계이므로 점수를 직접 합산하거나 같은 척도라고 단정하지 않습니다. 숨은 심리나 무의식적 동기를 판정하지 않으며, 통합 분석의 추론은 여러 관계에서 반복된 자기보고 차이에 근거한 탐색적 가설입니다. 반복 검사와 실제 행동 기록으로 확인하기 전에는 확정적 성격 특성으로 해석하지 않습니다."
        )
    }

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
