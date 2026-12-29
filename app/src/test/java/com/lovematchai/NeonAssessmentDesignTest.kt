// App page: 로그인·홈·검사 허브·질문·리포트·설정 디자인 계약
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class NeonAssessmentDesignTest {
    @Test fun activeCardsAdaptToNarrowScreensAndLargeText() {
        assertEquals(1, neonCardColumns(280f, 1f))
        assertEquals(1, neonCardColumns(319f, 1f))
        assertEquals(2, neonCardColumns(320f, 1f))
        assertEquals(2, neonCardColumns(360f, 1.2f))
        assertEquals(1, neonCardColumns(360f, 1.3f))
        assertEquals(1, neonCardColumns(600f, 2f))
    }
    @Test fun draftReportPresentationOmitsRepeatedTitleAndInstructions() {
        val narrative = "기분과 흥미 검사\n지난 2주 동안의 경험을 살펴봅니다.\n\n기분과 흥미에서는\n일상에서의 변화가 다르게 나타납니다."
        assertEquals(
            listOf("기분과 흥미에서는\n일상에서의 변화가 다르게 나타납니다."),
            reportDisplayParagraphs(118, "기분과 흥미 검사", narrative)
        )
    }

    @Test fun oneStageReportPresentationKeepsItsOpeningDiscovery() {
        val narrative = "나의 NBTI 성향 조합\n뚜렷한 선호 축 · IN??\n\n에너지를 얻는 방식은 장면에 따라 달라집니다."
        assertEquals(
            listOf("나의 NBTI 성향 조합\n뚜렷한 선호 축 · IN??", "에너지를 얻는 방식은 장면에 따라 달라집니다."),
            reportDisplayParagraphs(114, "NBTI", narrative)
        )
    }

    @Test fun draftReportPresentationKeepsNarrativeWithoutExactDuplicateHeader() {
        val narrative = "특별한 발견\n첫 영역과 두 번째 영역의 차이가 뚜렷합니다."
        assertEquals(
            listOf(narrative),
            reportDisplayParagraphs(118, "기분과 흥미 검사", narrative)
        )
    }

    @Test fun reportCardsUseStackedLayoutForCompactWidthsAndLargeText() {
        assertTrue(reportUsesStackedLayout(280f, 1f))
        assertFalse(reportUsesStackedLayout(360f, 1f))
        assertTrue(reportUsesStackedLayout(360f, 1.30f))
        assertTrue(reportUsesStackedLayout(600f, 2f))
    }

    @Test fun reportHeadingsDoNotPromoteLongProseOrDiscardBodyText() {
        val heading = "기분과 흥미에서는\n마음의 리듬이 달라질 수 있습니다.\n측정 요약: 4개"
        val parts = reportNarrativeParts(heading)
        assertEquals("기분과 흥미에서는", parts.first)
        assertEquals("마음의 리듬이 달라질 수 있습니다.\n측정 요약: 4개", parts.second)
        assertEquals(heading, parts.first + "\n" + parts.second)
        val prose = "실수한 뒤 자신에게 어떤 말을 건네는지 이해할 수 있습니다.\n도움이 되는 조건도 따로 확인합니다."
        assertNull(reportNarrativeParts(prose).first)
        assertEquals(prose, reportNarrativeParts(prose).second)
        val measurement = "측정 요약: 3개\n안전 정보는 별도로 안내합니다."
        assertNull(reportNarrativeParts(measurement).first)
        assertEquals(measurement, reportNarrativeParts(measurement).second)
        val longLine = "가".repeat(45) + "\n본문"
        assertNull(reportNarrativeParts(longLine).first)
        assertEquals(longLine, reportNarrativeParts(longLine).second)
    }

    @Test fun everyAssessmentHasADistinctArtworkKey() {
        val ids = Theme2Routes.assessmentRoutes
        assertEquals(21, ids.size)
        assertEquals(21, ids.map(::assessmentArt).distinct().size)
        assertTrue(ids.all { assessmentArt(it) != "test" })
        assertTrue(ids.all { AssessmentMenuCatalog.entry(it).art == assessmentArt(it) })
    }

    @Test fun reportSignatureSeedIsStableForSamePatternAndChangesWithMeasuredValues() {
        val base = ArchivedAssessmentReport(
            "first", 118, "불안", "anxiety", 10L, 4, 5, false, false,
            "일반", "요약", "전문", "상세",
            listOf(ArchivedReportSection("긴장", 2, 3, signal = 1.25)),
            "안내"
        )
        val samePattern = base.copy(id = "second", createdAt = 99L)
        val changedPattern = base.copy(sections = listOf(
            ArchivedReportSection("긴장", 2, 3, signal = 3.75)
        ))
        assertEquals(assessmentReportSignatureSeed(base), assessmentReportSignatureSeed(samePattern))
        assertNotEquals(assessmentReportSignatureSeed(base), assessmentReportSignatureSeed(changedPattern))
    }

    @Test fun responseDisplayFractionIsBoundedAndHandlesEmptyData() {
        assertEquals(0f, neonCompletionFraction(0, 0), 0f)
        assertEquals(0f, neonCompletionFraction(-1, 10), 0f)
        assertEquals(.25f, neonCompletionFraction(3, 12), .0001f)
        assertEquals(1f, neonCompletionFraction(12, 12), 0f)
        assertEquals(1f, neonCompletionFraction(15, 12), 0f)
        assertEquals(0f, neonCompletionFraction(4, -1), 0f)
    }

    @Test fun onlyActiveUserDetailRoutesUseTransparentHeader() {
        val expected = Theme2Routes.assessmentRoutes + setOf(4, 5, 11, 16, Theme2Routes.TESTS,Theme2Routes.REPORT_COMPARE)
        val allKnown = (0..20).toSet() + Theme2Routes.presentationOnly
        assertEquals(expected, allKnown.filter(Theme2Routes::usesTransparentHeader).toSet())
        assertFalse(Theme2Routes.usesTransparentHeader(0))
        assertFalse(Theme2Routes.usesTransparentHeader(7))
        assertFalse(Theme2Routes.usesTransparentHeader(-1))
        assertFalse(Theme2Routes.usesTransparentHeader(Theme2Routes.REPORT_TEST))
        assertTrue(Theme2Routes.assessmentRoutes.all(Theme2Routes::hideBottom))
        assertTrue(Theme2Routes.primary.none(Theme2Routes::hideBottom))
    }

    @Test fun professionalReportRequiresConfirmedOffPolicyOrEarnedReward() {
        assertFalse(assessmentReportCanOpen(true, false, false, false))
        assertFalse(assessmentReportCanOpen(true, false, true, true))
        assertTrue(assessmentReportCanOpen(true, false, true, false))
        assertTrue(assessmentReportCanOpen(true, true, false, true))
        assertTrue(assessmentReportCanOpen(true, true, true, true))
        // Leaving the professional tab closes the grant even if a reward was previously earned.
        assertFalse(assessmentReportCanOpen(false, true, true, true))
        // A new visit to the same report does not inherit its previous reward.
        assertFalse(assessmentReportCanOpen(true, false, true, true))
        // Admin OFF applies to every new visit without a reward.
        assertTrue(assessmentReportCanOpen(true, false, true, false))
        // A stale/unconfirmed OFF setting cannot bypass the access gate.
        assertFalse(assessmentReportCanOpen(true, false, false, false))
    }

    @Test fun previewAndDebugUseOnlyTheTestRewardedUnit() {
        val real = "configured-production-unit"
        val test = "ca-app-pub-3940256099942544/5224354917"
        assertEquals(test, assessmentReportAdUnitId(true, false, real))
        assertEquals(test, assessmentReportAdUnitId(false, true, real))
        assertEquals(test, assessmentReportAdUnitId(true, true, real))
        assertEquals(real, assessmentReportAdUnitId(false, false, real))
    }

    @Test fun archiveCreatesTwoSeparateCardsAndKeepsDistinctRetakes() {
        fun record(id: String, time: Long, preview: Boolean = false, sample: Boolean = false) =
            ArchivedAssessmentReport(id, 114, "NBTI", "nbti", time, 2, 2, preview, sample,
                "일반", "general", "전문", "professional", emptyList(), "참고")
        val first = record("first", 10L)
        val second = record("second", 20L)
        val cards = assessmentArchiveCards(listOf(first, second))
        assertEquals(listOf("second:GENERAL", "second:PROFESSIONAL", "first:GENERAL", "first:PROFESSIONAL"),
            cards.map { it.key })
        assertEquals(4, cards.map { it.key }.distinct().size)
        assertTrue(assessmentArchiveCanPersist(first))
        assertFalse(assessmentArchiveCanPersist(record("preview", 30L, preview = true)))
        assertFalse(assessmentArchiveCanPersist(record("sample", 40L, sample = true)))
        assertTrue(assessmentArchiveCanPersist(first.copy(route = 118)))
        assertTrue(assessmentArchiveCanPersist(first.copy(route = 135)))
        assertFalse(assessmentArchiveCanPersist(first.copy(answered = 1)))
        assertTrue(assessmentArchiveCanPersist(first.copy(route = 118, answered = 1)))
        assertFalse(assessmentArchiveCanPersist(first.copy(route = 118, answered = 0)))
        assertFalse(assessmentArchiveCanPersist(first.copy(route = 117)))
    }

    @Test fun realAdditionalAssessmentReportsPersistAndCountInArchiveProgress() {
        val route = Theme2Routes.draftRoutes.first()
        val total = requireNotNull(DraftAssessmentBank.byRoute(route)).questions.size
        val report = ArchivedAssessmentReport(
            "draft-real", route, "추가 검사", "mood", 1L, total - 1, total,
            false, false, "일반", "g", "전문", "p", emptyList(), "참고"
        )
        assertTrue(assessmentArchiveCanPersist(report))
        val progress = assessmentArchiveProgress(AssessmentVisibility.defaults, listOf(report))
        assertEquals(1, progress.completed)
        assertEquals(1, progress.testCompleted)
    }

    @Test fun retakeGateDependsOnCompletedRealOrDraftAttemptAndCurrentGrant() {
        val real = ArchivedAssessmentReport("r", Theme2Routes.NBTI_TEST, "NBTI", "nbti", 1L,
            2, 2, false, false, "일반", "g", "전문", "p", emptyList(), "참고")
        val preview = real.copy(id = "d", route = 118, preview = true)
        val realDraft = real.copy(id = "draft-real", route = 118)
        assertTrue(assessmentArchiveCanPersist(realDraft))
        assertTrue(assessmentHasCompletedBefore(listOf(realDraft), 118))
        assertFalse(assessmentHasCompletedBefore(emptyList(), Theme2Routes.NBTI_TEST))
        assertFalse(assessmentHasCompletedBefore(listOf(real.copy(sample = true)), Theme2Routes.NBTI_TEST))
        assertFalse(assessmentHasCompletedBefore(listOf(real.copy(answered = 1)), Theme2Routes.NBTI_TEST))
        assertTrue(assessmentHasCompletedBefore(listOf(real), Theme2Routes.NBTI_TEST))
        assertFalse(assessmentHasCompletedBefore(listOf(real), Theme2Routes.ADHD_TEST))
        assertTrue(assessmentHasCompletedBefore(listOf(preview), 118))
        assertFalse(assessmentHasCompletedBefore(listOf(preview.copy(sample = true)), 118))
        assertFalse(assessmentRetakeNeedsGate(false, false))
        assertTrue(assessmentRetakeNeedsGate(true, false))
        assertFalse(assessmentRetakeNeedsGate(true, true))
    }

    @Test fun archiveProgressUsesExactlyVisibleCatalogRoutesOnce() {
        val real = ArchivedAssessmentReport("first", Theme2Routes.NBTI_TEST, "NBTI", "nbti", 1L,
            4, 4, false, false, "일반", "g", "전문", "p", emptyList(), "참고")
        val retake = real.copy(id = "second", createdAt = 2L)
        val hidden = real.copy(id = "hidden", route = Theme2Routes.ADHD_TEST)
        val sample = real.copy(id = "sample", route = Theme2Routes.PSYCHOPATHY_TEST, sample = true)
        val incomplete = real.copy(id = "incomplete", route = Theme2Routes.PSYCHOPATHY_TEST, answered = 2)
        val preview = real.copy(id = "draft", route = 118, preview = true)
        val records = listOf(real, real, retake, hidden, sample, incomplete, preview)
        val visibility = AssessmentVisibility(setOf(114, 116, 118, 122), emptyList())
        val progress = assessmentArchiveProgress(visibility, records)
        assertEquals(4, progress.total)
        assertEquals(1, progress.completed)
        assertEquals(3, progress.remaining)
        assertEquals(2, progress.draftCount)
        assertEquals(8L, progress.answers)
        assertEquals(1, progress.retakes)
        assertEquals(.25f, progress.fraction, .0001f)
        assertEquals(listOf("성격과 관계", "마음 건강", "심리 특성과 대처"), progress.categories.map { it.title })
        assertEquals(listOf(2, 1, 1), progress.categories.map { it.total })
        assertEquals(listOf(1, 0, 0), progress.categories.map { it.completed })
        val all = assessmentArchiveProgress(AssessmentVisibility.defaults, records)
        assertEquals(21, all.total)
        assertEquals(5, all.categories.size)
        assertEquals(2, all.completed)
        assertEquals(18, all.draftCount)
        assertEquals(21, all.categories.sumOf { it.total })
        val empty = assessmentArchiveProgress(AssessmentVisibility.empty, records)
        assertEquals(0, empty.total)
        assertEquals(0, empty.completed)
        assertEquals(0L, empty.answers)
        assertEquals(0, empty.retakes)
        assertEquals(0f, empty.fraction, 0f)
        assertTrue(empty.categories.isEmpty())
    }

    @Test fun normalDebugUserCanCompleteEveryVisibleTestForDashboardWithoutCountingSamples() {
        assertTrue(DraftAssessmentBank.canPreviewSample(false, true))
        assertFalse(DraftAssessmentBank.canPreviewSample(false, false))
        val records = Theme2Routes.assessmentRoutes.map { route ->
            val draft = route in Theme2Routes.draftRoutes
            val total = if (draft) requireNotNull(DraftAssessmentBank.byRoute(route)).questions.size else 4
            ArchivedAssessmentReport("test-$route", route, "검사", "test", 1L,
                total, total, draft, false, "일반", "g", "전문", "p", emptyList(), "참고")
        }
        val draftRecord = records.first { it.preview }
        val sample = draftRecord.copy(id = "sample", sample = true)
        val retake = draftRecord.copy(id = "retake", answered = 0)
        val invalid = draftRecord.copy(id = "invalid", total = 0, answered = 0)
        assertTrue(assessmentArchiveTestCompletion(retake)) // Manually finished with skipped answers.
        assertFalse(assessmentArchiveTestCompletion(sample))
        assertFalse(assessmentArchiveTestCompletion(invalid))
        assertFalse(assessmentArchiveCanPersist(draftRecord))
        val debug = assessmentArchiveProgress(AssessmentVisibility.defaults,
            records + listOf(sample, retake, invalid, draftRecord), includeTestCompletions = true)
        assertEquals(21, debug.total)
        assertEquals(21, debug.completed)
        assertEquals(18, debug.testCompleted)
        assertTrue(debug.testMode)
        assertEquals(1, debug.retakes)
        assertEquals(1f, debug.fraction, 0f)
        assertEquals(21, debug.categories.sumOf { it.completed })
        val release = assessmentArchiveProgress(AssessmentVisibility.defaults, records)
        assertEquals(3, release.completed)
        assertEquals(0, release.testCompleted)
        assertFalse(release.testMode)
        val onlyDraft = AssessmentVisibility(setOf(draftRecord.route), listOf(draftRecord.route))
        val sampleOnly = assessmentArchiveProgress(onlyDraft, listOf(sample), includeTestCompletions = true)
        assertEquals(0, sampleOnly.completed)
        val hidden = assessmentArchiveProgress(AssessmentVisibility.empty, records, includeTestCompletions = true)
        assertEquals(0, hidden.completed)
    }

    @Test fun everyAssessmentHasAnIntroHeadlineDescriptionAndFourInformationCards() {
        val specs = AssessmentIntroCatalog.entries
        assertEquals(Theme2Routes.assessmentRoutes, specs.keys)
        assertEquals(21, specs.size)
        assertEquals(21, specs.values.map { it.headline }.distinct().size)
        specs.forEach { (route, spec) ->
            assertTrue("headline $route", spec.headline.isNotBlank())
            assertTrue("name $route", spec.name.isNotBlank())
            assertTrue("description $route", spec.description.isNotBlank())
            assertEquals("four topic cards $route", 4, spec.features.size)
            assertEquals(4, spec.features.map { it.label }.distinct().size)
            assertTrue(spec.features.all { it.label.isNotBlank() && it.art.isNotBlank() })
            assertNotEquals("test", assessmentArt(route))
        }
        DraftAssessmentBank.placeholderRoutes.forEach { route ->
            assertTrue(specs.getValue(route).description.contains("임시 문항"))
            assertEquals(listOf("문항 응답", "응답 요약", "리포트"),
                specs.getValue(route).features.drop(1).map { it.label })
        }
    }


    @Test fun reportSpectrumUsesStoredSignalsInEngineDirectionAndOmitsInvalidData() {
        fun section(key:String,value:String,answered:Int=3)=ArchivedReportSection(key,answered,answered,
            commonLines=listOf("자기보고 선택 방향 · "+value))
        val report=ArchivedAssessmentReport("r",Theme2Routes.NBTI_TEST,"NBTI","nbti",1L,4,4,
            false,false,"일반","g","전문","p",
            listOf(section("JP","0.00"),section("TF","-2.00"),section("EI","2.00"),section("SN","0.25")),"참고")
        val axes=reportPreferenceAxes(report)
        assertEquals(listOf("EI","SN","TF","JP"),axes.map { it.key })
        assertEquals(0f,axes[0].position,.0001f)
        assertEquals(1f,axes[2].position,.0001f)
        assertEquals(.5f,axes[3].position,.0001f)
        assertEquals(axes[0].left,axes[0].direction)
        assertEquals(axes[2].right,axes[2].direction)
        assertEquals("두 방식 함께",axes[1].direction)
        assertEquals(listOf("EI","TF"),reportTopPreferenceAxes(axes).map { it.key })
        assertEquals(listOf("EI"),reportTopPreferenceAxes(listOf(axes[0],axes[1])).map { it.key })
        val lowEvidence=report.copy(sections=listOf(section("EI","2.00",2),section("SN","0.00",3)))
        assertEquals(listOf("SN"),reportPreferenceAxes(lowEvidence).map { it.key })
        val malformed=report.copy(sections=listOf(section("EI","NaN"),section("SN","3"),section("TF","-1",0),section("JP","bad")))
        assertTrue(reportPreferenceAxes(malformed).isEmpty())
        assertTrue(reportPreferenceAxes(report.copy(preview=true)).isEmpty())
        assertTrue(reportPreferenceAxes(report.copy(route=Theme2Routes.ADHD_TEST)).isEmpty())
    }

    @Test fun reportSignalGraphsOnlyUseValidAdhdSelfReportMeans() {
        val report=ArchivedAssessmentReport("a",Theme2Routes.ADHD_TEST,"ADHD","adhd",1L,3,3,
            false,false,"일반","g","전문","p",listOf(
                ArchivedReportSection("정리",1,1,signal=0.0),
                ArchivedReportSection("주의",1,1,signal=4.0),
                ArchivedReportSection("잘못된 값",1,1,signal=Double.NaN),
                ArchivedReportSection("범위 초과",1,1,signal=4.1),
                ArchivedReportSection("미응답",0,1,signal=2.0),
                ArchivedReportSection("없는 값",1,1)
            ),"참고")
        assertEquals(listOf(0.0,4.0),reportResponseSignals(report).map { it.mean })
        assertTrue(reportResponseSignals(report.copy(preview=true)).isEmpty())
        assertTrue(reportResponseSignals(report.copy(route=118)).isEmpty())
        assertTrue(reportResponseSignals(report.copy(route=118)).isEmpty())
        val psych = report.copy(route=Theme2Routes.PSYCHOPATHY_TEST, sections=listOf(
            ArchivedReportSection("자기중심성",2,2,signal=3.0),
            ArchivedReportSection("냉담성",2,2,signal=2.0)
        ))
        assertEquals(listOf(3.0,2.0),reportResponseSignals(psych).map { it.mean })
        assertEquals(listOf(2,2),reportResponseSignals(psych).map { it.answered })
        assertTrue(reportResponseSignals(psych.copy(preview=true)).isEmpty())
        assertEquals(5,Theme2Routes.testCategoryRoutes.map { categoryVector(it.first).accent }.distinct().size)
    }

    @Test fun oneStageBehaviorDomainsRemainIndependentInProfessionalVisuals() {
        assertTrue(reportOneStageDomainsAreIndependent(Theme2Routes.ADHD_TEST))
        assertTrue(reportOneStageDomainsAreIndependent(Theme2Routes.PSYCHOPATHY_TEST))
        assertFalse(reportOneStageDomainsAreIndependent(Theme2Routes.NBTI_TEST))
        assertFalse(reportOneStageDomainsAreIndependent(118))
    }

    @Test fun weightedMeanHelperWeightsAnswersForComparableSignals() {
        val signals = listOf(
            ReportResponseSignal("Metric A", 4.0, 7),
            ReportResponseSignal("Metric B", 0.0, 7),
            ReportResponseSignal("Metric C", 0.0, 7),
            ReportResponseSignal("Metric D", 0.0, 6)
        )
        assertEquals(28.0 / 27.0, requireNotNull(reportResponseWeightedMean(signals)), .0001)
        assertNotEquals(signals.map { it.mean }.average(),
            requireNotNull(reportResponseWeightedMean(signals)), .0001)
        assertNull(reportResponseWeightedMean(emptyList()))
    }

    @Test fun nbtiBalancedAxesAreNotForcedIntoATypeLetter() {
        val questions = listOf("EI", "SN", "TF", "JP").flatMapIndexed { index, axis ->
            (1..3).map { repeat ->
                OneStageQuestion("BAL-$axis-$repeat", axis, "상황을 어떻게 선택하나요?", listOf(
                    OneStageChoice("A", "상황에 맞게 선택한다.", if (index == 0 || index == 3) 0 else 2),
                    OneStageChoice("B", "반대 방식을 선택한다.", if (index == 0 || index == 3) 0 else -2)
                ))
            }
        }
        val result = OneStageScoring.analyze(OneStageTestId.NBTI, questions, List(questions.size) { 0 })
        assertTrue(result.generalText.contains("뚜렷한 선호 축 · ?ST?"))
        assertTrue(result.generalText.contains("EI·JP 축은 평균 선호가 중앙에 가까워"))
        assertFalse(result.generalText.contains("대표 유형 ·"))
        assertTrue(result.professionalText.contains("뚜렷한 선호 축 조합 · ?ST?"))
        assertFalse(result.professionalText.contains("친절한 관찰자"))
    }

    @Test fun oneStageChoicesMatchTheirQuestionScenarios() {
        val adhd = OneStageQuestionBank.questions(OneStageTestId.ADHD)
            .single { it.id == "ADHD-13" }
        assertTrue(adhd.prompt.contains("대화"))
        assertTrue(adhd.choices.all { it.text.contains("말") || it.text.contains("대화") || it.text.contains("기다") })
        assertEquals(setOf(0, 1, 2, 3, 4), adhd.choices.map { it.signal }.toSet())

        val reward = OneStageQuestionBank.questions(OneStageTestId.PSYCHOPATHY)
            .single { it.id == "PSY-08" }
        assertTrue(reward.prompt.contains("보상"))
        assertTrue(reward.choices.all { it.text.contains("보상") || it.text.contains("상대") || it.text.contains("부담") })
        assertEquals(setOf(0, 1, 2, 3, 4), reward.choices.map { it.signal }.toSet())

        val plan = OneStageQuestionBank.questions(OneStageTestId.PSYCHOPATHY)
            .single { it.id == "PSY-22" }
        assertTrue(plan.prompt.contains("실행"))
        assertTrue(plan.choices.all { it.text.contains("실행") || it.text.contains("계획") || it.text.contains("확인") || it.text.contains("영향") })
        assertEquals(setOf(0, 1, 2, 3, 4), plan.choices.map { it.signal }.toSet())
    }

    @Test fun draftReportIndicesNeverMixDifferentMetricOrMeaningGroups() {
        fun section(title:String,metric:String,meaning:String,mean:Double,count:Int) =
            ArchivedReportSection(title, count, count,
                generalLines=listOf("점수화 가능한 응답 ${count}개 · 평균 ${mean}/4"),
                commonLines=listOf("$metric · $meaning"), signal=mean)
        val report=ArchivedAssessmentReport("s",124,"스트레스","stress",1L,8,8,false,false,
            "일반","g","전문","p",listOf(
                section("업무","빈도","경험 빈도·불편 신호",3.0,3),
                section("관계","빈도","경험 빈도·불편 신호",1.0,1),
                section("회복","빈도","심리적 자원·기술",4.0,4),
                section("환경","영향","경험 빈도·불편 신호",2.0,2)
            ),"참고")
        val groups=reportDraftIndexGroups(report)
        assertEquals(3,groups.size)
        val stress=groups.single { it.metric=="빈도" && it.meaning=="경험 빈도·불편 신호" }
        assertEquals("스트레스 · 빈도",stress.title)
        assertEquals(2.5,stress.mean,.0001)
        assertEquals(listOf("업무", "관계"), stress.signals.map { it.title })
        assertEquals(listOf(3.0, 1.0), stress.signals.map { it.mean })
        assertEquals(listOf(3, 1), stress.signals.map { it.answered })
        val resource=groups.single { it.meaning=="심리적 자원·기술" }
        assertEquals("스트레스 자원 지수",resource.title)
        assertEquals(4.0,resource.mean,.0001)
        assertTrue(reportDraftIndexGroups(report.copy(preview=true)).isEmpty())
        assertTrue(reportDraftIndexGroups(report.copy(route=Theme2Routes.ADHD_TEST)).isEmpty())
    }


    @Test fun overviewMeanTilesDoNotRepeatInSectionCardsButPreviewsKeepMeters() {
        fun section(title: String, mean: Double, count: Int) = ArchivedReportSection(
            title = title,
            answered = count,
            total = count,
            generalLines = listOf("점수화 가능한 응답 ${count}개 · 평균 ${mean}/4"),
            commonLines = listOf("경험 빈도 · 불편 신호"),
            signal = mean
        )
        val threeAxisReport = ArchivedAssessmentReport(
            id = "mean-overview-three",
            route = 124,
            title = "스트레스",
            art = "stress",
            createdAt = 1L,
            answered = 9,
            total = 9,
            preview = false,
            sample = false,
            generalHeading = "일반",
            generalText = "일반 본문",
            professionalHeading = "전문",
            professionalText = "전문 본문",
            sections = listOf(section("업무", 3.0, 3), section("관계", 1.0, 3), section("회복", 2.0, 3)),
            disclaimer = "안내"
        )
        val work = threeAxisReport.sections.first()
        assertFalse(reportShouldShowSectionSignalMeter(threeAxisReport, work, professional = false))
        assertFalse(reportShouldShowSectionSignalMeter(threeAxisReport, work, professional = true))
        assertTrue(reportShouldShowSectionSignalMeter(threeAxisReport.copy(preview = true), work, professional = true))

        val twoAxisReport = threeAxisReport.copy(
            id = "mean-overview-two",
            answered = 6,
            total = 6,
            sections = listOf(section("업무", 3.0, 3), section("관계", 1.0, 3))
        )
        assertFalse(reportShouldShowSectionSignalMeter(twoAxisReport, twoAxisReport.sections.first(), professional = false))
        assertTrue(reportShouldShowSectionSignalMeter(twoAxisReport, twoAxisReport.sections.first(), professional = true))

        val adhd = threeAxisReport.copy(
            route = Theme2Routes.ADHD_TEST,
            sections = listOf(section("주의", 2.0, 3), section("실행", 3.0, 3))
        )
        assertFalse(reportShouldShowSectionSignalMeter(adhd, adhd.sections.first(), professional = false))
        assertFalse(reportShouldShowSectionSignalMeter(adhd, adhd.sections.first(), professional = true))
    }

    @Test fun archivedOrdinalOverviewOwnsMedianMeterWithoutRepeatingInDetailCard() {
        val section = ArchivedReportSection(
            title = "수면 리듬과 환경",
            answered = 4,
            total = 5,
            signal = 2.5,
            ordinalSignal = 2
        )
        val record = ArchivedAssessmentReport(
            id = "ordinal-overview",
            route = 126,
            title = "수면 패턴",
            art = "mood",
            createdAt = 1L,
            answered = 4,
            total = 5,
            preview = false,
            sample = false,
            generalHeading = "일반",
            generalText = "일반 본문",
            professionalHeading = "전문",
            professionalText = "전문 본문",
            sections = listOf(section),
            disclaimer = "안내"
        )

        assertTrue(reportOrdinalSignals(record).isNotEmpty())
        assertFalse(reportShouldShowOrdinalMeterInSection(record, section))
        assertTrue(reportShouldShowOrdinalMeterInSection(record.copy(preview = true), section))
    }

    @Test fun ordinalCompositeRoutesNeverRenderStoredMeanSignalsInArchivedSections() {
        listOf(120, 121, 123, 125, 126, 127, 128, 129, 130, Theme2Routes.BPD_TEST).forEach { route ->
            val record = ArchivedAssessmentReport(
                id = "ordinal-$route",
                route = route,
                title = "ordinal report",
                art = "bpd",
                createdAt = 1L,
                answered = 5,
                total = 5,
                preview = false,
                sample = false,
                generalHeading = "general",
                generalText = "general",
                professionalHeading = "professional",
                professionalText = "professional",
                sections = emptyList(),
                disclaimer = "notice"
            )
            val legacySection = ArchivedReportSection(
                title = "ordinal facet",
                answered = 5,
                total = 5,
                signal = 3.5,
                ordinalSignal = 3
            )
            assertNull("route=$route must not expose a stored arithmetic mean",
                reportSectionSignal(record, legacySection))
            assertEquals("route=$route must expose the stored ordinal median",
                3, reportOrdinalSectionSignal(record, legacySection))
            val ordinalRecord = record.copy(sections = listOf(legacySection))
            assertEquals(3, reportOrdinalSignals(ordinalRecord).single().median)
        }
    }

    @Test fun everyDraftReportGraphPreservesScoredDomainMetricMeaningAndWeightedMean() {
        fun meaningLabel(domain: DraftDomainResult) = when (domain.meaning) {
            DraftSignalMeaning.SYMPTOM_EXPERIENCE -> "증상 경험·생활 영향"
            DraftSignalMeaning.PERSONAL_RESOURCE -> "심리적 자원·기술"
            DraftSignalMeaning.PATTERN_ENDORSEMENT ->
                if (domain.metric == EvidenceMetric.AGREEMENT) "경험 패턴 동의" else "변화 양상"
            DraftSignalMeaning.CONTEXT_ONLY -> "맥락 정보"
            DraftSignalMeaning.SAFETY_CHECK -> "별도 안전 확인"
        }
        DraftAssessmentBank.publicRoutes
            .filterNot { it in setOf(118, 119, 120, 121, 123, 125, 126, 127, 128, 129, 130, Theme2Routes.BPD_TEST) }
            .forEach { route ->
            val assessment = DraftAssessmentBank.byRoute(route)!!
            val answers = MutableList(assessment.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
            assessment.questions.forEachIndexed { index, question ->
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                if (rule.meaning == DraftSignalMeaning.SAFETY_CHECK) return@forEachIndexed
                val options = DraftAssessmentEngine.optionsFor(assessment, question)
                val selected = if (rule.meaning == DraftSignalMeaning.CONTEXT_ONLY) {
                    0
                } else {
                    options.indexOfFirst { it.score == 3 }.also {
                        assertTrue("${assessment.title} / ${question.id} needs a score-3 option", it >= 0)
                    }
                }
                answers[index] = DraftAssessmentEngine.encodeSelection(assessment, question, setOf(selected))
            }
            val result = DraftAssessmentEngine.analyze(assessment, answers)
            val sections = result.domains.map { domain ->
                val metric = draftMetricDisplayLabel(domain)
                val meaning = meaningLabel(domain)
                ArchivedReportSection(
                    title = "${domain.domain} · $metric",
                    answered = domain.answered,
                    total = domain.total,
                    generalLines = listOfNotNull(
                        domain.meanScore?.let {
                            "점수화 가능한 응답 ${domain.scoredCount}개 · 평균 ${it}/4"
                        },
                        "응답 문항 · ${domain.answered}/${domain.total}"
                    ),
                    commonLines = listOf("$metric · $meaning"),
                    signal = domain.meanScore,
                    ordinalSignal = if (route in setOf(118, 119, 120, 121, 123, 125, 126, 127, 128, 129, 130, Theme2Routes.BPD_TEST))
                        ordinalDraftDomainMedian(domain) else null
                )
            }
            val record = ArchivedAssessmentReport(
                "graph-$route", route, result.title, "graph-$route", 1L,
                result.total, result.answered, false, false,
                "일반", result.generalText, "전문", result.professionalText,
                sections, result.disclaimer
            )
            val groups = reportDraftIndexGroups(record)
            val scoredDomains = result.domains.filter { it.meanScore != null }
            val expectedSignals = if (route in setOf(118, 119, 120, 121, 123, 125, 126, 127, 128, 129, 130, Theme2Routes.BPD_TEST)) {
                // These routes use composite ordinal categories, so mean-based graph signals are suppressed.
                emptyList()
            } else scoredDomains.map {
                Triple(it.domain, draftMetricDisplayLabel(it), meaningLabel(it))
            }
            val actualSignals = groups.flatMap { group ->
                group.signals.map { Triple(it.title, group.metric, group.meaning) }
            }
            assertEquals("${assessment.title} graph signals", expectedSignals.toSet(), actualSignals.toSet())
            assertEquals("${assessment.title} graph signal count", expectedSignals.size, actualSignals.size)

            groups.forEach { group ->
                val domains = group.signals.map { signal ->
                    scoredDomains.single {
                        it.domain == signal.title &&
                            draftMetricDisplayLabel(it) == group.metric &&
                            meaningLabel(it) == group.meaning
                    }
                }
                val totalWeight = domains.sumOf { it.scoredCount }
                val expectedMean = domains.sumOf { it.meanScore!! * it.scoredCount } / totalWeight
                assertEquals("${assessment.title} / ${group.title} weighted mean", expectedMean, group.mean, .0001)
                group.signals.forEachIndexed { index, signal ->
                    assertEquals("${assessment.title} / ${signal.title} scored weight",
                        domains[index].scoredCount, signal.answered)
                    assertEquals("${assessment.title} / ${signal.title} score",
                        domains[index].meanScore!!, signal.mean, .0001)
                }
            }
        }
    }

    @Test fun ocdAndAlcoholGraphsKeepDifferentMetricsSeparateAndExcludeContextFromWeights() {
        data class BuiltReport(
            val result: DraftAssessmentResult,
            val record: ArchivedAssessmentReport
        )
        fun meaningLabel(domain: DraftDomainResult) = when (domain.meaning) {
            DraftSignalMeaning.SYMPTOM_EXPERIENCE -> "증상 경험·생활 영향"
            DraftSignalMeaning.PERSONAL_RESOURCE -> "심리적 자원·기술"
            DraftSignalMeaning.PATTERN_ENDORSEMENT ->
                if (domain.metric == EvidenceMetric.AGREEMENT) "경험 패턴 동의" else "변화 양상"
            DraftSignalMeaning.CONTEXT_ONLY -> "맥락 정보"
            DraftSignalMeaning.SAFETY_CHECK -> "별도 안전 확인"
        }
        fun buildReport(route: Int): BuiltReport {
            val assessment = DraftAssessmentBank.byRoute(route)!!
            val answers = MutableList(assessment.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
            assessment.questions.forEachIndexed { index, question ->
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                if (rule.meaning == DraftSignalMeaning.SAFETY_CHECK) return@forEachIndexed
                val options = DraftAssessmentEngine.optionsFor(assessment, question)
                val selected = when (rule.meaning) {
                    DraftSignalMeaning.CONTEXT_ONLY -> setOf(0)
                    else -> setOf(options.indexOfFirst { it.score == 3 }.also {
                        assertTrue("${question.id} must have a scored option", it >= 0)
                    })
                }
                answers[index] = DraftAssessmentEngine.encodeSelection(assessment, question, selected)
            }
            val result = DraftAssessmentEngine.analyze(assessment, answers)
            val sections = result.domains.map { domain ->
                val metric = draftMetricDisplayLabel(domain)
                val meaning = meaningLabel(domain)
                ArchivedReportSection(
                    title = "${domain.domain} · $metric",
                    answered = domain.answered,
                    total = domain.total,
                    generalLines = listOfNotNull(
                        domain.meanScore?.let {
                            "점수화 가능한 응답 ${domain.scoredCount}개 · 평균 ${it}/4"
                        },
                        "응답 문항 · ${domain.answered}/${domain.total}"
                    ),
                    commonLines = listOf("$metric · $meaning"),
                    signal = domain.meanScore,
                    ordinalSignal = if (route in setOf(118, 119, 120, 121, 123, 125, 126, 127, 128, 129, 130, Theme2Routes.BPD_TEST))
                        ordinalDraftDomainMedian(domain) else null
                )
            }
            val record = ArchivedAssessmentReport(
                "draft-$route", route, result.title, "draft-$route", 1L,
                result.total, result.answered, false, false,
                "일반", result.generalText, "전문", result.professionalText,
                sections, result.disclaimer
            )
            return BuiltReport(result, record)
        }

        val ocd = buildReport(120)
        assertTrue("OCD ordinal impact profile must not be averaged into an interval index",
            reportDraftIndexGroups(ocd.record).isEmpty())
        assertTrue(reportOrdinalSignals(ocd.record).isNotEmpty())
        assertTrue(ocd.result.domains.filter {
            it.meanScore != null && it.metric == EvidenceMetric.IMPACT
        }.all { ordinalDraftDomainMedian(it) != null })

        val alcohol = buildReport(127)
        assertTrue("alcohol ordinal frequency profile must not be averaged into an interval index",
            reportDraftIndexGroups(alcohol.record).isEmpty())
        assertTrue(reportOrdinalSignals(alcohol.record).isNotEmpty())
        val occurrenceDomains = alcohol.result.domains.filter { domain ->
            domain.evidence.any { it.questionId == "ALC-11" || it.questionId == "ALC-20" }
        }
        assertTrue(occurrenceDomains.isNotEmpty())
        assertTrue(occurrenceDomains.all { it.metric == EvidenceMetric.OCCURRENCE_COUNT })
        assertTrue("same-scale monthly frequency domains retain ordinal medians",
            alcohol.result.domains.filter {
                it.domain in setOf("음주 빈도와 양상", "음주 동기와 상황", "조절 경험과 반복 패턴") &&
                    it.metric == EvidenceMetric.FREQUENCY &&
                    it.meaning == DraftSignalMeaning.SYMPTOM_EXPERIENCE
            }.all { ordinalDraftDomainMedian(it) != null })

        val eating = buildReport(128)
        assertTrue("eating ordinal frequency profile must not be averaged into an interval index",
            reportDraftIndexGroups(eating.record).isEmpty())
        assertTrue(reportOrdinalSignals(eating.record).isNotEmpty())

    }

    @Test fun autismDevelopmentalContextAndFunctionalImpactRemainSeparateGraphGroups() {
        fun section(title: String, metric: String, meaning: String, mean: Double, count: Int) =
            ArchivedReportSection(
                title, count, count,
                generalLines = listOf("점수화 가능한 응답 ${count}개 · 평균 ${mean}/4"),
                commonLines = listOf("${metric} · ${meaning}"),
                signal = mean
            )
        val report = ArchivedAssessmentReport(
            "autism", Theme2Routes.AUTISM_TEST, "자폐 스펙트럼 특성", "autism", 1L, 10, 10,
            false, false, "일반", "general", "전문", "professional",
            listOf(
                section("사회적 의사소통", "동의", "특성 패턴", 1.0, 4),
                section("관심의 집중과 반복", "동의", "특성 패턴", 3.0, 4),
                section("발달 시기와 생활 영향", "동의", "특성 패턴", 4.0, 2),
                section("생활 기능 영향", "불편·생활 영향", "경험·생활 영향", 3.0, 3)
            ),
            "참고"
        )

        val groups = reportDraftIndexGroups(report)
        assertEquals(3, groups.size)
        val traits = groups.single { it.title.endsWith("패턴 지수") }
        assertEquals(2.0, traits.mean, .0001)
        assertEquals(listOf("사회적 의사소통", "관심의 집중과 반복"), traits.signals.map { it.title })

        val developmental = groups.single { it.title.endsWith("발달 맥락") }
        assertEquals(4.0, developmental.mean, .0001)
        assertEquals(listOf("발달 시기와 생활 영향"), developmental.signals.map { it.title })

        val functional = groups.single { it.title.endsWith("생활 기능 영향") }
        assertEquals(3.0, functional.mean, .0001)
        assertEquals(listOf("생활 기능 영향"), functional.signals.map { it.title })
    }

    @Test fun attachmentAnxietyAndIntimacyAvoidanceRemainSeparateGraphAxes() {
        fun section(title: String, mean: Double, count: Int) =
            ArchivedReportSection(
                title, count, count,
                generalLines = listOf("점수화 가능한 응답 ${count}개 · 평균 ${mean}/4"),
                commonLines = listOf("동의 · 경험 패턴 동의"),
                signal = mean
            )
        val report = ArchivedAssessmentReport(
            "attachment", 122, "애착 패턴 체크", "bpd", 1L, 16, 16,
            false, false, "일반", "general", "전문", "professional",
            listOf(
                section("관계 불안 · 동의", 3.5, 8),
                section("친밀감 회피 · 동의", 1.0, 8)
            ),
            "관계 경험은 상대와 관계의 맥락에 따라 달라질 수 있습니다."
        )
        val groups = reportDraftIndexGroups(report)
        assertEquals(2, groups.size)
        assertEquals(
            setOf("애착 패턴 체크 · 관계 불안", "애착 패턴 체크 · 친밀감 회피"),
            groups.map { it.title }.toSet()
        )
        assertTrue(groups.all { it.signals.size == 1 })
        assertEquals(3.5, groups.single { it.signals.single().title == "관계 불안" }.mean, .0001)
        assertEquals(1.0, groups.single { it.signals.single().title == "친밀감 회피" }.mean, .0001)
    }

    @Test fun bipolarGraphKeepsAnnualMonthlyAndObserverCountsAsDistinctLabeledGroups() {
        fun section(title: String, metric: String, mean: Double, count: Int) =
            ArchivedReportSection(
                title, count, count,
                generalLines = listOf("점수화 가능한 응답 ${count}개 · 평균 ${mean}/4"),
                commonLines = listOf("${metric} · 변화 양상"),
                signal = mean
            )
        val report = ArchivedAssessmentReport(
            "bipolar", 131, "양극성 기분 변화 체크", "adhd", 1L, 24, 24,
            false, false, "일반", "general", "전문", "professional",
            listOf(
                section("기분 변화 · 발생 횟수", "발생 횟수", 3.0, 4),
                section("생각 변화 · 발생 횟수", "발생 횟수", 2.5, 4),
                section("기분 변화 · 경험 빈도", "경험 빈도", 1.0, 2),
                section("생각 변화 · 경험 빈도", "경험 빈도", 1.5, 2),
                section("주변 관찰 · 주변 관찰 횟수", "주변 관찰 횟수", 2.0, 1)
            ),
            "기분 변화의 시기와 주변 관찰은 서로 다른 정보입니다."
        )
        val groups = reportDraftIndexGroups(report)
        assertEquals(3, groups.size)
        assertEquals(
            setOf(
                "양극성 기분 변화 체크 · 발생 횟수",
                "양극성 기분 변화 체크 · 경험 빈도",
                "양극성 기분 변화 체크 · 주변 관찰 횟수"
            ),
            groups.map { it.title }.toSet()
        )
        assertEquals(2, groups.single { it.metric == "발생 횟수" }.signals.size)
        assertEquals(2, groups.single { it.metric == "경험 빈도" }.signals.size)
        assertEquals(1, groups.single { it.metric == "주변 관찰 횟수" }.signals.size)
    }
    @Test fun knownRoutesUseTheSameNeonPresentation() {
        assertTrue((0..20).all(Theme2Routes::usesNeon))
        assertTrue(Theme2Routes.presentationOnly.all(Theme2Routes::usesNeon))
        assertEquals(NeonAssessmentDesign.background, Theme2Design.palette.background)
        assertEquals(NeonAssessmentDesign.ink, Theme2Design.palette.ink)
        assertEquals(NeonAssessmentDesign.surface, Theme2Design.palette.surface)
    }
    @Test fun radarContrastRequiresEnoughEvidenceAndAUniqueClearDifference() {
        val signals = listOf(
            ReportResponseSignal("업무", 3.5, 4),
            ReportResponseSignal("관계", 1.5, 3),
            ReportResponseSignal("회복", 2.5, 5)
        )
        val contrast = requireNotNull(reportSignalContrast(signals))
        assertEquals("업무", contrast.higherTitle)
        assertEquals(3.5, contrast.higherMean, .0001)
        assertEquals("관계", contrast.lowerTitle)
        assertEquals(1.5, contrast.lowerMean, .0001)
        assertEquals(2.0, contrast.gap, .0001)

        assertNull(reportSignalContrast(signals.take(2)))
        assertNull(reportSignalContrast(signals.map { it.copy(answered = 2) }))
        assertNull(reportSignalContrast(signals.map { it.copy(mean = when (it.title) {
            "업무" -> 3.0
            "관계" -> 2.25
            else -> 2.5
        }) }))
        assertNull(reportSignalContrast(listOf(
            ReportResponseSignal("업무", 3.5, 3),
            ReportResponseSignal("관계", 3.5, 3),
            ReportResponseSignal("회복", 1.5, 3)
        )))
        assertNull(reportSignalContrast(listOf(
            ReportResponseSignal("업무", 4.5, 3),
            ReportResponseSignal("관계", 1.0, 3),
            ReportResponseSignal("회복", 2.0, 3)
        )))
    }

    @Test fun graphContrastCaptionIsSuppressedWhenNarrativeAlreadyComparesTheSameDomains() {
        assertTrue(reportNarrativeAlreadyExplainsSignalContrast(
            "영역 간 상대 대비: 업무 영역의 평균은 관계 영역보다 높게 나타납니다.",
            "업무",
            "관계"
        ))
        assertFalse(reportNarrativeAlreadyExplainsSignalContrast(
            "업무 영역은 상대적으로 높습니다.\n\n관계 영역은 다른 양상을 보입니다.",
            "업무",
            "관계"
        ))
        assertFalse(reportNarrativeAlreadyExplainsSignalContrast(
            "업무 영역과 관계 영역의 점수는 각각 표시됩니다.",
            "업무",
            "관계"
        ))
        assertFalse(reportNarrativeAlreadyExplainsSignalContrast(
            "업무 영역과 관계 영역은 상대방의 평가를 함께 고려합니다.",
            "업무",
            "관계"
        ))
    }

}
