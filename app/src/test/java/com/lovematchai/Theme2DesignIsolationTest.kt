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
        assertEquals(setOf(20, 21, 22, 23, 24), Theme2Routes.presentationOnly)
        assertTrue(Theme2Routes.presentationOnly.none { it in 0..19 })
        assertEquals(Theme2Routes.SELF, Theme2Routes.parent(1))
        assertEquals(Theme2Routes.SELF, Theme2Routes.parent(Theme2Routes.INNER))
        assertEquals("assessment", themeScreenKey(1))
        assertEquals("compatibility", themeScreenKey(2))
        assertEquals("self_discovery", themeScreenKey(Theme2Routes.SELF))
        assertEquals(Theme2Routes.POINTS, Theme2Routes.bottomSelected(9))
        assertTrue(Theme2Routes.hideBottom(1))
        assertFalse(Theme2Routes.hideBottom(0))
    }
}
