// App page: N/A — 관리자 검사 노출 정책 단위 테스트
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class AssessmentVisibilityTest {
    @Test fun defaultCatalogMatchesAll21Routes() {
        val config = AssessmentVisibility.defaults
        assertTrue(config.canSave)
        assertEquals(21, config.visible.size)
        assertEquals(listOf(114,115,118,132), config.featured)
        assertEquals(config.visible, config.categories().flatMap { it.second }.toSet())
        assertEquals(21, config.visible.map { AssessmentMenuCatalog.entry(it).route }.distinct().size)
    }
    @Test fun retiredReportNavigatorIsNotAnActiveRoute() {
        assertEquals(21, Theme2Routes.reportTestRoutes.size)
        assertEquals(Theme2Routes.assessmentRoutes.sorted(), Theme2Routes.reportTestRoutes)
        assertFalse(Theme2Routes.REPORT_TEST in Theme2Routes.assessmentRoutes)
        assertFalse(Theme2Routes.REPORT_TEST in Theme2Routes.presentationOnly)
        assertEquals(Theme2Routes.assessmentRoutes, ActiveAssessmentReports.routes)
        assertEquals(Theme2Routes.TESTS, Theme2Routes.parent(Theme2Routes.REPORT_TEST))
        assertEquals(Theme2Routes.TESTS, Theme2Routes.bottomSelected(Theme2Routes.REPORT_TEST, listOf(Theme2Routes.TESTS)))
        assertTrue(Theme2Routes.hideBottom(Theme2Routes.REPORT_TEST))
    }

    @Test fun hiddenFeaturedIsRemovedAndCanBeReplaced() {
        val changed = AssessmentVisibility.defaults.setVisible(114,false)
        assertFalse(changed.canSave)
        assertFalse(114 in changed.featured)
        assertFalse(changed.categories().any { 114 in it.second })
        assertEquals(changed, changed.toggleFeatured(114))
        val replaced = changed.toggleFeatured(130)
        assertTrue(replaced.canSave)
        assertEquals(listOf(115,118,132,130), replaced.featured)
        assertEquals(listOf(130,115,118,132), replaced.moveFeatured(130,-3).featured)
        assertEquals(replaced, replaced.toggleFeatured(116))
    }
    @Test fun allHiddenAndFewerThanFourAreSupported() {
        val empty = AssessmentVisibility.empty
        assertTrue(empty.canSave)
        assertTrue(empty.categories().isEmpty())
        val two = empty.setVisible(114,true).setVisible(135,true).toggleFeatured(135).toggleFeatured(114)
        assertTrue(two.canSave)
        assertEquals(listOf(135,114), two.featured)
        assertFalse(AssessmentVisibility(setOf(114),listOf(114,114)).canSave)
        assertFalse(AssessmentVisibility(setOf(999),listOf(999)).canSave)
    }
}
