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

    @Test fun knownRoutesUseTheSameNeonPresentation() {
        assertTrue((0..20).all(Theme2Routes::usesNeon))
        assertTrue(Theme2Routes.presentationOnly.all(Theme2Routes::usesNeon))
        assertEquals(NeonAssessmentDesign.background, Theme2Design.palette.background)
        assertEquals(NeonAssessmentDesign.ink, Theme2Design.palette.ink)
        assertEquals(NeonAssessmentDesign.surface, Theme2Design.palette.surface)
    }
}
