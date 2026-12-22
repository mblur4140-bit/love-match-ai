package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertNotNull
import org.junit.Test

class SharedDesignSystemTest {
    @Test
    fun applicationUsesThemeOneAsTheRetainedBuiltInDesign() {
        assertEquals("theme1", WorldThemeState.DEFAULT_THEME_ID)
        assertEquals("theme1", WorldThemeState.selectedId)
        assertEquals("theme1", WorldThemeState.layoutId)
        assertEquals("focused", WorldThemeState.navigationStyle)
        org.junit.Assert.assertTrue(WorldThemeState.isEditorialShell)
        assertEquals(androidx.compose.ui.graphics.Color(0xFF31594A), WorldThemeState.palette.primary)
        assertEquals(androidx.compose.ui.graphics.Color(0xFFF5F3EE), WorldThemeState.palette.background)
        assertEquals(34f, WorldThemeState.definition.typography.display)
        assertEquals(20f, WorldThemeState.definition.spacing.screen)
        assertEquals(22f, WorldThemeState.definition.corners.card)
    }

    @Test
    fun removedOrUnknownThemeIdsFallBackToThemeOne() {
        assertSame(WorldThemeState.definitionFor("theme1"), WorldThemeState.definitionFor("removed-theme"))
    }

    @Test
    fun onlyThemeOneVisualDefinitionIsResolvedForEveryThemeId() {
        val theme1 = WorldThemeState.definitionFor("theme1")

        assertSame(theme1, WorldThemeState.definitionFor("forest"))
        assertSame(theme1, WorldThemeState.definitionFor("garden"))
        assertSame(theme1, WorldThemeState.definitionFor("pixel"))
        assertSame(theme1, WorldThemeState.definitionFor("unknown-theme"))
    }
}


class ThemeVisualRegistryIsolationTest {
    @Test
    fun removingAnotherThemePreservesThemeOneVisualDefinitionExactly() {
        val theme1Definition = WorldThemeState.definitionFor("theme1")
        val forestDefinition = WorldThemeState.definitionFor("forest")
        val original = ThemeVisualRegistry.Empty
            .withTheme("theme1", theme1Definition)
            .withTheme("forest", forestDefinition)

        val afterRemoval = original.withoutTheme("forest")

        assertFalse(afterRemoval.containsTheme("forest"))
        org.junit.Assert.assertTrue(afterRemoval.containsTheme("theme1"))
        assertSame(theme1Definition, afterRemoval.definitionFor("theme1"))
        assertSame(theme1Definition, original.definitionFor("theme1"))
    }

    @Test
    fun replacingAnotherThemeDoesNotChangeThemeOneVisualDefinition() {
        val theme1Definition = WorldThemeState.definitionFor("theme1")
        val original = ThemeVisualRegistry.Empty
            .withTheme("theme1", theme1Definition)
            .withTheme("forest", WorldThemeState.definitionFor("forest"))

        val updated = original.withTheme("forest", WorldThemeState.definitionFor("theme1"))

        assertSame(theme1Definition, updated.definitionFor("theme1"))
        assertSame(theme1Definition, original.definitionFor("theme1"))
    }

    @Test
    fun removingAllOtherCatalogThemesLeavesThemeOneUntouched() {
        val theme1Definition = WorldThemeState.definitionFor("theme1")
        val otherDefinition = WorldThemeState.definitionFor("forest")
        val otherThemeIds = listOf(
            "forest", "garden", "moon", "atelier",
            "afterglow", "pixel", "starlight", "celestial"
        )
        val original = otherThemeIds.fold(
            ThemeVisualRegistry.Empty.withTheme("theme1", theme1Definition)
        ) { registry, themeId ->
            registry.withTheme(themeId, otherDefinition)
        }

        val retained = otherThemeIds.fold(original) { registry, themeId ->
            registry.withoutTheme(themeId)
        }

        assertSame(theme1Definition, retained.definitionFor("theme1"))
        org.junit.Assert.assertTrue(retained.containsTheme("theme1"))
        otherThemeIds.forEach { themeId ->
            assertFalse(retained.containsTheme(themeId))
        }
    }

    @Test
    fun removingUnknownThemeLeavesThemeOneDefinitionUnchanged() {
        val theme1Definition = WorldThemeState.definitionFor("theme1")
        val original = ThemeVisualRegistry.Empty.withTheme("theme1", theme1Definition)

        val afterRemoval = original.withoutTheme("unknown-theme")

        assertSame(theme1Definition, afterRemoval.definitionFor("theme1"))
        org.junit.Assert.assertTrue(afterRemoval.containsTheme("theme1"))
    }
}


class ThemeLayoutRegistryIsolationTest {
    @Test
    fun themeOneOwnsAllThreeAppShellRendererSlots() {
        // Touching the app theme initializes and registers the retained shell.
        assertEquals("theme1", WorldThemeState.selectedId)
        assertEquals("theme1", WorldThemeState.layoutId)
        assertEquals(true, ThemeLayoutCatalog.contains("theme1"))

        val definition = theme1LayoutDefinition()
        assertNotNull(definition.topBar)
        assertNotNull(definition.bottomNavigation)
        assertNotNull(definition.backdrop)
    }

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
    fun removingAllOtherLayoutThemesLeavesThemeOneRenderersUntouched() {
        val theme1Definition = theme1LayoutDefinition()
        val otherThemeIds = listOf(
            "forest", "garden", "moon", "atelier",
            "afterglow", "pixel", "starlight", "celestial"
        )
        val original = otherThemeIds.fold(
            ThemeLayoutRegistry.Empty.withTheme("theme1", theme1Definition)
        ) { registry, themeId ->
            registry.withTheme(themeId, ThemeLayoutDefinition())
        }

        val retained = otherThemeIds.fold(original) { registry, themeId ->
            registry.withoutTheme(themeId)
        }

        assertSame(theme1Definition, retained.definitionFor("theme1"))
        assertSame(theme1Definition, original.definitionFor("theme1"))
        org.junit.Assert.assertTrue(retained.containsTheme("theme1"))
        assertNotNull(retained.definitionFor("theme1")?.topBar)
        assertNotNull(retained.definitionFor("theme1")?.bottomNavigation)
        assertNotNull(retained.definitionFor("theme1")?.backdrop)
        otherThemeIds.forEach { themeId ->
            assertFalse(retained.containsTheme(themeId))
        }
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
