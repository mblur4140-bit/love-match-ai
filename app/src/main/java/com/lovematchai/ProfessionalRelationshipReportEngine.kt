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

enum class ProfessionalReportKind {
    CORE_DNA,
    RELATIONSHIP_NBTI,
    PAIR_COMPATIBILITY
}

data class ProfessionalRelationshipReport(
    /** Relationship context is absent for context-neutral assessments such as CORE DNA. */
    val context: RelationshipContext? = null,
    val headline: String,
    val overview: String,
    val confidence: String,
    val sections: List<ProfessionalReportSection>,
    val sharedStrengths: List<String>,
    val adjustmentPoints: List<String>,
    val conversationPlan: List<String>,
    val weeklyPractice: List<String>,
    val limitations: String,
    /** Unlock identity is independent for CORE DNA and each relationship context. */
    val unlockScope: String = context?.name?.lowercase() ?: "core",
    val isPairReport: Boolean = false,
    /** Evidence-qualified individual patterns; these are not personality strengths/defects. */
    val firstPersonStrengths: List<String> = emptyList(),
    val firstPersonGrowthAreas: List<String> = emptyList(),
    val secondPersonStrengths: List<String> = emptyList(),
    val secondPersonGrowthAreas: List<String> = emptyList(),
    val mutualDynamics: List<String> = emptyList()
) {
    val kind: ProfessionalReportKind
        get() = when {
            unlockScope == "core" -> ProfessionalReportKind.CORE_DNA
            isPairReport -> ProfessionalReportKind.PAIR_COMPATIBILITY
            else -> ProfessionalReportKind.RELATIONSHIP_NBTI
        }
}

object ProfessionalRelationshipReportEngine {
    /**
     * Describe only patterns supported by directly measured facets. A preferred
     * response direction is a possible resource, never proof of a skill or virtue.
     */
    private fun observedStrengthNotes(report: LoveDnaReport): List<String> =
        report.dimensions.mapNotNull { item ->
            val measured = item.facets.filterNot { it.isEstimated }
            if (measured.size < 3) return@mapNotNull null
            item to measured
        }.sortedWith(
            compareByDescending<Pair<DimensionResult, List<FacetResult>>> { it.second.size }
                .thenByDescending { kotlin.math.abs(it.first.rightPercent - 50) }
        ).take(4).map { (item, measured) ->
            val names = measured.sortedByDescending { kotlin.math.abs(it.rightPercent - 50) }
                .take(3).joinToString(" · ") { it.name }
            "${item.dimension.title}: '${item.tendency}' 쪽 선호가 직접 측정된 세부 응답 ${measured.size}/${item.facets.size}개에서 관찰됐어요. 특히 ${names} 응답이 단서입니다. 이는 활용 가능한 관계 자원 후보이지, 실제 행동 능력을 증명하는 결과는 아니므로 경험과 함께 확인해 보세요."
        }

    /**
     * Frame pronounced pair differences as mutual adjustment tasks, not defects.
     * A person's needs are taken from their own report, not inferred from the partner.
     */
    private fun individualAdjustmentNotes(
        compatibility: RelationshipCompatibilityReport,
        person: LoveDnaReport,
        other: LoveDnaReport
    ): List<String> {
        val sufficientlySupported = compatibility.observedCoveragePercent >= 35 &&
            compatibility.dimensions.count { it.observedFacetCount >= 2 } >= 2
        if (!sufficientlySupported) return emptyList()
        val personById = person.dimensions.associateBy { it.dimension.id }
        val otherById = other.dimensions.associateBy { it.dimension.id }
        return compatibility.dimensions
            .filter { it.observedFacetCount >= 2 && it.alignmentPercent < 75 }
            .sortedBy { it.alignmentPercent }
            .take(3)
            .mapNotNull { fit ->
                val own = personById[fit.dimensionId] ?: return@mapNotNull null
                val partner = otherById[fit.dimensionId] ?: return@mapNotNull null
                "${fit.title}: 두 사람 모두 직접 답한 세부 항목 ${fit.observedFacetCount}개에서 응답 유사도는 ${fit.alignmentPercent}%예요. 당신은 '${own.tendency}' 쪽을, 상대는 '${partner.tendency}' 쪽을 더 편안하게 선택했어요. 당신에게 중요한 필요는 '${own.possibleNeed}'입니다. 이 필요를 상대에게 구체적으로 알리고, 상대에게도 같은 방식으로 필요한 점을 물어보세요. 이는 결함 판정이 아니라 상호 조율 과제입니다."
            }
    }

