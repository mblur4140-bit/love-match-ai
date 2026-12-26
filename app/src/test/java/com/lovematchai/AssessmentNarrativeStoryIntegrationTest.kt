// App page: N/A — ACTIVE 추가 검사 일반·전문 리포트 이야기 연결 단위 테스트
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class AssessmentNarrativeStoryIntegrationTest {
    @Test fun draftAssessmentReportsUsePlannerPatternsFromActualItemResponses() {
        val test = DraftAssessmentBank.byRoute(118)!!
        val seenByDomain = mutableMapOf<String, Int>()
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            val scored = rule.options.indices.filter { rule.options[it].score != null }
            val ordinal = seenByDomain.getOrDefault(question.domain, 0)
            seenByDomain[question.domain] = ordinal + 1
            val targetHigh = ordinal % 2 == 1
            val high = scored.maxByOrNull { index ->
                val raw = rule.options[index].score!!
                if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
            }
            val low = scored.minByOrNull { index ->
                val raw = rule.options[index].score!!
                if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
            }
            if (targetHigh) high ?: -1 else low ?: -1
        }

        val result = DraftAssessmentEngine.analyze(test, answers)

        assertTrue(result.generalText.contains("문항 사이에서 드러난 차이"))
        assertTrue(result.professionalText.contains("문항 간 응답 구조"))
        assertTrue(result.generalText.contains("거의 신경 쓰이지 않는 때와 자주 의식되는 때가 함께 나타나요."))
        assertTrue(result.professionalText.contains("동일한 측정 기준의"))
    }

    @Test fun opposingResponsesAreDistinguishedFromOrdinaryVariation() {
        val evidence = listOf(0.0, 2.0, 4.0).mapIndexed { index, score ->
            AssessmentNarrativeEvidence(
                domain = "정서 경험",
                prompt = "정서 경험 문항 ${index + 1}",
                selectedText = "",
                score = score,
                meaning = DraftSignalMeaning.SYMPTOM_EXPERIENCE.name,
                metric = EvidenceMetric.FREQUENCY,
                contextTags = emptySet(),
                comparisonGroup = null,
                comparisonValue = null
            )
        }

        val general = AssessmentNarrativeEngine.domainStory(evidence, professional = false)
        val professional = AssessmentNarrativeEngine.domainStory(evidence, professional = true)

        assertNotNull(general)
        assertTrue(general!!.contains("거의 신경 쓰이지 않는 때와 자주 의식되는 때가 함께 나타나요."))
        assertNotNull(professional)
        assertTrue(professional!!.contains("낮은 값과 높은 값이 함께"))
        assertTrue(professional.contains("평균만으로 단일한 응답 양상을 대표하기 어렵습니다"))
    }

    @Test fun supportedSelfViewResourcesProduceDistinctGeneralAndProfessionalStorySections() {
        val test = DraftAssessmentBank.byRoute(123)!!
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            rule.options.indices.maxByOrNull { index ->
                val raw = rule.options[index].score ?: Int.MIN_VALUE
                if (raw == Int.MIN_VALUE) raw
                else if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
            } ?: -1
        }

        val result = DraftAssessmentEngine.analyze(test, answers)
        val profile = AssessmentEvidenceProfileBuilder.fromDraft(test, result)
        val resourceFacet = profile.facets.firstOrNull {
            it.facetId == "자기-수용과-기본-가치감" &&
                it.meaning == DraftSignalMeaning.PERSONAL_RESOURCE.name
        }
        assertNotNull(resourceFacet)
        assertTrue(resourceFacet!!.scoredResponses >= 3)
        assertTrue(AssessmentNarrativePlanner.plan(profile).generalInsights.any {
            it.kind == AssessmentNarrativeInsightKind.PERSONAL_RESOURCE
        })
        assertTrue(AssessmentNarrativeStoryMatcher.match(profile).isNotEmpty())

        assertTrue(result.generalText.contains("예를 들어"))
        assertTrue(result.generalText.contains("자원이 대응의 실마리가 될 수 있어요"))
        assertFalse(result.generalText.contains("부담으로 이어질 수 있어요"))
        assertTrue(result.professionalText.contains("자원 응답"))
        assertTrue(result.professionalText.contains("실제 인물의 일화"))
        assertNotEquals(result.generalText, result.professionalText)
    }

    @Test fun multipleStrengthStoriesVaryTheirOpeningsAndShareOneEvidenceCaveat() {
        val test = DraftAssessmentBank.byRoute(123)!!
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            rule.options.indices.maxByOrNull { index ->
                val raw = rule.options[index].score ?: Int.MIN_VALUE
                if (raw == Int.MIN_VALUE) raw
                else if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
            } ?: -1
        }
        val result = DraftAssessmentEngine.analyze(test, answers)
        val profile = AssessmentEvidenceProfileBuilder.fromDraft(test, result)
        val sections = AssessmentNarrativeStoryComposer.compose(
            profile,
            AssessmentNarrativeStoryMatcher.match(profile)
        )

        assertEquals(2, sections.size)
        assertTrue(sections[0].generalText.startsWith("예를 들어,"))
        assertTrue(sections[1].generalText.startsWith("또 하나의 활용 장면은"))
        assertTrue(sections[0].professionalText.startsWith("전환 조건:"))
        assertTrue(sections[1].professionalText.startsWith("다른 적용 장면:"))
        val professionalText = sections.joinToString(" ") { it.professionalText }
        assertEquals(1, Regex("실제 인물의 일화").findAll(professionalText).count())
    }

    @Test fun storyReferencesReadAsPersonCenteredEverydayScenes() {
        val test = DraftAssessmentBank.byRoute(123)!!
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            rule.options.indices.maxByOrNull { index ->
                val raw = rule.options[index].score ?: Int.MIN_VALUE
                if (raw == Int.MIN_VALUE) raw
                else if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
            } ?: -1
        }

        val result = DraftAssessmentEngine.analyze(test, answers)

        assertTrue(result.generalText.contains("예를 들어,"))
        assertFalse(result.generalText.contains("사람를 떠올릴 수 있어요."))
        assertFalse(result.generalText.contains("같은 장면을 떠올릴 수 있어요."))
        assertTrue(result.professionalText.contains("인물 예시로는"))
        assertTrue(result.professionalText.contains("사람을 들 수 있습니다."))
        assertFalse(result.professionalText.contains("사람를 들 수 있습니다."))
        assertTrue(result.professionalText.contains("실제 인물의 일화"))
    }

    @Test fun storyCatalogDistinguishesPersonReferencesFromSceneReferences() {
        assertEquals(
            AssessmentStoryReferenceKind.PERSON,
            AssessmentNarrativeStoryCatalog.findById("self-acceptance")?.referenceKind
        )
        assertEquals(
            AssessmentStoryReferenceKind.SCENE,
            AssessmentNarrativeStoryCatalog.findById("boundary-care")?.referenceKind
        )
        assertEquals(
            AssessmentStoryReferenceKind.SCENE,
            AssessmentNarrativeStoryCatalog.findById("high-standards")?.referenceKind
        )
        assertEquals(
            AssessmentStoryReferenceKind.SCENE,
            AssessmentNarrativeStoryCatalog.findById("conflict-avoidance")?.referenceKind
        )
    }

    @Test fun stressReportConnectsRepeatedBurdenWithSeparateRecoveryResources() {
        val test = DraftAssessmentBank.byRoute(124)!!
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            rule.options.indices.maxByOrNull { index ->
                val raw = rule.options[index].score ?: Int.MIN_VALUE
                if (raw == Int.MIN_VALUE) raw
                else if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
            } ?: -1
        }

        val result = DraftAssessmentEngine.analyze(test, answers)
        val profile = AssessmentEvidenceProfileBuilder.fromDraft(test, result)
        assertTrue(profile.facets.any {
            it.facetId == "대처-자원과-회복-여지" &&
                it.meaning == DraftSignalMeaning.PERSONAL_RESOURCE.name &&
                it.scoredResponses >= 3
        })
        assertTrue(AssessmentNarrativeStoryMatcher.match(profile).any { it.storyId == "recovery-rhythm" })

        assertTrue(result.generalText.contains("반복된 부담 신호"))
        assertTrue(result.generalText.contains("대처 자원과 회복 여지"))
        assertTrue(result.professionalText.contains("전환 조건"))
    }

    @Test fun nonResourceDraftAssessmentsNeverReceiveForcedStrengthStories() {
        val routesWithoutRepeatedResourceFacets = listOf(
            118, 119, 120, 121, 122, 125, 126, 127, 128, 129, 130, 131,
            Theme2Routes.BPD_TEST, Theme2Routes.AUTISM_TEST
        )

        routesWithoutRepeatedResourceFacets.forEach { route ->
            val test = DraftAssessmentBank.byRoute(route)!!
            val answers = test.questions.map { 0 }
            val result = DraftAssessmentEngine.analyze(test, answers)
            val profile = AssessmentEvidenceProfileBuilder.fromDraft(test, result)

            assertTrue("route=$route", AssessmentNarrativeStoryMatcher.match(profile).isEmpty())
            assertFalse("route=$route", result.generalText.contains("전환 조건:"))
            assertFalse("route=$route", result.professionalText.contains("실제 인물의 일화"))
        }
    }

    @Test fun eatingResourceItemsRemainSeparateLimitedEvidenceFacets() {
        val test = DraftAssessmentBank.byRoute(128)!!
        val resourceQuestions = test.questions.filter { question ->
            DraftAssessmentEngine.ruleFor(test, question).meaning == DraftSignalMeaning.PERSONAL_RESOURCE
        }

        assertEquals(listOf("ATE-17", "ATE-18", "ATE-19"), resourceQuestions.map { it.id }.sorted())
        resourceQuestions.forEach { question ->
            assertEquals(EvidenceMetric.FREQUENCY, DraftAssessmentEngine.ruleFor(test, question).metric)
        }

        val result = DraftAssessmentEngine.analyze(test, List(test.questions.size) { 0 })
        val profile = AssessmentEvidenceProfileBuilder.fromDraft(test, result)
        val resourceFacets = profile.facets.filter {
            it.meaning == DraftSignalMeaning.PERSONAL_RESOURCE.name
        }

        assertEquals(3, resourceFacets.size)
        assertEquals(
            setOf("식사 리듬과 몸의 신호", "감정과 식사의 관계", "외부·사회적 단서의 영향"),
            resourceFacets.map { it.facetLabel }.toSet()
        )
        assertTrue(resourceFacets.all { it.totalQuestions == 1 && it.scoredResponses == 1 })
        assertTrue(AssessmentNarrativeStoryMatcher.match(profile).isEmpty())
        assertFalse(result.generalText.contains("전환 조건:"))
        assertFalse(result.professionalText.contains("실제 인물의 일화"))
    }

    @Test fun symptomOnlyAssessmentDoesNotReceiveAResourceStory() {
        val test = DraftAssessmentBank.byRoute(118)!!
        val answers = test.questions.map { 0 }

        val result = DraftAssessmentEngine.analyze(test, answers)

        assertFalse(result.generalText.contains("전환 조건:"))
        assertFalse(result.professionalText.contains("자원 응답"))
    }
}
