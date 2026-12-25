// App page: N/A — ACTIVE 21개 검사 공통 일반·전문 리포트 서술 생성 계층
package com.lovematchai

internal data class AssessmentNarrativeSection(
    val insightId: String,
    val text: String
)

internal data class AssessmentNarrativeComposition(
    val assessmentId: String,
    val generalSections: List<AssessmentNarrativeSection>,
    val professionalSections: List<AssessmentNarrativeSection>
) {
    val generalText: String
        get() = generalSections.joinToString("\n\n") { it.text }

    val professionalText: String
        get() = professionalSections.joinToString("\n\n") { it.text }
}

/**
 * Turns already-selected evidence topics into report prose.
 *
 * It deliberately does not infer causes, motives, diagnoses, situational triggers,
 * or strengths from symptom signals. It also keeps general and professional
 * sections on separate analytical roles.
 */
internal object AssessmentNarrativeComposer {
    fun compose(
        profile: AssessmentEvidenceProfile,
        plan: AssessmentNarrativePlan = AssessmentNarrativePlanner.plan(profile)
    ): AssessmentNarrativeComposition {
        // Preserve separate profiles when one facet ID contains different meanings or metrics.
        val facets = profile.facets.groupBy { it.facetId }
        val general = plan.generalInsights.distinctBy { it.id }.mapNotNull { insight ->
            composeGeneral(insight, facets, profile.assessmentId)
        }
        val professional = plan.professionalInsights.distinctBy { it.id }.mapNotNull { insight ->
            composeProfessional(insight, facets)
        }
        return AssessmentNarrativeComposition(profile.assessmentId, general, professional)
    }

    private fun composeGeneral(
        insight: AssessmentNarrativeInsight,
        facets: Map<String, List<AssessmentFacetProfile>>,
        assessmentId: String
    ): AssessmentNarrativeSection? {
        val facet = insight.facetIds.firstNotNullOfOrNull { facetId ->
            facetForInsight(insight, facetId, facets)
        } ?: return null
        val mean = insight.meanSignal ?: facet.meanSignal ?: return null
        val text = when {
            facet.metric == EvidenceMetric.DIRECTIONAL_PREFERENCE ->
                nbtiPreference(facet.facetLabel, mean, insight.signalRange)
            insight.kind == AssessmentNarrativeInsightKind.PERSONAL_RESOURCE ->
                resourceNarrative(facet.facetLabel, mean, facet.metric, assessmentId)
            else -> experienceNarrative(facet.facetLabel, insight, facet.metric, mean, assessmentId)
        }
        return AssessmentNarrativeSection(insight.id, text)
    }

    private fun composeProfessional(
        insight: AssessmentNarrativeInsight,
        facets: Map<String, List<AssessmentFacetProfile>>
    ): AssessmentNarrativeSection? {
        val text = when (insight.kind) {
            AssessmentNarrativeInsightKind.RESPONSE_DISTRIBUTION -> {
                val facet = insight.facetIds.firstNotNullOfOrNull { facetId ->
                    facetForInsight(insight, facetId, facets)
                } ?: return null
                val mean = insight.meanSignal ?: facet.meanSignal ?: return null
                val range = insight.signalRange ?: facet.signalRange
                val metric = metricName(facet.metric)
                val spread = range?.let { " 응답 범위는 ${format(it)}였어요." }.orEmpty()
                val consistency = when (insight.analysisState) {
                    AssessmentFacetPatternState.CONSISTENT_RESPONSES.name ->
                        " 응답 신호는 비교적 한 방향으로 모였어요."
                    AssessmentFacetPatternState.VARIABLE_RESPONSES.name ->
                        " 응답 폭이 넓어 평균만으로는 세부 차이를 모두 설명하기 어려워요."
                    AssessmentFacetPatternState.OPPOSING_RESPONSES.name ->
                        " 서로 반대 방향의 응답도 함께 있어 평균 하나로 요약하면 차이가 가려질 수 있어요."
                    AssessmentFacetPatternState.LIMITED_CONSISTENT_RESPONSES.name,
                    AssessmentFacetPatternState.LIMITED_VARIABLE_RESPONSES.name,
                    AssessmentFacetPatternState.LIMITED_OPPOSING_RESPONSES.name,
                    AssessmentFacetPatternState.SINGLE_RESPONSE.name ->
                        " 응답 수가 적어 분포 해석은 제한적이에요."
                    else -> ""
                }
                if (facet.metric == EvidenceMetric.DIRECTIONAL_PREFERENCE) {
                    "${facet.facetLabel} 축에는 ${preferencePosition(mean)} 선호가 담겼어요. ${insight.evidenceCount}개 응답의 평균 신호는 ${format(mean)}이고,$spread$consistency"
                } else {
                    "${facet.facetLabel}에서는 ${metric}을 살펴본 ${insight.evidenceCount}개 응답의 평균 신호가 ${format(mean)}였어요.$spread$consistency"
                }
            }
            AssessmentNarrativeInsightKind.CROSS_FACET_INTERACTION -> {
                if (insight.facetIds.size < 2) return null
                val first = facetForInsight(insight, insight.facetIds[0], facets) ?: return null
                val second = facetForInsight(insight, insight.facetIds[1], facets) ?: return null
                val state = insight.analysisState
                val relation = when (state) {
                    AssessmentFacetInteractionState.SIMILAR_SIGNAL.name ->
                        "두 영역의 평균 신호가 서로 가까운 편이에요."
                    AssessmentFacetInteractionState.DIFFERENT_SIGNAL.name ->
                        "두 영역 사이에 뚜렷한 평균 신호 차이가 있어요."
                    AssessmentFacetInteractionState.LIMITED_SIMILAR_SIGNAL.name ->
                        "현재 응답 수에서는 두 영역의 신호가 비슷하게 보이지만, 근거가 제한적이에요."
                    AssessmentFacetInteractionState.LIMITED_DIFFERENT_SIGNAL.name ->
                        "현재 응답 수에서는 두 영역의 신호 차이가 보이지만, 근거가 제한적이에요."
                    else -> return null
                }
                val difference = kotlin.math.abs((first.meanSignal ?: return null) - (second.meanSignal ?: return null))
                "${first.facetLabel}과 ${second.facetLabel}을 같은 기준으로 비교하면 $relation 평균 신호 차이는 ${format(difference)}예요. 이 차이만으로 한쪽이 다른 쪽의 원인이라고 볼 수는 없어요."
            }
            AssessmentNarrativeInsightKind.LIMITED_EVIDENCE -> {
                val count = insight.evidenceCount
                val facet = insight.facetIds.firstNotNullOfOrNull { facetId ->
                    facetForInsight(insight, facetId, facets)
                } ?: return null
                "${facet.facetLabel}은 점수화 가능한 응답이 ${count}개라 아직 반복 패턴을 확정하기 어려워요. 이 신호는 결론이 아니라 전문 리포트에서 살펴볼 단서로 남겨요."
            }
            else -> return null
        }
        return AssessmentNarrativeSection(insight.id, text)
    }

