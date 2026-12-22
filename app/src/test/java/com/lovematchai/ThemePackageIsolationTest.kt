package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemePackageIsolationTest {
    private fun packageOf(id: String, color: String) = ThemePackageDefinition(
        id = id,
        version = 1,
        displayName = id,
        tokens = ThemePackageTokens(palette = mapOf("primary" to color)),
        assets = mapOf("home" to ThemeAssetReference("themes/$id/home.webp", "image/webp")),
        layouts = mapOf("home" to ThemeLayoutReference("home", "home")),
        components = mapOf("hero" to ThemeComponentReference("home")),
        motion = mapOf("entrance" to ThemeMotionReference(320, "ease-out")),
        audio = mapOf("ambience" to ThemeAudioReference("home", loop = true)),
        scenes = mapOf("world" to ThemeSceneReference("home", "home", motionKeys = listOf("entrance")))
    )

    @Test
    fun replacingOnePackageLeavesEveryOtherPackageUntouched() {
        val theme1 = packageOf("theme1", "#31594A")
        val forest = packageOf("forest", "#8A766B")
        val original = ThemePackageRegistry.Empty.withPackage(theme1).withPackage(forest)

        val changed = original.withPackage(packageOf("forest", "#112233"))

        assertSame(theme1, changed.packageFor("theme1"))
        assertSame(theme1, original.packageFor("theme1"))
        assertSame(forest, original.packageFor("forest"))
        assertEquals("#112233", changed.packageFor("forest")?.tokens?.palette?.get("primary"))
    }

    @Test
    fun removingOnePackageDoesNotRemoveOrMutateAnotherPackage() {
        val theme1 = packageOf("theme1", "#31594A")
        val forest = packageOf("forest", "#8A766B")
        val original = ThemePackageRegistry.Empty.withPackage(theme1).withPackage(forest)

        val changed = original.withoutPackage("forest")

        assertFalse(changed.contains("forest"))
        assertTrue(changed.contains("theme1"))
        assertSame(theme1, changed.packageFor("theme1"))
        assertSame(theme1, original.packageFor("theme1"))
    }

    @Test
    fun unknownThemeResolvesToExplicitFallbackOnly() {
        val theme1 = packageOf("theme1", "#31594A")
        val registry = ThemePackageRegistry.Empty.withPackage(theme1)

        assertSame(theme1, registry.resolve("not-installed", "theme1"))
        assertNull(registry.resolve("not-installed", "missing-fallback"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun assetCannotEscapeItsOwningThemeDirectory() {
        ThemePackageDefinition(
            id = "theme1",
            version = 1,
            displayName = "Theme 1",
            assets = mapOf("hero" to ThemeAssetReference("themes/forest/hero.webp", "image/webp"))
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun pathTraversalCannotEscapePackageDirectory() {
        ThemePackageDefinition(
            id = "theme1",
            version = 1,
            displayName = "Theme 1",
            assets = mapOf("hero" to ThemeAssetReference("themes/theme1/../../theme2/hero.webp", "image/webp"))
        )
    }

    @Test
    fun serverManifestIsParsedIntoAThemeOwnedPackage() {
        val json = org.json.JSONObject()
            .put("id", "theme1")
            .put("display_name", "Signature")
            .put("version", 3)
            .put("design_tokens", org.json.JSONObject()
                .put("palette", org.json.JSONObject().put("primary", "#31594A"))
                .put("typography", org.json.JSONObject().put("family", "serif"))
                .put("spacing", org.json.JSONObject().put("screen", 20)))
            .put("assets", org.json.JSONObject().put("home_background", "themes/theme1/home.webp"))

        val parsed = ThemePackageParser.fromServerJson(json)

        assertEquals("theme1", parsed?.id)
        assertEquals(3, parsed?.version)
        assertEquals("#31594A", parsed?.tokens?.palette?.get("primary"))
        assertEquals("serif", parsed?.tokens?.typography?.get("family"))
        assertEquals("themes/theme1/home.webp", parsed?.assets?.get("home_background")?.path)
    }

    @Test
    fun malformedServerManifestIsRejectedWithoutCrashing() {
        val json = org.json.JSONObject()
            .put("id", "theme1")
            .put("display_name", "Invalid")
            .put("assets", org.json.JSONObject().put("hero", "themes/other/hero.exe"))

        assertNull(ThemePackageParser.fromServerJson(json))
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidMotionDurationIsRejected() {
        ThemePackageDefinition(
            id = "theme1",
            version = 1,
            displayName = "Theme 1",
            motion = mapOf("entrance" to ThemeMotionReference(120_001))
        )
    }
}
