package com.lovematchai

/**
 * Evidence-bounded behavioral formulation for self-reflection.
 * It describes reported patterns and practical experiments; it does not diagnose.
 */
data class BehavioralPsychologyFinding(
    val domainTitle: String,
    val evidenceSummary: String,
    val coreDnaContext: String,
    val relationshipContext: String,
    val behavioralLens: String,
    val alternativeExplanations: String,
    val practicalExperiment: String,
    val confidenceLabel: String,
    val evidenceBoundary: String,
    val verificationTarget: String,
    val interpretationChangeCondition: String
)

data class BehavioralPsychologyReport(
    val headline: String,
    val coreFoundation: String,
    val findings: List<BehavioralPsychologyFinding>,
    val synthesis: String,
    val limitations: String,
    val evidenceAudit: List<String>,
    val nextReviewCriteria: List<String>
)

object BehavioralPsychologyReportEngine {
    fun analyze(
        coreDna: LoveDnaReport,
        innerMindAnswers: List<InnerMindAnswer>,
        contextProfiles: List<ContextNbtiProfile>,
        integrated: IntegratedPersonalityReport
    ): BehavioralPsychologyReport {
        val validAnswers = innerMindAnswers.filter { it.answer.isNotBlank() }
        val innerReport = InnerMindAnalysisEngine.analyze(validAnswers)
        val coreFoundation = coreDna.dimensions
            .filter { dimension -> dimension.facets.count { !it.isEstimated } >= 3 }
            .sortedByDescending { kotlin.math.abs(it.rightPercent - 50) }
            .take(3)
            .joinToString(" · ") { dimension ->
                "${dimension.dimension.title}: ${dimension.tendency} (직접 응답한 세부 항목 ${dimension.facets.count { !it.isEstimated }}개)"
            }.ifBlank { "CORE DNA의 직접 응답 근거가 아직 충분하지 않습니다." }

        val findings = InnerMindDomain.values().mapNotNull { domain ->
            val domainAnswers = validAnswers.filter { it.domain == domain }
            if (domainAnswers.isEmpty()) return@mapNotNull null
            val evidence = innerReport.domains.first { it.domain == domain }
            val matchingAxes = when (domain) {
                InnerMindDomain.EMOTIONAL_ROOTS -> setOf("TF")
                InnerMindDomain.ATTACHMENT_SECURITY -> setOf("EI")
                InnerMindDomain.RELATIONSHIP_REPETITION -> setOf("EI", "JP")
                InnerMindDomain.LOVE_NEEDS -> setOf("TF", "EI")
                InnerMindDomain.PROTECTIVE_PATTERNS -> setOf("EI", "TF")
                InnerMindDomain.INNER_CONFLICT -> setOf("JP", "TF")
            }
            val matchingPattern = integrated.dynamics.firstOrNull { it.axisCode in matchingAxes }
            val stablePattern = integrated.stablePatterns.firstOrNull { it.axisCode in matchingAxes }
            val contextualPattern = integrated.contextualPatterns.firstOrNull { it.axisCode in matchingAxes }
            val coreContext = integrated.coreAnchors.firstOrNull()?.let {
                "CORE DNA 응답에서 확인된 '${it.title}: ${it.tendency}'와 함께 살펴볼 수 있습니다. 두 자료가 같은 특성을 측정한다는 뜻은 아닙니다."
            } ?: "CORE DNA에서 이 영역과 직접 연결되는 충분한 응답 근거는 아직 없습니다."
            val lens = when (domain) {
                InnerMindDomain.EMOTIONAL_ROOTS -> "감정이 커진 장면에서 촉발 상황, 순간적으로 떠오른 해석, 실제 감정, 이후 행동을 나누어 살펴보세요. 감정 자체보다 이 네 단계의 연결이 행동 선택을 이해하는 단서가 됩니다."
                InnerMindDomain.ATTACHMENT_SECURITY -> "친밀감이나 거리감이 달라질 때 내가 필요로 하는 확인·자율성·안정감이 무엇인지 살펴보세요. 한두 장면만으로 애착유형을 단정하지 않습니다."
                InnerMindDomain.RELATIONSHIP_REPETITION -> "반복된 갈등이 있다면 시작 신호, 나의 첫 반응, 상대의 반응, 갈등 이후 결과가 비슷했는지 비교해 보세요. 반복 여부는 여러 실제 사례가 있을 때만 판단할 수 있습니다."
                InnerMindDomain.LOVE_NEEDS -> "중요한 욕구를 상대가 알아서 알아주길 기다리는지, 구체적으로 요청하는지 살펴보세요. 욕구의 크기보다 표현 방식과 상호 조율 가능성이 실제 관계 행동에 중요할 수 있습니다."
                InnerMindDomain.PROTECTIVE_PATTERNS -> "침묵·거리두기·설명·유머 같은 반응이 당장은 무엇을 지켜주고, 이후 관계에는 어떤 결과를 남기는지 단기 효과와 장기 효과를 나누어 보세요."
                InnerMindDomain.INNER_CONFLICT -> "원하는 마음과 실제 행동이 달랐던 장면에서 갈등하는 두 필요를 각각 적어보세요. 어느 한쪽을 억누르기보다 둘을 함께 존중하는 작은 행동을 찾는 것이 목표입니다."
            }
            val practice = when (domain) {
                InnerMindDomain.EMOTIONAL_ROOTS -> "다음 감정이 올라오면 바로 결론 내리기 전에 '사실로 확인한 것 / 내가 해석한 것 / 지금 필요한 것'을 각각 한 문장으로 적어보세요."
                InnerMindDomain.ATTACHMENT_SECURITY -> "상대의 마음을 추측하기 전에 원하는 행동을 구체적이고 부담 없는 요청으로 표현해 보세요."
                InnerMindDomain.RELATIONSHIP_REPETITION -> "비슷한 갈등이 생기면 평소 첫 반응을 10분 늦추고, 이번에는 다르게 시도할 행동 하나를 선택해 보세요."
                InnerMindDomain.LOVE_NEEDS -> "중요한 욕구 하나를 비난 없이 '나는 ___할 때 존중받는다고 느껴. 가능할까?' 형식으로 전달해 보세요."
                InnerMindDomain.PROTECTIVE_PATTERNS -> "잠시 거리가 필요하다면 이유와 다시 대화할 시점을 함께 알려 침묵이 단절로 해석되지 않도록 해보세요."
                InnerMindDomain.INNER_CONFLICT -> "상충하는 두 필요를 모두 적고, 각 필요를 조금씩 충족하는 1개의 작은 행동을 정해보세요."
            }
            val relationship = when {
                matchingPattern != null -> "${matchingPattern.title}: ${matchingPattern.interpretation} 근거 수준은 '${matchingPattern.confidenceLabel}'이며, 관계별 차이를 보조적으로 참고합니다."
                stablePattern != null -> "${stablePattern.title}: ${stablePattern.interpretation} 근거 수준은 '${stablePattern.confidenceLabel}'이며, 여러 관계에서 비슷하게 나타난 응답 경향을 보조적으로 참고합니다."
                contextualPattern != null -> "${contextualPattern.title}: ${contextualPattern.interpretation} 근거 수준은 '${contextualPattern.confidenceLabel}'이며, 관계별 차이를 보조적으로 참고합니다."
                else -> "현재 관계별 NBTI 자료에서는 이 주제와 연결해 비교할 만큼 충분한 패턴이 확인되지 않았습니다."
            }
            BehavioralPsychologyFinding(
                domainTitle = domain.title,
                evidenceSummary = "${domainAnswers.size}개 자기보고 응답 · 구체적 경험 단서 ${evidence.substantiveAnswerCount}개 · ${if (evidence.needsConcreteExample) "실제 장면 추가 확인 필요" else if (evidence.substantiveAnswerCount > 0) "구체적 경험 단서 확인" else "초기 단서"}",
                coreDnaContext = coreContext,
                relationshipContext = relationship,
                behavioralLens = lens,
                alternativeExplanations = "상대의 실제 행동, 당시의 스트레스와 피로, 관계의 권력·역할 차이, 의사소통 환경도 같은 반응에 영향을 줄 수 있습니다. 현재 자료만으로 원인을 하나로 확정하지 않습니다.",
                practicalExperiment = practice,
                confidenceLabel = when {
                    evidence.substantiveAnswerCount >= 2 && !evidence.needsConcreteExample -> "자기보고 근거가 비교적 구체적"
                    evidence.substantiveAnswerCount > 0 && !evidence.needsConcreteExample -> "초기 구체적 단서"
                    else -> "탐색 초기 · 추가 사례 필요"
                },
                evidenceBoundary = "이 영역에서 확인된 것은 자기보고 응답 ${domainAnswers.size}개와 구체적 경험 단서 ${evidence.substantiveAnswerCount}개입니다. 응답에 직접 적히지 않은 동기나 과거 경험은 사실로 간주하지 않습니다.",
                verificationTarget = when (domain) {
                    InnerMindDomain.EMOTIONAL_ROOTS -> "촉발 상황·생각·감정·행동이 실제 사례에서 반복되는지"
                    InnerMindDomain.ATTACHMENT_SECURITY -> "친밀감과 거리감이 달라질 때 필요한 요청과 실제 행동이 어떻게 달라지는지"
                    InnerMindDomain.RELATIONSHIP_REPETITION -> "서로 다른 시점의 실제 갈등 사례에서 같은 시작 신호와 반응이 나타나는지"
                    InnerMindDomain.LOVE_NEEDS -> "표현한 욕구와 상대가 이해한 내용, 이후 행동 변화가 일치하는지"
                    InnerMindDomain.PROTECTIVE_PATTERNS -> "보호 반응의 단기 이점과 장기 결과가 실제로 어떻게 나타나는지"
                    InnerMindDomain.INNER_CONFLICT -> "상충하는 두 필요가 구체적인 선택 상황에서 어떻게 드러나는지"
                },
                interpretationChangeCondition = "새로운 실제 사례가 현재 해석과 다르거나, 관계·역할·스트레스 조건을 고려했을 때 설명이 달라지면 이 해석을 수정하거나 보류합니다."
            )
        }
        val synthesis = when {
            findings.isEmpty() -> "심층분석 응답이 없어 행동심리 해설을 생성하지 않았습니다. 자료가 없는 영역은 추정하지 않습니다."
            findings.size >= 4 -> "여러 내면 영역의 자기보고가 확보되었습니다. CORE DNA 응답을 기본 성향을 살펴보는 기준으로 두고, 심층분석은 감정·욕구·보호 반응을 이해하는 맥락으로, 관계별 NBTI는 상황에 따른 차이를 살펴보는 보조 자료로 사용합니다. 세 자료의 일치와 차이를 실제 행동 사례로 검토하세요."
            else -> "현재 ${findings.size}개 내면 영역의 응답을 바탕으로 제한적인 행동심리 해설을 제공합니다. 응답하지 않은 영역은 추정하지 않으며, 더 많은 실제 사례가 쌓이면 해석 범위를 넓힐 수 있습니다."
        }
        return BehavioralPsychologyReport(
            headline = if (findings.isEmpty()) "행동심리 해설 대기" else "CORE DNA 기반 행동심리 해설",
            coreFoundation = coreFoundation,
            findings = findings,
            synthesis = synthesis,
            limitations = "이 보고서는 자기보고 응답을 정리한 자기이해 도구이며 임상 심리평가가 아닙니다. 정신질환·트라우마·무의식·애착유형을 진단하지 않습니다. CORE DNA와 관계별 NBTI 점수는 합산하거나 변경하지 않으며, 해석은 실제 생활 사례와 함께 검토해야 합니다.",
            evidenceAudit = buildList {
                add("CORE DNA: ${integrated.coreEvidence.label} — ${integrated.coreEvidence.explanation}")
                add("심층분석: ${validAnswers.size}개 유효 자기보고 응답, ${findings.size}개 영역에서 해설 생성")
                add("관계별 자료: ${contextProfiles.map { it.context }.distinct().size}개 관계 맥락의 프로필 제공")
                if (findings.any { it.confidenceLabel.startsWith("탐색 초기") }) add("구체적 사례가 부족한 영역은 결론 대신 추가 확인 대상으로 남겼습니다.")
                if (integrated.stablePatterns.isEmpty() && integrated.contextualPatterns.isEmpty()) add("관계 간 안정성·차이를 판단할 만큼 충분한 비교 패턴이 확인되지 않았습니다.")
                add("심리적 연결은 인과관계나 진단이 아닌 검토 가능한 가설로 취급합니다.")
            },
            nextReviewCriteria = listOf(
                "새로운 실제 행동 사례가 기존 해석과 일치하는지 확인",
                "연애·우정·가족·직장 등 관계 맥락이 달라질 때 반응도 달라지는지 비교",
                "시간이 지난 뒤에도 같은 패턴이 반복되는지 확인",
                "사용자의 추가 설명이 기존 가설과 다르면 신뢰도를 낮추거나 해석을 수정"
            )
        )
    }
}