    private fun mutualDynamicNotes(compatibility: RelationshipCompatibilityReport): List<String> {
        val measured = compatibility.dimensions.filter { it.observedFacetCount >= 2 }
        if (compatibility.observedCoveragePercent < 35 || measured.size < 2) return emptyList()
        val strongestFirst = measured.sortedByDescending { it.alignmentPercent }
        val highlightCount = (measured.size / 2).coerceAtLeast(1)
        val harmony = strongestFirst.take(highlightCount)
        val harmonyIds = harmony.map { it.dimensionId }.toSet()
        val differences = measured.sortedBy { it.alignmentPercent }
            .filterNot { it.dimensionId in harmonyIds }
            .take(highlightCount)
        return buildList {
            harmony.forEach {
                add("${it.title}: 직접 측정 응답에서 유사도가 ${it.alignmentPercent}%로 나타났어요. 이 공통점을 당연하게 여기기보다 서로에게 왜 편안한지 확인하고 관계의 자원으로 활용해 보세요.")
            }
            differences.forEach {
                add("${it.title}: 직접 측정 응답에서 차이가 관찰됐어요(유사도 ${it.alignmentPercent}%). 누가 맞는지 정하기보다 각자의 필요와 가능한 합의점을 구체적으로 확인하는 것이 중요합니다.")
            }
        }
    }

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
        // A useful pair report must show both natural common ground and
        // the areas that may need active coordination. Showing only the
        // highest-alignment dimensions can hide the most meaningful differences.
        val rankedFits = compatibility.dimensions
            .filter { it.observedFacetCount >= 2 }
            .sortedByDescending { it.alignmentPercent }
        val pairEvidenceSufficient = compatibility.observedCoveragePercent >= 35 && rankedFits.size >= 2
        val reportFits = if (pairEvidenceSufficient) {
            (rankedFits.take(2) + rankedFits.asReversed().take(2))
                .distinctBy { it.dimensionId }
                .take(4)
        } else emptyList()
        val sections = if (reportFits.isEmpty()) {
            listOf(
                ProfessionalReportSection(
                    title = "추가 응답이 필요한 이유",
                    finding = "두 사람의 직접 응답 범위 또는 비교 가능한 영역 수가 아직 충분하지 않아 관계 패턴을 단정하지 않았습니다.",
                    evidence = "전체 직접 비교 응답 범위 ${compatibility.observedCoveragePercent}% · 두 사람이 각각 직접 답한 세부 항목이 두 개 이상인 영역 ${rankedFits.size}개.",
                    practicalGuidance = "두 사람이 같은 관계 맥락을 떠올리며 LOVE DNA 검사를 더 진행한 뒤 다시 비교해 주세요. 지금은 개인별 성향 단서만 참고하고 서로의 차이를 결론처럼 받아들이지 않는 것이 좋습니다."
                )
            )
        } else reportFits.mapNotNull { fit ->
                val a = firstById[fit.dimensionId] ?: return@mapNotNull null
                val b = secondById[fit.dimensionId] ?: return@mapNotNull null
                ProfessionalReportSection(
                    title = fit.title,
                    finding = fit.explanation,
                    evidence = "두 사람 모두 직접 답한 세부 항목 ${fit.observedFacetCount}/${fit.totalFacetCount}개를 비교했습니다. 첫 번째 응답 경향: ${a.tendency} (영역 응답값 ${a.rightPercent}%) / 두 번째 응답 경향: ${b.tendency} (영역 응답값 ${b.rightPercent}%).",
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
            limitations = "이 분석은 두 사람이 직접 제출한 자기보고 응답에 한정됩니다. 측정되지 않은 행동이나 숨은 의도, 관계의 성공 여부를 판정하지 않습니다. 응답하지 않은 세부 요소는 추정치일 수 있으며, 중요한 결정은 실제 대화와 경험을 함께 고려해 주세요. 강점·보완점은 인격이나 능력의 판정이 아니라, 현재 응답에서 확인된 관계 방식과 조율 과제를 설명합니다.",
            isPairReport = true,
            firstPersonStrengths = observedStrengthNotes(first),
            firstPersonGrowthAreas = individualAdjustmentNotes(compatibility, first, second),
            secondPersonStrengths = observedStrengthNotes(second),
            secondPersonGrowthAreas = individualAdjustmentNotes(compatibility, second, first),
            mutualDynamics = mutualDynamicNotes(compatibility)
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
            limitations = "분석은 두 사람이 직접 제출한 자기보고 응답에 한정됩니다. 응답하지 않은 상황, 실제 행동, 관계의 안전성이나 상대의 숨은 의도는 판정할 수 없습니다. 응답 범위가 낮으면 결과가 달라질 수 있으며, 중요한 문제는 당사자 간 대화와 실제 경험을 함께 살펴보세요. 강점과 보완점은 성격의 우열이 아니라 각자 보고한 관계 선호와 조율 과제를 뜻합니다.",
            isPairReport = true,
            firstPersonStrengths = first.axisInsights.take(4).map {
                "${it.axisLabel}: ${it.helpfulSide} 실제 관계에서 이 방식이 도움이 된 장면을 확인해 보세요."
            },
            firstPersonGrowthAreas = first.axisInsights.take(4).map {
                "${it.axisLabel}: ${it.watchPoint} 약점으로 단정하기보다 상황에 따라 조정할 수 있는 행동으로 살펴보세요."
            },
            secondPersonStrengths = second.axisInsights.take(4).map {
                "${it.axisLabel}: ${it.helpfulSide} 실제 관계에서 이 방식이 도움이 된 장면을 확인해 보세요."
            },
            secondPersonGrowthAreas = second.axisInsights.take(4).map {
                "${it.axisLabel}: ${it.watchPoint} 약점으로 단정하기보다 상황에 따라 조정할 수 있는 행동으로 살펴보세요."
            },
            mutualDynamics = sections.take(4).map { "${it.title}: ${it.finding}" }
        )
    }
}


