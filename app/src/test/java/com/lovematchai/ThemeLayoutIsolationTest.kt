package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class SharedDesignSystemTest {
    @Test
    fun applicationUsesOneStableBuiltInDesign() {
        assertEquals("forest", WorldThemeState.selectedId)
        assertEquals("world", WorldThemeState.layoutId)
        assertEquals("standard", WorldThemeState.navigationStyle)
        assertFalse(WorldThemeState.isEditorialShell)
        assertEquals(34f, WorldThemeState.definition.typography.display)
        assertEquals(20f, WorldThemeState.definition.spacing.screen)
        assertEquals(20f, WorldThemeState.definition.corners.card)
    }
}


class ThemeLayoutRegistryIsolationTest {
    @Test
    fun removingOneThemeDoesNotRemoveAnotherTheme() {
        val original = ThemeLayoutRegistry.Empty
            .withTheme("forest", ThemeLayoutDefinition())
            .withTheme("pixel", ThemeLayoutDefinition())

        val afterRemoval = original.withoutTheme("forest")

        assertFalse(afterRemoval.containsTheme("forest"))
        org.junit.Assert.assertTrue(afterRemoval.containsTheme("pixel"))
        // Removal returns a new snapshot; the previous snapshot is unchanged.
        org.junit.Assert.assertTrue(original.containsTheme("forest"))
        org.junit.Assert.assertTrue(original.containsTheme("pixel"))
    }

    @Test
    fun replacingOneThemeDoesNotChangeOtherThemeDefinitions() {
        val pixelDefinition = ThemeLayoutDefinition()
        val original = ThemeLayoutRegistry.Empty
            .withTheme("forest", ThemeLayoutDefinition())
            .withTheme("pixel", pixelDefinition)

        val updated = original.withTheme("forest", ThemeLayoutDefinition())

        org.junit.Assert.assertTrue(updated.containsTheme("forest"))
        org.junit.Assert.assertTrue(updated.containsTheme("pixel"))
        org.junit.Assert.assertTrue(original.containsTheme("pixel"))
    }

    @Test
    fun removingUnknownThemeIsSafeAndLeavesCatalogUnchanged() {
        val original = ThemeLayoutRegistry.Empty
            .withTheme("forest", ThemeLayoutDefinition())

        val afterRemoval = original.withoutTheme("does-not-exist")

        org.junit.Assert.assertTrue(afterRemoval.containsTheme("forest"))
        org.junit.Assert.assertTrue(original.containsTheme("forest"))
    }
}
