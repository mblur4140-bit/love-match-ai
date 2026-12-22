package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class Theme2DesignIsolationTest {
    @Test fun separateThemeIdAndPaletteDoNotChangeThemeOne() {
        val baseline = WorldThemeState.definitionFor("theme1")
        val illustrated = WorldThemeState.definitionFor("theme2")
        assertEquals("theme2", Theme2Design.ID)
        assertNotEquals(baseline.palette.primary, illustrated.palette.primary)
        assertSame(baseline, WorldThemeState.definitionFor("theme1"))
        assertEquals(Theme2Design.palette, illustrated.palette)
        assertEquals(WorldThemeState.DEFAULT_THEME_ID, "theme1")
    }

    @Test fun newLandingIdsDoNotReplaceExistingFeatureRoutes() {
        assertEquals((20..33).toSet(), Theme2Routes.presentationOnly)
        assertTrue(Theme2Routes.presentationOnly.none { it in 0..19 })
        assertEquals(Theme2Routes.SELF, Theme2Routes.parent(1))
        assertEquals(Theme2Routes.SELF, Theme2Routes.parent(Theme2Routes.INNER))
        assertEquals("assessment", themeScreenKey(1))
        assertEquals("compatibility", themeScreenKey(2))
        assertEquals("self_discovery", themeScreenKey(Theme2Routes.SELF))
        assertEquals(0, Theme2Routes.bottomSelected(9))
        assertTrue(Theme2Routes.hideBottom(1))
        assertFalse(Theme2Routes.hideBottom(0))
        assertEquals(listOf(0, 20, 25, 26, 27), Theme2Routes.primary)
        assertEquals(5, Theme2Routes.primary.distinct().size)
        assertEquals(Theme2Routes.ROMANCE, Theme2Routes.bottomSelected(2, pairMode = true))
        assertEquals(Theme2Routes.RECORDS, Theme2Routes.bottomSelected(2, listOf(Theme2Routes.RECORDS, 11)))
        assertEquals(Theme2Routes.RECORDS, Theme2Routes.parent(11))
        assertEquals(Theme2Routes.TRAINING, Theme2Routes.parent(Theme2Routes.TALK))
        assertEquals("growth", Theme2Routes.trainingMode(Theme2Routes.GROWTH))
        assertEquals(setOf("talk", "chat", "story", "growth"), Theme2Routes.modeRoutes.mapNotNull(Theme2Routes::trainingMode).toSet())
        assertEquals("training_chat", themeScreenKey(Theme2Routes.CHAT))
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
}
