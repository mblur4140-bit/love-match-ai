// App page: N/A — ACTIVE 21개 검사 공통 서술 생성 계층 단위 테스트
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class AssessmentNarrativeComposerTest {
    @Test fun generalAndProfessionalUseDifferentAnalyticalContent() {
        val profile = profile(
            "synthetic",
            listOf(facet("focus", "집중", "BEHAVIOR", EvidenceMetric.FREQUENCY, listOf(1.0, 3.0, 4.0)))
        )
        val composition = AssessmentNarrativeComposer.compose(profile)
        assertEquals(1, composition.generalSections.size)
        assertEquals(1, composition.professionalSections.size)
        assertTrue(composition.generalText.contains("집중"))
        assertTrue(composition.professionalText.contains("평균 신호"))
        assertNotEquals(composition.generalText, composition.professionalText)
    }

    @Test fun duplicateFacetIdsResolveEachInsightToItsOwnEvidenceProfile() {
        fun profileFacet(
            prefix: String,
            meaning: String,
            metric: EvidenceMetric,
            signal: Double
        ): AssessmentFacetProfile {
            val evidence = (0 until 3).map { index ->
                AssessmentEvidenceUnit(
                    "${prefix}-${index}", "shared", "공통 영역", "합성 질문",
                    emptyList(), listOf(signal.toInt()), signal, meaning, metric,
                    EvidencePolarity.UNASSESSED, emptySet(), emptyList(), false, false
                )
            }
            return AssessmentFacetProfile(
                "shared", "공통 영역", meaning, metric, 3, 3, 3,
                signal, 0.0, evidence
            )
        }

        val symptom = profileFacet(
            "symptom", DraftSignalMeaning.SYMPTOM_EXPERIENCE.name,
            EvidenceMetric.FREQUENCY, 4.0
        )
        val resource = profileFacet(
            "resource", DraftSignalMeaning.PERSONAL_RESOURCE.name,
            EvidenceMetric.AGREEMENT, 0.0
        )
        val general = AssessmentNarrativeInsight(
            "pattern:shared", AssessmentNarrativeInsightKind.CORE_PATTERN,
            "공통 영역", listOf("shared"), symptom.evidence.map { it.questionId },
            3, AssessmentNarrativeEvidenceLevel.REPEATED_RESPONSES,
            AssessmentFacetPatternState.CONSISTENT_RESPONSES.name,
            4.0, 0.0, true, false
        )
        val professional = AssessmentNarrativeInsight(
            "resource-distribution:shared", AssessmentNarrativeInsightKind.RESPONSE_DISTRIBUTION,
            "공통 영역", listOf("shared"), resource.evidence.map { it.questionId },
            3, AssessmentNarrativeEvidenceLevel.REPEATED_RESPONSES,
            AssessmentFacetPatternState.CONSISTENT_RESPONSES.name,
            0.0, 0.0, false, true
        )
        val profile = AssessmentEvidenceProfile(
            "assessment-route-118", "합성 검사", "최근", 6, 6, 1.0,
            listOf(symptom, resource), symptom.evidence + resource.evidence
        )
        val plan = AssessmentNarrativePlan(
            profile.assessmentId, listOf(general), listOf(professional), emptyList()
        )

        val composition = AssessmentNarrativeComposer.compose(profile, plan)
        assertTrue(composition.generalText.contains("매우 자주 보고됐어요."))
        assertTrue(composition.professionalText.contains("동의 정도"))
        assertFalse(composition.professionalText.contains("경험 빈도"))
    }

    @Test fun symptomExperienceIsNotReframedAsPersonalStrength() {
        val profile = profile(
            "assessment-route-118",
            listOf(facet("mood", "기분과 흥미", DraftSignalMeaning.SYMPTOM_EXPERIENCE.name,
                EvidenceMetric.FREQUENCY, listOf(4.0, 4.0, 4.0)))
        )
        val text = AssessmentNarrativeComposer.compose(profile).generalText
        assertTrue(text.contains("매우 자주"))
        assertFalse(text.contains("강점"))
        assertFalse(text.contains("개인 자원"))
    }

    @Test fun balancedNbtiAxisDescribesBothAvailableModes() {
        val profile = profile(
            "assessment-nbti",
            listOf(facet("EI", "EI", "NBTI", EvidenceMetric.DIRECTIONAL_PREFERENCE, listOf(-1.0, 0.0, 1.0)))
        )
        val text = AssessmentNarrativeComposer.compose(profile).generalText
        assertTrue(text.contains("사람들과 반응을 주고받으며 생각을 키우는 방식"))
        assertTrue(text.contains("혼자 생각을 정리하며 에너지를 회복하는 방식"))
    }

    @Test fun oneStageBehaviorSignalsUseZeroToFourBands() {
        listOf("assessment-adhd", "assessment-psychopathy").forEach { assessmentId ->
            fun report(signal: Double): String = AssessmentNarrativeComposer.compose(
                profile(
                    assessmentId,
                    listOf(facet(
                        "focus", "주의 유지", "BEHAVIOR", EvidenceMetric.ENDORSED_BEHAVIOR,
                        listOf(signal, signal, signal)
                    ))
                )
            ).generalText

            assertTrue("$assessmentId: zero is low", report(0.0).contains("행동 신호가 낮게 나타났어요."))
            assertTrue("$assessmentId: midpoint is middle", report(2.0).contains("행동 신호가 중간 정도였어요."))
            assertTrue("$assessmentId: four is high", report(4.0).contains("행동 신호가 매우 높게 나타났어요."))
        }
    }

    @Test fun limitedEvidenceUsesTheFacetProfileMatchingItsEvidenceIds() {
        fun profileFacet(prefix: String, label: String, meaning: String): AssessmentFacetProfile {
            val evidence = listOf(
                AssessmentEvidenceUnit(
                    "${prefix}-q1", "shared", label, "합성 질문", emptyList(), listOf(1),
                    1.0, meaning, EvidenceMetric.FREQUENCY, EvidencePolarity.UNASSESSED,
                    emptySet(), emptyList(), false, false
                )
            )
            return AssessmentFacetProfile(
                "shared", label, meaning, EvidenceMetric.FREQUENCY,
                1, 1, 1, 1.0, null, evidence
            )
        }

        val symptom = profileFacet("symptom", "증상 경험 프로필", DraftSignalMeaning.SYMPTOM_EXPERIENCE.name)
        val resource = profileFacet("resource", "개인 자원 프로필", DraftSignalMeaning.PERSONAL_RESOURCE.name)
        val insight = AssessmentNarrativeInsight(
            "limited:shared", AssessmentNarrativeInsightKind.LIMITED_EVIDENCE,
            "공통 영역", listOf("shared"), resource.evidence.map { it.questionId },
            1, AssessmentNarrativeEvidenceLevel.SINGLE_RESPONSE, "SINGLE_RESPONSE",
            1.0, null, false, true
        )
        val profile = AssessmentEvidenceProfile(
            "assessment-route-120", "합성 검사", "최근", 2, 2, 1.0,
            listOf(symptom, resource), symptom.evidence + resource.evidence
        )
        val plan = AssessmentNarrativePlan(profile.assessmentId, emptyList(), listOf(insight), emptyList())

        val text = AssessmentNarrativeComposer.compose(profile, plan).professionalText
        assertTrue(text.contains("개인 자원 프로필"))
        assertFalse(text.contains("증상 경험 프로필"))
    }

    @Test fun mismatchedEvidenceIdsDoNotFallBackToAnUnrelatedSingleFacet() {
        val source = facet(
            "focus", "집중", DraftSignalMeaning.SYMPTOM_EXPERIENCE.name,
            EvidenceMetric.FREQUENCY, listOf(2.0, 3.0)
        )
        val profile = profile("synthetic", listOf(source))
        val insight = AssessmentNarrativeInsight(
            "limited:focus", AssessmentNarrativeInsightKind.LIMITED_EVIDENCE,
            "집중", listOf("focus"), listOf("question-not-in-profile"),
            1, AssessmentNarrativeEvidenceLevel.LIMITED_RESPONSES,
            AssessmentFacetPatternState.INSUFFICIENT_EVIDENCE.name,
            2.0, null, false, true
        )
        val plan = AssessmentNarrativePlan(
            profile.assessmentId, emptyList(), listOf(insight), emptyList()
        )

        val composition = AssessmentNarrativeComposer.compose(profile, plan)
        assertTrue(composition.professionalText.isEmpty())
    }

    @Test fun limitedEvidenceAppearsOnlyAsAQualifiedProfessionalNote() {
        val profile = profile(
            "assessment-route-119",
            listOf(facet("worry", "걱정의 지속", DraftSignalMeaning.SYMPTOM_EXPERIENCE.name,
                EvidenceMetric.FREQUENCY, listOf(3.0, 4.0)))
        )
        val composition = AssessmentNarrativeComposer.compose(profile)
        assertTrue(composition.generalText.isEmpty())
        assertTrue(composition.professionalText.contains("2개"))
        assertTrue(composition.professionalText.contains("확정하기 어려워요"))
    }

    private fun profile(assessmentId: String, facets: List<AssessmentFacetProfile>): AssessmentEvidenceProfile {
        val all = facets.flatMap { it.evidence }
        return AssessmentEvidenceProfile(
            assessmentId, "합성 검사", "최근", facets.sumOf { it.totalQuestions },
            all.map { it.questionId }.distinct().size, 1.0, facets, all
        )
    }

    private fun facet(
        id: String,
        label: String,
        meaning: String,
        metric: EvidenceMetric,
        signals: List<Double>
    ): AssessmentFacetProfile {
        val evidence = signals.mapIndexed { index, signal ->
            AssessmentEvidenceUnit(
                "$id-$index", id, label, "합성 질문", emptyList(), listOf(signal.toInt()),
                signal, meaning, metric, EvidencePolarity.UNASSESSED, emptySet(),
                emptyList(), false, false
            )
        }
        return AssessmentFacetProfile(
            id, label, meaning, metric, signals.size, signals.size, signals.size,
            signals.average(), if (signals.size >= 2) signals.maxOrNull()!! - signals.minOrNull()!! else null,
            evidence
        )
    }
}
