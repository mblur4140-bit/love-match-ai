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

    private fun contextPrompt(context: RelationshipContext, dimensionId: String): String {
        val prompts = when (context) {
            RelationshipContext.ROMANTIC -> mapOf(
                "conflict" to "서운함이 생겼을 때 감정을 가라앉힐 시간과 다시 연결되는 방법을 어떻게 정하면 좋을까요?",
                "communication" to "애정과 관심을 충분히 느끼는 연락·대화 방식은 서로 어떻게 다를까요?",
                "trust" to "연인 사이에서 안심과 신뢰를 느끼게 하는 약속은 무엇인가요?",
                "future" to "함께 결정하고 싶은 생활 방식이나 미래 계획은 무엇인가요?",
                "care" to "힘든 날 상대에게 가장 받고 싶은 애정 표현이나 도움은 무엇인가요?",
                "independence" to "둘만의 시간과 각자의 시간을 어떤 방식으로 조율하면 편안할까요?"
            )
            RelationshipContext.FRIENDSHIP -> mapOf(
                "conflict" to "친구 사이에 서운함이 생기면 부담 없이 풀기 위해 어떤 대화가 필요할까요?",
                "communication" to "연락 빈도와 만나는 방식에서 서로 편안한 기준은 무엇인가요?",
                "trust" to "오래 가는 우정에서 서로 지키고 싶은 신뢰의 약속은 무엇인가요?",
                "future" to "앞으로 함께 해보고 싶은 활동이나 경험은 무엇인가요?",
                "care" to "힘든 일이 있을 때 조언·경청·실질적인 도움 중 무엇을 기대하나요?",
                "independence" to "각자의 일정과 사생활을 존중하면서 우정을 이어가는 방법은 무엇인가요?"
            )
            RelationshipContext.WORKPLACE -> mapOf(
                "conflict" to "업무 의견이 다를 때 쟁점을 정리하고 합의에 이르는 절차를 어떻게 정하면 좋을까요?",
                "communication" to "업무 진행 상황과 피드백을 어떤 채널·주기로 공유하면 효율적일까요?",
                "trust" to "협업에서 서로 믿고 맡길 수 있도록 역할과 완료 기준을 어떻게 합의할까요?",
                "future" to "팀 목표와 개인 업무 우선순위를 어떤 기준으로 맞추면 좋을까요?",
                "care" to "업무 부담이 커졌을 때 동료에게 어떤 지원이나 조정이 현실적으로 도움이 될까요?",
                "independence" to "집중 업무 시간과 협업 시간을 어떻게 나누면 서로의 생산성을 지킬 수 있을까요?"
            )
            RelationshipContext.FAMILY -> mapOf(
                "conflict" to "가족 간 갈등이 커지기 전에 대화를 멈추고 다시 이야기할 기준을 어떻게 정할까요?",
                "communication" to "가족 구성원 모두가 존중받는다고 느끼려면 어떤 대화 습관이 필요할까요?",
                "trust" to "가족 안에서 사생활과 서로의 약속을 존중하는 기준은 무엇인가요?",
                "future" to "가족의 생활 계획이나 중요한 결정을 어떤 방식으로 함께 논의하면 좋을까요?",
                "care" to "돌봄이나 도움이 필요할 때 각자가 감당할 수 있는 범위를 어떻게 나눌까요?",
                "independence" to "가족의 유대와 각자의 공간·선택권을 어떻게 균형 있게 지킬까요?"
            )
        }
        return prompts[dimensionId] ?: when (dimensionId) {
            "decision" -> "중요한 선택을 할 때 어떤 기준과 절차를 함께 사용하면 좋을까요?"
            "stress" -> "부담이 커질 때 서로 알아차리고 조정할 수 있는 신호는 무엇인가요?"
            "repair" -> "오해가 생긴 뒤 신뢰를 회복하는 데 어떤 행동이 도움이 될까요?"
            else -> "이 영역에서 서로에게 바라는 작고 구체적인 행동 한 가지는 무엇인가요?"
        }
    }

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
            val prompt = contextPrompt(context, definition.id)
            RelationshipDimensionFit(
                definition.id, definition.title, alignment, observedCount,
                definition.facets.size, explanation, prompt
            )
        }

        val weighted = fits.mapNotNull { fit ->
            contextWeights[fit.dimensionId]?.let { fit.alignmentPercent * it to it }
        }
        val score = if (weighted.isEmpty()) 0 else
            (weighted.sumOf { it.first } / weighted.sumOf { it.second }).roundToInt().coerceIn(0, 100)
        val observedCount = fits.sumOf { it.observedFacetCount }
        val expectedCount = LoveDnaEngine.dimensions.sumOf { it.facets.size }
        val coverage = if (expectedCount == 0) 0 else
            (observedCount * 100.0 / expectedCount).roundToInt().coerceIn(0, 100)
        val confidence = when {
            coverage >= 75 -> "응답 범위가 충분한 편"
            coverage >= 35 -> "중간 단계 · 추가 응답 권장"
            else -> "초기 참고 단계 · 결과 변동 가능"
        }
        val strongest = fits.sortedByDescending { it.alignmentPercent }.take(3)
        val discuss = fits.sortedBy { it.alignmentPercent }.take(3)
        val summary = when {
            fits.isEmpty() -> "두 사람의 공통 분석 영역이 없어 아직 비교할 수 없어요."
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
