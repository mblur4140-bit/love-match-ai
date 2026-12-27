// App page: 검사 허브·21개 검사 전문 리포트 회귀 테스트
package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfessionalReportInsightsTest {
    private fun record(
        route: Int,
        sections: List<ArchivedReportSection>,
        preview: Boolean = false,
        sample: Boolean = false,
        selectedContext: String? = null
    ) = ArchivedAssessmentReport(
        id = "00000000-0000-0000-0000-000000000001",
        route = route,
        title = "검사 결과",
        art = "report",
        createdAt = 1L,
        answered = sections.sumOf { it.answered },
        total = sections.sumOf { it.total },
        preview = preview,
        sample = sample,
        generalHeading = "일반 리포트",
        generalText = "일반 리포트 본문",
        professionalHeading = "전문 리포트",
        professionalText = "전문 리포트 본문",
        sections = sections,
        disclaimer = "자기이해 참고 자료",
        selectedContext = selectedContext
    )

    private fun itemEvidence(
        id: String,
        facet: String,
        score: Double?,
        meaning: String = "SYMPTOM_EXPERIENCE",
        metric: String = "FREQUENCY",
        timeframe: String = "최근 한 달",
        contextTags: List<String> = listOf("self_report", "daily_function"),
        semanticTags: List<String> = when {
            score == null -> listOf("response.not_scored")
            score >= 3.0 -> listOf("response.high_endorsement")
            score <= 1.0 -> listOf("response.low_endorsement")
            else -> listOf("response.middle_endorsement")
        },
        safetyConcern: Boolean = false
    ) = ArchivedAnswerEvidence(
        questionId = id,
        domain = facet,
        prompt = "검증용 응답 문항",
        selectedTexts = listOf("선택 내용은 서술에 직접 인용하지 않음"),
        selectedScores = listOfNotNull(score),
        interpretedScore = score,
        metric = metric,
        meaning = meaning,
        timeframe = timeframe,
        facetId = facet,
        facetLabel = facet,
        contextTags = contextTags,
        semanticTags = semanticTags,
        polarity = "UNASSESSED",
        evidenceWeight = 1.0,
        safetyConcern = safetyConcern
    )

    @Test
    fun catalogContainsExactlyThreeUniqueQuestionsForEachOfTwentyOneTests() {
        assertEquals(21, ProfessionalReportQuestionCatalog.byRoute.size)
        assertEquals(63, ProfessionalReportQuestionCatalog.byRoute.values.sumOf { it.size })
        assertTrue(ProfessionalReportQuestionCatalog.byRoute.values.all { it.size == 3 })
        assertEquals(
            63,
            ProfessionalReportQuestionCatalog.byRoute.values.flatten().map { it.question }.distinct().size
        )
    }

    @Test
    fun psychopathyShowsFourIndependentScalePercentagesWithoutPopulationPercentiles() {
        val domains = listOf("자기 목표", "보상 지향", "냉담성", "충동성")
        val sections = domains.mapIndexed { index, title ->
            ArchivedReportSection(title, 5, 5, signal = listOf(3.2, 2.4, 1.6, 2.8)[index])
        }
        val insights = ProfessionalReportInsightBuilder.build(record(116, sections))

        assertEquals(3, insights.size)
        assertEquals(4, insights.first().measures.size)
        assertTrue(insights.first().measures.all { it.value.contains("%") })
        assertTrue(insights.first().measures.all { it.detail.contains("인구 백분위 아님") })
        assertTrue(insights[1].comparison.contains("서로 다른 행동 주제"))
        assertFalse(insights[0].personalAnswer.contains("위험도"))
        assertTrue(insights[0].expertNote.contains("진단"))
    }

    @Test
    fun adhdQuestionTwoStatesActualDomainValuesWithoutCreatingARank() {
        val evidence = listOf(
            itemEvidence("ADHD-04", "정리·작업기억", 1.0, meaning = "SELF_REPORT", metric = "ENDORSED_BEHAVIOR"),
            itemEvidence("ADHD-05", "정리·작업기억", 2.0, meaning = "SELF_REPORT", metric = "ENDORSED_BEHAVIOR"),
            itemEvidence("ADHD-06", "정리·작업기억", 3.0, meaning = "SELF_REPORT", metric = "ENDORSED_BEHAVIOR")
        )
        val insight = ProfessionalReportInsightBuilder.build(
            record(115, emptyList()).copy(answerEvidence = evidence)
        )[1]

        assertTrue(insight.personalAnswer.contains("정리·작업기억"))
        assertTrue(insight.personalAnswer.contains("2.00 / 4"))
        assertTrue(insight.personalAnswer.contains("종합 점수로 환산하지 않습니다"))
        assertEquals(1, insight.measures.size)
        assertEquals("정리·작업기억", insight.measures.single().title)
    }

    @Test
    fun ordinalComparisonUsesOnlySectionsWithTheSameMetricAndMeaning() {
        val sections = listOf(
            ArchivedReportSection("오염", 4, 4, commonLines = listOf("영향 · 생활 부담 범주"), ordinalSignal = 4),
            ArchivedReportSection("확인", 4, 4, commonLines = listOf("영향 · 생활 부담 범주"), ordinalSignal = 2),
            ArchivedReportSection("하루 소요 시간", 1, 1, commonLines = listOf("시간 · 하루 범주"), ordinalSignal = 3)
        )
        val insight = ProfessionalReportInsightBuilder.build(record(120, sections))[1]

        assertTrue(insight.comparison.contains("같은 '영향 · 생활 부담 범주' 기준"))
        assertTrue(insight.comparison.contains("오염"))
        assertTrue(insight.comparison.contains("확인"))
        assertFalse(insight.comparison.contains("하루 소요 시간"))
        assertEquals(2, insight.measures.size)
        assertTrue(insight.measures.all { it.kind == ProfessionalMeasureKind.ORDINAL })
    }

    @Test
    fun nbtiDoesNotInventWithinAxisStabilityOrRankDifferentAxes() {
        val axes = listOf("EI", "SN", "TF", "JP").mapIndexed { index, key ->
            ArchivedReportSection(
                title = key,
                answered = 20,
                total = 20,
                commonLines = listOf("자기보고 선택 방향 · ${listOf(1.2, -0.8, 0.4, -1.1)[index]}")
            )
        }
        val insights = ProfessionalReportInsightBuilder.build(record(114, axes))

        assertEquals(4, insights.first().measures.size)
        assertTrue(insights[1].comparison.contains("서로 다른 선호 차원"))
        assertTrue(insights[1].comparison.contains("문항별 선택 분포가 없어"))
        assertTrue(insights[2].personalAnswer.contains("협력"))
    }


    @Test
    fun ordinalComparisonFiltersNewSnapshotsToQuestionMappedEvidence() {
        val sections = listOf(
            ArchivedReportSection("오염", 4, 4, commonLines = listOf("영향 · 생활 부담 범주"),
                ordinalSignal = 4, evidenceIds = listOf("OCD-01")),
            ArchivedReportSection("확인", 4, 4, commonLines = listOf("영향 · 생활 부담 범주"),
                ordinalSignal = 2, evidenceIds = listOf("OCD-02")),
            ArchivedReportSection("대칭/정돈", 4, 4, commonLines = listOf("영향 · 생활 부담 범주"),
                ordinalSignal = 3, evidenceIds = listOf("OCD-13"))
        )
        val insight = ProfessionalReportInsightBuilder.build(record(120, sections))[1]

        assertTrue(insight.comparison.contains("같은 '영향 · 생활 부담 범주' 기준"))
        assertTrue(insight.comparison.contains("오염"))
        assertTrue(insight.comparison.contains("확인"))
        assertFalse(insight.comparison.contains("대칭/정돈"))
        assertEquals(setOf("오염", "확인"), insight.measures.map { it.title }.toSet())
        assertTrue(insight.measures.all { it.kind == ProfessionalMeasureKind.ORDINAL })
    }

    @Test
    fun draftComparisonsRequireThreeResponsesPerFacetAndNeverMixDifferentMetrics() {
        val lowEvidence = listOf(
            ArchivedReportSection("오염", 2, 4, commonLines = listOf("영향 · 생활 부담 범주"), ordinalSignal = 4),
            ArchivedReportSection("확인", 2, 4, commonLines = listOf("영향 · 생활 부담 범주"), ordinalSignal = 1)
        )
        val lowInsight = ProfessionalReportInsightBuilder.build(record(120, lowEvidence))[1]
        assertTrue(lowInsight.comparison.contains("같은 metric과 해석 의미를 공유하는 비교 집단"))
        assertTrue(lowInsight.measures.isEmpty())

        val mixedMetrics = listOf(
            ArchivedReportSection("생활 부담", 4, 4, commonLines = listOf("영향 · 생활 부담 범주"), ordinalSignal = 4),
            ArchivedReportSection("하루 시간", 4, 4, commonLines = listOf("시간 · 하루 범주"), ordinalSignal = 1)
        )
        val mixedInsight = ProfessionalReportInsightBuilder.build(record(120, mixedMetrics))[1]
        assertTrue(mixedInsight.comparison.contains("같은 metric과 해석 의미를 공유하는 비교 집단"))
        assertTrue(mixedInsight.measures.isEmpty())
    }


    @Test
    fun oneStageQuestionMappingsUseCompleteDomainsForSectionLevelMeasures() {
        val routes = listOf(
            114 to "NBTI-",
            115 to "ADHD-",
            116 to "PSY-"
        )
        routes.forEach { (route, prefix) ->
            val questions = OneStageQuestionBank.all.filter { it.id.startsWith(prefix) }
            repeat(3) { questionIndex ->
                val expected = ProfessionalReportQuestionCatalog.evidenceIds(route, questionIndex)
                val includedDomains = questions.filter { it.id in expected }.map { it.domain }.toSet()
                val completeDomainIds = questions.filter { it.domain in includedDomains }.map { it.id }.toSet()
                assertTrue(
                    "$route Q${questionIndex + 1} must map complete domains when reports store domain aggregates",
                    expected == completeDomainIds
                )
            }
        }
    }

    @Test
    fun psychopathyQuestionThreeUsesOnlyCompleteRelevantDomains() {
        val groups = listOf(
            "자기중심성" to ((1..7).toList() + (28..29).toList()),
            "물질·보상 지향" to ((8..14).toList() + (30..31).toList()),
            "냉담성" to ((15..21).toList() + (32..33).toList()),
            "충동성" to ((22..27).toList() + (34..35).toList())
        )
        val sections = groups.mapIndexed { index, (title, numbers) ->
            ArchivedReportSection(
                title = title,
                answered = numbers.size,
                total = numbers.size,
                signal = listOf(3.2, 2.4, 1.6, 2.8)[index],
                evidenceIds = numbers.map { "PSY-${it.toString().padStart(2, '0')}" }
            )
        }
        val insight = ProfessionalReportInsightBuilder.build(record(116, sections))[2]
        val expected = ProfessionalReportQuestionCatalog.evidenceIds(116, 2)

        assertEquals(26, expected.size)
        assertEquals(expected, insight.evidenceIds.toSet())
        assertEquals(
            setOf("물질·보상 지향", "냉담성", "충동성"),
            insight.measures.map { it.title }.toSet()
        )
        assertTrue(insight.measures.flatMap { it.evidenceIds }.all { it in expected })
        assertFalse(insight.measures.any { it.title == "자기중심성" })
    }

    @Test
    fun allSixtyThreeEvidenceMappingsReferenceRealQuestionBankIds() {
        val bankIds = OneStageQuestionBank.all.map { it.id }.toSet() +
            DraftAssessmentBank.tests.flatMap { test -> test.questions.map { it.id } }
        val mappedIds = ProfessionalReportQuestionCatalog.evidenceIdsByRoute.values.flatten().flatten().toSet()

        assertEquals(21, ProfessionalReportQuestionCatalog.evidenceIdsByRoute.size)
        assertTrue(mappedIds.isNotEmpty())
        assertTrue(mappedIds.subtract(bankIds).isEmpty())
    }

    @Test
    fun questionCardsFilterMeasuresByTheirMappedEvidenceAndShowCoverage() {
        val sections = listOf(
            ArchivedReportSection("주의 유지", 3, 5, commonLines = listOf("자기보고 응답 평균 · 1.20 / 4"), signal = 1.2,
                evidenceIds = listOf("ADHD-01", "ADHD-02", "ADHD-03")),
            ArchivedReportSection("정리·작업기억", 3, 5, commonLines = listOf("자기보고 응답 평균 · 2.10 / 4"), signal = 2.1,
                evidenceIds = listOf("ADHD-04", "ADHD-05", "ADHD-06")),
            ArchivedReportSection("시작·마무리", 3, 5, commonLines = listOf("자기보고 응답 평균 · 3.10 / 4"), signal = 3.1,
                evidenceIds = listOf("ADHD-07", "ADHD-08", "ADHD-09")),
            ArchivedReportSection("활동 조절", 3, 5, commonLines = listOf("자기보고 응답 평균 · 1.50 / 4"), signal = 1.5,
                evidenceIds = listOf("ADHD-10", "ADHD-11", "ADHD-12")),
            ArchivedReportSection("즉각 반응·충동 조절", 3, 5, commonLines = listOf("자기보고 응답 평균 · 2.70 / 4"), signal = 2.7,
                evidenceIds = listOf("ADHD-13", "ADHD-14", "ADHD-15")),
            ArchivedReportSection("기다림·전환", 3, 5, commonLines = listOf("자기보고 응답 평균 · 2.00 / 4"), signal = 2.0,
                evidenceIds = listOf("ADHD-16", "ADHD-17", "ADHD-18"))
        )
        val insights = ProfessionalReportInsightBuilder.build(record(115, sections))

        assertEquals(listOf("주의 유지"), insights[0].measures.map { it.title })
        assertTrue(insights[0].evidenceNote.contains("3/5개"))
        assertEquals(
            setOf("정리·작업기억", "시작·마무리", "기다림·전환"),
            insights[1].measures.map { it.title }.toSet()
        )
        assertTrue(insights[1].comparison.contains("순위"))
        assertEquals(18, insights[2].evidenceIds.size)
        assertTrue(insights[2].evidenceNote.contains("18/30개"))
    }

    @Test
    fun questionSpecificPersonalInterpretationIsSuppressedBelowThreeDirectEvidenceItems() {
        val sections = listOf(
            ArchivedReportSection("기분과 흥미", 2, 5, commonLines = listOf("빈도 · 증상 경험·생활 영향"),
                ordinalSignal = 2, evidenceIds = listOf("MOOD-01", "MOOD-02"))
        )
        val insight = ProfessionalReportInsightBuilder.build(record(118, sections)).first()

        assertTrue(insight.personalAnswer.contains("근거가 2개로 충분하지 않아"))
        assertTrue(insight.evidenceNote.contains("2/18개"))
    }

    @Test
    fun questionScopedMeasuresUseOnlyMappedItemAnswersNotWholeDomainAggregates() {
        val sections = listOf(
            ArchivedReportSection("걱정의 확장과 지속", 4, 4,
                commonLines = listOf("빈도 · 증상 경험·생활 영향"), ordinalSignal = 4,
                evidenceIds = listOf("ANX-01", "ANX-02", "ANX-03", "ANX-20"))
        )
        fun item(id: String, score: Double) = ArchivedAnswerEvidence(
            questionId = id, domain = "걱정의 확장과 지속", prompt = "걱정 경험",
            selectedTexts = listOf("선택 응답"), selectedScores = listOf(score),
            interpretedScore = score, metric = "FREQUENCY", meaning = "SYMPTOM_EXPERIENCE",
            timeframe = "최근 2주", facetId = "worry", facetLabel = "걱정의 확장과 지속",
            contextTags = listOf("self_report"), semanticTags = emptyList(),
            polarity = "POSITIVE", evidenceWeight = 1.0, safetyConcern = false
        )
        val base = record(119, sections).copy(answerEvidence = listOf(
            item("ANX-01", 0.0), item("ANX-02", 2.0), item("ANX-03", 4.0),
            item("ANX-20", 4.0)
        ))
        val insight = ProfessionalReportInsightBuilder.build(base).first()
        assertEquals(1, insight.measures.size)
        assertEquals(2.0, insight.measures.single().numericValue!!, 0.0)
        assertEquals(setOf("ANX-01", "ANX-02", "ANX-03"), insight.measures.single().evidenceIds.toSet())
        assertTrue(insight.evidenceNote.contains("점수화 근거 3개"))
    }

    @Test
    fun contextAndSafetyEvidenceNeverIncreaseScoredCoverageOrCreateMeasures() {
        val section = ArchivedReportSection("영역", 4, 4, evidenceIds = listOf("TR-00", "TR-01", "TR-02", "TR-03"))
        fun item(id: String, score: Double?, meaning: String, safety: Boolean = false) = ArchivedAnswerEvidence(
            questionId = id, domain = "영역", prompt = "맥락 또는 응답",
            selectedTexts = listOf("선택 응답"), selectedScores = emptyList(), interpretedScore = score,
            metric = "FREQUENCY", meaning = meaning, timeframe = "최근 경험",
            facetId = "facet", facetLabel = "영역", contextTags = emptyList(), semanticTags = emptyList(),
            polarity = "UNASSESSED", evidenceWeight = 1.0, safetyConcern = safety
        )
        val record = record(130, listOf(section)).copy(answerEvidence = listOf(
            item("TR-00", null, "CONTEXT_ONLY"),
            item("TR-03", 3.0, "SYMPTOM_EXPERIENCE"),
            item("TR-07", 4.0, "SYMPTOM_EXPERIENCE", safety = true)
        ))
        val insight = ProfessionalReportInsightBuilder.build(record)[1]
        assertTrue(insight.measures.isEmpty())
        assertTrue(insight.evidenceNote.contains("점수화 근거 1개"))
        assertTrue(insight.evidenceNote.contains("맥락 1개"))
        assertTrue(insight.evidenceNote.contains("안전 확인 1개"))
        assertTrue(insight.personalAnswer.contains("점수화 근거가 1개로 충분하지 않습니다"))
    }

    @Test
    fun nbtiQuestionTwoUsesStoredItemDistributionWithoutInventingSituationCausality() {
        val axes = listOf("EI", "SN", "TF", "JP").map { axis ->
            ArchivedReportSection(axis, 20, 20, commonLines = listOf("자기보고 선택 방향 · 0.0"),
                evidenceIds = (1..20).map { "NBTI-${it.toString().padStart(2, '0')}" })
        }
        val evidence = listOf(
            ArchivedAnswerEvidence("NBTI-01", "EI", "모임", listOf("사람들과 먼저 이야기한다."), listOf(2.0),
                2.0, "DIRECTIONAL_PREFERENCE", "PREFERENCE", "평소", "ei", "EI", emptyList(), emptyList(),
                "UNASSESSED", 1.0, false),
            ArchivedAnswerEvidence("NBTI-02", "EI", "생각", listOf("혼자 정리한다."), listOf(-1.0),
                -1.0, "DIRECTIONAL_PREFERENCE", "PREFERENCE", "평소", "ei", "EI", emptyList(), emptyList(),
                "UNASSESSED", 1.0, false),
            ArchivedAnswerEvidence("NBTI-03", "EI", "휴식", listOf("상황에 따라 다르다."), listOf(0.0),
                0.0, "DIRECTIONAL_PREFERENCE", "PREFERENCE", "평소", "ei", "EI", emptyList(), emptyList(),
                "UNASSESSED", 1.0, false)
        )
        val insight = ProfessionalReportInsightBuilder.build(record(114, axes).copy(answerEvidence = evidence))[1]
        assertTrue(insight.comparison.contains("한쪽 방향 1개"))
        assertTrue(insight.comparison.contains("중간 선택 1개"))
        assertTrue(insight.comparison.contains("반대 방향 1개"))
        assertTrue(insight.comparison.contains("입증하지는 않습니다"))
    }


    @Test
    fun expertSourcesCoverAllTwentyOneRoutesAndStateTheirLimits() {
        assertEquals(21, ProfessionalReportExpertSources.all.keys.size)
        assertEquals(ProfessionalReportQuestionCatalog.byRoute.keys, ProfessionalReportExpertSources.all.keys)
        ProfessionalReportExpertSources.all.values.flatten().forEach { source ->
            assertTrue(source.url.startsWith("https://"))
            assertTrue(source.title.isNotBlank())
            assertTrue(source.publisher.isNotBlank())
            assertTrue(source.scopeNote.isNotBlank())
        }
    }


    @Test
    fun questionVectorGroupsNeverMixDifferentMetricsOrMeanings() {
        fun measure(title: String, key: String, value: Double) = ProfessionalReportMeasure(
            title = title, value = "$value / 4", detail = "test", comparisonKey = key, numericValue = value
        )
        val sameScale = listOf(
            measure("영역 A", "빈도 · 경험 · 최근 2주", 1.0),
            measure("영역 B", "빈도 · 경험 · 최근 2주", 2.0),
            measure("영역 C", "빈도 · 경험 · 최근 2주", 3.0)
        )
        val mixed = sameScale + measure("영역 D", "영향 · 기능 · 최근 2주", 4.0)
        assertEquals(1, professionalQuestionVectorGroups(sameScale).size)
        assertEquals(3, professionalQuestionVectorGroups(sameScale).single().size)
        assertTrue(professionalQuestionVectorGroups(mixed).single().all {
            it.comparisonKey == "빈도 · 경험 · 최근 2주"
        })
        assertTrue(professionalQuestionVectorGroups(sameScale.take(2)).isEmpty())
        val ordinal = measure("순서형 범주", "빈도 · 경험 · 최근 2주", 3.0)
            .copy(kind = ProfessionalMeasureKind.ORDINAL, ordinal = 3)
        assertEquals(1, professionalQuestionVectorGroups(sameScale + ordinal).size)
        assertEquals(3, professionalQuestionVectorGroups(sameScale + ordinal).single().size)
        assertTrue(professionalQuestionVectorGroups(sameScale + ordinal).flatten().none { it.kind == ProfessionalMeasureKind.ORDINAL })
        assertTrue(professionalQuestionVectorGroups(sameScale + measure("범위 밖", "빈도 · 경험 · 최근 2주", 5.0))
            .single().none { it.title == "범위 밖" })
    }


    @Test
    fun applicationQuestionUsesItsOwnAnswersAndShowsQuestionScopedMeasures() {
        val evidence = listOf(
            itemEvidence("STR-09", "대처 자원과 회복 여지", 3.0, meaning = "PERSONAL_RESOURCE"),
            itemEvidence("STR-10", "대처 자원과 회복 여지", 4.0, meaning = "PERSONAL_RESOURCE"),
            itemEvidence("STR-11", "대처 자원과 회복 여지", 3.0, meaning = "PERSONAL_RESOURCE")
        )
        val insight = ProfessionalReportInsightBuilder.build(
            record(124, emptyList()).copy(answerEvidence = evidence)
        )[2]

        assertTrue(insight.personalAnswer.contains("높은 응답 범주 3개"))
        assertTrue(insight.personalAnswer.contains("대처 자원과 회복 여지"))
        assertEquals(1, insight.measures.size)
        assertEquals("대처 자원과 회복 여지", insight.measures.single().title)
        assertTrue(insight.evidenceNote.contains("점수화 근거 3개"))
    }

    @Test
    fun applicationNarrativeChangesWhenTheSelectedResponsePatternChanges() {
        val high = (9..11).map { number ->
            itemEvidence("STR-${number.toString().padStart(2, '0')}", "대처 자원과 회복 여지", 4.0, meaning = "PERSONAL_RESOURCE")
        }
        val low = (9..11).map { number ->
            itemEvidence(
                "STR-${number.toString().padStart(2, '0')}", "대처 자원과 회복 여지", 0.0,
                meaning = "PERSONAL_RESOURCE",
                semanticTags = listOf("response.low_endorsement")
            )
        }
        val highAnswer = ProfessionalReportInsightBuilder.build(
            record(124, emptyList()).copy(answerEvidence = high)
        )[2].personalAnswer
        val lowAnswer = ProfessionalReportInsightBuilder.build(
            record(124, emptyList()).copy(answerEvidence = low)
        )[2].personalAnswer

        assertTrue(highAnswer.contains("높은 응답 범주 3개"))
        assertTrue(lowAnswer.contains("낮은 응답 범주 3개"))
        assertFalse(highAnswer == lowAnswer)
    }

    @Test
    fun panicAndTraumaQuestionTwoUseQuestionAlignedSameScaleFacets() {
        val panic = (5..12).map { number ->
            val id = "PAN-${number.toString().padStart(2, '0')}"
            val facet = if (number <= 8) "신체감각 해석과 재발 걱정" else "회피와 안전 행동"
            itemEvidence(id, facet, (number % 4).toDouble())
        } + (20..23).map { number ->
            val id = "PAN-$number"
            val facet = if (number <= 21) "신체감각 해석과 재발 걱정" else "회피와 안전 행동"
            itemEvidence(id, facet, (number % 4).toDouble())
        }
        val trauma = listOf(
            itemEvidence("TR-00", "외상 경험 맥락", null, meaning = "CONTEXT_ONLY",
                metric = "CONTEXT", semanticTags = listOf("response.not_scored"))
        ) + (1..8).map { number ->
            val id = "TR-${number.toString().padStart(2, '0')}"
            val facet = if (number <= 4) "원치 않는 기억과 재경험" else "회피와 거리두기"
            itemEvidence(id, facet, (number % 4).toDouble(), metric = "IMPACT")
        } + listOf(13, 14, 24).map { number ->
            itemEvidence("TR-$number", "경계·각성과 일상 영향", 3.0, metric = "IMPACT")
        }
        val panicInsight = ProfessionalReportInsightBuilder.build(
            record(129, emptyList()).copy(answerEvidence = panic)
        )[1]
        val traumaInsight = ProfessionalReportInsightBuilder.build(
            record(130, emptyList()).copy(answerEvidence = trauma)
        )[1]

        assertEquals(2, panicInsight.measures.size)
        assertTrue(panicInsight.comparison.contains("신체감각 해석과 재발 걱정"))
        assertTrue(panicInsight.comparison.contains("회피와 안전 행동"))
        assertTrue(panicInsight.evidenceNote.contains("점수화 근거 12개"))

        assertEquals(3, traumaInsight.measures.size)
        assertEquals(
            setOf("원치 않는 기억과 재경험", "회피와 거리두기", "경계·각성과 일상 영향"),
            traumaInsight.measures.map { it.title }.toSet()
        )
        assertTrue(traumaInsight.comparison.contains("원치 않는 기억과 재경험"))
        assertTrue(traumaInsight.comparison.contains("경계·각성과 일상 영향"))
        assertTrue(traumaInsight.evidenceNote.contains("점수화 근거 11개"))
        assertTrue(traumaInsight.evidenceNote.contains("맥락 1개"))
        assertTrue(traumaInsight.measures.all { it.kind == ProfessionalMeasureKind.ORDINAL })
        assertTrue(professionalQuestionVectorGroups(traumaInsight.measures).isEmpty())
    }

    @Test
    fun panicQuestionThreeUsesRecoveryAndDailyImpactEvidence() {
        val evidence = (13..15).map { number ->
            itemEvidence("PAN-$number", "회복과 일상 영향", (number % 4).toDouble())
        } + itemEvidence("PAN-24", "회복과 일상 영향", 3.0)
        val insight = ProfessionalReportInsightBuilder.build(
            record(129, emptyList()).copy(answerEvidence = evidence)
        )[2]

        assertEquals(1, insight.measures.size)
        assertEquals("회복과 일상 영향", insight.measures.single().title)
        assertTrue(insight.personalAnswer.contains("회복과 일상 영향"))
        assertTrue(insight.evidenceNote.contains("점수화 근거 4개"))
    }

    @Test
    fun attachmentQuestionThreeUsesOnlyTheSelectedRelationshipContext() {
        val test = DraftAssessmentBank.tests.first { it.route == 122 }
        val expected = ProfessionalReportQuestionCatalog.evidenceIds(122, 2)
        assertEquals(
            (1..12).map { "ATT-A${it.toString().padStart(2, '0')}" }.toSet() +
                (1..12).map { "ATT-V${it.toString().padStart(2, '0')}" }.toSet(),
            expected
        )
        val evidence = test.questions.filter { it.id in expected }.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            itemEvidence(
                question.id,
                question.domain,
                if (question.id.startsWith("ATT-A")) 3.0 else 2.0,
                meaning = rule.meaning.name,
                metric = rule.metric.name,
                timeframe = "평소"
            )
        }
        val selected = ProfessionalReportInsightBuilder.build(
            record(122, emptyList(), selectedContext = "연인·배우자")
                .copy(answerEvidence = evidence)
        )[2]
        assertTrue(selected.personalAnswer.contains("살펴볼 관계 맥락은 '연인·배우자'로 선택되어 있습니다"))
        assertTrue(selected.personalAnswer.contains("실제 관계 상태나 상대의 반응을 확인한 자료는 아닙니다"))

        val unspecified = ProfessionalReportInsightBuilder.build(
            record(122, emptyList()).copy(answerEvidence = evidence)
        )[2]
        assertFalse(unspecified.personalAnswer.contains("연인·배우자"))
        assertFalse(unspecified.personalAnswer.contains("가족"))
    }

    @Test
    fun obsessiveCompulsiveQuestionsCompareFourImpactFacetsAndKeepDailyTimeSeparate() {
        val test = DraftAssessmentBank.tests.first { it.route == 120 }
        val q2Expected = ((1..12) + (14..20))
            .map { "OCD-${it.toString().padStart(2, '0')}" }.toSet()
        assertEquals(q2Expected, ProfessionalReportQuestionCatalog.evidenceIds(120, 1))
        val q2Evidence = test.questions.filter { it.id in q2Expected }.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            itemEvidence(
                question.id, question.domain, 2.0,
                meaning = rule.meaning.name,
                metric = rule.metric.name,
                timeframe = "최근 한 달"
            )
        }
        val q2 = ProfessionalReportInsightBuilder.build(
            record(120, emptyList()).copy(answerEvidence = q2Evidence)
        )[1]
        assertEquals(4, q2.measures.size)
        assertEquals(
            setOf("오염·청결 관련 부담", "책임감·확인 관련 부담", "원치 않는 생각의 침투", "대칭·정돈 관련 부담"),
            q2.measures.map { it.title }.toSet()
        )
        assertTrue(q2.measures.all { it.detail.contains("IMPACT") })

        val q3Expected = (1..20).map { "OCD-${it.toString().padStart(2, '0')}" }.toSet()
        assertEquals(q3Expected, ProfessionalReportQuestionCatalog.evidenceIds(120, 2))
        val q3Evidence = test.questions.filter { it.id in q3Expected }.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            itemEvidence(
                question.id, question.domain, 3.0,
                meaning = rule.meaning.name,
                metric = rule.metric.name,
                timeframe = "최근 한 달"
            ).copy(
                selectedTexts = if (question.id == "OCD-13") listOf("하루 1~3시간")
                    else listOf("검증용 선택 범주")
            )
        }
        val q3 = ProfessionalReportInsightBuilder.build(
            record(120, emptyList()).copy(answerEvidence = q3Evidence)
        )[2]
        val dailyTime = q3.measures.single {
            it.title == "하루 중 반복 사고·행동에 쓰인 시간"
        }
        assertEquals("응답 범주: 하루 1~3시간", dailyTime.value)
        assertTrue(dailyTime.detail.contains("DURATION"))
        assertTrue(dailyTime.comparisonKey == null && dailyTime.numericValue == null)
        assertTrue(q3.personalAnswer.contains("'하루 1~3시간' 범주"))
        assertTrue(q3.personalAnswer.contains("진단적 중증도"))
        assertEquals(5, q3.measures.size)
    }

    @Test
    fun alcoholQuestionOneNarrativeUsesTheSelectedSituationContext() {
        val scored = listOf(
            itemEvidence("ALC-01", "음주 빈도와 양상", 2.0),
            itemEvidence("ALC-03", "음주 빈도와 양상", 3.0),
            itemEvidence("ALC-13", "음주 빈도와 양상", 1.0)
        )
        val context = itemEvidence(
            "ALC-04", "음주 동기와 상황", null,
            meaning = "CONTEXT_ONLY", metric = "CONTEXT"
        ).copy(selectedTexts = listOf("모임·식사 자리", "혼자 쉬는 시간"))
        val insight = ProfessionalReportInsightBuilder.build(
            record(127, emptyList()).copy(answerEvidence = scored + context)
        )[0]

        assertTrue(insight.personalAnswer.contains("함께 선택한 음주 상황은 모임·식사 자리·혼자 쉬는 시간"))
        assertTrue(insight.personalAnswer.contains("음주의 원인을 확정하지 않습니다"))
        assertTrue(insight.evidenceNote.contains("맥락 1개"))
    }

    @Test
    fun alcoholQuestionTwoShowsControlContextSeparatelyFromScoredDomainComparison() {
        val scored = listOf(
            itemEvidence("ALC-01", "음주 빈도와 양상", 1.0),
            itemEvidence("ALC-03", "음주 빈도와 양상", 1.0),
            itemEvidence("ALC-13", "음주 빈도와 양상", 1.0),
            itemEvidence("ALC-14", "음주 빈도와 양상", 1.0),
            itemEvidence("ALC-05", "음주 동기와 상황", 3.0),
            itemEvidence("ALC-15", "음주 동기와 상황", 3.0),
            itemEvidence("ALC-16", "음주 동기와 상황", 3.0),
            itemEvidence("ALC-08", "조절 경험과 반복 패턴", 2.0),
            itemEvidence("ALC-09", "조절 경험과 반복 패턴", 2.0),
            itemEvidence("ALC-17", "조절 경험과 반복 패턴", 2.0),
            itemEvidence("ALC-11", "다음 날 영향과 생활 결과", 2.0)
                .copy(metric = "OCCURRENCE_COUNT", selectedTexts = listOf("2~3회 있었다")),
            itemEvidence("ALC-20", "다음 날 영향과 생활 결과", 1.0)
                .copy(metric = "OCCURRENCE_COUNT", selectedTexts = listOf("한 번 있었다"))
        )
        val context = itemEvidence(
            "ALC-07", "조절 경험과 반복 패턴", null,
            meaning = "CONTEXT_ONLY", metric = "CONTEXT"
        ).copy(selectedTexts = listOf("시도했지만 계획한 기간보다 일찍 중단했다"))
        val insight = ProfessionalReportInsightBuilder.build(
            record(127, emptyList()).copy(answerEvidence = scored + context)
        )[1]

        assertTrue(insight.personalAnswer.contains("줄이거나 쉬려는 시도"))
        assertTrue(insight.personalAnswer.contains("계획한 기간보다 일찍 중단했다"))
        assertTrue(insight.measures.map { it.title }.containsAll(listOf(
            "음주 빈도와 양상", "음주 동기와 상황", "조절 경험과 반복 패턴"
        )))
        assertTrue(insight.comparison.contains("음주 빈도와 양상"))
        assertTrue(insight.comparison.contains("약속·업무·관계"))
        assertTrue(insight.comparison.contains("맡은 일·약속 수행"))
        assertTrue(insight.comparison.contains("2~3회 있었다"))
        assertTrue(insight.comparison.contains("서로 합산하거나 음주 빈도·수량과 같은 지표로 취급하지 않습니다"))
        assertTrue(insight.measures.any { it.title == "생활 차질: 약속·업무·관계" })
        assertTrue(insight.measures.any { it.title == "생활 차질: 맡은 일·약속 수행" })
        assertTrue(insight.personalAnswer != insight.comparison)
        assertTrue(insight.evidenceNote.contains("맥락 1개"))
    }

    @Test
    fun alcoholQuestionThreeKeepsNextDayRecoveryAndLifeImpactItemsSeparate() {
        val scored = listOf(
            itemEvidence("ALC-10", "다음 날 영향과 생활 결과", 2.0)
                .copy(metric = "FREQUENCY", selectedTexts = listOf("한 달에 1~3회")),
            itemEvidence("ALC-19", "다음 날 영향과 생활 결과", 3.0)
                .copy(metric = "FREQUENCY", selectedTexts = listOf("일주일에 1~2회")),
            itemEvidence("ALC-11", "다음 날 영향과 생활 결과", 1.0)
                .copy(metric = "OCCURRENCE_COUNT", selectedTexts = listOf("한 번 있었다")),
            itemEvidence("ALC-20", "다음 날 영향과 생활 결과", 2.0)
                .copy(metric = "OCCURRENCE_COUNT", selectedTexts = listOf("2~3회 있었다"))
        )
        val insight = ProfessionalReportInsightBuilder.build(
            record(127, emptyList()).copy(answerEvidence = scored)
        )[2]

        val expectedTitles = listOf(
            "다음 날 피로·몸 상태·집중 영향",
            "다음 날 회복에 더 시간이 필요했던 경험",
            "생활 차질: 약속·업무·관계",
            "생활 차질: 맡은 일·약속 수행"
        )
        assertEquals(4, insight.measures.size)
        expectedTitles.forEach { title ->
            assertTrue(
                insight.measures.any {
                    it.title == title && it.kind == ProfessionalMeasureKind.ORDINAL &&
                        it.comparisonKey == null && it.numericValue == null
                }
            )
        }
        assertTrue(insight.personalAnswer.contains(
            "다음 날 피로·몸 상태·집중 영향: 응답 범주: 한 달에 1~3회"
        ))
        assertTrue(insight.personalAnswer.contains(
            "다음 날 회복에 더 시간이 필요했던 경험: 응답 범주: 일주일에 1~2회"
        ))
        assertTrue(insight.personalAnswer.contains(
            "생활 차질: 약속·업무·관계: 응답 범주: 한 번 있었다"
        ))
        assertTrue(insight.personalAnswer.contains(
            "생활 차질: 맡은 일·약속 수행: 응답 범주: 2~3회 있었다"
        ))
        assertTrue(insight.personalAnswer.contains(
            "다음 날 경험 빈도와 생활 차질 발생 횟수는 서로 다른 단위"
        ))
        assertTrue(insight.evidenceNote.contains("점수화 근거 4개"))
    }

    @Test
    fun bipolarQuestionTwoUsesTheSelectedTimingContextWithoutTreatingItAsAScore() {
        val scored = listOf(
            itemEvidence("BIP-01", "기분 변화", 1.0),
            itemEvidence("BIP-02", "기분 변화", 2.0),
            itemEvidence("BIP-03", "기분 변화", 3.0),
            itemEvidence("BIP-05", "활동 변화", 3.0),
            itemEvidence("BIP-06", "활동 변화", 2.0),
            itemEvidence("BIP-07", "활동 변화", 1.0),
            itemEvidence("BIP-13", "지속 기간", 2.0).copy(metric = "DURATION", selectedTexts = listOf("2~3일")),
            itemEvidence("BIP-14", "주변 관찰", 1.0).copy(metric = "OBSERVATION_COUNT", selectedTexts = listOf("한 차례 들었다")),
            itemEvidence("BIP-15", "생활 영향", 3.0).copy(metric = "IMPACT", selectedTexts = listOf("여러 생활 영역에 뚜렷한 영향이 있었다")),
            itemEvidence("BIP-24", "주변에서 알아차린 지속 기간", 4.0).copy(metric = "DURATION", selectedTexts = listOf("일주일 이상"))
        )
        val context = itemEvidence(
            "BIP-17", "변화 시기의 관계", null,
            meaning = "CONTEXT_ONLY", metric = "CONTEXT"
        ).copy(selectedTexts = listOf("여러 변화가 같은 시기에 함께 나타났다"))
        val insight = ProfessionalReportInsightBuilder.build(
            record(131, emptyList()).copy(answerEvidence = scored + context)
        )[1]

        assertTrue(insight.comparison.contains("같은 시기에 함께 나타났다고 선택했습니다"))
        assertTrue(insight.comparison.contains("시기 관계에 관한 회상"))
        assertTrue(insight.comparison.contains("가장 긴 변화 지속 기간"))
        assertTrue(insight.comparison.contains("주변에서 알아차린 횟수"))
        assertTrue(insight.comparison.contains("생활 영향 범주"))
        assertTrue(insight.comparison.contains("주변에서 알아차린 상태의 지속 기간"))
        assertTrue(insight.personalAnswer != insight.comparison)
        assertTrue(insight.evidenceNote.contains("맥락 1개"))
        assertTrue(insight.measures.any { it.title == "가장 긴 변화 지속 기간" && it.kind == ProfessionalMeasureKind.ORDINAL })
        assertTrue(insight.measures.any { it.title == "주변에서 알아차린 횟수" && it.comparisonKey == null })
    }

    @Test
    fun recoveryQuestionsExcludeSafetyChecksAndUseTheActualEatingResourceItems() {
        assertFalse("MOOD-13" in ProfessionalReportQuestionCatalog.evidenceIds(118, 2))
        assertFalse("ALC-12" in ProfessionalReportQuestionCatalog.evidenceIds(127, 2))
        assertEquals(
            setOf("ATE-17", "ATE-18", "ATE-19"),
            ProfessionalReportQuestionCatalog.evidenceIds(128, 2)
        )
        assertFalse("ATE-16" in ProfessionalReportQuestionCatalog.evidenceIds(128, 2))
    }

    @Test
    fun alcoholQuestionsIncludeTheSituationMotivationAndControlItemsTheyAskAbout() {
        val first = ProfessionalReportQuestionCatalog.evidenceIds(127, 0)
        val second = ProfessionalReportQuestionCatalog.evidenceIds(127, 1)
        assertTrue("ALC-04" in first)
        assertTrue(setOf("ALC-05", "ALC-15", "ALC-16").all { it in first })
        assertTrue(setOf("ALC-01", "ALC-03", "ALC-13", "ALC-14").all { it in second })
        assertTrue(setOf("ALC-05", "ALC-15", "ALC-16").all { it in second })
        assertTrue("ALC-07" in second)
        assertTrue(setOf("ALC-11", "ALC-20").all { it in second })
        assertFalse("ALC-12" in ProfessionalReportQuestionCatalog.evidenceIds(127, 2))
    }

    @Test
    fun eatingApplicationExplainsTheThreeDistinctResourceAnswersWithoutCombiningThem() {
        val evidence = listOf(
            itemEvidence("ATE-17", "식사 리듬과 몸의 신호", 3.0, meaning = "PERSONAL_RESOURCE")
                .copy(selectedTexts = listOf("주 4~5일")),
            itemEvidence("ATE-18", "감정과 식사의 관계", 2.0, meaning = "PERSONAL_RESOURCE")
                .copy(selectedTexts = listOf("주 2~3일")),
            itemEvidence("ATE-19", "외부·사회적 단서의 영향", 4.0, meaning = "PERSONAL_RESOURCE")
                .copy(selectedTexts = listOf("거의 매일"))
        )
        val insight = ProfessionalReportInsightBuilder.build(
            record(128, emptyList()).copy(answerEvidence = evidence)
        )[2]

        assertTrue(insight.personalAnswer.contains("배고픔·포만감 신호 알아차림: 주 4~5일"))
        assertTrue(insight.personalAnswer.contains("음식 외 방법으로 감정 다루기: 주 2~3일"))
        assertTrue(insight.personalAnswer.contains("주변 권유와 무관하게 몸의 신호에 맞춰 먹기: 거의 매일"))
        assertTrue(insight.personalAnswer.contains("평균·순위·하나의 자원 점수로 합치지 않습니다"))
        assertTrue(insight.measures.isEmpty())
        assertTrue(insight.evidenceNote.contains("점수화 근거 3개"))
    }

    @Test
    fun borderlineRecoveryApplicationUsesTheSelectedContextMethodWithoutScoringIt() {
        val context = itemEvidence(
            "BPD-25", "감정 회복을 돕는 방법", null,
            meaning = "CONTEXT_ONLY", metric = "CONTEXT"
        ).copy(selectedTexts = listOf("믿을 수 있는 사람과 대화하기", "감정을 글이나 메모로 정리하기"))
        val insight = ProfessionalReportInsightBuilder.build(
            record(132, emptyList()).copy(answerEvidence = listOf(context))
        )[2]

        assertTrue(insight.personalAnswer.contains("믿을 수 있는 사람과 대화하기"))
        assertTrue(insight.personalAnswer.contains("감정을 글이나 메모로 정리하기"))
        assertTrue(insight.personalAnswer.contains("실제 효과나 모든 상황에서의 유용성을 입증하지는 않습니다"))
        assertTrue(insight.evidenceNote.contains("맥락 1개"))
        assertTrue(insight.evidenceNote.contains("점수화 근거 0개"))
        assertTrue(insight.measures.isEmpty())
    }

    @Test
    fun bipolarQuestionThreeShowsDurationObservationAndImpactAsSeparateItems() {
        val evidence = listOf(
            itemEvidence("BIP-13", "지속 기간", 2.0).copy(metric = "DURATION", selectedTexts = listOf("2~3일")),
            itemEvidence("BIP-14", "주변 관찰", 1.0).copy(metric = "OBSERVATION_COUNT", selectedTexts = listOf("한 차례 들었다")),
            itemEvidence("BIP-15", "생활 영향", 3.0).copy(metric = "IMPACT", selectedTexts = listOf("여러 생활 영역에 뚜렷한 영향이 있었다")),
            itemEvidence("BIP-24", "주변에서 알아차린 지속 기간", 4.0).copy(metric = "DURATION", selectedTexts = listOf("일주일 이상")),
            itemEvidence("BIP-16", "별도 저하 시기", null, meaning = "CONTEXT_ONLY", metric = "CONTEXT")
                .copy(selectedTexts = listOf("그런 시기가 있었다")),
            itemEvidence("BIP-17", "변화 시기의 관계", null, meaning = "CONTEXT_ONLY", metric = "CONTEXT")
        )
        val insight = ProfessionalReportInsightBuilder.build(
            record(131, emptyList()).copy(answerEvidence = evidence)
        )[2]

        assertTrue(insight.measures.map { it.title }.containsAll(listOf(
            "가장 긴 변화 지속 기간",
            "주변에서 알아차린 횟수",
            "생활 영향 범주",
            "주변에서 알아차린 상태의 지속 기간"
        )))
        assertTrue(insight.measures.all { it.kind == ProfessionalMeasureKind.ORDINAL })
        assertTrue(insight.measures.none { it.comparisonKey != null })
        assertTrue(insight.personalAnswer.contains("상승 변화와는 별도로 기분·에너지가 낮아진 시기가 있었다고 선택했습니다"))
        assertTrue(insight.personalAnswer.contains("두 변화의 순서·원인·진단을 이 선택만으로 추정하지 않습니다"))
        assertTrue(insight.evidenceNote.contains("점수화 근거 4개"))
        assertTrue(insight.evidenceNote.contains("맥락 2개"))
    }

    @Test
    fun draftQuestionCardsNeverUseAnswersOutsideTheirMappedQuestionEvidence() {
        DraftAssessmentBank.tests.forEach { test ->
            repeat(3) { questionIndex ->
                val expected = ProfessionalReportQuestionCatalog.evidenceIds(test.route, questionIndex)
                val mapped = test.questions.filter { it.id in expected }.map { question ->
                    val rule = DraftAssessmentEngine.ruleFor(test, question)
                    val unscored = rule.meaning in setOf(
                        DraftSignalMeaning.CONTEXT_ONLY,
                        DraftSignalMeaning.SAFETY_CHECK
                    )
                    itemEvidence(
                        question.id,
                        question.domain,
                        if (unscored) null else 3.0,
                        meaning = rule.meaning.name,
                        metric = rule.metric.name,
                        timeframe = "fixture period"
                    ).copy(
                        selectedTexts = if (unscored) emptyList() else listOf("fixture choice")
                    )
                }
                val distractor = test.questions.firstOrNull { it.id !in expected }?.let { question ->
                    itemEvidence(question.id, question.domain, 2.0, timeframe = "fixture period")
                }
                val answers = mapped + listOfNotNull(distractor)
                val insight = ProfessionalReportInsightBuilder.build(
                    record(test.route, emptyList()).copy(answerEvidence = answers)
                )[questionIndex]

                assertTrue("${test.route} Q${questionIndex + 1}: unexpected evidence ID",
                    insight.evidenceIds.all { it in expected })
                assertTrue("${test.route} Q${questionIndex + 1}: distractor leaked into measures",
                    insight.measures.flatMap { it.evidenceIds }.none { id -> distractor?.questionId == id })
            }
        }
    }

    @Test
    fun autismQuestionTwoShowsDevelopmentalContextSeparatelyFromCurrentFunction() {
        val expected = ProfessionalReportQuestionCatalog.evidenceIds(135, 1)
        assertTrue(setOf("AUT-15", "AUT-16", "AUT-17", "AUT-22", "AUT-23").all { it in expected })
        val test = DraftAssessmentBank.tests.first { it.route == 135 }
        val evidence = test.questions.filter { it.id in expected }.map { question ->
            val choice = when (question.id) {
                "AUT-15" -> listOf("어린 시절부터 이어졌다")
                "AUT-16" -> listOf("학교와 가정 등 여러 환경에서 반복됐다")
                else -> listOf("자주 그렇다")
            }
            itemEvidence(
                question.id, question.domain, 3.0,
                meaning = "PATTERN_ENDORSEMENT",
                metric = "AGREEMENT",
                timeframe = "평소"
            ).copy(selectedTexts = choice)
        }
        val insight = ProfessionalReportInsightBuilder.build(
            record(135, emptyList()).copy(answerEvidence = evidence)
        )[1]

        assertTrue(insight.measures.any { it.title == "어린 시절부터 이어진 특성" })
        assertTrue(insight.measures.any { it.title == "여러 생활 환경에서 반복된 특성" })
        assertTrue(insight.measures.any { it.title == "생활 기능 영향" })
        assertTrue(insight.comparison.contains("발달 시기와 여러 환경에서의 반복 여부는 별도 자기보고"))
        assertTrue(insight.comparison.contains("회상 응답만으로 발달 이력이나 진단을 확정하지 않습니다"))
    }

    @Test
    fun empathyQuestionOneIncludesPerspectiveEmotionAndHelpingBehavior() {
        val expected = ProfessionalReportQuestionCatalog.evidenceIds(134, 0)
        assertTrue(setOf("EMP-11", "EMP-12", "EMP-19", "EMP-20").all { it in expected })
        val test = DraftAssessmentBank.tests.first { it.route == 134 }
        val evidence = test.questions.filter { it.id in expected }.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            itemEvidence(
                question.id, question.domain, 3.0,
                meaning = rule.meaning.name,
                metric = rule.metric.name,
                timeframe = "평소"
            )
        }
        val insight = ProfessionalReportInsightBuilder.build(
            record(134, emptyList()).copy(answerEvidence = evidence)
        )[0]
        assertTrue(insight.measures.map { it.title }.containsAll(listOf(
            "관점 수용", "정서적 공감", "공감 행동과 경계"
        )))
    }

    @Test
    fun emotionExpressionQuestionsCompareAwarenessNamingExpressionAndRegulation() {
        val allIds = (1..20).map { "EMO-${it.toString().padStart(2, '0')}" }.toSet()
        repeat(3) { index ->
            assertEquals(allIds, ProfessionalReportQuestionCatalog.evidenceIds(133, index))
        }
        val test = DraftAssessmentBank.tests.first { it.route == 133 }
        val evidence = test.questions.map { question ->
            itemEvidence(
                question.id, question.domain, 3.0,
                meaning = "PERSONAL_RESOURCE",
                metric = "AGREEMENT",
                timeframe = "평소"
            )
        }
        val insights = ProfessionalReportInsightBuilder.build(
            record(133, emptyList()).copy(answerEvidence = evidence)
        )
        val expectedFacets = setOf("감정 알아차림", "감정에 이름 붙이기", "타인에게 표현하기", "표현 조절")
        insights.forEach { insight ->
            assertEquals(expectedFacets, insight.measures.map { it.title }.toSet())
        }
    }

    @Test
    fun borderlineQuestionsCoverAllFourDomainsAndOnlyTheDirectRecoveryContextForQ3() {
        val allScoredIds = (1..24).map { "BPD-${it.toString().padStart(2, '0')}" }.toSet()
        assertEquals(allScoredIds, ProfessionalReportQuestionCatalog.evidenceIds(132, 0))
        assertEquals(allScoredIds, ProfessionalReportQuestionCatalog.evidenceIds(132, 1))
        assertEquals(setOf("BPD-25"), ProfessionalReportQuestionCatalog.evidenceIds(132, 2))

        val test = DraftAssessmentBank.tests.first { it.route == 132 }
        val evidence = test.questions.filter { it.id in allScoredIds }.map { question ->
            itemEvidence(
                question.id, question.domain, 2.0,
                meaning = "PATTERN_ENDORSEMENT",
                metric = "AGREEMENT",
                timeframe = "평소"
            )
        }
        val insights = ProfessionalReportInsightBuilder.build(
            record(132, emptyList()).copy(answerEvidence = evidence)
        )
        val expectedDomains = setOf("감정의 강도와 회복", "관계의 안정감과 거리", "자기 이미지와 정체감", "충동과 행동 조절")
        assertEquals(expectedDomains, insights[0].measures.map { it.title }.toSet())
        assertEquals(expectedDomains, insights[1].measures.map { it.title }.toSet())

        val recovery = itemEvidence(
            "BPD-25", "감정 회복을 돕는 방법", null,
            meaning = "CONTEXT_ONLY", metric = "CONTEXT"
        ).copy(selectedTexts = listOf("믿을 수 있는 사람과 대화하기"))
        val q3 = ProfessionalReportInsightBuilder.build(
            record(132, emptyList()).copy(answerEvidence = listOf(recovery))
        )[2]
        assertTrue(q3.personalAnswer.contains("믿을 수 있는 사람과 대화하기"))
        assertTrue(q3.measures.isEmpty())
        assertTrue(q3.evidenceNote.contains("맥락 1개"))
    }

    @Test
    fun moodQuestionTwoCoversAllFourCooccurringSymptomFacetsWithoutSafetyItem() {
        val expected = ((1..12) + (14..19))
            .map { "MOOD-${it.toString().padStart(2, '0')}" }.toSet()
        assertEquals(expected, ProfessionalReportQuestionCatalog.evidenceIds(118, 1))
        assertFalse(
            "MOOD-13 safety check must remain outside symptom evidence",
            "MOOD-13" in ProfessionalReportQuestionCatalog.evidenceIds(118, 1)
        )

        val test = DraftAssessmentBank.tests.first { it.route == 118 }
        val evidence = test.questions.filter { it.id in expected }.map { question ->
            itemEvidence(
                question.id,
                question.domain,
                2.0,
                metric = "FREQUENCY",
                timeframe = "최근 2주"
            )
        }
        val insight = ProfessionalReportInsightBuilder.build(
            record(118, emptyList()).copy(answerEvidence = evidence)
        )[1]
        assertEquals(4, insight.measures.size)
        assertEquals(
            setOf("기분과 흥미", "몸과 생활 리듬", "생각과 자기평가", "관계와 일상 기능"),
            insight.measures.map { it.title }.toSet()
        )
        assertEquals(expected, insight.evidenceIds.toSet())
        assertTrue(insight.evidenceNote.contains("점수화 근거 18개"))
    }

    @Test
    fun moodQ2AndQ3UseAllScoredDomainsButNeverTheSeparateSafetyItem() {
        val expected = ((1..12) + (14..19))
            .map { "MOOD-${it.toString().padStart(2, '0')}" }.toSet()
        repeat(3) { index ->
            assertEquals(expected, ProfessionalReportQuestionCatalog.evidenceIds(118, index))
            assertFalse("MOOD-13" in ProfessionalReportQuestionCatalog.evidenceIds(118, index))
        }
        val test = DraftAssessmentBank.tests.first { it.route == 118 }
        val evidence = test.questions.filter { it.id in expected }.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            itemEvidence(
                question.id, question.domain, 2.0,
                meaning = rule.meaning.name,
                metric = rule.metric.name,
                timeframe = "최근 2주"
            )
        }
        val insights = ProfessionalReportInsightBuilder.build(
            record(118, emptyList()).copy(answerEvidence = evidence)
        )
        assertEquals(4, insights[1].measures.size)
        assertEquals(4, insights[2].measures.size)
        assertFalse("MOOD-13" in insights[2].evidenceIds)
    }

    @Test
    fun anxietyQuestionTwoComparesAllFourWorryAndAvoidanceFacets() {
        val expected = (1..19).map { "ANX-${it.toString().padStart(2, '0')}" }.toSet()
        assertEquals(expected, ProfessionalReportQuestionCatalog.evidenceIds(119, 0))
        assertEquals(expected, ProfessionalReportQuestionCatalog.evidenceIds(119, 1))
        assertEquals(
            setOf("ANX-10", "ANX-11", "ANX-12", "ANX-19"),
            ProfessionalReportQuestionCatalog.evidenceIds(119, 2)
        )
        val test = DraftAssessmentBank.tests.first { it.route == 119 }
        val evidence = test.questions.filter { it.id in expected }.map { question ->
            itemEvidence(question.id, question.domain, 2.0, metric = "FREQUENCY", timeframe = "최근 2주")
        }
        val insight = ProfessionalReportInsightBuilder.build(
            record(119, emptyList()).copy(answerEvidence = evidence)
        )[1]
        assertEquals(4, insight.measures.size)
        assertTrue(insight.measures.map { it.title }.containsAll(listOf(
            "걱정의 확장과 지속",
            "긴장과 경계",
            "초조와 감정 반응",
            "회피와 일상 영향"
        )))
    }

    @Test
    fun socialAnxietyQ2AndQ3CoverAllFourSituationFacets() {
        val allIds = (1..20).map { "SOC-${it.toString().padStart(2, '0')}" }.toSet()
        assertEquals(allIds, ProfessionalReportQuestionCatalog.evidenceIds(121, 0))
        assertEquals(allIds, ProfessionalReportQuestionCatalog.evidenceIds(121, 1))
        assertEquals(allIds, ProfessionalReportQuestionCatalog.evidenceIds(121, 2))

        val evidence = (1..20).map { number ->
            val facet = when (number) {
                in 1..3, in 13..14 -> "부정적 평가와 시선에 대한 걱정"
                in 4..6, in 15..16 -> "대화와 관계 상황의 긴장"
                in 7..9, in 17..18 -> "발표·주목 상황의 부담"
                else -> "회피와 신체 반응"
            }
            itemEvidence(
                "SOC-${number.toString().padStart(2, '0')}",
                facet,
                (number % 4).toDouble(),
                metric = "IMPACT",
                timeframe = "최근 한 달"
            )
        }
        val insights = ProfessionalReportInsightBuilder.build(
            record(121, emptyList()).copy(answerEvidence = evidence)
        )
        val expectedFacets = setOf(
            "부정적 평가와 시선에 대한 걱정",
            "대화와 관계 상황의 긴장",
            "발표·주목 상황의 부담",
            "회피와 신체 반응"
        )
        assertEquals(expectedFacets, insights[1].measures.map { it.title }.toSet())
        assertEquals(expectedFacets, insights[2].measures.map { it.title }.toSet())
    }

    @Test
    fun selfEsteemQuestionsUseAllPositiveAndVulnerableSelfWorthFacets() {
        val allIds = (1..20).map { "SE-${it.toString().padStart(2, '0')}" }.toSet()
        assertEquals(allIds, ProfessionalReportQuestionCatalog.evidenceIds(123, 0))
        assertEquals(allIds, ProfessionalReportQuestionCatalog.evidenceIds(123, 1))
        assertEquals(
            ((5..8) + (18..18)).map { "SE-${it.toString().padStart(2, '0')}" }.toSet(),
            ProfessionalReportQuestionCatalog.evidenceIds(123, 2)
        )
    }

    @Test
    fun sleepQuestionUsesSleepOnsetRecoveryAndDayFunctionNotUnmeasuredHours() {
        val expectedQ2 = ((1..4) + (9..16) + (19..20))
            .map { "SL-${it.toString().padStart(2, '0')}" }.toSet()
        assertEquals(expectedQ2, ProfessionalReportQuestionCatalog.evidenceIds(126, 1))
        assertEquals(
            (1..20).map { "SL-${it.toString().padStart(2, '0')}" }.toSet(),
            ProfessionalReportQuestionCatalog.evidenceIds(126, 2)
        )
        assertTrue(ProfessionalReportQuestionCatalog.byRoute[126]!![1].question.contains("잠들기·수면 유지"))
        assertFalse(ProfessionalReportQuestionCatalog.byRoute[126]!![1].question.contains("잠을 잔 시간"))
    }

    @Test
    fun sleepQuestionTwoShowsOnsetQualityAndDayFunctionAsSeparateFacets() {
        val test = DraftAssessmentBank.tests.first { it.route == 126 }
        val expected = ProfessionalReportQuestionCatalog.evidenceIds(126, 1)
        val evidence = test.questions.filter { it.id in expected }.map { question ->
            itemEvidence(question.id, question.domain, 2.0, metric = "FREQUENCY", timeframe = "최근 한 달")
        }
        val insight = ProfessionalReportInsightBuilder.build(
            record(126, emptyList()).copy(answerEvidence = evidence)
        )[1]

        assertTrue(insight.measures.map { it.title }.containsAll(listOf(
            "잠들기와 수면 유지",
            "주관적 수면의 질과 회복감",
            "낮 시간 기능과 졸림"
        )))
        assertEquals(3, insight.measures.size)
    }

    @Test
    fun burnoutQuestionMappingsCoverTheFacetsNamedByEachQuestion() {
        assertEquals(
            (1..20).map { "BO-${it.toString().padStart(2, '0')}" }.toSet(),
            ProfessionalReportQuestionCatalog.evidenceIds(125, 0)
        )
        assertEquals(
            ((2..12) + (17..19)).map { "BO-${it.toString().padStart(2, '0')}" }.toSet(),
            ProfessionalReportQuestionCatalog.evidenceIds(125, 1)
        )
        assertEquals(
            (1..20).map { "BO-${it.toString().padStart(2, '0')}" }.toSet(),
            ProfessionalReportQuestionCatalog.evidenceIds(125, 2)
        )
    }

    @Test
    fun burnoutQuestionTwoComparesRecoveryParticipationAndConcentrationFacets() {
        val evidence = buildList {
            (2..12).forEach { number ->
                val facet = when (number) {
                    in 2..4 -> "에너지 고갈과 회복 지연"
                    in 5..8 -> "심리적 거리와 참여 저하"
                    else -> "집중과 사고 조절의 어려움"
                }
                add(itemEvidence("BO-${number.toString().padStart(2, '0')}", facet, (number % 4).toDouble()))
            }
            (17..19).forEach { number ->
                val facet = when (number) {
                    17 -> "에너지 고갈과 회복 지연"
                    18 -> "심리적 거리와 참여 저하"
                    else -> "집중과 사고 조절의 어려움"
                }
                add(itemEvidence("BO-$number", facet, (number % 4).toDouble()))
            }
        }
        val insight = ProfessionalReportInsightBuilder.build(
            record(125, emptyList()).copy(answerEvidence = evidence)
        )[1]

        assertTrue(insight.measures.map { it.title }.containsAll(listOf(
            "에너지 고갈과 회복 지연",
            "심리적 거리와 참여 저하",
            "집중과 사고 조절의 어려움"
        )))
        assertTrue(insight.comparison.contains("같은"))
        assertTrue(insight.evidenceNote.contains("점수화 근거 14개"))
    }

    @Test
    fun burnoutQuestionThreeUsesAllFourAdjustmentDomains() {
        val evidence = (1..20).map { number ->
            val facet = when (number) {
                in 1..4, 17 -> "에너지 고갈과 회복 지연"
                in 5..8, 18 -> "심리적 거리와 참여 저하"
                in 9..12, 19 -> "집중과 사고 조절의 어려움"
                else -> "정서 조절의 어려움"
            }
            itemEvidence("BO-${number.toString().padStart(2, '0')}", facet, (number % 4).toDouble())
        }
        val insight = ProfessionalReportInsightBuilder.build(
            record(125, emptyList()).copy(answerEvidence = evidence)
        )[2]

        assertTrue(insight.measures.map { it.title }.containsAll(listOf(
            "에너지 고갈과 회복 지연",
            "심리적 거리와 참여 저하",
            "집중과 사고 조절의 어려움",
            "정서 조절의 어려움"
        )))
        assertEquals(4, insight.measures.size)
    }

    @Test
    fun stressQuestionMappingsCoverBurdenResourcesAndAdjustableConditions() {
        assertEquals(
            (1..20).map { "STR-${it.toString().padStart(2, '0')}" }.toSet(),
            ProfessionalReportQuestionCatalog.evidenceIds(124, 0)
        )
        assertEquals(
            ((1..12) + (17..19)).map { "STR-${it.toString().padStart(2, '0')}" }.toSet(),
            ProfessionalReportQuestionCatalog.evidenceIds(124, 1)
        )
        assertEquals(
            ((5..12) + (18..19)).map { "STR-${it.toString().padStart(2, '0')}" }.toSet(),
            ProfessionalReportQuestionCatalog.evidenceIds(124, 2)
        )
    }

    @Test
    fun stressQuestionTwoShowsBurdenAndResourcesWithoutCrossMeaningComparison() {
        val test = DraftAssessmentBank.tests.first { it.route == 124 }
        val expected = ProfessionalReportQuestionCatalog.evidenceIds(124, 1)
        val evidence = test.questions.filter { it.id in expected }.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            itemEvidence(
                question.id, question.domain, 3.0,
                meaning = rule.meaning.name,
                metric = rule.metric.name,
                timeframe = "평소"
            )
        }
        val insight = ProfessionalReportInsightBuilder.build(
            record(124, emptyList()).copy(answerEvidence = evidence)
        )[1]

        assertTrue(insight.measures.any { it.title == "요구와 부담의 누적" })
        assertTrue(insight.measures.any { it.title == "통제감과 예측 가능성" })
        assertTrue(insight.measures.any { it.title == "대처 자원과 회복 여지" })
        assertTrue(insight.personalAnswer.contains("대처 자원과 회복 여지"))
        assertTrue(insight.comparison.contains("요구와 부담의 누적"))
        assertTrue(insight.comparison.contains("통제감과 예측 가능성"))
        assertFalse(insight.comparison.contains("대처 자원과 회복 여지"))
    }

    @Test
    fun stressQuestionThreeIncludesControlAndRecoveryResourceEvidence() {
        val test = DraftAssessmentBank.tests.first { it.route == 124 }
        val expected = ProfessionalReportQuestionCatalog.evidenceIds(124, 2)
        val evidence = test.questions.filter { it.id in expected }.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            itemEvidence(
                question.id, question.domain, 3.0,
                meaning = rule.meaning.name,
                metric = rule.metric.name,
                timeframe = "평소"
            )
        }
        val insight = ProfessionalReportInsightBuilder.build(
            record(124, emptyList()).copy(answerEvidence = evidence)
        )[2]

        assertTrue(insight.measures.any { it.title == "통제감과 예측 가능성" })
        assertTrue(insight.measures.any { it.title == "대처 자원과 회복 여지" })
        assertFalse(insight.measures.any { it.title == "요구와 부담의 누적" })
    }

    @Test
    fun sampleAndPreviewReportsDoNotExposeThePublicQuestionCards() {
        val section = ArchivedReportSection("영역", 4, 4, signal = 2.0)
        assertTrue(ProfessionalReportInsightBuilder.build(record(116, listOf(section), preview = true)).isEmpty())
        assertTrue(ProfessionalReportInsightBuilder.build(record(116, listOf(section), sample = true)).isEmpty())
    }
    @Test
    fun additionalSixtyQuestionsUseQuestionSpecificHighLowMixedAndMissingEvidence() {
        val routes = ProfessionalReportQuestionCatalog.byRoute.keys - 122
        var checked = 0
        routes.forEach { route ->
            repeat(3) { index ->
                val expected = ProfessionalReportQuestionCatalog.evidenceIds(route, index)
                val bank = DraftAssessmentBank.tests.firstOrNull { it.route == route }
                val oneStage = OneStageQuestionBank.all.filter { it.id in expected }
                fun fixture(pattern: Int): ArchivedAssessmentReport {
                    if (route == 132 && index == 2) {
                        val choice = when (pattern) {
                            0 -> "현재 도움이 된다고 느끼는 방법은 없다"
                            1 -> "믿을 수 있는 사람과 대화하기"
                            else -> "판단하기 어렵다"
                        }
                        return record(route, emptyList()).copy(answerEvidence = listOf(
                            itemEvidence("BPD-25", "감정 회복", null,
                                meaning = "CONTEXT_ONLY", metric = "CONTEXT").copy(selectedTexts = listOf(choice))
                        ))
                    }
                    fun score(i: Int): Double = when (pattern) {
                        0 -> if (route == 114) -2.0 else 0.0
                        1 -> if (route == 114) 2.0 else 4.0
                        else -> if (i % 2 == 0) 2.0 else if (route == 114) -2.0 else 0.0
                    }
                    val evidence = if (bank != null) bank.questions.filter { it.id in expected }
                        .mapIndexed { i, question ->
                            val rule = DraftAssessmentEngine.ruleFor(bank, question)
                            val excluded = rule.meaning in setOf(DraftSignalMeaning.CONTEXT_ONLY, DraftSignalMeaning.SAFETY_CHECK)
                            itemEvidence(question.id, question.domain, if (excluded) null else score(i),
                                meaning = rule.meaning.name, metric = rule.metric.name)
                        }
                    else oneStage.mapIndexed { i, question ->
                        itemEvidence(question.id, question.domain, score(i),
                            meaning = if (route == 114) "PREFERENCE" else "SELF_REPORT",
                            metric = if (route == 114) "DIRECTIONAL_PREFERENCE" else "ENDORSED_BEHAVIOR")
                    }
                    val sections = if (route == 114) evidence.groupBy { it.domain }.map { (axis, items) ->
                        ArchivedReportSection(axis, items.size, items.size,
                            commonLines = listOf("자기보고 선택 방향 · ${items.mapNotNull { it.interpretedScore }.average()}"),
                            evidenceIds = items.map { it.questionId })
                    } else emptyList()
                    return record(route, sections).copy(answerEvidence = evidence)
                }
                val answers = (0..2).map { pattern ->
                    ProfessionalReportInsightBuilder.build(fixture(pattern))[index].personalAnswer
                }
                assertEquals("$route Q${index + 1} counterfactual outputs", 3, answers.distinct().size)
                answers.forEach { answer ->
                    listOf("확인된 반복 신호:", "축별 선택 방향(+ / 중간 / -):").forEach { marker ->
                        if (answer.contains(marker)) {
                            assertTrue("$route Q${index + 1}: meaning must precede $marker",
                                answer.indexOf(marker) > answer.indexOf('\n') && answer.indexOf('\n') > 0)
                        }
                    }
                }
                val missing = ProfessionalReportInsightBuilder.build(record(route, emptyList()))[index].personalAnswer
                assertFalse(missing.contains("확인된 반복 신호:"))
                assertFalse(missing.contains("개별 범주:"))
                assertFalse(missing.contains("축별 선택 방향(+ / 중간 / -):"))
                checked++
            }
        }
        assertEquals(60, checked)
    }

    @Test
    fun professionalQuestionsSeparateUniformMiddleFromMixedEvidenceAtEqualMean() {
        fun stress(scores: List<Double>): ProfessionalReportInsight {
            val evidence = scores.mapIndexed { i, score ->
                itemEvidence("STR-${(9 + i).toString().padStart(2, '0')}",
                    "대처 자원과 회복 여지", score, meaning = "PERSONAL_RESOURCE")
            }
            return ProfessionalReportInsightBuilder.build(record(124, emptyList()).copy(answerEvidence = evidence))[2]
        }
        val middle = stress(listOf(2.0, 2.0, 2.0))
        val mixed = stress(listOf(0.0, 2.0, 4.0))
        assertEquals(middle.measures.single().value, mixed.measures.single().value)
        assertTrue(middle.personalAnswer.contains("중간 범주에 모여 있습니다."))
        assertTrue(middle.personalAnswer.contains("중간 범주 반복"))
        assertTrue(mixed.personalAnswer.contains("여러 범주 포함"))
        assertFalse(mixed.personalAnswer.contains("중간 범주에 모여 있습니다."))
        assertFalse(middle.personalAnswer.lineSequence().first() == mixed.personalAnswer.lineSequence().first())
    }

    @Test
    fun nbtiProfessionalQuestionsDistinguishNeutralOpposedAndOneDirectionPlusNeutral() {
        val expected = ProfessionalReportQuestionCatalog.evidenceIds(114, 2)
        val questions = OneStageQuestionBank.all.filter { it.id in expected && it.domain == "EI" }.take(4)
        assertEquals(4, questions.size)
        fun answer(scores: List<Double>): String {
            val evidence = questions.mapIndexed { i, q ->
                itemEvidence(q.id, q.domain, scores[i], meaning = "PREFERENCE", metric = "DIRECTIONAL_PREFERENCE")
            }
            val section = ArchivedReportSection("EI", 4, 4,
                commonLines = listOf("자기보고 선택 방향 · ${scores.average()}"),
                evidenceIds = evidence.map { it.questionId })
            return ProfessionalReportInsightBuilder.build(record(114, listOf(section)).copy(answerEvidence = evidence))[2].personalAnswer
        }
        val neutral = answer(listOf(0.0, 0.0, 0.0, 0.0))
        val opposed = answer(listOf(2.0, -2.0, 2.0, -2.0))
        val one = answer(listOf(1.0, 0.0, 1.0, 0.0))
        assertTrue(neutral.contains("EI 축은 중간 선택으로만 이루어졌습니다."))
        assertTrue(opposed.contains("EI 축에는 서로 반대되는 방향이 함께 나타납니다."))
        assertTrue(one.contains("EI 축에는 한쪽 방향과 중간 선택이 있습니다."))
        assertFalse(neutral.contains("양방향 선택 포함"))
        assertFalse(one.contains("양방향 선택 포함"))
    }

    @Test
    fun attachmentFiveCombinationsLeadWithThreeDistinctInterpretationsBeforeAxisValues() {
        val combinations = listOf(4.0 to 4.0, 4.0 to 0.0, 0.0 to 4.0, 0.0 to 0.0, 2.0 to 2.0)
        val leadingLines = combinations.map { (anxiety, avoidance) ->
            val evidence = (1..12).flatMap { n ->
                val suffix = n.toString().padStart(2, '0')
                listOf(
                    itemEvidence("ATT-A$suffix", "관계 불안", anxiety, meaning = "PATTERN_ENDORSEMENT", metric = "AGREEMENT"),
                    itemEvidence("ATT-V$suffix", "친밀감 회피", avoidance, meaning = "PATTERN_ENDORSEMENT", metric = "AGREEMENT")
                )
            }
            val answers = ProfessionalReportInsightBuilder.build(record(122, emptyList()).copy(answerEvidence = evidence))
            assertEquals(3, answers.size)
            answers.map { insight ->
                assertTrue(insight.personalAnswer.indexOf("나의 관계 불안") > 0)
                assertTrue(insight.personalAnswer.contains("인구 규준이나 애착 유형 판정은 아닙니다"))
                insight.personalAnswer.lineSequence().first()
            }.also { assertEquals(3, it.distinct().size) }
        }
        repeat(3) { index ->
            assertEquals(5, leadingLines.map { it[index] }.distinct().size)
        }
    }

}
