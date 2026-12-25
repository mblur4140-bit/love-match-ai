// App page: 로그인·홈·검사 허브·질문·리포트·설정 디자인 계약
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class NeonAssessmentDesignTest {
    @Test fun everyAssessmentHasADistinctArtworkKey() {
        val ids = Theme2Routes.assessmentRoutes
        assertEquals(21, ids.size)
        assertEquals(21, ids.map(::assessmentArt).distinct().size)
        assertTrue(ids.all { assessmentArt(it) != "test" })
        assertTrue(ids.all { AssessmentMenuCatalog.entry(it).art == assessmentArt(it) })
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
        val expected = Theme2Routes.assessmentRoutes + setOf(4, 5, 11, 16, Theme2Routes.TESTS)
        val allKnown = (0..20).toSet() + Theme2Routes.presentationOnly
        assertEquals(expected, allKnown.filter(Theme2Routes::usesTransparentHeader).toSet())
        assertFalse(Theme2Routes.usesTransparentHeader(0))
        assertFalse(Theme2Routes.usesTransparentHeader(7))
        assertFalse(Theme2Routes.usesTransparentHeader(-1))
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
        assertFalse(assessmentArchiveCanPersist(first.copy(route = 118)))
        assertFalse(assessmentArchiveCanPersist(first.copy(answered = 1)))
    }

    @Test fun retakeGateDependsOnCompletedRealOrDraftAttemptAndCurrentGrant() {
        val real = ArchivedAssessmentReport("r", Theme2Routes.NBTI_TEST, "NBTI", "nbti", 1L,
            2, 2, false, false, "일반", "g", "전문", "p", emptyList(), "참고")
        val preview = real.copy(id = "d", route = 118, preview = true)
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
        assertTrue(DraftAssessmentBank.canPreview(false, true))
        assertFalse(DraftAssessmentBank.canPreview(false, false))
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

    @Test fun knownRoutesUseTheSameNeonPresentation() {
        assertTrue((0..20).all(Theme2Routes::usesNeon))
        assertTrue(Theme2Routes.presentationOnly.all(Theme2Routes::usesNeon))
        assertEquals(NeonAssessmentDesign.background, Theme2Design.palette.background)
        assertEquals(NeonAssessmentDesign.ink, Theme2Design.palette.ink)
        assertEquals(NeonAssessmentDesign.surface, Theme2Design.palette.surface)
    }
}