    private fun facetForInsight(
        insight: AssessmentNarrativeInsight,
        facetId: String,
        facets: Map<String, List<AssessmentFacetProfile>>
    ): AssessmentFacetProfile? {
        val candidates = facets[facetId].orEmpty()
        return if (insight.evidenceQuestionIds.isEmpty()) {
            candidates.singleOrNull()
        } else {
            candidates.firstOrNull { facet ->
                facet.evidence.any { it.questionId in insight.evidenceQuestionIds }
            }
        }
    }

    private fun nbtiPreference(axis: String, mean: Double, range: Double?): String {
        val axisName = when (axis) {
            "EI" -> "에너지와 교류 방식"
            "SN" -> "정보를 받아들이는 방식"
            "TF" -> "판단할 때 중요하게 보는 기준"
            "JP" -> "일정과 선택을 다루는 방식"
            else -> axis
        }
        val direction = when (axis) {
            "EI" -> "사람들과 반응을 주고받으며 생각을 키우는 방식" to
                "혼자 생각을 정리하며 에너지를 회복하는 방식"
            "SN" -> "구체적인 사실과 실제 사례를 먼저 살피는 방식" to
                "정보 사이의 관계와 앞으로의 가능성을 먼저 연결하는 방식"
            "TF" -> "일관된 기준과 논리적 근거를 먼저 검토하는 방식" to
                "사람에게 미치는 영향과 관계의 맥락을 함께 고려하는 방식"
            "JP" -> "계획과 순서를 정해 차근차근 진행하는 방식" to
                "선택지를 열어 두고 상황에 맞춰 유연하게 조정하는 방식"
            else -> "한 방향을 먼저 선택하는 방식" to "다른 방향을 먼저 선택하는 방식"
        }
        val preference = when {
            mean > 0.25 -> "현재는 ${direction.first}이 조금 더 자연스럽게 나타나요."
            mean < -0.25 -> "현재는 ${direction.second}이 조금 더 자연스럽게 나타나요."
            else -> "한쪽에 고정되기보다 ${direction.first}과 ${direction.second}을 함께 활용하는 모습에 가까워요."
        }
        val variation = if (range != null && range >= 2.0) {
            " 응답 안에는 선택 폭도 있어, 한 가지 방식만으로 설명하기보다 여러 선택을 함께 보는 편이 정확해요."
        } else ""
        return "${axisName}에서는 $preference$variation"
    }

    private fun resourceNarrative(title: String, mean: Double, metric: EvidenceMetric, assessmentId: String): String {
        val level = level(mean, assessmentId)
        val action = when {
            level >= 3 -> "여러 응답에서 활용 가능한 개인 자원으로 확인돼요."
            level == 2 -> "필요한 상황에서 힘을 보탤 수 있는 자원으로 나타나요."
            else -> "현재 응답만으로는 이 자원이 안정적으로 활용된다고 보기 어려워요."
        }
        val basis = if (metric == EvidenceMetric.AGREEMENT) "자원이나 기술을 활용한다는 응답" else "자원이나 기술을 활용한 경험"
        return "${title}에서는 ${basis}이 반복해서 확인됐어요. $action"
    }

