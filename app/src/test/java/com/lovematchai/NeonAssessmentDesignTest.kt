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
        assertFalse(assessmentReportCanOpen(false, false, false))
        assertFalse(assessmentReportCanOpen(false, true, true))
        assertTrue(assessmentReportCanOpen(false, true, false))
        assertTrue(assessmentReportCanOpen(true, false, true))
        assertTrue(assessmentReportCanOpen(true, true, true))
    }

    @Test fun previewAndDebugUseOnlyTheTestRewardedUnit() {
        val real = "configured-production-unit"
        val test = "ca-app-pub-3940256099942544/5224354917"
        assertEquals(test, assessmentReportAdUnitId(true, false, real))
        assertEquals(test, assessmentReportAdUnitId(false, true, real))
        assertEquals(test, assessmentReportAdUnitId(true, true, real))
        assertEquals(real, assessmentReportAdUnitId(false, false, real))
    }

    @Test fun knownRoutesUseTheSameNeonPresentation() {
        assertTrue((0..20).all(Theme2Routes::usesNeon))
        assertTrue(Theme2Routes.presentationOnly.all(Theme2Routes::usesNeon))
        assertEquals(NeonAssessmentDesign.background, Theme2Design.palette.background)
        assertEquals(NeonAssessmentDesign.ink, Theme2Design.palette.ink)
        assertEquals(NeonAssessmentDesign.surface, Theme2Design.palette.surface)
    }
}
