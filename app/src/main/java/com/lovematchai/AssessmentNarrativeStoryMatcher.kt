// App page: N/A — ACTIVE 21개 검사 공통 이야기·비유 매칭 계층
package com.lovematchai

internal enum class AssessmentStoryContrastKind {
    HIGHER_BURDEN_SIGNAL,
    LESS_ESTABLISHED_RESOURCE,
    EMPATHY_DISTRESS_WITH_RECOVERY
}

internal data class AssessmentNarrativeStoryMatch(
    val storyId: String,
    val facetId: String,
    val metric: EvidenceMetric,
    val evidenceQuestionIds: List<String>,
    val semanticTags: Set<String>,
    val contrastFacetIds: List<String>,
    val contrastKind: AssessmentStoryContrastKind?,
    val contrastMeaning: String? = null,
    val contrastMetric: EvidenceMetric? = null
)

/**
 * Matches only reviewed item-ID/facet combinations.
 *
 * Prompt-word heuristics, symptom scores, safety signals and context-only answers
 * can never independently qualify a strength story. This is report-only and
 * does not modify scoring, assessment answers or archived results.
 */
internal object AssessmentNarrativeStoryMatcher {
    private data class Rule(
        val questionPrefix: String,
        val facetId: String,
        val storyId: String,
        val semanticTags: Set<String>,
        val requiredEvidenceRequirements: Set<String>,
        val minimumEvidence: Int = 3,
        val requiredItemTags: Set<String> = emptySet(),
        val requiredQuestionIds: Set<String> = emptySet()
    )

    private val rules = listOf(
        Rule("SE-", "자기-수용과-기본-가치감", "self-acceptance",
            setOf("selfview.self_acceptance", "strength.self_respect"),
            setOf("self_acceptance_resource_evidence")),
        Rule("SE-", "자기-신뢰와-유능감-인식", "self-trust",
            setOf("selfview.self_trust", "strength.self_efficacy"),
            setOf("self_trust_resource_evidence")),
        Rule("SE-", "실수-후-자기-대우", "self-kindness",
            setOf("selfview.self_compassion", "growth.learning"),
            setOf("self_compassion_resource_evidence")),
        Rule("SE-", "비교와-외부-평가의-영향", "inner-standard",
            setOf("selfview.external_validation", "strength.internal_standard"),
            setOf("internal_standard_resource_evidence")),
        Rule("STR-", "대처-자원과-회복-여지", "recovery-rhythm",
            setOf("stress.recovery_resource", "recovery.self_care", "strength.pacing"),
            setOf("stress_or_impact_evidence", "recovery_strategy_evidence")),
        Rule("EMO-", "감정-알아차림", "emotion-noticing",
            setOf("emotion.awareness", "strength.self_awareness"),
            setOf("emotion_awareness_resource_evidence")),
        Rule("EMO-", "감정에-이름-붙이기", "emotion-labeling",
            setOf("emotion.labeling", "communication.named_feelings", "strength.clear_expression"),
            setOf("emotion_labeling_resource_evidence")),
        Rule("EMP-", "공감-후-정서-회복", "empathy-recovery",
            setOf("empathy.post_empathy_recovery", "recovery.emotional_regulation", "strength.recovery_resource"),
            setOf("empathy_recovery_resource_evidence"),
            minimumEvidence = 3,
            requiredItemTags = setOf("empathy.post_empathy_emotion_awareness", "empathy.emotion_regulation", "empathy.recovery_time_protection"),
            requiredQuestionIds = setOf("EMP-21", "EMP-22", "EMP-23")),
        Rule("EMP-", "공감-행동과-경계", "empathy-boundary",
            setOf("empathy.support_preference_check", "empathy.boundary_resource", "relationship.autonomy", "strength.respectful_support"),
            setOf("empathy_support_choice_evidence", "empathy_boundary_resource_evidence"),
            minimumEvidence = 4,
            requiredItemTags = setOf("empathy.support_preference_check", "empathy.boundary_resource"),
            requiredQuestionIds = setOf("EMP-11", "EMP-12", "EMP-19", "EMP-20")),
        Rule("EMP-", "관점-수용", "perspective-taking",
            setOf("empathy.perspective_taking", "relationship.listening", "strength.synthesis"),
            setOf("perspective_taking_resource_evidence")),
        Rule("EMP-", "정서적-공감", "attuned-support",
            setOf("empathy.emotional_attunement", "relationship.attunement", "strength.supportive_presence"),
            setOf("emotional_attunement_resource_evidence"))
    )

