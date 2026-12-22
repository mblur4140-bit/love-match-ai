package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ThemeLayoutIsolationTest {
    @Test
    fun everyServerThemeUsesTheSameSharedLayoutIdentity() {
        val serverThemeIds = setOf(
            "forest", "garden", "moon", "atelier", "afterglow", "pixel",
            "theme1", "starlight", "celestial"
        )

        assertEquals(setOf(ThemeLayoutRegistry.SHARED_LAYOUT_ID), ThemeLayoutRegistry.registeredLayoutIds)
        serverThemeIds.forEach { id ->
            val renderer = ThemeLayoutRegistry.resolve(id)
            assertEquals(ThemeLayoutRegistry.SHARED_LAYOUT_ID, renderer.layoutId)
            assertFalse(renderer.isTheme1)
            assertEquals(ThemeLayoutRegistry.SHARED_LAYOUT_ID, ThemeLayoutRegistry.homeRendererId(id))
        }
    }

    @Test
    fun unknownOrMalformedThemeIdsCannotSelectAnotherLayout() {
        listOf("unknown-theme", "../theme1", "", "THEME1").forEach { id ->
            assertEquals(ThemeLayoutRegistry.SHARED_LAYOUT_ID, ThemeLayoutRegistry.resolve(id).layoutId)
            assertEquals(ThemeLayoutRegistry.SHARED_LAYOUT_ID, ThemeLayoutRegistry.homeRendererId(id))
        }
    }
}
