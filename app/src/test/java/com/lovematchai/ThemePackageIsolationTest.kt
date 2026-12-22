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
    fun invalidMotionDurationIsRejected() {
        ThemePackageDefinition(
            id = "theme1",
            version = 1,
            displayName = "Theme 1",
            motion = mapOf("entrance" to ThemeMotionReference(120_001))
        )
    }
}
