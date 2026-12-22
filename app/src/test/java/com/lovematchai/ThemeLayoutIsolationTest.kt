package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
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
        val forestDefinition = ThemeLayoutDefinition()
        val pixelDefinition = ThemeLayoutDefinition()
        val original = ThemeLayoutRegistry.Empty
            .withTheme("forest", forestDefinition)
            .withTheme("pixel", pixelDefinition)

        val afterRemoval = original.withoutTheme("forest")

        assertFalse(afterRemoval.containsTheme("forest"))
        org.junit.Assert.assertTrue(afterRemoval.containsTheme("pixel"))
        assertSame(pixelDefinition, afterRemoval.definitionFor("pixel"))
        // Removal returns a new snapshot; the previous snapshot is unchanged.
        org.junit.Assert.assertTrue(original.containsTheme("forest"))
        org.junit.Assert.assertTrue(original.containsTheme("pixel"))
        assertSame(forestDefinition, original.definitionFor("forest"))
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
        assertSame(pixelDefinition, updated.definitionFor("pixel"))
        assertSame(pixelDefinition, original.definitionFor("pixel"))
    }

    @Test
    fun removingUnknownThemeIsSafeAndLeavesCatalogUnchanged() {
        val forestDefinition = ThemeLayoutDefinition()
        val original = ThemeLayoutRegistry.Empty
            .withTheme("forest", forestDefinition)

        val afterRemoval = original.withoutTheme("does-not-exist")

        org.junit.Assert.assertTrue(afterRemoval.containsTheme("forest"))
        assertSame(forestDefinition, afterRemoval.definitionFor("forest"))
        org.junit.Assert.assertTrue(original.containsTheme("forest"))
    }
}
