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
            "${item.dimension.title}: '${item.tendency}' 쪽 선호가 직접 측정된 세부 응답 ${measured.size}/${item.facets.size}개에서 확인됐어요. 특히 ${names} 응답이 단서입니다. 이는 활용 가능한 관계 자원 후보이지, 실제 행동 능력을 증명하는 결과는 아니므로 경험과 함께 확인해 보세요."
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
            compatibility.dimensions.count { it.observedFacetCount >= 3 } >= 2
        if (!sufficientlySupported) return emptyList()
        val personById = person.dimensions.associateBy { it.dimension.id }
        val otherById = other.dimensions.associateBy { it.dimension.id }
        return compatibility.dimensions
            .filter { it.observedFacetCount >= 3 && it.alignmentPercent < 75 }
            .sortedBy { it.alignmentPercent }
            .take(3)
            .mapNotNull { fit ->
                val own = personById[fit.dimensionId] ?: return@mapNotNull null
                val partner = otherById[fit.dimensionId] ?: return@mapNotNull null
                "${fit.title}: 두 사람 모두 직접 답한 세부 항목 ${fit.observedFacetCount}개에서 응답 유사도는 ${fit.alignmentPercent}%예요. 당신은 '${own.tendency}' 쪽을, 상대는 '${partner.tendency}' 쪽을 더 편안하게 선택했어요. 당신에게 중요한 필요는 '${own.possibleNeed}'입니다. 이 필요를 상대에게 구체적으로 알리고, 상대에게도 같은 방식으로 필요한 점을 물어보세요. 이는 결함 판정이 아니라 상호 조율 과제입니다."
            }
    }

    private fun mutualDynamicNotes(compatibility: RelationshipCompatibilityReport): List<String> {
        val measured = compatibility.dimensions.filter { it.observedFacetCount >= 3 }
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
                add("${it.title}: 직접 측정 응답에서 차이가 확인됐어요(유사도 ${it.alignmentPercent}%). 누가 맞는지 정하기보다 각자의 필요와 가능한 합의점을 구체적으로 확인하는 것이 중요합니다.")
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
            .filter { it.observedFacetCount >= 3 }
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
            val firstInsufficient = a.pattern == "응답 더 필요"
            val secondInsufficient = b.pattern == "응답 더 필요"
            val finding = when {
                firstInsufficient && secondInsufficient ->
                    "두 사람 모두 이 영역의 직접 응답 근거가 부족해 아직 비교하지 않았습니다. 추가 응답이 쌓이면 각자 편안한 방식을 살펴볼 수 있어요."
                firstInsufficient ->
                    "첫 번째 사람의 이 영역은 직접 응답 근거가 부족해 두 사람의 패턴 비교를 보류했습니다. 추가 응답 후 함께 살펴보세요."
                secondInsufficient ->
                    "두 번째 사람의 이 영역은 직접 응답 근거가 부족해 두 사람의 패턴 비교를 보류했습니다. 추가 응답 후 함께 살펴보세요."
                a.pattern == b.pattern ->
                    "두 사람 모두 ${a.pattern} 경향을 보였어요. 비슷한 방식이 편안함을 줄 수 있지만, 실제 필요는 상황마다 확인하는 것이 좋아요."
                else ->
                    "두 사람의 응답 패턴은 서로 다르게 나타났어요. 한쪽의 방식이 더 옳다는 뜻은 아니며, 서로에게 편안한 속도와 표현을 조율하는 것이 중요해요."
            }
            ProfessionalReportSection(
                title = title,
                finding = finding,
                evidence = "첫 번째 응답: ${a.tendency} / 두 번째 응답: ${b.tendency}",
                practicalGuidance = "첫 번째 제안: ${a.watchPoint} 두 번째 제안: ${b.watchPoint}"
            )
        }

        val reportable = compatibility.dimensions.filter { it.observedFacetCount >= 3 }
        val ranked = if (compatibility.observedCoveragePercent >= 35 && reportable.size >= 2) {
            reportable.sortedByDescending { it.alignmentPercent }
        } else emptyList()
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
            firstPersonStrengths = first.axisInsights.filter { it.pattern != "응답 더 필요" }.take(4).map {
                "${it.axisLabel}: ${it.helpfulSide} 실제 관계에서 이 방식이 도움이 된 장면을 확인해 보세요."
            },
            firstPersonGrowthAreas = first.axisInsights.filter { it.pattern != "응답 더 필요" }.take(4).map {
                "${it.axisLabel}: ${it.watchPoint} 약점으로 단정하기보다 상황에 따라 조정할 수 있는 행동으로 살펴보세요."
            },
            secondPersonStrengths = second.axisInsights.filter { it.pattern != "응답 더 필요" }.take(4).map {
                "${it.axisLabel}: ${it.helpfulSide} 실제 관계에서 이 방식이 도움이 된 장면을 확인해 보세요."
            },
            secondPersonGrowthAreas = second.axisInsights.filter { it.pattern != "응답 더 필요" }.take(4).map {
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
            val directResponses = report.responses.filter { it.dimensionId == item.dimension.id }
            val responseEvidenceText = directResponses
                .sortedByDescending { kotlin.math.abs(it.scoredValue - 3) }
                .take(3)
                .joinToString(" ") { response ->
                    "실제 문항 '${response.prompt}'에서 '${response.selectedChoice}'를 선택했습니다(성향 반영값 ${response.scoredValue}/5)."
                }
            val responseTagText = directResponses
                .flatMap { it.evidenceTags }
                .distinct()
                .take(5)
                .joinToString("·") { it.replace('_', ' ') }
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
                finding = buildString {
                    append(item.insight)
                    append(" ")
                    append(scoreInterpretation)
                    if (responseEvidenceText.isNotBlank()) {
                        append(" 실제 질문에 대한 선택을 함께 보면 ")
                        append(responseEvidenceText)
                        if (responseTagText.isNotBlank()) {
                            append(" 선택에서 확인된 구체적인 단서는 ${responseTagText}입니다.")
                        }
                    } else {
                        append(" 이 영역은 질문별 원문 응답 근거가 현재 리포트에 포함되지 않아 점수 중심의 잠정 해석입니다.")
                    }
                    if (measured.size >= 2) {
                        val low = measured.filter { it.rightPercent <= 25 }
                        val high = measured.filter { it.rightPercent >= 75 }
                        if (low.isNotEmpty() && high.isNotEmpty()) {
                            append(" 특히 ")
                            append(low.joinToString("·") { it.name })
                            append("에서는 한쪽 선택이, ")
                            append(high.joinToString("·") { it.name })
                            append("에서는 반대 방향 선택이 함께 확인됐습니다. 이는 한 가지 성향으로 단순화하기보다 주제별로 편안한 반응이 달라질 수 있음을 보여주는 단서입니다.")
                        } else {
                            val standout = measured.sortedByDescending { kotlin.math.abs(it.rightPercent - 50) }.take(2)
                            append(" 세부 응답에서는 ")
                            append(standout.joinToString("·") { "${it.name} ${it.rightPercent}%" })
                            append("가 비교적 뚜렷한 단서로 나타났습니다. 이 선택이 실제 생활에서 언제 나타나는지 구체적인 장면과 함께 확인하는 것이 좋습니다.")
                        }
                    } else {
                        append(" 직접 측정된 세부 응답이 충분하지 않아 이 영역의 설명은 전체 점수에 기반한 잠정 해석입니다.")
                    }
                },
                evidence = "상위 영역 점수 ${item.rightPercent}% · ${item.tendency}. ${facetEvidence}" +
                    if (directResponses.isEmpty()) "" else " 질문별 직접 응답 ${directResponses.size}개가 분석에 반영됐습니다.",
                practicalGuidance = buildString {
                    append("이 영역이 실제로 작동하는 장면: ${item.dimension.description}과 관련해 최근 경험한 일을 하나 떠올려 보세요. 당시 상대와의 관계, 내가 이루려던 목표, 시간 압박, 감정 상태를 함께 기록하면 응답의 맥락을 더 정확히 이해할 수 있습니다. ")
                    append("현재 응답에서 중요할 수 있는 조건: ${item.possibleNeed} ")
                    append("대화에서 시도할 표현: ${item.conversationTip} ")
                    append("작은 행동 실험: 다음 비슷한 상황에서 익숙한 방식과 대안 방식을 각각 한 번씩 시도하고, 어느 쪽이 상황과 필요에 더 잘 맞았는지 비교해 보세요. ")
                    append("성찰 질문: '내가 선택한 방식은 그 순간 무엇을 지키려는 선택이었나? 다른 선택을 했다면 무엇이 달라졌을까?'")
                }
            )
        }
        val contextProfiles = report.contextProfiles.filter { it.answeredCount > 0 }
        val contextComparisonSection = if (contextProfiles.size >= 2) {
            val contextComparisons = report.dimensions.mapNotNull { dimension ->
                val observations = contextProfiles.mapNotNull { profile ->
                    profile.dimensions.firstOrNull { it.dimensionId == dimension.dimension.id }
                        ?.takeIf { it.answeredCount >= 3 }
                        ?.let { profile.contextKey to it }
                }
                if (observations.size < 2) null else {
                    val range = observations.maxOf { it.second.rightPercent } - observations.minOf { it.second.rightPercent }
                    Triple(dimension, observations, range)
                }
            }.sortedByDescending { it.third }
            val notableDifferences = contextComparisons.filter { it.third >= 20 }.take(4)
            ProfessionalReportSection(
                title = "생활 맥락에 따라 달라지는 반응",
                finding = buildString {
                    append("일상생활·일과 학습·친구 및 공동 활동의 응답을 하나의 점수로만 해석하지 않고 각각 나누어 살펴봤습니다. ")
                    if (contextComparisons.isEmpty()) {
                        append("각 생활 맥락에서 같은 영역에 직접 응답한 문항이 3개 이상 확보된 비교 대상이 없어, 맥락별 선호 차이를 해석하지 않았습니다.")
                    } else if (notableDifferences.isEmpty()) {
                        append("비교 가능한 맥락별 응답에서는 큰 점수 범위가 확인되지 않았습니다. 이는 세 상황에서 행동이 완전히 같다는 증거가 아니라, 이번 응답에서 큰 차이가 확인되지 않았다는 뜻입니다.")
                    } else {
                        notableDifferences.forEach { (dimension, observations, range) ->
                            append(dimension.dimension.title).append(": ")
                            append(observations.joinToString(" · ") { (context, result) -> "${context} ${result.rightPercent}%" })
                            append(" (맥락 간 범위 ${range}%p). ")
                        }
                        append("같은 영역에서도 생활 장면에 따라 편안하게 선택한 방식이 달라질 수 있습니다. 어느 한 결과를 진짜 성향으로 단정하지 말고, 당시의 역할·목표·시간 압박·함께한 사람을 비교해 보세요.")
                    }
                },
                evidence = "맥락별 직접 응답: " + contextProfiles.joinToString(" · ") { "${it.contextKey} ${it.answeredCount}개" } +
                    ". 각 점수는 해당 맥락에서 직접 응답한 문항만 사용하며, 응답이 없는 맥락은 추정해 채우지 않습니다.",
                practicalGuidance = "점수 차이가 나타난 영역에서 실제 경험을 하나씩 떠올려 보세요. 일상과 일·학습, 친구·공동 활동에서 내가 맡은 역할과 기대가 무엇이었는지, 시간과 에너지가 충분했는지, 함께한 사람과의 관계가 어땠는지 기록하면 차이가 생긴 조건을 더 구체적으로 이해할 수 있습니다."
            )
        } else null
        val ranked = report.dimensions
            .filter { item -> report.responses.count { it.dimensionId == item.dimension.id } >= 3 }
            .sortedByDescending { kotlin.math.abs(it.rightPercent - 50) }
        val stronglyTilted = ranked.filter { kotlin.math.abs(it.rightPercent - 50) >= 20 }
        val balanced = ranked.filter { kotlin.math.abs(it.rightPercent - 50) <= 10 }
        val developing = ranked.filter { kotlin.math.abs(it.rightPercent - 50) in 11..19 }
        val patternSummary = when {
            ranked.isEmpty() -> "분석할 핵심 영역이 아직 충분하지 않습니다."
            stronglyTilted.isEmpty() -> "현재 응답에서는 한쪽으로 뚜렷하게 기운 영역보다 균형에 가까운 영역이 많습니다."
            else -> "현재 응답에서는 ${stronglyTilted.size}개 영역에서 한쪽 선호가 비교적 뚜렷하게 나타났습니다."
        }
        val responseHighlights = report.responses
            .groupBy { it.dimensionId }
            .values
            .mapNotNull { responses ->
                responses.maxByOrNull { kotlin.math.abs(it.scoredValue - 3) }
            }
            .sortedByDescending { kotlin.math.abs(it.scoredValue - 3) }
            .take(5)
        val responseStorySection = ProfessionalReportSection(
            title = "실제 질문과 선택에서 발견한 나의 모습",
            finding = if (responseHighlights.isEmpty()) {
                "현재 리포트에는 질문별 원문 응답이 연결되지 않아 구체적인 선택 장면을 서술하기 어렵습니다. 아래 영역별 점수와 세부 측정값은 참고용으로만 살펴봐 주세요."
            } else {
                responseHighlights.joinToString(" ") { response ->
                    "${response.dimensionTitle} 영역의 '${response.prompt}'라는 질문에서 '${response.selectedChoice}'를 선택했습니다. 이 선택은 해당 상황에서 ${response.facetName}과 관련해 편안하게 느끼는 방향을 보여주는 자기보고 단서입니다."
                }
            },
            evidence = "검사에서 직접 답한 질문 ${report.responses.size}개를 보존해 분석에 연결했습니다. 각 문항의 선택은 질문이 제시한 상황 안에서만 해석하며, 실제 행동을 관찰한 결과로 간주하지 않습니다.",
            practicalGuidance = "위 질문 중 가장 마음에 남는 장면 하나를 골라 실제 경험을 떠올려 보세요. 그때의 상대와 환경, 내가 지키려던 것, 선택 이후의 결과를 기록하면 점수만으로는 드러나지 않는 선택의 맥락을 이해하는 데 도움이 됩니다."
        )
        val responsePatterns = report.responses
            .groupBy { it.dimensionId }
            .mapNotNull { (dimensionId, responses) ->
                if (responses.size < 2) return@mapNotNull null
                val dimension = report.dimensions.firstOrNull { it.dimension.id == dimensionId }
                    ?: return@mapNotNull null
                val spread = (responses.maxOf { it.scoredValue } - responses.minOf { it.scoredValue })
                Triple(dimension, responses, spread)
            }
        val variedResponsePatterns = responsePatterns
            .filter { it.third >= 3 }
            .sortedByDescending { it.third }
            .take(3)
        val similarResponsePatterns = responsePatterns
            .filter { it.third <= 1 && it.second.size >= 3 }
            .sortedByDescending { it.second.size }
            .take(3)
        val responseFlowSection = ProfessionalReportSection(
            title = "상황에 따라 달라지는 선택의 흐름",
            finding = buildString {
                if (variedResponsePatterns.isEmpty() && similarResponsePatterns.isEmpty()) {
                    append("같은 영역 안에서 질문별 선택의 차이나 유사한 방향을 비교할 만큼 충분한 응답이 확보되지 않았습니다. 각 문항의 결과를 따로 살펴보는 것이 더 정확합니다.")
                } else {
                    if (variedResponsePatterns.isNotEmpty()) {
                        append("같은 영역 안에서도 질문에 따라 선택 강도가 달라진 부분이 있습니다. ")
                        variedResponsePatterns.forEach { (dimension, responses, spread) ->
                            val low = responses.minBy { it.scoredValue }
                            val high = responses.maxBy { it.scoredValue }
                            append("${dimension.dimension.title}에서는 '${low.prompt}'(${low.selectedChoice})와 '${high.prompt}'(${high.selectedChoice})의 응답 차이가 나타났습니다. ")
                            if (low.context.isNotBlank() || high.context.isNotBlank()) {
                                append("각 문항이 제시한 상황은 '${low.context}'와 '${high.context}'였습니다. ")
                            }
                        }
                        append("이는 한 영역 안에서도 질문의 상황과 표현에 따라 선택이 달라질 수 있음을 보여주는 단서이며, 실제 생활에서 어떤 조건이 차이를 만드는지는 경험을 통해 확인해야 합니다. ")
                    }
                    if (similarResponsePatterns.isNotEmpty()) {
                        append("반대로 여러 질문에서 비슷한 방향을 선택한 영역도 있습니다. ")
                        similarResponsePatterns.forEach { (dimension, responses, _) ->
                            val examples = responses.take(2).joinToString(" · ") {
                                "'${it.prompt}'에서 '${it.selectedChoice}'"
                            }
                            append("${dimension.dimension.title}: ${examples}. ")
                        }
                        append("이 반복은 이번 검사에서 비교적 일관된 선택 방향이 나타났다는 뜻이며, 모든 상황에서 같은 행동을 한다는 의미는 아닙니다.")
                    }
                }
            },
            evidence = "같은 영역에 직접 답한 문항이 2개 이상인 경우에만 응답값 범위를 비교했습니다. 1~5점 응답의 차이는 자기보고 선택의 차이이며 실제 행동 빈도나 심리적 원인을 측정한 값은 아닙니다.",
            practicalGuidance = "차이가 컸던 두 문항의 실제 경험을 각각 떠올리고, 상대·목표·시간 압박·감정 상태·선택 이후 결과를 비교해 보세요. 비슷한 응답이 반복된 영역에서는 그 방식이 도움이 되는 조건과 오히려 불편해지는 조건을 함께 찾아보세요."
        )
        val measuredDimensions = report.dimensions.filter { item ->
            report.responses.count { it.dimensionId == item.dimension.id } >= 3
        }
        val contrastingPair = measuredDimensions.flatMapIndexed { index, first ->
            measuredDimensions.drop(index + 1).map { second -> first to second }
        }.filter { (first, second) ->
            (first.rightPercent <= 40 && second.rightPercent >= 60) ||
                (first.rightPercent >= 60 && second.rightPercent <= 40)
        }.maxByOrNull { (first, second) ->
            kotlin.math.abs(first.rightPercent - second.rightPercent)
        }
        val alignedPair = measuredDimensions.flatMapIndexed { index, first ->
            measuredDimensions.drop(index + 1).map { second -> first to second }
        }.filter { (first, second) ->
            kotlin.math.abs(first.rightPercent - second.rightPercent) <= 15 &&
                ((first.rightPercent <= 40 && second.rightPercent <= 40) ||
                    (first.rightPercent >= 60 && second.rightPercent >= 60))
        }.maxByOrNull { (first, second) ->
            report.responses.count { it.dimensionId == first.dimension.id } +
                report.responses.count { it.dimensionId == second.dimension.id }
        }
        val interactionSection = ProfessionalReportSection(
            title = "성향의 조합과 서로 다른 반응",
            finding = buildString {
                if (contrastingPair == null && alignedPair == null) {
                    append("현재 직접 응답이 확보된 영역 사이에서 뚜렷하게 대비되거나 함께 움직이는 조합을 특정하기 어렵습니다. 이는 성향 간 연결이 없다는 뜻이 아니라, 이번 검사 자료만으로 조합을 설명할 근거가 충분하지 않다는 뜻입니다.")
                } else {
                    contrastingPair?.let { (first, second) ->
                        val firstResponse = report.responses.firstOrNull { it.dimensionId == first.dimension.id }
                        val secondResponse = report.responses.firstOrNull { it.dimensionId == second.dimension.id }
                        append("${first.dimension.title}에서는 '${first.tendency}' 방향의 선택이, ${second.dimension.title}에서는 '${second.tendency}' 방향의 선택이 상대적으로 나타났습니다. ")
                        append("두 영역의 점수 차이는 ${kotlin.math.abs(first.rightPercent - second.rightPercent)}%p이며, 한 사람 안에서도 주제에 따라 편안하게 선택하는 방식이 달라질 수 있음을 보여줍니다. ")
                        if (firstResponse != null && secondResponse != null) {
                            append("예를 들어 '${firstResponse.prompt}' 문항에서는 '${firstResponse.selectedChoice}'를, '${secondResponse.prompt}' 문항에서는 '${secondResponse.selectedChoice}'를 선택했습니다. ")
                        }
                        append("이 차이가 실제 생활에서 어떤 조건과 함께 나타나는지는 해당 경험을 추가로 확인해야 하며, 한 영역이 다른 영역의 원인이라고 해석할 수는 없습니다.")
                    }
                    alignedPair?.let { (first, second) ->
                        if (isNotEmpty()) append(" ")
                        val firstResponse = report.responses.firstOrNull { it.dimensionId == first.dimension.id }
                        val secondResponse = report.responses.firstOrNull { it.dimensionId == second.dimension.id }
                        append("${first.dimension.title}과 ${second.dimension.title}은 이번 응답에서 비슷한 방향을 보였습니다(${first.rightPercent}% / ${second.rightPercent}%). ")
                        if (firstResponse != null && secondResponse != null) {
                            append("각 영역의 문항인 '${firstResponse.prompt}'와 '${secondResponse.prompt}'에서도 각각 '${firstResponse.selectedChoice}', '${secondResponse.selectedChoice}'를 선택했습니다. ")
                        }
                        append("이 공통 방향이 실제로 함께 나타나는 상황이 있는지 살펴보면 자신에게 익숙한 선택 패턴을 더 구체적으로 이해할 수 있습니다.")
                    }
                }
            },
            evidence = "각 영역에서 직접 답한 질문이 3개 이상인 경우만 조합 비교에 사용했습니다. 영역별 점수는 별개의 자기보고 응답이며, 상관관계나 인과관계를 검증한 통계 분석은 아닙니다.",
            practicalGuidance = "대비되는 두 영역이 제시되었다면 각각의 선택이 실제로 나타났던 장면을 하나씩 기록해 보세요. 사람, 목표, 시간 압박, 감정 상태 중 무엇이 달랐는지 비교하되, 검사 결과에 맞추어 경험을 끼워 맞추지는 마세요. 비슷한 방향의 영역은 두 경향이 함께 나타났던 경험이 있는지 확인해 보세요."
        )
        val profileSection = ProfessionalReportSection(
            title = "영역 간 패턴과 해석",
            finding = "${report.dimensions.size}개 핵심 영역 중 ${stronglyTilted.size}개는 한쪽 선호가 비교적 뚜렷하고, ${balanced.size}개는 균형에 가까우며, ${developing.size}개는 중간 정도의 기울기를 보입니다. ${patternSummary} 영역별 차이는 모순이라기보다 주제와 상황에 따라 편안한 방식이 달라질 수 있다는 단서입니다.",
            evidence = "전체 응답 ${report.answeredCount}/${report.totalCount}개 · 직접 측정된 세부 요소 ${measuredFacets}/${totalFacets}개 · 영역별 점수는 자기보고 응답으로 계산했습니다. 한쪽 선호 기준은 50%에서 20%p 이상, 균형 기준은 10%p 이내입니다.",
            practicalGuidance = buildString {
                append("선호가 뚜렷한 영역에서는 그 방식이 도움이 되는 상황과 불편해지는 상황을 각각 기록해 보세요. ")
                append("균형에 가까운 영역은 고정된 장점으로 단정하지 말고 상황에 따라 선택할 수 있는 영역으로 살펴보세요.")
            }
        )
        val mixedResponseAreas = report.dimensions.filter { item ->
            val observed = item.facets.filterNot { it.isEstimated }
            report.responses.count { it.dimensionId == item.dimension.id } >= 3 &&
                observed.size >= 2 &&
                observed.any { it.rightPercent <= 25 } &&
                observed.any { it.rightPercent >= 75 }
        }
        val priorityCandidates = (mixedResponseAreas + ranked.filter { item ->
            report.responses.count { it.dimensionId == item.dimension.id } >= 3 &&
                item.facets.count { !it.isEstimated } >= 2 &&
                kotlin.math.abs(item.rightPercent - 50) <= 10
        }).distinctBy { it.dimension.id }.take(3)
        val prioritySection = ProfessionalReportSection(
            title = "나를 더 깊이 이해하기 위한 탐색 지점",
            finding = if (priorityCandidates.isEmpty()) {
                "현재 직접 측정된 세부 응답만으로는 특별히 우선 탐색할 영역을 고르기 어렵습니다. 뚜렷한 차이가 없다는 사실 자체를 문제로 볼 필요는 없습니다."
            } else {
                priorityCandidates.joinToString(" · ") { item ->
                    val measured = item.facets.filterNot { it.isEstimated }
                    "${item.dimension.title}: ${item.tendency} (직접 측정 ${measured.size}개)"
                } + " 영역을 실제 경험과 대조해 보면 응답의 맥락을 더 깊이 이해할 수 있습니다."
            },
            evidence = "탐색 후보는 점수의 높고 낮음이 아니라, 직접 측정된 세부 응답 안의 서로 다른 선택 또는 균형에 가까운 영역을 기준으로 골랐습니다. 이는 결함이나 개선 필요의 순위가 아닙니다.",
            practicalGuidance = priorityCandidates.joinToString(" ") {
                "${it.dimension.title}: ${it.possibleNeed} 편안했던 장면과 부담스러웠던 장면을 각각 기록하고, 두 장면의 조건이 어떻게 달랐는지 비교해 보세요."
            }.ifBlank { "다음 일주일 동안 인상 깊었던 선택 한 가지를 기록하고, 그 선택이 나온 상황을 살펴보세요." }
        )
        val evidenceRich = report.dimensions
            .filter { item ->
                report.responses.count { it.dimensionId == item.dimension.id } >= 3 &&
                    item.facets.count { !it.isEstimated } >= 2
            }
            .sortedByDescending { item -> item.facets.count { !it.isEstimated } }
            .take(4)
        val strengths = evidenceRich.map { item ->
            val observed = item.facets.filterNot { it.isEstimated }
                .sortedByDescending { kotlin.math.abs(it.rightPercent - 50) }.take(3)
            "${item.dimension.title}: 직접 응답에서 ${observed.joinToString("·") { it.name }}에 관한 선호가 확인됐습니다. 이 경향이 실제 생활에서 도움이 된 경험을 찾아 활용 조건을 구체화해 보세요."
        }
        val adjustments = priorityCandidates.map { item ->
            "${item.dimension.title}: ${item.possibleNeed} 이 내용은 약점 판정이 아니라 실제 상황에서 확인해 볼 자기이해 질문입니다."
        }
        val directlySupportedAreas = ranked.filter { item ->
            report.responses.count { it.dimensionId == item.dimension.id } >= 3
        }
        val dominantAreas = directlySupportedAreas
            .filter { kotlin.math.abs(it.rightPercent - 50) >= 20 }
            .take(3)
        val balancedAreas = directlySupportedAreas
            .filter { kotlin.math.abs(it.rightPercent - 50) <= 10 }
            .take(3)
        val coreStorySection = ProfessionalReportSection(
            title = "나의 본질과 핵심 작동 방식",
            finding = buildString {
                if (directlySupportedAreas.isEmpty()) {
                    append("현재는 세 개 이상의 직접 응답이 확보된 영역이 없어 핵심 작동 방식을 하나의 이야기로 묶기 어렵습니다. 결과를 확정적인 자기 설명으로 받아들이기보다 추가 응답과 실제 경험을 함께 살펴보는 것이 적절합니다.")
                } else {
                    if (dominantAreas.isNotEmpty()) {
                        append("이번 응답에서 비교적 뚜렷한 선호가 확인된 영역은 ")
                        append(dominantAreas.joinToString(", ") { "${it.dimension.title}(${it.tendency})" })
                        append("입니다. 이 영역들은 현재 어떤 방식이 더 편안하게 느껴지는지 보여주는 중심 단서입니다. ")
                    } else {
                        append("이번 응답에서는 한 방향으로 강하게 기운 영역보다 여러 방식 사이에서 균형을 보이는 영역이 중심에 있습니다. ")
                    }
                    if (balancedAreas.isNotEmpty()) {
                        append("반면 ")
                        append(balancedAreas.joinToString(", ") { it.dimension.title })
                        append(" 영역은 양쪽 선택이 균형에 가까웠습니다. 따라서 당신을 한 가지 방식으로만 설명하기보다, 주제에 따라 선택의 폭이 달라질 수 있는 사람으로 이해하는 편이 이번 자료에 더 잘 맞습니다. ")
                    }
                    append("이 결과는 무엇을 잘하거나 못한다는 판정이 아니라, 현재 질문에 답할 때 어떤 방향을 더 편안하게 선택했는지를 정리한 자기이해의 출발점입니다. ")
                }
                if (responseHighlights.isNotEmpty()) {
                    append("구체적인 선택을 함께 놓고 보면 ")
                    append(responseHighlights.take(2).joinToString(" 그리고 ") { response ->
                        "${response.dimensionTitle} 영역의 '${response.prompt}'에서 '${response.selectedChoice}'를 선택한 장면"
                    })
                    append("이 이번 결과를 이해하는 중요한 단서입니다. ")
                }
                variedResponsePatterns.firstOrNull()?.let { (dimension, responses, _) ->
                    val low = responses.minBy { it.scoredValue }
                    val high = responses.maxBy { it.scoredValue }
                    append("${dimension.dimension.title}에서는 '${low.prompt}'와 '${high.prompt}'의 선택이 달랐습니다. 따라서 이 영역을 단일한 성향으로 요약하기보다 질문에 제시된 상황과 실제 경험을 함께 살펴보는 것이 더 정확합니다. ")
                }
                contrastingPair?.let { (first, second) ->
                    append("${first.dimension.title}과 ${second.dimension.title}에서 서로 다른 방향의 선호가 나타난 점도 함께 고려할 필요가 있습니다. 이는 서로 모순되는 인격이라는 뜻이 아니라, 서로 다른 주제에서 편안하게 느끼는 선택이 다를 수 있다는 의미입니다. ")
                }
                append("결국 이번 결과는 당신을 한 문장이나 하나의 유형으로 고정하기보다, 반복해서 편안하게 선택한 방식과 상황에 따라 달라진 선택을 함께 이해하도록 돕는 자료입니다. 실제 경험이 결과와 다르다면 경험을 우선해 해석을 조정하세요.")
            },
            evidence = "핵심 서술에는 영역별 직접 응답이 3개 이상인 결과와 실제 문항별 응답만 사용했습니다. 뚜렷한 선호는 50%에서 20%p 이상, 균형에 가까운 응답은 10%p 이내로 구분했습니다. 문항 간 차이는 선택 강도의 차이로만 해석하며 원인이나 실제 행동을 단정하지 않습니다.",
            practicalGuidance = buildString {
                append("뚜렷한 선호가 확인된 영역에서는 그 방식이 실제로 도움이 된 경험과 부담이 된 경험을 각각 찾아보세요. ")
                append("균형에 가까운 영역에서는 상황에 따라 어떤 기준으로 한쪽을 선택하는지 살펴보세요. ")
                append("검사 결과와 실제 경험이 다르면 실제 경험을 우선해 해석을 조정하는 것이 좋습니다.")
            }
        )
        val confidence = when {
            coverage >= 80 && measuredFacets >= totalFacets / 2 -> "응답 범위가 넓고 직접 측정된 세부 항목이 충분한 편 · 응답 ${report.answeredCount}/${report.totalCount}"
            coverage >= 40 -> "중간 응답 범위 · 일부 세부 해석은 제한적 · 응답 ${report.answeredCount}/${report.totalCount}"
            else -> "초기 참고 단계 · 추가 응답 전까지 해석에 주의 · 응답 ${report.answeredCount}/${report.totalCount}"
        }
        val narrativeGroups = listOf(
            "감정과 문제 해결" to listOf("emotion", "conflict", "decision"),
            "소통과 관계 형성" to listOf("communication", "trust", "social", "care", "intimacy"),
            "안정감과 관계의 기준" to listOf("affection", "independence", "values"),
            "일상과 변화에 대한 대응" to listOf("romance", "future", "stress", "repair", "play")
        )
        val integratedNarrative = narrativeGroups.mapNotNull { (label, ids) ->
            val items = report.dimensions.filter { item ->
                item.dimension.id in ids && report.responses.any { it.dimensionId == item.dimension.id }
            }
            if (items.isEmpty()) return@mapNotNull null
            val supportedItems = items.filter { item ->
                report.responses.count { it.dimensionId == item.dimension.id } >= 3
            }
            val interpretation = supportedItems.joinToString(" ") { item ->
                val direction = when {
                    item.rightPercent < 40 -> item.dimension.leftPole
                    item.rightPercent > 60 -> item.dimension.rightPole
                    else -> "두 방향을 상황에 따라 조절하는 선택"
                }
                "${item.dimension.title}에서는 '${direction}' 쪽 선택이 상대적으로 나타났습니다."
            }
            val evidence = items.flatMap { item ->
                report.responses.filter { it.dimensionId == item.dimension.id }
                    .distinctBy { it.questionId }
                    .map { item to it }
            }.sortedByDescending { (_, response) -> kotlin.math.abs(response.scoredValue - 3) }
                .take(2)
                .map { (_, response) ->
                    val tags = response.evidenceTags.take(4).joinToString("·") { it.replace('_', ' ') }
                    "'${response.prompt}'라는 상황에서 '${response.selectedChoice}'를 선택한 점이 구체적인 근거입니다." +
                        if (tags.isNotBlank()) " 선택지에는 ${tags}와 같은 세부 단서가 담겨 있습니다." else ""
                }
            val balancedCount = supportedItems.count { it.rightPercent > 40 && it.rightPercent < 60 }
            val interpretationText = when {
                supportedItems.isEmpty() ->
                    "직접 응답이 3개 미만인 영역은 선호 방향을 단정하지 않고, 실제 선택한 문항의 단서만 살펴봅니다."
                interpretation.isBlank() ->
                    "충분한 응답이 확보된 영역에서는 한쪽으로 뚜렷하게 기운 방향이 확인되지 않았습니다."
                else -> interpretation
            }
            buildString {
                append("${label}에서는 ")
                append(interpretationText)
                if (balancedCount > 0) append(" 함께 살펴본 영역 중 일부는 균형에 가까워 상황에 따른 선택 가능성도 남아 있습니다.")
                if (evidence.isNotEmpty()) {
                    append(" 실제 선택을 보면 ")
                    append(evidence.joinToString(" "))
                } else {
                    append(" 이 주제에 대한 직접 응답 근거가 아직 충분하지 않습니다.")
                }
            }
        }
        val integratedNarrativeSection = ProfessionalReportSection(
            title = "실제 응답을 연결한 종합 서술",
            finding = integratedNarrative.joinToString("\n\n").ifBlank {
                "직접 응답 근거가 충분하지 않아 여러 성향을 하나의 이야기로 연결하기 어렵습니다. 현재 확인 가능한 영역별 결과를 잠정적으로 살펴보고 추가 응답과 실제 경험을 함께 확인해 주세요."
            },
            evidence = "총 ${report.answeredCount}/${report.totalCount}개 응답 중 실제 질문과 선택지가 보존된 ${report.responses.size}개를 사용했습니다. 직접 응답이 있는 영역만 포함했으며, 미응답 영역은 추정해 서술하지 않았습니다.",
            practicalGuidance = "서술에 인용된 선택 중 실제 경험과 가장 가까운 장면을 하나 골라 당시의 상대, 역할, 목표, 시간 압박과 감정 상태를 함께 돌아보세요. 같은 선택이 반복되는 조건과 다른 선택이 나타나는 조건을 비교하면 성향이 작동하는 맥락을 더 구체적으로 이해할 수 있습니다."
        )
        val coreNarrative = buildString {
            append(integratedNarrativeSection.finding)
            if (contrastingPair != null || alignedPair != null) {
                append("\n\n").append(interactionSection.finding)
            }
            if (variedResponsePatterns.isNotEmpty() || similarResponsePatterns.isNotEmpty()) {
                append("\n\n").append(responseFlowSection.finding)
            }
            contextComparisonSection?.let { append("\n\n").append(it.finding) }

            val facetDetails = evidenceRich.take(2).mapNotNull { item ->
                val observed = item.facets.filterNot { it.isEstimated }
                val response = report.responses.firstOrNull { it.dimensionId == item.dimension.id }
                    ?: return@mapNotNull null
                if (observed.isEmpty()) return@mapNotNull null
                val tags = response.evidenceTags.take(4).joinToString("·") { it.replace('_', ' ') }
                "${item.dimension.title}에서는 직접 측정된 ${observed.joinToString("·") { it.name }}의 응답도 함께 확인됩니다. '${response.prompt}'라는 질문에서 '${response.selectedChoice}'를 선택했으며" +
                    if (tags.isNotBlank()) " 선택지에는 ${tags}라는 구체적인 단서가 포함되어 있습니다." else " 이 선택은 해당 상황에서의 자기보고 단서입니다."
            }
            if (facetDetails.isNotEmpty()) append("\n\n").append(facetDetails.joinToString(" "))

            if (priorityCandidates.isNotEmpty()) {
                append("\n\n앞으로 더 살펴볼 부분은 ")
                append(priorityCandidates.take(3).joinToString(", ") { it.dimension.title })
                append("입니다. 이는 결함이나 약점의 순위가 아니라, 직접 응답에서 서로 다른 선택이 나타났거나 실제 경험과 대조해 맥락을 확인할 필요가 있는 영역입니다.")
            }
            report.nbtiResult?.let {
                append("\n\nNBTI에서는 ${it.type}로 요약되는 선호 방향이 함께 제시됩니다. 이 유형은 네 가지 축의 응답을 요약한 참고 지표이며, CORE DNA가 보여주는 관계와 생활의 구체적인 선택 패턴 전체를 대신하지 않습니다.")
            }
            append("\n\n종합하면 이번 응답은 한 가지 유형이나 고정된 성격으로 당신을 규정하기보다, 반복해서 선택한 방식과 상황에 따라 달라진 반응을 함께 이해하도록 돕는 자료입니다. NBTI 유형으로 고정해 해석하지 않고 실제 경험에서 비슷한 장면이 반복되는지 살펴보세요. 검사 결과와 경험이 다르다면 경험을 우선해 해석을 조정해 주세요.")
            val practice = ranked.firstOrNull()?.let { "${it.dimension.title}과 관련해 이번 주 실제 상황을 하나 기록하고, ${it.possibleNeed}이 필요했던 순간인지 돌아보세요." }
            if (!practice.isNullOrBlank()) append(" ").append(practice)
        }
        return ProfessionalRelationshipReport(
            context = null,
            headline = "나의 CORE DNA 심층 성향 분석",
            overview = "CORE DNA의 ${report.dimensions.size}개 핵심 영역을 기준으로 이번에 직접 응답한 범위와 근거 수준을 살펴봅니다. 응답이 충분한 영역만 선호 방향을 설명하며, 나머지 영역은 방향을 단정하지 않습니다. 이 결과는 고정된 성격 판정이 아니라 현재 자기보고 응답의 요약입니다.",
            confidence = confidence,
            sections = listOf(
                ProfessionalReportSection(
                    title = "통합 심층 분석",
                    finding = coreNarrative,
                    evidence = "실제 문항별 응답 ${report.responses.size}개와 직접 측정된 세부 항목 ${measuredFacets}/${totalFacets}개를 근거로 작성했습니다. 모든 내용은 자기보고 선택에 한정되며, 직접 응답이 없는 영역은 추정해 서술하지 않았고 영역 간 연결은 상관관계나 인과관계의 증거로 해석하지 않습니다.",
                    practicalGuidance = "서술에 포함된 선택 중 실제 경험과 가장 가까운 장면을 떠올리고 당시의 상대, 역할, 목표, 시간 압박과 감정 상태를 함께 돌아보세요. 편안했던 방식이 도움이 된 조건과 부담이 된 조건을 비교하면 성향이 작동하는 맥락을 더 구체적으로 이해할 수 있습니다."
                )
            ),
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
        val behaviorSections = report.axisInsights.mapIndexed { index, insight ->
            val measured = nuance.axes.getOrNull(index)
            val evidence = if (measured == null) {
                "세부 응답 근거가 충분하지 않아 현재 해석은 잠정적입니다."
            } else {
                "직접 응답 ${measured.answeredCount}개 · 응답 일관성 ${measured.pattern}."
            }
            ProfessionalReportSection(
                title = insight.axisLabel,
                finding = listOf(insight.tendency, insight.helpfulSide)
                    .filter { it.isNotBlank() }.distinct().joinToString(" "),
                evidence = evidence,
                practicalGuidance = "살펴볼 점: ${insight.watchPoint} 대화 실천: ${insight.conversationPrompt} 확인 질문: '${insight.axisLabel}에서 내가 편안함을 느끼는 조건과 부담을 느끼는 조건은 각각 무엇인가?'"
            )
        }
        val learningSections = nuance.knowledgeCards.take(4).map { knowledge ->
            ProfessionalReportSection(
                title = "${knowledge.domain} · ${knowledge.title}",
                finding = knowledge.explanation,
                evidence = "관련성: ${knowledge.relevance}. 참고 이론: ${knowledge.sourceNotes.joinToString("; ")}",
                practicalGuidance = knowledge.practice
            )
        }
        val lowCoverage = nuance.axes.count { it.pattern == "응답 더 필요" }
        val consistentAreas = nuance.axes.count { it.pattern == "비교적 일관된 경향" || it.pattern == "뚜렷한 기울기" }
        val flexibleAreas = nuance.axes.count { it.pattern == "상황에 따라 달라짐" || it.pattern == "균형에 가까움" || it.pattern == "완만한 기울기" }
        val summarySection = ProfessionalReportSection(
            title = "전체 프로필 · 관계 행동의 일관성과 상황별 변화",
            finding = buildString {
                append("네 가지 행동 영역 가운데 비교적 일관된 반응이 나타난 영역은 ${consistentAreas}개, 상황에 따라 달라지거나 균형에 가까운 영역은 ${flexibleAreas}개입니다. 추가 응답이 필요한 영역은 ${lowCoverage}개입니다. ")
                append("일관성은 반복해서 선택한 방향을, 응답의 변화는 관계 장면에 따라 조율할 여지를 살펴보는 단서입니다. 어느 쪽도 우열이나 관계의 성공 가능성을 뜻하지 않습니다.")
            },
            evidence = nuance.axes.mapIndexed { index, axis ->
                "${report.axisInsights.getOrNull(index)?.axisLabel ?: "관계 행동"}: 직접 응답 ${axis.answeredCount}개 · ${axis.pattern}"
            }.joinToString(" · "),
            practicalGuidance = "일주일 동안 관계에서 실제로 있었던 장면을 기록해 보세요. 그때 상대가 누구였는지, 내가 맡은 역할은 무엇이었는지, 무엇을 지키거나 얻고 싶었는지, 몸과 마음의 여유는 어땠는지를 함께 적으면 좋습니다. 편안했던 행동과 부담스러웠던 행동을 비교하면서 같은 성향이 어떤 환경에서는 강점이 되고 다른 환경에서는 부담이 되는지 살펴보세요. 마지막으로 다음 비슷한 상황에서 시도할 작은 행동 하나를 정하고, 실제로 어떤 변화가 있었는지 확인해 보세요."
        )
        val responseStorySection = ProfessionalReportSection(
            title = "실제 선택으로 읽는 나의 관계 행동 이야기",
            finding = buildString {
                append("관계 행동을 이해할 때는 유형 이름보다 실제 질문에서 무엇을 선택했는지가 더 중요합니다. ")
                append("아래 내용은 이번 검사에서 제출한 선택을 네 가지 행동 영역으로 묶어 읽은 것으로, 숨은 동기나 과거 경험을 단정하지 않습니다. ")
                listOf("EI", "SN", "TF", "JP").forEach { axisCode ->
                    val axisName = report.axisInsights.getOrNull(listOf("EI", "SN", "TF", "JP").indexOf(axisCode))?.axisLabel ?: axisCode
                    val responses = nuance.responses.filter { it.axis == axisCode }
                    if (responses.isNotEmpty()) {
                        val low = responses.minByOrNull { it.scoredValue }
                        val high = responses.maxByOrNull { it.scoredValue }
                        append("$axisName 영역에서는 ")
                        if (low != null) append("'${low.prompt}' 질문에 '${low.selectedChoice}'를 선택했습니다. ")
                        if (high != null && high.questionId != low?.questionId) {
                            append("다른 장면인 '${high.prompt}' 질문에서는 '${high.selectedChoice}'를 선택했습니다. ")
                            if (high.scoredValue - (low?.scoredValue ?: high.scoredValue) >= 2) {
                                append("두 응답의 차이는 관계 상황에 따라 반응이 달라질 가능성을 살펴볼 단서입니다. ")
                            }
                        }
                    }
                }
                append("이 선택들은 관계에서 반복되는 고정 행동을 증명하지 않습니다. 실제 경험에서도 비슷한 반응이 반복되는지, 상대와 상황이 달라질 때 선택이 달라지는지 확인할 때 비로소 개인적인 의미가 분명해집니다.")
            },
            evidence = nuance.responses.takeIf { it.isNotEmpty() }?.let { responses ->
                "실제 선택 응답 ${responses.size}개를 근거로 구성했습니다. 대표 문항과 선택지를 함께 제시하며, 선택 강도 차이는 추가 탐색 단서로만 사용합니다."
            } ?: "실제 선택 응답이 없어 이 서술을 구성할 근거가 부족합니다.",
            practicalGuidance = "최근의 관계 장면 하나를 떠올려 보세요. 질문에서 선택한 반응이 실제로 나타났는지, 그렇지 않았다면 당시의 상대·목표·시간 압박·감정 상태 중 무엇이 달랐는지 기록해 보세요. 다음 비슷한 상황에서는 기존 방식과 다른 작은 행동을 하나만 시도하고 결과를 비교해 보세요."
        )
        val confidence = when {
            lowCoverage == 0 -> "네 가지 행동 영역에 기본 응답 근거가 확보됨 · 관계 상황별 반응을 중심으로 해석"
            else -> "${lowCoverage}개 행동 영역의 응답 근거가 부족함 · 해당 영역은 잠정 해석"
        }
        return ProfessionalRelationshipReport(
            context = context,
            headline = "${context.label} 관계 행동 심층 리포트",
            overview = "${context.label} 관계에서 제출한 응답을 대화와 에너지 사용, 정보 이해, 갈등과 판단, 약속과 일정 조율의 네 영역으로 살펴봤습니다. 아래에서는 전체 응답 흐름, 실제 선택 예시, 영역별 해석을 나누어 확인할 수 있습니다.",
            confidence = confidence,
            sections = (listOf(summarySection, responseStorySection) + behaviorSections + learningSections).take(9),
            sharedStrengths = report.sharedStrengths.take(4),
            adjustmentPoints = report.carePoints.take(4),
            conversationPlan = report.conversationExamples.take(4),
            weeklyPractice = report.weeklyPractice.take(5),
            limitations = "이 분석은 해당 관계 유형을 떠올리며 답한 자기보고 응답에 기반합니다. 성격 유형이나 NBTI 코드를 산출하거나 판정하지 않으며, 실제 행동을 직접 관찰한 결과도 아닙니다. 참고 이론 카드는 관계 행동을 이해하기 위한 교육 자료이며 개인의 심리 상태를 진단하는 근거가 아닙니다. 낮은 응답 수와 역할·상황의 차이는 해석의 불확실성을 높일 수 있습니다. 상대의 의도나 관계의 안전성을 점수만으로 판단하지 마세요.",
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

