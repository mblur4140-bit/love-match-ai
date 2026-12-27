// App page: N/A — ACTIVE 21개 검사 공통 응답 근거 정규화 계층
package com.lovematchai

/**
 * A report-only, normalized view of one answered item.
 *
 * Raw selected signals and interpreted signals remain separate so reverse-scored
 * items cannot silently lose their original response meaning.
 */
internal data class AssessmentEvidenceUnit(
    val questionId: String,
    val facetId: String,
    val facetLabel: String,
    val prompt: String,
    val selectedResponses: List<String>,
    val rawSignals: List<Int>,
    val interpretedSignal: Double?,
    val meaning: String,
    val metric: EvidenceMetric,
    val polarity: EvidencePolarity,
    val contextTags: Set<String>,
    val signalDirections: List<String>,
    val isContextOnly: Boolean,
    val isSafetySignal: Boolean,
    val semanticTags: Set<String> = emptySet()
)

internal data class AssessmentFacetProfile(
    val facetId: String,
    val facetLabel: String,
    val meaning: String,
    val metric: EvidenceMetric,
    val totalQuestions: Int,
    val answeredQuestions: Int,
    val scoredResponses: Int,
    val meanSignal: Double?,
    val signalRange: Double?,
    val evidence: List<AssessmentEvidenceUnit>
) {
    val answerCoverage: Double
        get() = if (totalQuestions == 0) 0.0 else answeredQuestions.toDouble() / totalQuestions

    val scoredCoverage: Double
        get() = if (totalQuestions == 0) 0.0 else scoredResponses.toDouble() / totalQuestions
}

/**
 * Shared report input for the next analysis layers. This is derived from the
 * existing scoring results and never writes back to scoring or archived records.
 */
internal data class AssessmentEvidenceProfile(
    val assessmentId: String,
    val title: String,
    val timeframe: String,
    val totalQuestions: Int,
    val answeredQuestions: Int,
    val answerCoverage: Double,
    val facets: List<AssessmentFacetProfile>,
    val evidence: List<AssessmentEvidenceUnit>,
    val selectedContext: String? = null
) {
    val safetyEvidence: List<AssessmentEvidenceUnit>
        get() = evidence.filter { it.isSafetySignal }

    val contextEvidence: List<AssessmentEvidenceUnit>
        get() = evidence.filter { it.isContextOnly }
}

internal object AssessmentEvidenceProfileBuilder {
    fun fromOneStage(
        test: OneStageTestId,
        questions: List<OneStageQuestion>,
        result: OneStageResult
    ): AssessmentEvidenceProfile {
        val assessmentId = "assessment-${test.name.lowercase()}"
        val meaning = if (test == OneStageTestId.NBTI) "PREFERENCE" else "BEHAVIOR"
        val metric = if (test == OneStageTestId.NBTI) {
            EvidenceMetric.DIRECTIONAL_PREFERENCE
        } else {
            EvidenceMetric.ENDORSED_BEHAVIOR
        }
        val evidence = result.domains.flatMap { domain ->
            domain.evidence.map { item ->
                AssessmentEvidenceUnit(
                    questionId = item.questionId,
                    facetId = item.questionTags.facetId,
                    facetLabel = item.questionTags.facetLabel,
                    prompt = item.prompt,
                    selectedResponses = listOf(item.selectedText),
                    rawSignals = listOfNotNull(item.choiceTags.rawSignal),
                    interpretedSignal = item.choiceTags.rawSignal?.toDouble(),
                    meaning = meaning,
                    metric = item.choiceTags.metric,
                    polarity = item.questionTags.polarity,
                    contextTags = item.questionTags.contextTags,
                    signalDirections = listOf(item.choiceTags.signalDirection),
                    isContextOnly = false,
                    isSafetySignal = false,
                    semanticTags = item.questionTags.semanticTags + item.choiceTags.semanticTags
                )
            }
        }
        val facets = questions.groupBy { question ->
            val tags = AssessmentEvidenceTagger.forOneStage(test, question)
            tags.facetId to tags.facetLabel
        }.map { (key, facetQuestions) ->
            val items = evidence.filter { it.facetId == key.first }
            val signals = items.mapNotNull { it.interpretedSignal }
            AssessmentFacetProfile(
                facetId = key.first,
                facetLabel = oneStageFacetLabel(test, key.second),
                meaning = meaning,
                metric = metric,
                totalQuestions = facetQuestions.size,
                answeredQuestions = items.size,
                scoredResponses = signals.size,
                meanSignal = signals.takeIf { it.isNotEmpty() }?.average(),
                signalRange = signals.takeIf { it.size >= 2 }?.let {
                    (it.maxOrNull()!! - it.minOrNull()!!)
                },
                evidence = items
            )
        }.sortedBy { it.facetLabel }
        val answered = evidence.map { it.questionId }.distinct().size
        return AssessmentEvidenceProfile(
            assessmentId = assessmentId,
            title = test.title,
            timeframe = testTimeframe(test),
            totalQuestions = questions.size,
            answeredQuestions = answered,
            answerCoverage = if (questions.isEmpty()) 0.0 else answered.toDouble() / questions.size,
            facets = facets,
            evidence = evidence
        )
    }

