// App page: N/A — ACTIVE 21개 검사 공통 서술 계획 계층 단위 테스트
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class AssessmentNarrativePlannerTest {
    @Test fun limitedEvidenceIsRetainedForProfessionalOnly() {
        val profile = profile(listOf(facet("short", "짧은 영역", "BEHAVIOR", listOf(4.0, 4.0), 2)))
        val plan = AssessmentNarrativePlanner.plan(profile)
        assertTrue(plan.generalInsights.none { "short" in it.facetIds })
        val item = plan.professionalInsights.single { "short" in it.facetIds }
        assertEquals(AssessmentNarrativeEvidenceLevel.LIMITED_RESPONSES, item.evidenceLevel)
        assertEquals(2, item.evidenceCount)
        assertEquals(AssessmentNarrativeInsightKind.LIMITED_EVIDENCE, item.kind)
    }

    @Test fun resourceEvidenceIsNotDuplicatedAsACorePattern() {
        val profile = profile(listOf(facet("resource", "자기조절 자원", DraftSignalMeaning.PERSONAL_RESOURCE.name, listOf(3.0, 3.0, 3.0), 3)))
        val plan = AssessmentNarrativePlanner.plan(profile)
        assertEquals(1, plan.generalInsights.size)
        assertEquals(AssessmentNarrativeInsightKind.PERSONAL_RESOURCE, plan.generalInsights.single().kind)
        val professional = plan.professionalInsights.single()
        assertEquals(AssessmentNarrativeInsightKind.RESPONSE_DISTRIBUTION, professional.kind)
        assertEquals(3, professional.evidenceCount)
        assertEquals(3.0, professional.meanSignal!!, 0.0)
        assertEquals(0.0, professional.signalRange!!, 0.0)
    }

    @Test fun unscoredEvidenceIsNotPresentedAsNarrativeSupport() {
        val base = profile(listOf(facet("focus", "집중", "BEHAVIOR", listOf(3.0, 3.0), 3)))
        val unscored = evidence("unscored", "focus", 0.0).copy(interpretedSignal = null)
        val updated = base.copy(
            facets = base.facets.map { it.copy(evidence = it.evidence + unscored) },
            evidence = base.evidence + unscored
        )
        val plan = AssessmentNarrativePlanner.plan(updated)
        val insight = plan.professionalInsights.single()
        assertEquals(AssessmentNarrativeInsightKind.LIMITED_EVIDENCE, insight.kind)
        assertEquals(2, insight.evidenceCount)
        assertEquals(setOf("focus-0", "focus-1"), insight.evidenceQuestionIds.toSet())
        assertFalse("unscored" in insight.evidenceQuestionIds)
    }

    @Test fun generalAndProfessionalPlansUseDifferentAnalyticalRoles() {
        val profile = profile(listOf(facet("focus", "집중", "BEHAVIOR", listOf(1.0, 3.0, 4.0), 3)))
        val plan = AssessmentNarrativePlanner.plan(profile)
        assertEquals(AssessmentNarrativeInsightKind.CORE_PATTERN, plan.generalInsights.single().kind)
        assertEquals(AssessmentNarrativeInsightKind.RESPONSE_DISTRIBUTION, plan.professionalInsights.single().kind)
        assertTrue(plan.generalInsights.none { it.kind == AssessmentNarrativeInsightKind.RESPONSE_DISTRIBUTION })
        assertTrue(plan.professionalInsights.none { it.kind == AssessmentNarrativeInsightKind.CORE_PATTERN })
        assertEquals(3, plan.professionalInsights.single().evidenceCount)
        assertEquals(8.0 / 3.0, plan.professionalInsights.single().meanSignal!!, 0.0001)
        assertEquals(3.0, plan.professionalInsights.single().signalRange!!, 0.0)
    }

    @Test fun safetyEvidenceIsExcludedFromNarrativeCandidates() {
        val base = profile(listOf(facet("ordinary", "일반 영역", "BEHAVIOR", listOf(3.0, 3.0, 3.0), 3)))
        val safety = evidence("safety-question", "ordinary", 4.0).copy(
            meaning = DraftSignalMeaning.SAFETY_CHECK.name, isSafetySignal = true
        )
        val updated = base.copy(
            evidence = base.evidence + safety,
            facets = base.facets.map { it.copy(evidence = it.evidence + safety) }
        )
        val plan = AssessmentNarrativePlanner.plan(updated)
        assertEquals(listOf("safety-question"), plan.safetyReviewQuestionIds)
        assertTrue(plan.generalInsights.flatMap { it.evidenceQuestionIds }.none { it == "safety-question" })
        assertTrue(plan.professionalInsights.flatMap { it.evidenceQuestionIds }.none { it == "safety-question" })
    }

    @Test fun explicitComparableFacetsCanBecomeInteractionTopics() {
        val first = facet("a", "영역 A", "BEHAVIOR", listOf(3.0, 3.0, 3.0), 3).copy(comparisonGroup = "reviewed")
        val second = facet("b", "영역 B", "BEHAVIOR", listOf(3.0, 3.0, 3.0), 3).copy(comparisonGroup = "reviewed")
        val plan = AssessmentNarrativePlanner.plan(profile(listOf(first, second)))
        assertTrue(plan.professionalInsights.any { it.kind == AssessmentNarrativeInsightKind.CROSS_FACET_INTERACTION })
    }

    @Test fun duplicateResourceFacetIdsRemainSeparatedByMetric() {
        fun resourceFacet(label: String, metric: EvidenceMetric, prefix: String): AssessmentFacetProfile {
            val items = (1..3).map { index ->
                AssessmentEvidenceUnit(
                    "${prefix}-${index}", "shared-resource", label, "합성 자원 질문",
                    emptyList(), listOf(3), 3.0, DraftSignalMeaning.PERSONAL_RESOURCE.name,
                    metric, EvidencePolarity.UNASSESSED, emptySet(), emptyList(), false, false
                )
            }
            return AssessmentFacetProfile(
                "shared-resource", label, DraftSignalMeaning.PERSONAL_RESOURCE.name, metric,
                3, 3, 3, 3.0, 0.0, items
            )
        }

        val frequency = resourceFacet("자원 활용 빈도", EvidenceMetric.FREQUENCY, "frequency")
        val impact = resourceFacet("자원 활용 영향", EvidenceMetric.IMPACT, "impact")
        val profile = profile(listOf(frequency, impact))
        val plan = AssessmentNarrativePlanner.plan(profile)

        assertEquals(2, plan.generalInsights.size)
        assertEquals(2, plan.professionalInsights.size)
        assertEquals(
            frequency.evidence.map { it.questionId }.toSet(),
            plan.generalInsights.single { it.title == "자원 활용 빈도" }.evidenceQuestionIds.toSet()
        )
        assertEquals(
            impact.evidence.map { it.questionId }.toSet(),
            plan.generalInsights.single { it.title == "자원 활용 영향" }.evidenceQuestionIds.toSet()
        )
        assertEquals(
            setOf("resource-distribution:shared-resource:FREQUENCY", "resource-distribution:shared-resource:IMPACT"),
            plan.professionalInsights.map { it.id }.toSet()
        )

        val composition = AssessmentNarrativeComposer.compose(profile, plan)
        assertTrue(composition.generalText.contains("자원 활용 빈도"))
        assertTrue(composition.generalText.contains("자원 활용 영향"))
        assertTrue(composition.professionalText.contains("경험 빈도"))
        assertTrue(composition.professionalText.contains("생활 영향"))
    }

    private fun profile(facets: List<AssessmentFacetProfile>): AssessmentEvidenceProfile {
        val all = facets.flatMap { it.evidence }
        return AssessmentEvidenceProfile("synthetic", "합성 검사", "최근",
            facets.sumOf { it.totalQuestions }, all.map { it.questionId }.distinct().size,
            1.0, facets, all)
    }

    private fun facet(id: String, label: String, meaning: String, signals: List<Double>, total: Int): AssessmentFacetProfile {
        val items = signals.mapIndexed { index, signal -> evidence("$id-$index", id, signal).copy(meaning = meaning) }
        return AssessmentFacetProfile(id, label, meaning, EvidenceMetric.FREQUENCY, total, signals.size,
            signals.size, signals.average(), if (signals.size > 1) signals.maxOrNull()!! - signals.minOrNull()!! else null, items)
    }

    private fun evidence(id: String, facetId: String, signal: Double) = AssessmentEvidenceUnit(
        id, facetId, facetId, "합성 질문", emptyList(), listOf(signal.toInt()), signal, "BEHAVIOR",
        EvidenceMetric.FREQUENCY, EvidencePolarity.UNASSESSED, emptySet(), emptyList(), false, false
    )
}