    fun match(
        profile: AssessmentEvidenceProfile,
        plan: AssessmentNarrativePlan = AssessmentNarrativePlanner.plan(profile),
        strengths: AssessmentStrengthContextAnalysis = AssessmentStrengthContextAnalyzer.analyze(profile)
    ): List<AssessmentNarrativeStoryMatch> {
        val eligibleInsights = plan.generalInsights
            .filter { it.kind == AssessmentNarrativeInsightKind.PERSONAL_RESOURCE }
        val patterns = AssessmentPatternAnalyzer.analyze(profile).facets.associateBy {
            Triple(it.facetId, it.meaning, it.metric)
        }
        val matches = rules.mapNotNull { rule ->
            val candidates = profile.facets.mapNotNull { facet ->
                if (facet.facetId != rule.facetId ||
                    facet.meaning != DraftSignalMeaning.PERSONAL_RESOURCE.name
                ) {
                    null
                } else {
                    val evidence = facet.evidence.filter { item ->
                        item.questionId.startsWith(rule.questionPrefix) &&
                            item.meaning == DraftSignalMeaning.PERSONAL_RESOURCE.name &&
                            item.metric == facet.metric &&
                            item.interpretedSignal != null &&
                            !item.isContextOnly &&
                            !item.isSafetySignal &&
                            (rule.requiredItemTags.isEmpty() || item.semanticTags.any(rule.requiredItemTags::contains)) &&
                            (rule.storyId !in setOf("empathy-boundary", "empathy-recovery") || item.interpretedSignal >= 3.0)
                    }.distinctBy { it.questionId }
                    val evidenceIds = evidence.map { it.questionId }
                    val matchingInsight = eligibleInsights.singleOrNull { insight ->
                        insight.id == "resource:${facet.facetId}:${facet.metric.name}" &&
                            insight.evidenceQuestionIds.containsAll(evidenceIds)
                    }
                    val finding = strengths.resourceFindings.singleOrNull {
                        it.facetId == rule.facetId && it.metric == facet.metric
                    }
                    val evidenceTags = evidence.flatMap { it.semanticTags }.toSet()
                    if (evidence.size < rule.minimumEvidence ||
                        !evidenceTags.containsAll(rule.requiredItemTags) ||
                        !evidenceIds.containsAll(rule.requiredQuestionIds) ||
                        matchingInsight == null ||
                        finding == null ||
                        finding.state !in setOf(
                            AssessmentResourceEvidenceState.RESOURCE_SIGNAL_SUPPORTED,
                            AssessmentResourceEvidenceState.MODERATE_RESOURCE_SIGNAL
                        )
                    ) null else facet to evidence
                }
            }

            // If multiple metric profiles independently qualify for one fixed story,
            // do not select one by list order; the evidence-to-story mapping is ambiguous.
            val candidate = candidates.singleOrNull()
            if (candidate == null) {
                null
            } else {
                val (facet, evidence) = candidate
                val story = AssessmentNarrativeStoryCatalog.findById(rule.storyId)
                if (story == null ||
                    story.tags.intersect(rule.semanticTags).isEmpty() ||
                    story.evidenceRequirements != rule.requiredEvidenceRequirements
                ) {
                    null
                } else {
                    val contrast = relatedContrast(profile, rule, facet.metric, patterns)
                    if (rule.storyId == "recovery-rhythm" && contrast.facetIds.isEmpty()) {
                        null
                    } else {
                        AssessmentNarrativeStoryMatch(
                            storyId = story.id,
                            facetId = facet.facetId,
                            metric = facet.metric,
                            evidenceQuestionIds = evidence.map { it.questionId }.sorted(),
                            semanticTags = rule.semanticTags,
                            contrastFacetIds = contrast.facetIds,
                            contrastKind = contrast.kind,
                            contrastMeaning = contrast.meaning,
                            contrastMetric = contrast.metric
                        )
                    }
                }
            }
        }
        return matches.distinctBy { it.storyId }.take(2)
    }

    private data class RelatedContrast(
        val facetIds: List<String>,
        val kind: AssessmentStoryContrastKind?,
        val meaning: String?,
        val metric: EvidenceMetric?
    )

