package com.lovematchai

/**
 * A grounded, context-specific professional report assembled from the pair
 * compatibility result and each person's independently assessed context profile.
 * It deliberately does not infer unobserved motives or diagnose either person.
 */
data class ProfessionalReportSection(
    val title: String,
    val finding: String,
    val evidence: String,
    val practicalGuidance: String
)

data class ProfessionalRelationshipReport(
    val context: RelationshipContext,
    val headline: String,
    val overview: String,
    val confidence: String,
    val sections: List<ProfessionalReportSection>,
    val sharedStrengths: List<String>,
    val adjustmentPoints: List<String>,
    val conversationPlan: List<String>,
    val weeklyPractice: List<String>,
    val limitations: String
)

object ProfessionalRelationshipReportEngine {
    /**
     * Pair report adapter for the current LOVE DNA comparison flow.
     * Evidence is taken from each person's measured dimension results.
     */
    fun create(
        compatibility: RelationshipCompatibilityReport,
        first: LoveDnaReport,
        second: LoveDnaReport,
        coach: RelationshipCoachPlan
    ): ProfessionalRelationshipReport {
        val firstById = first.dimensions.associateBy { it.dimension.id }
        val secondById = second.dimensions.associateBy { it.dimension.id }
        val sections = compatibility.dimensions
            .sortedByDescending { it.alignmentPercent }
            .take(4)
            .mapNotNull { fit ->
                val a = firstById[fit.dimensionId] ?: return@mapNotNull null
                val b = secondById[fit.dimensionId] ?: return@mapNotNull null
                ProfessionalReportSection(
                    title = fit.title,
                    finding = fit.explanation,
                    evidence = "첫 번째 응답 경향: ${a.tendency} (측정값 ${a.rightPercent}%) / 두 번째 응답 경향: ${b.tendency} (측정값 ${b.rightPercent}%).",
                    practicalGuidance = "첫 번째 사람의 대화 제안: ${a.conversationTip} 두 번째 사람의 대화 제안: ${b.conversationTip}"
                )
            }
        val contextTitle = when (compatibility.context) {
            RelationshipContext.ROMANTIC -> "애정 표현과 친밀감, 갈등 회복을 살펴보는 연인 관계 리포트"
            RelationshipContext.FRIENDSHIP -> "신뢰와 소통, 서로의 생활 리듬을 살펴보는 우정 리포트"
            RelationshipContext.WORKPLACE -> "업무 소통과 판단, 협업 방식을 살펴보는 직장 관계 리포트"
            RelationshipContext.FAMILY -> "돌봄과 기대, 역할과 경계를 살펴보는 가족 관계 리포트"
        }
        val strengths = compatibility.strongestAlignment.take(3).map {
            "${it.title}: 응답 유사도 ${it.alignmentPercent}% — ${it.explanation}"
        }
        val adjustments = compatibility.areasToDiscuss.take(3).map {
            "${it.title}: ${it.explanation} 대화 질문: ${it.conversationPrompt}"
        }
        val coverage = when {
            compatibility.observedCoveragePercent >= 75 -> "비교적 충분한 응답 범위"
            compatibility.observedCoveragePercent >= 35 -> "중간 응답 범위 · 더 깊은 검사를 권장"
            else -> "초기 참고 단계 · 해석에 주의"
        }
        return ProfessionalRelationshipReport(
            context = compatibility.context,
            headline = contextTitle,
            overview = "${compatibility.summary} 두 사람의 실제 LOVE DNA 응답에서 확인된 경향을 비교한 결과입니다.",
            confidence = coverage,
            sections = sections,
            sharedStrengths = strengths,
            adjustmentPoints = adjustments,
            conversationPlan = listOf(coach.nextConversation, coach.firstRequest, coach.secondRequest),
            weeklyPractice = coach.weeklyPractice,
            limitations = "이 분석은 두 사람이 직접 제출한 자기보고 응답에 한정됩니다. 측정되지 않은 행동이나 숨은 의도, 관계의 성공 여부를 판정하지 않습니다. 응답하지 않은 세부 요소는 추정치일 수 있으며, 중요한 결정은 실제 대화와 경험을 함께 고려해 주세요."
        )
    }

