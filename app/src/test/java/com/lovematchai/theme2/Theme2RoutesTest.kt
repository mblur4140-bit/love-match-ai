package com.lovematchai.theme2

import com.lovematchai.Theme2Routes

import org.junit.Assert.*
import org.junit.Test

class Theme2RouteTest {
    @Test fun reportDiscoveryStartsTheRealPsychopathyAssessment() {
        assertFalse(Theme2Routes.samplePreviewOnlyForRoute(Theme2Routes.PSYCHOPATHY_TEST, true))
        assertFalse(Theme2Routes.samplePreviewOnlyForRoute(Theme2Routes.PSYCHOPATHY_TEST, false))
        assertTrue(Theme2Routes.samplePreviewOnlyForRoute(Theme2Routes.NBTI_TEST, true))
        assertTrue(Theme2Routes.samplePreviewOnlyForRoute(Theme2Routes.ADHD_TEST, true))
        assertTrue(Theme2Routes.samplePreviewOnlyForRoute(118, true))
    }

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

    @Test fun retiredCoreAssessmentRouteIsHidden() {
        assertFalse(Theme2Route.ASSESSMENT.isVisible(false, false, false))
    }

    @Test fun retiredCoreRouteTitleUsesTheActiveAssessmentLabel() {
        assertEquals("검사", Theme2Routes.title(1))
    }

    @Test fun remainingCoreRoutesStayAvailable() {
        listOf(Theme2Route.HOME, Theme2Route.COMPATIBILITY,
            Theme2Route.REPORTS, Theme2Route.PROFILE,
            Theme2Route.TRAINING).forEach {
            assertTrue(it.isVisible(false, false, false))
        }
    }

    @Test fun bottomNavigationStaysOnPrimaryHubsAndHidesOnFocusedPages() {
        Theme2Routes.primary.forEach { assertFalse("primary destination $it should show bottom navigation", Theme2Routes.hideBottom(it)) }
        assertEquals(listOf(0, Theme2Routes.TESTS, 11, 16), Theme2Routes.bottomDestinations)
        listOf(Theme2Routes.TESTS, 11, 16, 4, 5).forEach {
            assertFalse("primary destination $it should show bottom navigation", Theme2Routes.hideBottom(it))
        }
        listOf(1, 2, 3, 10, 14, 15, Theme2Routes.MORE, Theme2Routes.NBTI_TEST,
            Theme2Routes.ADHD_TEST, Theme2Routes.PSYCHOPATHY_TEST).forEach {
            assertTrue("focused destination $it should hide bottom navigation", Theme2Routes.hideBottom(it))
        }
    }
}