    private fun relatedContrast(
        profile: AssessmentEvidenceProfile,
        rule: Rule,
        resourceMetric: EvidenceMetric,
        patterns: Map<Triple<String, String, EvidenceMetric>, AssessmentFacetPattern>
    ): RelatedContrast {
        // Empathy recovery is paired with the separately measured discomfort facet
        // only when both discomfort items carry higher signals.
        if (rule.storyId == "empathy-recovery") {
            val distressId = "공감-상황의-불편감"
            val distress = profile.facets.singleOrNull {
                it.facetId == distressId && it.meaning == DraftSignalMeaning.SYMPTOM_EXPERIENCE.name &&
                    it.metric == EvidenceMetric.AGREEMENT
            }
            val pattern = distress?.let { patterns[Triple(it.facetId, it.meaning, it.metric)] }
            val higherDistressItems = distress?.evidence.orEmpty().filter {
                it.interpretedSignal != null && it.interpretedSignal >= 3.0 &&
                    !it.isContextOnly && !it.isSafetySignal
            }.distinctBy { it.questionId }
            val supported = distress != null && pattern != null &&
                pattern.scoredEvidenceCount >= 2 && pattern.signalBand == AssessmentSignalBand.HIGHER_SIGNAL &&
                higherDistressItems.size >= 2
            return RelatedContrast(
                facetIds = listOf(distressId).takeIf { supported }.orEmpty(),
                kind = AssessmentStoryContrastKind.EMPATHY_DISTRESS_WITH_RECOVERY.takeIf { supported },
                meaning = DraftSignalMeaning.SYMPTOM_EXPERIENCE.name.takeIf { supported },
                metric = EvidenceMetric.AGREEMENT.takeIf { supported }
            )
        }

        // Stress recovery is paired only with repeated, higher-burden evidence.
        if (rule.storyId == "recovery-rhythm") {
            val burdenIds = listOf("요구와-부담의-누적", "일상-기능과-긴장의-영향")
            val supported = burdenIds.filter { id ->
                val facet = profile.facets.singleOrNull {
                    it.facetId == id &&
                        it.meaning == DraftSignalMeaning.SYMPTOM_EXPERIENCE.name &&
                        it.metric == EvidenceMetric.FREQUENCY
                }
                val pattern = facet?.let {
                    patterns[Triple(it.facetId, it.meaning, it.metric)]
                }
                facet != null && pattern != null &&
                    pattern.scoredEvidenceCount >= 3 &&
                    pattern.signalBand == AssessmentSignalBand.HIGHER_SIGNAL
            }
            return RelatedContrast(
                facetIds = supported,
                kind = AssessmentStoryContrastKind.HIGHER_BURDEN_SIGNAL.takeIf { supported.isNotEmpty() },
                meaning = DraftSignalMeaning.SYMPTOM_EXPERIENCE.name.takeIf { supported.isNotEmpty() },
                metric = EvidenceMetric.FREQUENCY.takeIf { supported.isNotEmpty() }
            )
        }

        // Self-view contrasts are phrased as unevenly established resources,
        // never as a character flaw or a diagnosis.
        if (rule.questionPrefix == "SE-") {
            val lower = profile.facets.filter { facet ->
                facet.facetId != rule.facetId &&
                    facet.meaning == DraftSignalMeaning.PERSONAL_RESOURCE.name &&
                    facet.metric == resourceMetric &&
                    patterns[Triple(facet.facetId, facet.meaning, facet.metric)]?.signalBand ==
                        AssessmentSignalBand.LOWER_SIGNAL &&
                    (patterns[Triple(facet.facetId, facet.meaning, facet.metric)]?.scoredEvidenceCount ?: 0) >= 3
            }.map { it.facetId }.distinct()
            val selected = lower.take(1)
            return RelatedContrast(
                facetIds = selected,
                kind = AssessmentStoryContrastKind.LESS_ESTABLISHED_RESOURCE.takeIf { selected.isNotEmpty() },
                meaning = DraftSignalMeaning.PERSONAL_RESOURCE.name.takeIf { selected.isNotEmpty() },
                metric = resourceMetric.takeIf { selected.isNotEmpty() }
            )
        }
        return RelatedContrast(emptyList(), null, null, null)
    }
}
