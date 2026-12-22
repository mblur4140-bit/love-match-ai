package com.lovematchai

import androidx.compose.ui.graphics.Color
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeLayoutIsolationTest {
    private val fallback = WorldPalette(
        primary = Color(0xFF31594A),
        primaryDark = Color(0xFF203F35),
        primarySoft = Color(0xFFE6EEE8),
        secondary = Color(0xFFB58A58),
        secondaryInk = Color(0xFF5C4630),
        background = Color(0xFFF5F3EE),
        surface = Color(0xFFFFFEFC),
        surfaceSoft = Color(0xFFECEAE3),
        ink = Color(0xFF202A26),
        muted = Color(0xFF68716B),
        outline = Color(0xFFE2E0D8)
    )

    @Test
    fun rendererRegistryKeepsThemeNamespacesIndependent() {
        val theme1 = ThemeLayoutRegistry.resolve("theme1")
        val garden = ThemeLayoutRegistry.resolve("garden")
        val moon = ThemeLayoutRegistry.resolve("moon")

        assertEquals("theme1", theme1.layoutId)
        assertEquals(ThemeLayoutRenderer.Family.THEME1, theme1.family)
        assertEquals("garden", garden.layoutId)
        assertEquals(ThemeLayoutRenderer.Family.CLASSIC, garden.family)
        assertEquals("moon", moon.layoutId)
        assertEquals(ThemeLayoutRenderer.Family.CLASSIC, moon.family)
    }

    @Test
    fun everyShippedThemeHasItsOwnStableLayoutNamespace() {
        val expected = setOf(
            "forest", "garden", "moon", "atelier", "afterglow", "pixel",
            "theme1", "starlight", "celestial"
        )

        assertEquals(expected, ThemeLayoutRegistry.registeredLayoutIds)
        expected.forEach { id ->
            val renderer = ThemeLayoutRegistry.resolve(id)
            assertEquals(id, renderer.layoutId)
            assertEquals(id == "theme1", renderer.isTheme1)
        }
        assertEquals(
            expected.size,
            expected.map { ThemeLayoutRegistry.resolve(it).layoutId }.toSet().size
        )
    }

    @Test
    fun dedicatedHomeCompositionsAreSelectedOnlyByTheirStableThemeIds() {
        assertEquals("theme1", ThemeLayoutRegistry.homeRendererId("theme1"))
        assertEquals("pixel", ThemeLayoutRegistry.homeRendererId("pixel"))
        assertEquals("starlight", ThemeLayoutRegistry.homeRendererId("starlight"))
        assertEquals("celestial", ThemeLayoutRegistry.homeRendererId("celestial"))
        assertEquals("forest", ThemeLayoutRegistry.homeRendererId("forest"))
        assertEquals("garden", ThemeLayoutRegistry.homeRendererId("garden"))
        assertEquals("moon", ThemeLayoutRegistry.homeRendererId("moon"))
        assertEquals("atelier", ThemeLayoutRegistry.homeRendererId("atelier"))
        assertEquals("afterglow", ThemeLayoutRegistry.homeRendererId("afterglow"))
        val dedicatedIds = listOf(
            "theme1", "pixel", "starlight", "celestial", "forest",
            "garden", "moon", "atelier", "afterglow"
).map { id -> ThemeLayoutRegistry.homeRendererId(id) }
        assertEquals(9, dedicatedIds.toSet().size)
        assertEquals("world", ThemeLayoutRegistry.homeRendererId("unknown-theme"))
    }

    @Test
    fun invalidRendererIdentityFallsBackWithoutBorrowingTheme1() {
        val renderer = ThemeLayoutRegistry.resolve("../theme1")

        assertEquals("forest", renderer.layoutId)
        assertEquals(ThemeLayoutRenderer.Family.CLASSIC, renderer.family)
    }

    @Test
    fun anotherThemeCannotAdoptTheme1LayoutThroughPresentationTokens() {
        val tokens = JSONObject().put(
            "presentation",
            JSONObject().put("shell", "editorial")
        )

        val theme = ThemeDefinition.fromServer("garden", 1L, tokens, null, fallback)

        assertEquals("garden", theme.layoutId)
        assertEquals("editorial", theme.shell)
    }

    @Test
    fun theme1KeepsItsOwnLayoutIdentityWhenItsShellTokenChanges() {
        val tokens = JSONObject().put(
            "presentation",
            JSONObject().put("shell", "classic")
        )

        val theme = ThemeDefinition.fromServer("theme1", 1L, tokens, null, fallback)

        assertEquals("theme1", theme.layoutId)
        assertEquals("classic", theme.shell)
    }
}