    fun create(
        compatibility: RelationshipCompatibilityReport,
        first: RelationshipContextInsightReport,
        second: RelationshipContextInsightReport
    ): ProfessionalRelationshipReport {
        require(first.contextTitle == compatibility.context.label) {
            "첫 번째 프로필의 관계 유형이 궁합 분석과 일치하지 않습니다."
        }
        require(second.contextTitle == compatibility.context.label) {
            "두 번째 프로필의 관계 유형이 궁합 분석과 일치하지 않습니다."
        }

        val context = compatibility.context
        val axisTitles = listOf("교류와 에너지", "정보를 이해하는 방식", "판단과 배려의 균형", "계획과 변화에 대한 태도")
        val sections = first.axisInsights.zip(second.axisInsights).take(4).mapIndexed { index, pair ->
            val (a, b) = pair
            val title = axisTitles[index]
            val finding = if (a.pattern == b.pattern) {
                "두 사람 모두 ${a.pattern} 경향을 보고했어요. 비슷한 방식이 편안함을 줄 수 있지만, 실제 필요는 상황마다 확인하는 것이 좋아요."
            } else {
                "두 사람의 응답 패턴은 서로 다르게 나타났어요. 한쪽의 방식이 더 옳다는 뜻은 아니며, 서로에게 편안한 속도와 표현을 조율하는 것이 중요해요."
            }
            ProfessionalReportSection(
                title = title,
                finding = finding,
                evidence = "첫 번째 응답: ${a.tendency} / 두 번째 응답: ${b.tendency}",
                practicalGuidance = "첫 번째 제안: ${a.watchPoint} 두 번째 제안: ${b.watchPoint}"
            )
        }

        val ranked = compatibility.dimensions.sortedByDescending { it.alignmentPercent }
        val strengths = ranked.take(3).map {
            "${it.title}: 응답 유사도 ${it.alignmentPercent}% — ${it.explanation}"
        }
        val adjustments = compatibility.areasToDiscuss.take(3).map {
            "${it.title}: ${it.explanation} 대화 질문: ${it.conversationPrompt}"
        }
        val prompts = (first.conversationExamples + second.conversationExamples)
            .distinct().take(4)
        val practices = (first.weeklyPractice + second.weeklyPractice)
            .distinct().take(4)

        val confidence = when {
            compatibility.observedCoveragePercent >= 75 -> "비교적 충분한 응답 범위"
            compatibility.observedCoveragePercent >= 35 -> "중간 응답 범위 · 추가 검사 권장"
            else -> "초기 참고 단계 · 해석에 주의"
        }
        val headline = when (context) {
            RelationshipContext.ROMANTIC -> "서로의 애정과 친밀감을 이해하는 관계 리포트"
            RelationshipContext.FRIENDSHIP -> "편안하고 오래가는 우정을 위한 관계 리포트"
            RelationshipContext.WORKPLACE -> "더 나은 협업을 위한 관계 리포트"
            RelationshipContext.FAMILY -> "가족 안의 기대와 경계를 이해하는 관계 리포트"
        }
        val overview = "${compatibility.summary} 두 사람의 관계별 응답에서 확인된 경향을 중심으로 정리했어요. 이 결과는 대화를 시작하기 위한 자료이며 관계의 가치를 판정하지 않아요."

        return ProfessionalRelationshipReport(
            context = context,
            headline = headline,
            overview = overview,
            confidence = confidence,
            sections = sections,
            sharedStrengths = strengths,
            adjustmentPoints = adjustments,
            conversationPlan = prompts,
            weeklyPractice = practices,
            limitations = "분석은 두 사람이 직접 제출한 자기보고 응답에 한정됩니다. 응답하지 않은 상황, 실제 행동, 관계의 안전성이나 상대의 숨은 의도는 판정할 수 없습니다. 응답 범위가 낮으면 결과가 달라질 수 있으며, 중요한 문제는 당사자 간 대화와 실제 경험을 함께 살펴보세요."
        )
    }
}
