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
}