    private fun experienceNarrative(
        title: String,
        insight: AssessmentNarrativeInsight,
        metric: EvidenceMetric,
        mean: Double,
        assessmentId: String
    ): String {
        val level = level(mean, assessmentId)
        val observation = when (metric) {
            EvidenceMetric.FREQUENCY -> listOf("드물게 보고됐어요.", "가끔 보고됐어요.", "중간 정도로 보고됐어요.", "자주 보고됐어요.", "매우 자주 보고됐어요.")[level]
            EvidenceMetric.DURATION -> listOf("지속 기간이 짧게 보고됐어요.", "비교적 짧게 이어졌어요.", "중간 정도의 지속으로 나타났어요.", "오래 이어지는 편으로 보고됐어요.", "지속 기간이 길게 보고됐어요.")[level]
            EvidenceMetric.IMPACT -> listOf("생활에 미치는 영향이 거의 없다고 보고됐어요.", "생활 영향이 크지 않은 편이에요.", "생활에 일부 영향이 보고됐어요.", "생활에 꽤 큰 영향이 보고됐어요.", "생활에 미치는 영향이 크게 보고됐어요.")[level]
            EvidenceMetric.EXPERIENCE_INTENSITY -> listOf("경험 강도가 낮게 보고됐어요.", "경험 강도가 다소 낮은 편이에요.", "경험 강도가 중간 정도로 나타났어요.", "경험 강도가 높은 편으로 보고됐어요.", "경험 강도가 매우 높게 보고됐어요.")[level]
            EvidenceMetric.AGREEMENT -> listOf("관련 경험에 대한 동의가 낮았어요.", "관련 경험에 대한 동의가 다소 낮았어요.", "관련 경험에 대한 동의가 중간 정도였어요.", "관련 경험에 비교적 높은 동의를 보였어요.", "관련 경험에 높은 동의를 보였어요.")[level]
            EvidenceMetric.ENDORSED_BEHAVIOR -> listOf("행동 신호가 낮게 나타났어요.", "행동 신호가 다소 낮은 편이에요.", "행동 신호가 중간 정도였어요.", "행동 신호가 높은 편이에요.", "행동 신호가 매우 높게 나타났어요.")[level]
            EvidenceMetric.DIRECTIONAL_PREFERENCE -> return nbtiPreference(title, mean, insight.signalRange)
        }
        val (framing, consistency) = when (insight.analysisState) {
            AssessmentFacetPatternState.CONSISTENT_RESPONSES.name ->
                "${title}에서는 " to " 응답도 비슷한 방향으로 모여 있어 이 영역의 모습이 비교적 선명해요."
            AssessmentFacetPatternState.VARIABLE_RESPONSES.name ->
                "응답의 폭이 넓다는 점이 눈에 띄어요. ${title}에서는 " to
                    " 한 가지 모습으로만 묶기보다 응답 분포를 함께 보는 편이 정확해요."
            AssessmentFacetPatternState.OPPOSING_RESPONSES.name ->
                "서로 다른 방향의 응답이 함께 나타난 ${title}에서는 " to
                    " 평균만으로는 응답 안의 차이가 가려질 수 있어요."
            else -> "${title}와 관련된 경험은 " to ""
        }
        return "$framing$observation$consistency"
    }

    private fun preferencePosition(mean: Double): String = when {
        mean > 0.25 -> "양의 방향"
        mean < -0.25 -> "음의 방향"
        else -> "균형에 가까운"
    }

    private fun level(mean: Double, assessmentId: String): Int {
        if (assessmentId == "assessment-adhd" || assessmentId == "assessment-psychopathy") {
            return when {
                mean < 0.4 -> 0
                mean < 0.8 -> 1
                mean < 1.2 -> 2
                mean < 1.6 -> 3
                else -> 4
            }
        }
        return when {
            mean < 0.8 -> 0
            mean < 1.6 -> 1
            mean < 2.4 -> 2
            mean < 3.2 -> 3
            else -> 4
        }
    }

    private fun metricName(metric: EvidenceMetric): String = when (metric) {
        EvidenceMetric.FREQUENCY -> "경험 빈도"
        EvidenceMetric.AGREEMENT -> "동의 정도"
        EvidenceMetric.IMPACT -> "생활 영향"
        EvidenceMetric.DURATION -> "지속 기간"
        EvidenceMetric.EXPERIENCE_INTENSITY -> "경험 강도"
        EvidenceMetric.DIRECTIONAL_PREFERENCE -> "선호 방향"
        EvidenceMetric.ENDORSED_BEHAVIOR -> "행동·경험 신호"
    }

    private fun format(value: Double): String = String.format(java.util.Locale.US, "%.2f", value)
}
