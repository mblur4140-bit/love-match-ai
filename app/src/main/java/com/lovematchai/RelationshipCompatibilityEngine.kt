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
                "emotion" to "서로의 감정을 알아차리고 표현할 때 어떤 말과 반응이 사랑받는다는 느낌을 줄까요?",
                "conflict" to "서운함이 생겼을 때 감정을 가라앉힐 시간과 다시 연결되는 방법을 어떻게 정할까요?",
                "affection" to "연락·칭찬·함께하는 시간 중 각자가 애정을 가장 잘 느끼는 신호는 무엇인가요?",
                "independence" to "둘만의 시간과 각자의 시간을 어떤 방식으로 조율하면 편안할까요?",
                "communication" to "애정과 관심을 충분히 느끼는 연락·대화 방식은 서로 어떻게 다를까요?",
                "trust" to "연인 사이에서 안심과 신뢰를 느끼게 하는 약속과 경계는 무엇인가요?",
                "romance" to "일상의 편안함과 특별한 이벤트 중 각자가 설렘을 느끼는 순간은 언제인가요?",
                "decision" to "데이트나 생활의 중요한 선택을 누가, 어떤 과정으로 함께 결정하면 좋을까요?",
                "future" to "함께 결정하고 싶은 생활 방식이나 미래 계획은 무엇인가요?",
                "social" to "친구·가족과 함께하는 자리와 둘만의 시간을 어떻게 균형 잡고 싶나요?",
                "care" to "힘든 날 상대에게 가장 받고 싶은 애정 표현이나 실제 도움은 무엇인가요?",
                "stress" to "스트레스를 받을 때 혼자 회복할 시간과 곁에서 함께할 시간을 어떻게 알려줄까요?",
                "intimacy" to "정서적·신체적 친밀감의 속도와 경계를 어떻게 확인하며 맞춰갈까요?",
                "values" to "서로 다르게 중요하게 여기는 가치가 있을 때 어떤 원칙으로 조율할까요?",
                "repair" to "다툰 뒤 사과와 행동 변화 중 무엇이 관계 회복에 도움이 되는지 어떻게 확인할까요?",
                "play" to "함께 웃고 즐거움을 느끼는 데이트나 일상의 방식은 무엇인가요?"
            )
            RelationshipContext.FRIENDSHIP -> mapOf(
                "emotion" to "친구에게 기분이나 고민을 어느 정도 솔직하게 나누는 것이 편안한가요?",
                "conflict" to "친구 사이에 서운함이 생기면 부담 없이 풀기 위해 어떤 대화가 필요할까요?",
                "affection" to "고마움과 우정을 말·연락·도움 중 어떤 방식으로 표현하면 자연스러울까요?",
                "independence" to "각자의 일정과 사생활을 존중하면서 우정을 이어가는 방법은 무엇인가요?",
                "communication" to "연락 빈도와 만나는 방식에서 서로 편안한 기준은 무엇인가요?",
                "trust" to "오래 가는 우정에서 비밀과 약속을 지키기 위해 어떤 기준이 필요할까요?",
                "romance" to "연애 감정과 혼동되지 않도록 친구 사이에서 편안한 친밀감의 경계는 무엇인가요?",
                "decision" to "함께하는 약속이나 모임을 정할 때 의견과 비용을 어떻게 조율하면 좋을까요?",
                "future" to "앞으로 함께 해보고 싶은 활동이나 오래 이어가고 싶은 우정의 모습은 무엇인가요?",
                "social" to "서로의 다른 친구 모임이나 새로운 사람을 소개할 때 어떤 방식이 편안한가요?",
                "care" to "힘든 일이 있을 때 조언·경청·실질적인 도움 중 무엇을 기대하나요?",
                "stress" to "친구가 힘들어할 때 먼저 연락하는 것과 혼자 쉴 시간을 주는 것 중 무엇이 도움이 될까요?",
                "intimacy" to "개인적인 이야기를 나누거나 가까워지는 속도에서 서로 존중할 기준은 무엇인가요?",
                "values" to "생각이 다른 주제에서도 우정을 지키기 위해 서로 존중할 원칙은 무엇인가요?",
                "repair" to "오해가 생긴 뒤 먼저 연락하거나 사과하는 방식 중 무엇이 화해에 도움이 될까요?",
                "play" to "함께 즐길 수 있는 취미·유머·즉흥적인 활동은 무엇인가요?"
            )
            RelationshipContext.WORKPLACE -> mapOf(
                "emotion" to "업무 중 감정이나 부담을 표현할 때 서로에게 전문적이고 존중받는 방식은 무엇인가요?",
                "conflict" to "업무 의견이 다를 때 쟁점을 정리하고 합의에 이르는 절차를 어떻게 정할까요?",
                "affection" to "개인적 친밀감보다 업무상 인정과 감사를 어떤 방식으로 표현하면 좋을까요?",
                "independence" to "집중 업무 시간과 협업 시간을 어떻게 나누면 서로의 생산성을 지킬 수 있을까요?",
                "communication" to "업무 진행 상황과 피드백을 어떤 채널·주기로 공유하면 효율적일까요?",
                "trust" to "협업에서 믿고 맡길 수 있도록 역할·기한·완료 기준을 어떻게 합의할까요?",
                "romance" to "사적인 친밀감과 업무 관계의 경계를 지키기 위해 어떤 기준을 합의하면 좋을까요?",
                "decision" to "업무 의사결정에서 담당자·의견 수렴·최종 승인 기준을 어떻게 명확히 할까요?",
                "future" to "팀 목표와 개인 업무 우선순위를 어떤 기준으로 맞추면 좋을까요?",
                "social" to "회식·팀 모임·비공식 교류 참여에서 서로의 선택과 경계를 어떻게 존중할까요?",
                "care" to "업무 부담이 커졌을 때 동료에게 어떤 지원이나 조정이 현실적으로 도움이 될까요?",
                "stress" to "마감이나 압박이 큰 시기에 업무량과 지원 필요를 어떤 신호로 공유할까요?",
                "intimacy" to "협업에 필요한 정보 공유와 개인 사생활의 경계를 어떻게 구분할까요?",
                "values" to "성과·공정성·성장 등 우선 가치가 다를 때 업무 원칙을 어떻게 맞출까요?",
                "repair" to "실수나 일정 차질이 생겼을 때 책임 공유와 재발 방지 조치를 어떻게 정할까요?",
                "play" to "업무 분위기를 해치지 않으면서 팀에 활력을 주는 유머와 교류 방식은 무엇인가요?"
            )
            RelationshipContext.FAMILY -> mapOf(
                "emotion" to "가족 구성원이 감정을 표현할 때 평가하거나 단정하지 않고 듣는 방법은 무엇인가요?",
                "conflict" to "가족 간 갈등이 커지기 전에 대화를 멈추고 다시 이야기할 기준을 어떻게 정할까요?",
                "affection" to "가족 간 고마움과 애정을 각자가 편안하게 느끼는 방식으로 어떻게 표현할까요?",
                "independence" to "가족의 유대와 각자의 공간·선택권을 어떻게 균형 있게 지킬까요?",
                "communication" to "가족 구성원 모두가 존중받는다고 느끼려면 어떤 대화 습관이 필요할까요?",
                "trust" to "가족 안에서 사생활과 서로의 약속을 존중하는 기준은 무엇인가요?",
                "romance" to "가족 구성원 각자의 연애·배우자 관계와 가족 모임의 경계를 어떻게 존중할까요?",
                "decision" to "가족의 중요한 결정을 할 때 구성원의 의견과 책임을 어떤 방식으로 나눌까요?",
                "future" to "가족의 생활 계획이나 중요한 변화를 어떤 방식으로 함께 논의하면 좋을까요?",
                "social" to "친척 모임과 각자의 대외 관계에서 참석 여부와 개인 시간을 어떻게 존중할까요?",
                "care" to "돌봄이나 도움이 필요할 때 각자가 감당할 수 있는 범위를 어떻게 나눌까요?",
                "stress" to "가족 중 누군가 힘들 때 함께 돕는 방식과 혼자 쉴 시간을 어떻게 조율할까요?",
                "intimacy" to "가족끼리 나누고 싶은 이야기와 개인적으로 간직하고 싶은 영역은 어디까지인가요?",
                "values" to "세대나 생활 방식에 따라 가치관이 다를 때 서로 존중할 공통 원칙은 무엇인가요?",
                "repair" to "오랜 갈등이나 서운함을 풀기 위해 사과·변화·대화 중 무엇부터 시작하면 좋을까요?",
                "play" to "연령과 취향이 달라도 함께 즐길 수 있는 가족 활동은 무엇인가요?"
            )
        }
        return prompts[dimensionId] ?: "이 영역에서 서로에게 바라는 작고 구체적인 행동 한 가지는 무엇인가요?"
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
