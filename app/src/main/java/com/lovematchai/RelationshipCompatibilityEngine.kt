package com.lovematchai

import kotlin.math.abs
import kotlin.math.roundToInt

enum class RelationshipContext(val label: String) {
    ROMANTIC("연인 관계"),
    FRIENDSHIP("친구 관계"),
    WORKPLACE("직장 관계"),
    FAMILY("가족 관계")
}

data class RelationshipDimensionFit(
    val dimensionId: String,
    val title: String,
    val alignmentPercent: Int,
    val observedFacetCount: Int,
    val totalFacetCount: Int,
    val explanation: String,
    val conversationPrompt: String
)

data class RelationshipCompatibilityReport(
    val context: RelationshipContext,
    val alignmentIndex: Int,
    val observedCoveragePercent: Int,
    val confidenceLabel: String,
    val dimensions: List<RelationshipDimensionFit>,
    val strongestAlignment: List<RelationshipDimensionFit>,
    val areasToDiscuss: List<RelationshipDimensionFit>,
    val summary: String,
    val interpretationNote: String
)

/**
 * Context-sensitive comparison of two self-reported LOVE DNA profiles.
 *
 * The index measures similarity of reported preferences, not relationship
 * success, attraction, safety, or a scientifically validated probability.
 * It is intentionally kept separate from the user's choice to connect.
 */
object RelationshipCompatibilityEngine {
    private val weights = mapOf(
        RelationshipContext.ROMANTIC to mapOf(
            "conflict" to 1.4, "trust" to 1.4, "communication" to 1.3,
            "future" to 1.3, "values" to 1.2, "repair" to 1.2,
            "emotion" to 1.1, "care" to 1.0, "intimacy" to 1.0,
            "affection" to 1.0, "independence" to 0.9, "stress" to 0.9,
            "decision" to 0.9, "social" to 0.8, "romance" to 0.8, "play" to 0.8
        ),
        RelationshipContext.FRIENDSHIP to mapOf(
            "communication" to 1.4, "values" to 1.3, "play" to 1.2,
            "trust" to 1.2, "social" to 1.2, "conflict" to 1.0,
            "independence" to 1.0, "care" to 1.0, "emotion" to 0.9,
            "stress" to 0.9, "decision" to 0.8, "future" to 0.7,
            "repair" to 0.9, "affection" to 0.7, "romance" to 0.1, "intimacy" to 0.6
        ),
        RelationshipContext.WORKPLACE to mapOf(
            "communication" to 1.5, "decision" to 1.4, "values" to 1.3,
            "stress" to 1.2, "conflict" to 1.2, "repair" to 1.1,
            "independence" to 1.0, "trust" to 1.0, "care" to 0.9,
            "future" to 0.9, "social" to 0.8, "emotion" to 0.8,
            "play" to 0.7, "affection" to 0.1, "romance" to 0.1, "intimacy" to 0.1
        ),
        RelationshipContext.FAMILY to mapOf(
            "trust" to 1.4, "care" to 1.4, "conflict" to 1.3,
            "values" to 1.3, "stress" to 1.2, "repair" to 1.2,
            "communication" to 1.1, "future" to 1.0, "emotion" to 1.0,
            "independence" to 0.9, "decision" to 0.9, "social" to 0.8,
            "play" to 0.7, "affection" to 0.8, "romance" to 0.1, "intimacy" to 0.8
        )
    )