/** Individual professional reports for CORE DNA and the four independent relationship NBTI assessments. */
object ProfessionalAssessmentReportEngine {
    fun createCore(report: LoveDnaReport): ProfessionalRelationshipReport {
        val measuredFacets = report.dimensions.sumOf { item -> item.facets.count { !it.isEstimated } }
        val totalFacets = report.dimensions.sumOf { it.facets.size }
        val coverage = if (report.totalCount == 0) 0 else report.answeredCount * 100 / report.totalCount
        val sections = report.dimensions.map { item ->
            val measured = item.facets.filterNot { it.isEstimated }
            val facetEvidence = if (measured.isEmpty()) {
                "이 영역의 세부 항목은 직접 측정된 값이 없습니다."
            } else {
                "직접 측정된 세부 항목 ${measured.size}/${item.facets.size}: " +
                    measured.joinToString(", ") { "${it.name} ${it.rightPercent}%" } +
                    ". 직접 측정되지 않은 항목은 근거와 구분해 해석합니다."
            }
            val scoreInterpretation = when {
                item.rightPercent < 40 -> "이번 응답은 '${item.dimension.leftPole}' 쪽을 더 편안하게 선택한 결과예요. 이는 해당 방식이 익숙하거나 선호될 수 있다는 뜻이지, 반대 방식을 할 수 없다는 뜻은 아닙니다."
                item.rightPercent > 60 -> "이번 응답은 '${item.dimension.rightPole}' 쪽을 더 편안하게 선택한 결과예요. 선호가 뚜렷해도 상황에 따라 다른 방식을 선택할 수 있습니다."
                else -> "이번 응답은 양쪽 방향이 비교적 균형에 가까워요. 맥락에 따라 두 방식을 조절할 여지가 있다는 해석이 적절합니다."
            }
            ProfessionalReportSection(
                title = item.dimension.title,
                finding = "${item.insight} 측정 해석: ${scoreInterpretation}",
                evidence = "상위 영역 점수 ${item.rightPercent}% · ${item.tendency}. ${facetEvidence}",
                practicalGuidance = "상황 적용: ${item.dimension.description}과 관련된 실제 장면을 하나 떠올리고, 당시의 목표·상대·시간 압박·감정 상태를 기록해 보세요. 나에게 필요한 조건: ${item.possibleNeed} 대화에서 시도할 표현: ${item.conversationTip} 행동 실험: 다음에 비슷한 상황이 오면 익숙한 방식과 대안 방식 중 하나를 의식적으로 선택하고, 결과가 어떻게 달라졌는지 확인해 보세요. 점검 질문: '이 선택은 내가 중요하게 여기는 필요를 충족했는가, 상대에게도 이해 가능한 방식이었는가?'"
            )
        }
        val ranked = report.dimensions.sortedByDescending { kotlin.math.abs(it.rightPercent - 50) }
        val stronglyTilted = ranked.filter { kotlin.math.abs(it.rightPercent - 50) >= 20 }
        val balanced = ranked.filter { kotlin.math.abs(it.rightPercent - 50) <= 10 }
        val developing = ranked.filter { kotlin.math.abs(it.rightPercent - 50) in 11..19 }
        val patternSummary = when {
            ranked.isEmpty() -> "분석할 핵심 영역이 아직 충분하지 않습니다."
            stronglyTilted.isEmpty() -> "현재 응답에서는 한쪽으로 뚜렷하게 기운 영역보다 균형에 가까운 영역이 많습니다."
            else -> "현재 응답에서는 ${stronglyTilted.size}개 영역에서 한쪽 선호가 비교적 뚜렷하게 나타났습니다."
        }
        val profileSection = ProfessionalReportSection(
            title = "영역 간 패턴과 해석",
            finding = "${report.dimensions.size}개 핵심 영역 중 ${stronglyTilted.size}개는 한쪽 선호가 비교적 뚜렷하고, ${balanced.size}개는 균형에 가까우며, ${developing.size}개는 중간 정도의 기울기를 보입니다. ${patternSummary} 영역별 차이는 모순이라기보다 주제와 상황에 따라 편안한 방식이 달라질 수 있다는 단서입니다.",
            evidence = "전체 응답 ${report.answeredCount}/${report.totalCount}개 · 직접 측정된 세부 요소 ${measuredFacets}/${totalFacets}개 · 영역별 점수는 자기보고 응답으로 계산했습니다. 한쪽 선호 기준은 50%에서 20%p 이상, 균형 기준은 10%p 이내입니다.",
            practicalGuidance = buildString {
                append("선호가 뚜렷한 영역에서는 그 방식이 도움이 되는 상황과 불편해지는 상황을 각각 기록해 보세요. ")
                append("균형에 가까운 영역은 고정된 장점으로 단정하지 말고 상황에 따라 선택할 수 있는 영역으로 살펴보세요.")
            }
        )
        val prioritySection = ProfessionalReportSection(
            title = "이번 달 자기이해 우선순위",
            finding = ranked.take(2).joinToString(" · ") { "${it.dimension.title}: ${it.tendency}" }
                .ifBlank { "현재 우선순위를 정할 만큼의 영역별 응답이 없습니다." },
            evidence = "우선순위는 50%에서 벗어난 정도를 기준으로 선정했습니다. 이는 중요도나 능력의 순위가 아니라 응답 경향을 더 자세히 살펴볼 후보입니다.",
            practicalGuidance = ranked.take(2).joinToString(" ") {
                "${it.dimension.title}: ${it.possibleNeed} 실제 상황에서 이 필요가 언제 중요해지는지 한 번 기록해 보세요."
            }.ifBlank { "검사를 더 완료한 뒤 관심 있는 영역부터 살펴보세요." }
        )
        val strengths = ranked.take(4).map { "${it.dimension.title}: ${it.insight}" }
        val adjustments = ranked.take(4).map { "${it.dimension.title}: ${it.possibleNeed}" }
        val confidence = when {
            coverage >= 80 && measuredFacets >= totalFacets / 2 -> "응답 범위가 넓고 직접 측정된 세부 항목이 충분한 편 · 응답 ${report.answeredCount}/${report.totalCount}"
            coverage >= 40 -> "중간 응답 범위 · 일부 세부 해석은 제한적 · 응답 ${report.answeredCount}/${report.totalCount}"
            else -> "초기 참고 단계 · 추가 응답 전까지 해석에 주의 · 응답 ${report.answeredCount}/${report.totalCount}"
        }
        return ProfessionalRelationshipReport(
            context = null,
            headline = "나의 CORE DNA 심층 성향 분석",
            overview = "이번 CORE DNA 응답에서 확인된 ${report.dimensions.size}개 핵심 영역을 분석합니다. 가장 두드러진 경향뿐 아니라 영역별 선호와 세부 응답의 범위를 함께 살펴봅니다. 이 결과는 고정된 성격 판정이 아니라 현재 자기보고 응답의 요약입니다.",
            confidence = confidence,
            sections = listOf(profileSection, prioritySection) + sections,
            sharedStrengths = strengths,
            adjustmentPoints = adjustments,
            conversationPlan = ranked.take(4).map { "${it.dimension.title}: ${it.conversationTip}" },
            weeklyPractice = buildList {
                ranked.take(2).forEach { item ->
                    add("${item.dimension.title}: 이번 주 실제 상황 한 가지를 기록하고, ${item.possibleNeed}이 필요한 순간이었는지 돌아보세요.")
                }
                add("편안했던 관계 장면과 불편했던 장면을 하나씩 기록하고 사람·목표·환경의 차이를 비교해 보세요.")
                add("익숙한 소통 방식 하나와 대안 하나를 정해 부담이 적은 상황에서 번갈아 시도해 보세요.")
                add("상대의 의도를 추측하기 전에 관찰한 사실과 내가 붙인 해석을 나누어 확인해 보세요.")
            }.distinct().take(5),
            limitations = "분석은 현재 검사에서 제출한 자기보고 응답과 측정된 세부 항목에 한정됩니다. 점수는 능력·가치·정신건강 상태를 측정하지 않으며 상대의 마음이나 실제 행동을 직접 확인한 결과도 아닙니다. 질문 수가 적거나 응답이 상황에 따라 달라질 수 있으므로 중요한 판단은 실제 경험과 대화를 함께 고려해 주세요.",
            unlockScope = "core"
        )
    }

