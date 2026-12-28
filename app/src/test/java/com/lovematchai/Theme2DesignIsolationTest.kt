package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class Theme2DesignIsolationTest {
    @Test fun themeTwoUsesItsNumberedWorldThemeSlot() {
        assertEquals("theme2", Theme2Design.ID)
        WorldThemeState.update("theme2")
        assertTrue(Theme2Design.active)
        WorldThemeState.update("forest")
        assertEquals("theme2", WorldThemeState.selectedId)
        assertTrue(Theme2Design.active)
    }

    @Test fun newLandingIdsDoNotReplaceExistingFeatureRoutes() {
        assertEquals((100..135).toSet()+Theme2Routes.REPORT_COMPARE+Theme2Routes.REPORT_TEST, Theme2Routes.presentationOnly)
        assertEquals(136,Theme2Routes.REPORT_COMPARE)
        assertEquals(137,Theme2Routes.REPORT_TEST)
        assertEquals("테스트검사", Theme2Routes.title(Theme2Routes.REPORT_TEST))
        assertTrue(Theme2Routes.usesTransparentHeader(Theme2Routes.REPORT_TEST))
        assertEquals(Theme2Routes.TESTS,Theme2Routes.parent(Theme2Routes.REPORT_TEST))
        assertFalse(Theme2Routes.REPORT_COMPARE in Theme2Routes.assessmentRoutes)
        assertEquals(11,Theme2Routes.parent(Theme2Routes.REPORT_COMPARE))
        assertEquals(11,Theme2Routes.bottomSelected(Theme2Routes.REPORT_COMPARE))
        assertTrue(Theme2Routes.hideBottom(Theme2Routes.REPORT_COMPARE))
        assertEquals((118..135).toSet(), Theme2Routes.draftRoutes)
        assertTrue(Theme2Routes.draftRoutes.all { Theme2Routes.hideBottom(it) })
        assertTrue(Theme2Routes.presentationOnly.none { it in 0..20 })
        assertEquals(Theme2Routes.SELF, Theme2Routes.parent(1))
        assertEquals(Theme2Routes.SELF, Theme2Routes.parent(Theme2Routes.INNER))
        assertEquals("assessment", themeScreenKey(1))
        assertEquals("compatibility", themeScreenKey(2))
        assertEquals("self_discovery", themeScreenKey(Theme2Routes.SELF))
        assertEquals(0, Theme2Routes.bottomSelected(9))
        assertTrue(Theme2Routes.hideBottom(1))
        assertFalse(Theme2Routes.hideBottom(0))
        assertEquals(listOf(0, Theme2Routes.TESTS, 11, 16), Theme2Routes.primary)
        assertEquals(4, Theme2Routes.primary.distinct().size)
        assertEquals(listOf(0, Theme2Routes.TESTS, 11, 16), Theme2Routes.bottomDestinations)
        assertEquals(0, Theme2Routes.bottomSelected(2, pairMode = true))
        assertEquals(Theme2Routes.TESTS, Theme2Routes.bottomSelected(Theme2Routes.TESTS))
        assertEquals(Theme2Routes.TESTS, Theme2Routes.bottomSelected(Theme2Routes.ADHD_TEST, listOf(0, Theme2Routes.TESTS)))
        assertEquals(11, Theme2Routes.bottomSelected(11))
        assertEquals(11, Theme2Routes.bottomSelected(1, listOf(11)))
        assertEquals(16, Theme2Routes.bottomSelected(4))
        assertEquals(16, Theme2Routes.parent(4))
        assertEquals(16, Theme2Routes.bottomSelected(5))
        assertEquals(16, Theme2Routes.parent(5))
        assertEquals(16, Theme2Routes.bottomSelected(16))
        assertFalse(Theme2Routes.hideBottom(4))
        assertFalse(Theme2Routes.hideBottom(5))
        assertFalse(Theme2Routes.hideBottom(16))
        assertFalse(Theme2Routes.hideBottom(Theme2Routes.TESTS))
        assertTrue(Theme2Routes.hideBottom(Theme2Routes.NBTI_TEST))
        assertEquals(0, Theme2Routes.parent(11))
        assertEquals(0, Theme2Routes.parent(Theme2Routes.TESTS))
        assertEquals(Theme2Routes.TRAINING, Theme2Routes.parent(Theme2Routes.TALK))
        assertEquals("growth", Theme2Routes.trainingMode(Theme2Routes.GROWTH))
        assertEquals(setOf("talk", "story", "growth"), Theme2Routes.modeRoutes.mapNotNull(Theme2Routes::trainingMode).toSet())
        assertEquals(Theme2Routes.presentationOnly.size, Theme2Routes.presentationOnly.map(::themeScreenKey).distinct().size)
    }

    @Test fun themeTwoNavigationDoesNotCreateCircularHistory() {
        val history = Theme2Routes.historyAfterOpen(16, 3, listOf(0, Theme2Routes.MORE, 3), false)
        assertEquals(listOf(0, Theme2Routes.MORE), history)
        assertEquals(listOf(0, Theme2Routes.SELF), Theme2Routes.historyAfterOpen(Theme2Routes.SELF, 1, listOf(0), false))
        assertTrue(Theme2Routes.historyAfterOpen(1, 0, history, true).isEmpty())
        assertEquals(listOf(0), Theme2Routes.historyAfterOpen(1, 1, listOf(0), false))
    }

    @Test fun nestedBackHandlerReturnsToPreviousPageWithoutHostNavigation() {
        val registry = Theme2BackRegistry()
        val first = Any()
        val second = Any()
        val output = mutableListOf<Int>()
        registry.register(first) { output += 1 }
        registry.register(second) { output += 2 }
        assertTrue(registry.dispatch())
        registry.remove(second)
        assertTrue(registry.dispatch())
        registry.remove(first)
        assertFalse(registry.dispatch())
        assertEquals(listOf(2, 1), output)
    }

    @Test fun corePresentationRequiresActualAnswersBeforeShowingResult() {
        assertEquals(Theme2CorePhase.LOADING, Theme2CorePhase.resolve(false, true, false, 16, 3))
        assertEquals(Theme2CorePhase.LEVELS, Theme2CorePhase.resolve(true, false, false, 0, 0))
        assertEquals(Theme2CorePhase.QUESTION, Theme2CorePhase.resolve(true, true, false, 16, 3))
        assertEquals(Theme2CorePhase.REVIEW, Theme2CorePhase.resolve(true, true, false, 16, 16))
        assertEquals(Theme2CorePhase.QUESTION, Theme2CorePhase.resolve(true, true, false, 16, 16, true))
        assertEquals(Theme2CorePhase.RESULT, Theme2CorePhase.resolve(true, false, true, 16, 16))
        assertNotEquals(Theme2CorePhase.RESULT, Theme2CorePhase.resolve(true, false, true, 16, 15))
    }

    @Test fun themeTwoPairPresentationNeverShowsInventedEvidenceScore() {
        val report = RelationshipCompatibilityReport(RelationshipContext.ROMANTIC, 75, 0, "근거 부족",
            emptyList(), emptyList(), emptyList(), "요약", "참고")
        assertNull(Theme2PairResult.from(report).score)
        val observed = RelationshipDimensionFit("trust", "신뢰", 82, 3, 8, "설명", "질문")
        val measured = report.copy(alignmentIndex = 82, observedCoveragePercent = 23,
            strongestAlignment = listOf(observed))
        assertEquals(82, Theme2PairResult.from(measured).score)
        assertEquals(23, Theme2PairResult.from(measured).coverage)
    }
}
