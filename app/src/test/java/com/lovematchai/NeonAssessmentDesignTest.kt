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

    @Test fun knownRoutesUseTheSameNeonPresentation() {
        assertTrue((0..20).all(Theme2Routes::usesNeon))
        assertTrue(Theme2Routes.presentationOnly.all(Theme2Routes::usesNeon))
        assertEquals(NeonAssessmentDesign.background, Theme2Design.palette.background)
        assertEquals(NeonAssessmentDesign.ink, Theme2Design.palette.ink)
        assertEquals(NeonAssessmentDesign.surface, Theme2Design.palette.surface)
    }
}