    fun analyze(
        first: LoveDnaReport,
        second: LoveDnaReport,
        context: RelationshipContext
    ): RelationshipCompatibilityReport {
        val firstById = first.dimensions.associateBy { it.dimension.id }
        val secondById = second.dimensions.associateBy { it.dimension.id }
        val contextWeights = weights.getValue(context)

        val fits = LoveDnaEngine.dimensions.mapNotNull { definition ->
            val a = firstById[definition.id] ?: return@mapNotNull null
            val b = secondById[definition.id] ?: return@mapNotNull null
            val firstFacets = a.facets.associateBy { it.name }
            val secondFacets = b.facets.associateBy { it.name }
            val sharedNames = definition.facets.filter { firstFacets.containsKey(it) && secondFacets.containsKey(it) }
            val observed = sharedNames.filter { name ->
                firstFacets.getValue(name).isEstimated.not() && secondFacets.getValue(name).isEstimated.not()
            }
            val comparisons = if (observed.isNotEmpty()) {
                observed.map { name ->
                    100 - abs(firstFacets.getValue(name).rightPercent - secondFacets.getValue(name).rightPercent)
                }
            } else {
                listOf(100 - abs(a.rightPercent - b.rightPercent))
            }
            val alignment = comparisons.average().roundToInt().coerceIn(0, 100)
            val observedCount = observed.size
            val difference = 100 - alignment
            val explanation = when {
                alignment >= 80 -> "이 영역에서는 두 사람의 응답 경향이 비교적 비슷해 자연스러운 공감대를 만들 여지가 있어요."
                alignment >= 60 -> "공통점과 차이가 함께 보여요. 상황별로 무엇이 편안한지 확인하면 서로의 방식을 맞춰갈 수 있어요."
                else -> "이 영역에서는 선호 차이가 비교적 크게 나타났어요. 불일치 자체보다 서로의 필요를 어떻게 조율하는지가 중요해요."
            }
            val prompt = when (definition.id) {
                "conflict" -> "의견이 다를 때 잠시 쉬는 시간과 다시 대화할 시점을 어떻게 정하면 좋을까요?"
                "communication" -> "내가 이해받았다고 느끼는 대화 방식은 무엇인가요?"
                "trust" -> "서로 안심할 수 있도록 지키고 싶은 약속은 무엇인가요?"
                "future" -> "함께 결정해야 할 미래의 주제 중 먼저 이야기하고 싶은 것은 무엇인가요?"
                "care" -> "힘들 때 조언, 공감, 실제 도움 중 무엇이 가장 필요한가요?"
                "independence" -> "함께하는 시간과 각자의 시간을 어떤 기준으로 나누면 편안할까요?"
                else -> "이 영역에서 서로에게 바라는 작은 행동 한 가지는 무엇인가요?"
            }
            RelationshipDimensionFit(
                definition.id, definition.title, alignment, observedCount,
                definition.facets.size, explanation, prompt
            )
        }

        // Only dimensions with at least one facet directly answered by BOTH people
        // contribute to the headline score. Estimated or inherited values remain visible
        // as context, but must not silently inflate the measured comparison.
        // One or two matched facets are too fragile to represent an entire relationship
        // dimension. Require at least three shared, directly answered facets before
        // including a dimension in the headline index or the highlighted findings.
        val reportableFits = fits.filter { it.observedFacetCount >= 3 }
        val observedCount = fits.sumOf { it.observedFacetCount }
        val expectedCount = LoveDnaEngine.dimensions.sumOf { it.facets.size }
        val coverage = if (expectedCount == 0) 0 else
            (observedCount * 100.0 / expectedCount).roundToInt().coerceIn(0, 100)
        // Require both breadth across the questionnaire and at least two dimensions
        // with three or more shared direct answers before publishing an overall index.
        val qualifiedFits = reportableFits.takeIf { it.size >= 2 && coverage >= 35 }.orEmpty()
        // Weight each measured facet, not just each dimension, so sparse dimensions
        // cannot count as much as dimensions supported by many direct answers.
        val weighted = qualifiedFits.mapNotNull { fit ->
            contextWeights[fit.dimensionId]?.let {
                val effectiveWeight = it * fit.observedFacetCount
                fit.alignmentPercent * effectiveWeight to effectiveWeight
            }
        }
        val score = if (weighted.isEmpty()) 0 else
            (weighted.sumOf { it.first } / weighted.sumOf { it.second }).roundToInt().coerceIn(0, 100)
        val confidence = when {
            qualifiedFits.isEmpty() -> "직접 응답 범위 또는 비교 가능 영역 부족 · 종합 지수 미산출"
            coverage >= 75 -> "넓은 응답 범위 · 직접 비교 가능한 영역 ${qualifiedFits.size}/${fits.size}"
            else -> "중간 응답 범위 · 직접 비교 가능한 영역 ${qualifiedFits.size}/${fits.size} · 추가 응답 권장"
        }
        val strongest = qualifiedFits.sortedByDescending { it.alignmentPercent }.take(3)
        val discuss = qualifiedFits.sortedBy { it.alignmentPercent }.take(3)
        val summary = when {
            qualifiedFits.isEmpty() -> "두 사람 모두 직접 답한 세부 항목의 수와 전체 응답 범위가 최소 기준에 아직 도달하지 않았어요. 현재는 신뢰할 만한 종합 유사도나 우선 조율 영역을 제시하지 않고, 검사를 더 진행한 뒤 비교할게요."
            coverage < 35 -> "실제 응답으로 확인된 범위가 아직 적어요. 현재 점수는 초기 참고값으로만 보고, 검사를 더 진행한 뒤 차분히 비교해 주세요."
            score >= 80 -> "이번 응답에서는 서로 비슷한 관계 선호가 많이 나타났어요. 비슷함을 당연하게 여기기보다 서로에게 중요한 이유를 계속 나눠보세요."
            score >= 60 -> "공통점과 조율할 부분이 함께 나타났어요. 차이를 대화로 확인하면 두 사람에게 맞는 관계 방식을 만들어갈 수 있어요."
            else -> "선호가 다른 영역이 비교적 많지만, 이것만으로 관계의 가능성을 판단할 수는 없어요. 서로의 필요와 경계를 존중하며 조율할 수 있는지 살펴보세요."
        }
        return RelationshipCompatibilityReport(
            context = context,
            alignmentIndex = score,
            observedCoveragePercent = coverage,
            confidenceLabel = confidence,
            dimensions = fits,
            strongestAlignment = strongest,
            areasToDiscuss = discuss,
            summary = summary,
            interpretationNote = "이 지수는 검사 응답의 성향 유사도를 요약한 참고값이며, 실제 궁합·애정·관계 성공 가능성이나 상대의 인격을 판정하지 않습니다. 최종 선택은 언제나 사용자에게 있습니다."
        )
    }
}
