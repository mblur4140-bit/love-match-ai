package com.lovematchai.theme2

import org.junit.Assert.*
import org.junit.Test

class Theme2RoutesTest {
    @Test fun routeIdsAreUniqueAndRoundTrip() {
        val routes = Theme2Route.values()
        assertEquals(routes.size, routes.map { it.tabId }.distinct().size)
        routes.forEach { assertEquals(it, Theme2Route.fromTab(it.tabId)) }
        assertNull(Theme2Route.fromTab(-1))
    }

    @Test fun disabledRomanceRoutesAreHidden() {
        listOf(Theme2Route.ROMANCE_GARDEN, Theme2Route.DISCOVERY,
            Theme2Route.RELATIONSHIP_QUEST).forEach {
            assertFalse(it.isVisible(false, true, true))
            assertTrue(it.isVisible(true, false, false))
        }
    }

    @Test fun restrictedMenusRespectFlags() {
        assertFalse(Theme2Route.ADMIN.isVisible(true, true, false))
        assertTrue(Theme2Route.ADMIN.isVisible(false, false, true))
        assertFalse(Theme2Route.PREMIUM.isVisible(true, false, true))
        assertTrue(Theme2Route.PREMIUM.isVisible(false, true, false))
    }

    @Test fun trainingRoutesSelectTheirOwnMode() {
        assertEquals("talk", Theme2Routes.trainingMode(Theme2Routes.TALK))
        assertEquals("chat", Theme2Routes.trainingMode(Theme2Routes.CHAT))
        assertEquals("story", Theme2Routes.trainingMode(Theme2Routes.STORY))
        assertEquals("growth", Theme2Routes.trainingMode(Theme2Routes.GROWTH))
        assertNull(Theme2Routes.trainingMode(Theme2Routes.TRAINING))
    }

    @Test fun coreFeaturesRemainAvailable() {
        listOf(Theme2Route.HOME, Theme2Route.ASSESSMENT,
            Theme2Route.COMPATIBILITY, Theme2Route.REPORTS,
            Theme2Route.PROFILE, Theme2Route.TRAINING).forEach {
            assertTrue(it.isVisible(false, false, false))
        }
    }
}