    private fun oneStageFacetLabel(test: OneStageTestId, domain: String): String {
        if (test != OneStageTestId.NBTI) return domain
        return when (domain) {
            "EI" -> "에너지와 교류 방식"
            "SN" -> "정보를 받아들이는 방식"
            "TF" -> "판단할 때 중요하게 보는 기준"
            else -> "일정과 선택을 다루는 방식"
        }
    }

    fun fromDraft(test: DraftTest, result: DraftAssessmentResult): AssessmentEvidenceProfile {
        val evidence = result.domains.flatMap { domain ->
            domain.evidence.map { item ->
                AssessmentEvidenceUnit(
                    questionId = item.questionId,
                    facetId = item.questionTags.facetId,
                    facetLabel = item.questionTags.facetLabel,
                    prompt = item.prompt,
                    selectedResponses = item.selectedTexts,
                    rawSignals = item.selectedScores,
                    interpretedSignal = item.interpretedScore,
                    meaning = item.meaning.name,
                    metric = item.metric,
                    polarity = item.questionTags.polarity,
                    contextTags = item.contextTags,
                    signalDirections = item.choiceTags.map { it.signalDirection },
                    isContextOnly = item.meaning == DraftSignalMeaning.CONTEXT_ONLY,
                    isSafetySignal = item.safetyConcern || item.meaning == DraftSignalMeaning.SAFETY_CHECK,
                    semanticTags = item.questionTags.semanticTags + item.choiceTags.flatMap { it.semanticTags }
                )
            }
        }
        val evidenceByFacet = evidence.groupBy { Triple(it.facetId, it.meaning, it.metric) }
        val facets = test.questions.groupBy { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            val tags = AssessmentEvidenceTagger.forDraft(test, question)
            Triple(tags.facetId, rule.meaning.name, rule.metric)
        }.map { (key, facetQuestions) ->
            val items = evidenceByFacet[key].orEmpty()
            val signals = items.mapNotNull { it.interpretedSignal }
            val first = facetQuestions.first()
            val tags = AssessmentEvidenceTagger.forDraft(test, first)
            AssessmentFacetProfile(
                facetId = key.first,
                facetLabel = tags.facetLabel,
                meaning = key.second,
                metric = key.third,
                totalQuestions = facetQuestions.size,
                answeredQuestions = items.size,
                scoredResponses = signals.size,
                meanSignal = signals.takeIf { it.isNotEmpty() }?.average(),
                signalRange = signals.takeIf { it.size >= 2 }?.let {
                    (it.maxOrNull()!! - it.minOrNull()!!)
                },
                evidence = items
            )
        }.sortedWith(compareBy<AssessmentFacetProfile>({ it.facetLabel }, { it.meaning }, { it.metric.name }))
        return AssessmentEvidenceProfile(
            assessmentId = "assessment-route-${test.route}",
            title = test.title,
            timeframe = test.instructions,
            totalQuestions = result.total,
            answeredQuestions = result.answered,
            answerCoverage = result.coverage,
            facets = facets,
            evidence = evidence,
            selectedContext = result.selectedContext
        )
    }

    private fun testTimeframe(test: OneStageTestId): String = when (test) {
        OneStageTestId.NBTI -> "평소의 선호와 일상 선택"
        OneStageTestId.ADHD -> "최근 생활에서의 주의·실행 경험"
        OneStageTestId.PSYCHOPATHY -> "평소 대인관계와 행동 선택"
    }
}
