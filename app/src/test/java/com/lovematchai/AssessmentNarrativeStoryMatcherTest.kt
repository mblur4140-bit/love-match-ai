// App page: N/A — ACTIVE 21개 검사 공통 이야기 매처 단위 테스트
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class AssessmentNarrativeStoryMatcherTest {
    @Test fun stressRecoveryStoryRequiresSeparateRepeatedResourceAndBurdenEvidence() {
        val profile = profile(
            assessmentId = "assessment-route-124",
            facets = listOf(
                facet("요구와-부담의-누적", "요구와 부담의 누적", DraftSignalMeaning.SYMPTOM_EXPERIENCE.name,
                    EvidenceMetric.FREQUENCY, listOf("STR-01", "STR-02", "STR-03", "STR-04"), 3.0),
                facet("일상-기능과-긴장의-영향", "일상 기능과 긴장의 영향", DraftSignalMeaning.SYMPTOM_EXPERIENCE.name,
                    EvidenceMetric.FREQUENCY, listOf("STR-13", "STR-14", "STR-15", "STR-16"), 3.0),
                facet("대처-자원과-회복-여지", "대처 자원과 회복 여지", DraftSignalMeaning.PERSONAL_RESOURCE.name,
                    EvidenceMetric.FREQUENCY, listOf("STR-09", "STR-10", "STR-11", "STR-12"), 3.0)
            )
        )

        val match = AssessmentNarrativeStoryMatcher.match(profile).single()

        assertEquals("recovery-rhythm", match.storyId)
        assertEquals(4, match.evidenceQuestionIds.size)
        assertEquals(
            listOf("요구와-부담의-누적", "일상-기능과-긴장의-영향"),
            match.contrastFacetIds.sorted()
        )
        assertEquals(AssessmentStoryContrastKind.HIGHER_BURDEN_SIGNAL, match.contrastKind)
    }

    @Test fun recoveryResourceAloneDoesNotCreateAWeaknessToStrengthStory() {
        val profile = profile(
            assessmentId = "assessment-route-124",
            facets = listOf(
                facet("대처-자원과-회복-여지", "대처 자원과 회복 여지",
                    DraftSignalMeaning.PERSONAL_RESOURCE.name, EvidenceMetric.FREQUENCY,
                    listOf("STR-09", "STR-10", "STR-11", "STR-12"), 3.5)
            )
        )

        assertTrue(AssessmentNarrativeStoryMatcher.match(profile).isEmpty())
    }

    @Test fun symptomOnlyEvidenceNeverCreatesAResourceStory() {
        val profile = profile(
            assessmentId = "assessment-route-118",
            facets = listOf(
                facet("기분과-흥미", "기분과 흥미", DraftSignalMeaning.SYMPTOM_EXPERIENCE.name,
                    EvidenceMetric.FREQUENCY, listOf("MOOD-01", "MOOD-02", "MOOD-03"), 4.0)
            )
        )

        assertTrue(AssessmentNarrativeStoryMatcher.match(profile).isEmpty())
    }

    @Test fun duplicateResourceFacetIdsMatchTheInsightAndFindingByMetric() {
        val supported = facet(
            "정서적-공감", "정서적 공감", DraftSignalMeaning.PERSONAL_RESOURCE.name,
            EvidenceMetric.AGREEMENT, listOf("EMP-05", "EMP-06", "EMP-07"), 3.5
        )
        val unsupported = facet(
            "정서적-공감", "정서적 공감", DraftSignalMeaning.PERSONAL_RESOURCE.name,
            EvidenceMetric.FREQUENCY, listOf("EMP-09", "EMP-10", "EMP-11"), 0.5
        )
        val profile = profile("assessment-route-empathy", listOf(supported, unsupported))

        val plan = AssessmentNarrativePlanner.plan(profile)
        val match = AssessmentNarrativeStoryMatcher.match(profile, plan).single()

        assertEquals(EvidenceMetric.AGREEMENT, match.metric)
        assertEquals(listOf("EMP-05", "EMP-06", "EMP-07"), match.evidenceQuestionIds)
        val sections = AssessmentNarrativeStoryComposer.compose(profile, listOf(match)).single()
        assertTrue(sections.professionalText.contains("점수화된 자원 항목 3개가 이 해석을 뒷받침합니다."))
    }

    @Test fun storyContrastLabelsIgnoreDuplicateFacetIdsWithDifferentMeaningOrMetric() {
        val primary = facet(
            "자기-수용과-기본-가치감", "자기 수용", DraftSignalMeaning.PERSONAL_RESOURCE.name,
            EvidenceMetric.AGREEMENT, listOf("SE-01", "SE-02", "SE-03"), 3.5
        )
        val matchingContrast = facet(
            "비교와-외부-평가의-영향", "외부 평가 자원", DraftSignalMeaning.PERSONAL_RESOURCE.name,
            EvidenceMetric.AGREEMENT, listOf("SE-04", "SE-05", "SE-06"), 1.0
        )
        val wrongMetric = facet(
            "비교와-외부-평가의-영향", "빈도 프로필(잘못된 연결)", DraftSignalMeaning.PERSONAL_RESOURCE.name,
            EvidenceMetric.FREQUENCY, listOf("SE-07", "SE-08", "SE-09"), 1.0
        )
        val wrongMeaning = facet(
            "비교와-외부-평가의-영향", "증상 프로필(잘못된 연결)", DraftSignalMeaning.SYMPTOM_EXPERIENCE.name,
            EvidenceMetric.AGREEMENT, listOf("SE-10", "SE-11", "SE-12"), 1.0
        )
        val profile = profile("assessment-route-self-view",
            listOf(primary, matchingContrast, wrongMetric, wrongMeaning))
        val match = AssessmentNarrativeStoryMatch(
            storyId = "self-acceptance",
            facetId = primary.facetId,
            metric = EvidenceMetric.AGREEMENT,
            evidenceQuestionIds = listOf("SE-01", "SE-02", "SE-03"),
            semanticTags = emptySet(),
            contrastFacetIds = listOf("비교와-외부-평가의-영향"),
            contrastKind = AssessmentStoryContrastKind.LESS_ESTABLISHED_RESOURCE,
            contrastMeaning = DraftSignalMeaning.PERSONAL_RESOURCE.name,
            contrastMetric = EvidenceMetric.AGREEMENT
        )

        val section = AssessmentNarrativeStoryComposer.compose(profile, listOf(match)).single()

        assertTrue(section.generalText.contains("외부 평가 자원"))
        assertFalse(section.generalText.contains("빈도 프로필"))
        assertFalse(section.generalText.contains("증상 프로필"))
        assertTrue(section.professionalText.contains("외부 평가 자원"))
        assertFalse(section.professionalText.contains("빈도 프로필"))
        assertFalse(section.professionalText.contains("증상 프로필"))
    }

    @Test fun contextOnlyItemsDoNotReplaceOrContaminateResourceFacetEvidence() {
        val resource = facet(
            "정서적-공감", "정서적 공감", DraftSignalMeaning.PERSONAL_RESOURCE.name,
            EvidenceMetric.AGREEMENT, listOf("EMP-05", "EMP-06", "EMP-07"), 3.5
        )
        val context = facet(
            "정서적-공감", "정서적 공감", DraftSignalMeaning.CONTEXT_ONLY.name,
            EvidenceMetric.AGREEMENT, listOf("EMP-08"), null
        )
        val profile = profile("assessment-route-empathy", listOf(resource, context))

        val plan = AssessmentNarrativePlanner.plan(profile)
        val resourceInsight = plan.generalInsights.single {
            it.kind == AssessmentNarrativeInsightKind.PERSONAL_RESOURCE
        }
        val match = AssessmentNarrativeStoryMatcher.match(profile, plan).single()

        assertEquals(listOf("EMP-05", "EMP-06", "EMP-07"), resourceInsight.evidenceQuestionIds)
        assertEquals(listOf("EMP-05", "EMP-06", "EMP-07"), match.evidenceQuestionIds)
        assertFalse(match.evidenceQuestionIds.contains("EMP-08"))
        assertEquals("attuned-support", match.storyId)
    }

    @Test fun higherBurdenStoryDescribesTheObservedResponseWithoutReportStyleWording() {
        val resource = facet(
            "대처-자원과-회복-여지", "대처 자원과 회복 여지",
            DraftSignalMeaning.PERSONAL_RESOURCE.name, EvidenceMetric.FREQUENCY,
            listOf("STR-09", "STR-10", "STR-11"), 3.0
        )
        val burden = facet(
            "요구와-부담의-누적", "요구와 부담의 누적",
            DraftSignalMeaning.SYMPTOM_EXPERIENCE.name, EvidenceMetric.FREQUENCY,
            listOf("STR-01", "STR-02", "STR-03"), 3.0
        )
        val dailyImpact = facet(
            "일상-기능과-긴장의-영향", "일상 기능과 긴장의 영향",
            DraftSignalMeaning.SYMPTOM_EXPERIENCE.name, EvidenceMetric.FREQUENCY,
            listOf("STR-13", "STR-14", "STR-15"), 3.0
        )
        val profile = profile("assessment-route-124", listOf(resource, burden, dailyImpact))
        val match = AssessmentNarrativeStoryMatch(
            storyId = "recovery-rhythm",
            facetId = resource.facetId,
            metric = EvidenceMetric.FREQUENCY,
            evidenceQuestionIds = listOf("STR-09", "STR-10", "STR-11"),
            semanticTags = emptySet(),
            contrastFacetIds = listOf(burden.facetId, dailyImpact.facetId),
            contrastKind = AssessmentStoryContrastKind.HIGHER_BURDEN_SIGNAL,
            contrastMeaning = DraftSignalMeaning.SYMPTOM_EXPERIENCE.name,
            contrastMetric = EvidenceMetric.FREQUENCY
        )

        val section = AssessmentNarrativeStoryComposer.compose(profile, listOf(match)).single()

        assertTrue(section.generalText.contains("부담이 쌓이거나 일상에 영향을 준 경험도 자주 나타났어요."))
        assertTrue(section.professionalText.contains(
            "부담 누적과 일상 기능의 제약이 상대적으로 두드러집니다."
        ))
        assertFalse(section.generalText.contains("부담을 자주 느낀다는 응답"))
        assertFalse(section.professionalText.contains("부담 경험에 해당하는 응답이 자주 확인됐습니다."))
        assertFalse(section.professionalText.contains("부담 경험을 자주 보고했습니다."))
    }

    private fun profile(
        assessmentId: String,
        facets: List<AssessmentFacetProfile>
    ) = AssessmentEvidenceProfile(
        assessmentId = assessmentId,
        title = "테스트",
        timeframe = "평소 경험",
        totalQuestions = facets.sumOf { it.totalQuestions },
        answeredQuestions = facets.sumOf { it.answeredQuestions },
        answerCoverage = 1.0,
        facets = facets,
        evidence = facets.flatMap { it.evidence }
    )

    private fun facet(
        id: String,
        label: String,
        meaning: String,
        metric: EvidenceMetric,
        questionIds: List<String>,
        mean: Double?
    ): AssessmentFacetProfile {
        val evidence = questionIds.map { questionId ->
            AssessmentEvidenceUnit(
                questionId = questionId,
                facetId = id,
                facetLabel = label,
                prompt = "검증용 응답 항목",
                selectedResponses = listOf("응답"),
                rawSignals = listOfNotNull(mean?.toInt()),
                interpretedSignal = mean,
                meaning = meaning,
                metric = metric,
                polarity = EvidencePolarity.POSITIVE,
                contextTags = setOf("self_report"),
                signalDirections = listOf("forward_scored_for_construct"),
                isContextOnly = meaning == DraftSignalMeaning.CONTEXT_ONLY.name,
                isSafetySignal = false
            )
        }
        val scored = evidence.count { it.interpretedSignal != null && !it.isContextOnly }
        return AssessmentFacetProfile(
            facetId = id,
            facetLabel = label,
            meaning = meaning,
            metric = metric,
            totalQuestions = questionIds.size,
            answeredQuestions = questionIds.size,
            scoredResponses = scored,
            meanSignal = mean,
            signalRange = 0.0.takeIf { scored > 1 },
            evidence = evidence
        )
    }
}