    fun createContext(report: RelationshipContextInsightReport, nuance: MbtiNuanceReport): ProfessionalRelationshipReport {
        val context = RelationshipContext.values().firstOrNull { it.label == report.contextTitle }
            ?: error("지원하지 않는 관계 유형입니다.")
        val nuanceByAxis = nuance.axes.associateBy { it.axisLabel }
        val axisSections = report.axisInsights.map { insight ->
            val measured = nuanceByAxis[insight.axisLabel]
            val evidence = if (measured == null) {
                "세부 응답 일관성 자료가 연결되지 않아 패턴 라벨만 근거로 사용합니다."
            } else {
                "응답 ${measured.answeredCount}개 · 방향 일관성 ${measured.directionalConsistencyPercent}% · 응답 표준편차 ${"%.2f".format(java.util.Locale.ROOT, measured.standardDeviation)} · ${measured.pattern}"
            }
            val patternMeaning = when (measured?.pattern ?: insight.pattern) {
                "비교적 일관된 경향" -> "반복 응답에서 한 방향의 선택이 비교적 꾸준했습니다. 익숙한 선호일 가능성이 있지만 모든 상황에서 고정적으로 나타난다고 볼 수는 없습니다."
                "뚜렷한 기울기" -> "한 방향을 더 자주 선택했지만, 선호의 강도와 실제 행동 능력은 구분해야 합니다."
                "완만한 기울기" -> "한 방향으로 약간 기울었으나 반대 방식도 충분히 활용할 여지가 있습니다."
                "상황에 따라 달라짐" -> "서로 다른 방향의 선택이 함께 나타났습니다. 관계 상대, 역할, 피로도, 목표에 따라 선택 조건이 달라지는지 확인해야 합니다."
                "균형에 가까움" -> "두 방향 중 하나가 뚜렷하게 앞서지 않았습니다. 우유부단함으로 해석하기보다 상황에 맞춘 조절 가능성을 살펴볼 수 있습니다."
                else -> "직접 응답이 충분하지 않아 현재 해석은 잠정적입니다. 이 축의 성향을 단정하지 않습니다."
            }
            ProfessionalReportSection(
                title = insight.axisLabel,
                finding = listOf(measured?.explanation, insight.tendency, patternMeaning, insight.helpfulSide)
                    .filterNotNull().filter { it.isNotBlank() }.distinct().joinToString(" "),
                evidence = evidence + if (measured != null) " 선호 방향 점수 ${measured.rightPercent}% · 응답 분산 ${"%.2f".format(java.util.Locale.ROOT, measured.standardDeviation)}. 점수는 선택 경향을 요약하며 능력이나 인격의 척도가 아닙니다." else "",
                practicalGuidance = "관계에서 활용할 자원: ${insight.helpfulSide} 점검할 위험: ${insight.watchPoint} 실천: ${insight.conversationPrompt} 확인 질문: '${insight.axisLabel}에서 내가 편안함을 느끼는 조건과 부담을 느끼는 조건은 각각 무엇인가?'"
            )
        }
        val learningSections = nuance.knowledgeCards.take(4).map { knowledge ->
            ProfessionalReportSection(
                title = "${knowledge.domain} · ${knowledge.title}",
                finding = knowledge.explanation,
                evidence = "검사에서 관찰된 패턴을 이해하기 위한 교육 자료입니다. 개인의 심리 상태를 진단하는 근거는 아닙니다. 관련성: ${knowledge.relevance}. 참고 이론: ${knowledge.sourceNotes.joinToString("; ")}",
                practicalGuidance = knowledge.practice
            )
        }
        val lowCoverage = nuance.axes.count { it.pattern == "응답 더 필요" }
        val consistentAxes = nuance.axes.filter { it.pattern == "비교적 일관된 경향" || it.pattern == "뚜렷한 기울기" }
        val flexibleAxes = nuance.axes.filter { it.pattern == "상황에 따라 달라짐" || it.pattern == "균형에 가까움" || it.pattern == "완만한 기울기" }
        val lowEvidenceAxes = nuance.axes.filter { it.pattern == "응답 더 필요" }
        val consistencySection = ProfessionalReportSection(
            title = "전체 프로필 · 응답 일관성과 상황별 변화",
            finding = nuance.overallExplanation + " 네 축을 함께 보면 일관된 선호가 관찰된 영역은 ${consistentAxes.size}개, 균형·상황 변화 가능성이 관찰된 영역은 ${flexibleAxes.size}개, 추가 응답이 필요한 영역은 ${lowEvidenceAxes.size}개입니다. 이 조합은 단일 유형 코드보다 관계에서 어떤 방식이 언제 편안한지 이해하는 데 활용해야 합니다.",
            evidence = nuance.axes.joinToString(" · ") { axis ->
                "${axis.axisLabel}: ${axis.answeredCount}개 응답, 선호 점수 ${axis.rightPercent}%, 방향 일관성 ${axis.directionalConsistencyPercent}%, 표준편차 ${"%.2f".format(java.util.Locale.ROOT, axis.standardDeviation)}, ${axis.pattern}"
            },
            practicalGuidance = nuance.reflectionPrompt + " 일주일 동안 이 네 축과 관련된 실제 장면을 기록하고, 응답과 일치한 행동·달랐던 행동을 각각 하나씩 찾아보세요. 달랐던 이유를 상대·역할·목표·컨디션으로 나누어 점검하면 해석을 구체화할 수 있습니다."
        )
        val confidence = when {
            lowCoverage == 0 && nuance.axes.all { it.answeredCount >= 8 } -> "네 축 모두 분석 가능한 응답 확보 · 축별 실제 응답 수와 일관성 반영"
            lowCoverage == 0 -> "기본 응답 확보 · 상황별 차이와 혼합 패턴을 함께 고려"
            else -> "${lowCoverage}개 축의 응답 근거가 부족함 · 해당 축은 임시 해석"
        }
        return ProfessionalRelationshipReport(
            context = context,
            headline = "${context.label} 관계 NBTI 심층 분석",
            overview = "${report.overview} 네 가지 선호 축을 유형 코드 하나로 단정하지 않고, 응답 방향·일관성·상황에 따른 변화와 관계 맥락을 함께 해석합니다.",
            confidence = confidence,
            sections = (listOf(consistencySection) + axisSections + learningSections).take(9),
            sharedStrengths = report.sharedStrengths.take(4),
            adjustmentPoints = report.carePoints.take(4),
            conversationPlan = report.conversationExamples.take(4),
            weeklyPractice = report.weeklyPractice.take(5),
            limitations = "이 분석은 해당 관계 유형을 떠올리며 답한 자기보고 응답에 기반합니다. NBTI 코드는 공식 MBTI 검사나 임상 평가가 아니며, 직장·가족·연인·친구 관계에서의 행동을 확정하지 않습니다. 낮은 응답 수, 혼합 응답, 역할과 상황의 차이는 해석의 불확실성을 높일 수 있습니다. 상대의 의도나 관계의 안전성을 점수만으로 판단하지 마세요.",
            unlockScope = context.name.lowercase()
        )
    }
}

/**
 * Single publication entry point for all professional report types.
 * Analysis engines remain independent; this facade only normalizes publication routing.
 */
object ProfessionalReportPublisher {
    fun publishCore(report: LoveDnaReport): ProfessionalRelationshipReport =
        ProfessionalAssessmentReportEngine.createCore(report)

    fun publishRelationship(
        report: RelationshipContextInsightReport,
        nuance: MbtiNuanceReport
    ): ProfessionalRelationshipReport =
        ProfessionalAssessmentReportEngine.createContext(report, nuance)

    fun publishPair(
        compatibility: RelationshipCompatibilityReport,
        first: LoveDnaReport,
        second: LoveDnaReport,
        coach: RelationshipCoachPlan
    ): ProfessionalRelationshipReport =
        ProfessionalRelationshipReportEngine.create(compatibility, first, second, coach)

    fun publishPair(
        compatibility: RelationshipCompatibilityReport,
        first: RelationshipContextInsightReport,
        second: RelationshipContextInsightReport
    ): ProfessionalRelationshipReport =
        ProfessionalRelationshipReportEngine.create(compatibility, first, second)
}

