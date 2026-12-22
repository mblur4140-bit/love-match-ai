package com.lovematchai

/**
 * Theme-owned presentation package.
 *
 * This contract deliberately contains presentation resources only. It cannot
 * replace feature routes, question/analysis engines, user data, permissions,
 * or business callbacks. A package may radically change how a screen looks
 * while the host continues to own what that screen does.
 */
internal data class ThemePackageDefinition(
    val id: String,
    val version: Int,
    val displayName: String,
    val description: String = "",
    val tokens: ThemePackageTokens = ThemePackageTokens(),
    val assets: Map<String, ThemeAssetReference> = emptyMap(),
    val layouts: Map<String, ThemeLayoutReference> = emptyMap(),
    val components: Map<String, ThemeComponentReference> = emptyMap(),
    val motion: Map<String, ThemeMotionReference> = emptyMap(),
    val audio: Map<String, ThemeAudioReference> = emptyMap(),
    val scenes: Map<String, ThemeSceneReference> = emptyMap(),
    val structure: ThemeStructure = ThemeStructure()
) {
    init {
        require(id.matches(Regex("[a-z0-9][a-z0-9_-]{1,63}"))) { "Invalid theme package id" }
        require(version > 0) { "Theme package version must be positive" }
        require(displayName.isNotBlank() && displayName.length <= 60) { "Invalid theme display name" }
        require(description.length <= 500) { "Theme description is too long" }
        require(tokens.palette.values.all { it.matches(Regex("#(?:[0-9a-fA-F]{6}|[0-9a-fA-F]{8})")) }) {
            "Theme palette values must be hexadecimal colors"
        }
        require(tokens.spacing.values.all { it.isFinite() && it in 0f..128f }) { "Invalid theme spacing token" }
        require(tokens.shapes.values.all { it.isFinite() && it in 0f..128f }) { "Invalid theme shape token" }
        assets.forEach { (key, asset) ->
            require(key.isNotBlank()) { "Asset key must not be blank" }
            require(asset.path.startsWith("themes/$id/")) { "Theme assets must stay inside their own package" }
            require(asset.path.split('/').all { segment -> segment.isNotEmpty() && segment != ".." && segment != "." && segment.matches(Regex("[A-Za-z0-9_.-]+")) }) { "Theme asset path must use safe package-local segments" }
            require(asset.contentType in setOf(
                "image/jpeg", "image/png", "image/webp", "image/avif", "font/woff2",
                "audio/mpeg", "audio/ogg", "audio/wav", "audio/mp4", "audio/aac"
            )) { "Unsupported theme asset content type" }
            require(asset.checksumSha256 == null || asset.checksumSha256.matches(Regex("[a-f0-9]{64}"))) {
                "Invalid asset checksum"
            }
        }
        layouts.forEach { (key, layout) ->
            require(key.isNotBlank() && layout.screenKey.isNotBlank()) { "Invalid theme layout entry" }
        }
        components.forEach { (key, component) ->
            require(key.isNotBlank() && component.assetKey.isNotBlank()) { "Invalid theme component entry" }
        }
        motion.forEach { (key, value) ->
            require(key.isNotBlank() && value.durationMillis in 0..120_000) { "Invalid theme motion entry" }
        }
        audio.forEach { (key, value) ->
            require(key.isNotBlank() && value.assetKey.isNotBlank()) { "Invalid theme audio entry" }
        }
        scenes.forEach { (key, value) ->
            require(key.isNotBlank() && layouts.containsKey(value.layoutKey)) { "Theme scene references an unknown layout" }
            (value.foregroundAssetKeys + listOfNotNull(value.backgroundAssetKey)).forEach {
                require(assets.containsKey(it)) { "Theme scene references an unknown asset" }
            }
            value.effectKeys.forEach { require(tokens.effects.containsKey(it)) { "Theme scene references an unknown effect" } }
            value.motionKeys.forEach { require(motion.containsKey(it)) { "Theme scene references unknown motion" } }
            value.audioKeys.forEach { require(audio.containsKey(it)) { "Theme scene references unknown audio" } }
        }
        layouts.values.forEach { layout ->
            layout.assetKey?.let { require(assets.containsKey(it)) { "Theme layout references an unknown asset" } }
            layout.componentKeys.forEach {
                require(components.containsKey(it)) { "Theme layout references an unknown component" }
            }
        }
        components.values.forEach { require(assets.containsKey(it.assetKey)) { "Theme component references an unknown asset" } }
        audio.values.forEach {
            val asset = assets[it.assetKey] ?: throw IllegalArgumentException("Theme audio references an unknown asset")
            require(asset.contentType.startsWith("audio/")) { "Theme audio must reference an audio asset" }
        }
    }
}

internal data class ThemePackageTokens(
    val palette: Map<String, String> = emptyMap(),
    val typography: Map<String, String> = emptyMap(),
    val spacing: Map<String, Float> = emptyMap(),
    val shapes: Map<String, Float> = emptyMap(),
    val effects: Map<String, String> = emptyMap()
)

internal data class ThemeAssetReference(
    val path: String,
    val contentType: String,
    val checksumSha256: String? = null
)

internal data class ThemeLayoutReference(
    val screenKey: String,
    val assetKey: String? = null,
    val componentKeys: List<String> = emptyList()
)

internal data class ThemeComponentReference(
    val assetKey: String,
    val variant: String = "default"
)

internal data class ThemeMotionReference(
    val durationMillis: Int,
    val curve: String = "standard",
    val loop: Boolean = false
)

internal data class ThemeAudioReference(
    val assetKey: String,
    val loop: Boolean = false,
    val volume: Float = 1f
) {
    init { require(volume.isFinite() && volume in 0f..1f) { "Audio volume must be between 0 and 1" } }
}

internal data class ThemeSceneReference(
    val layoutKey: String,
    val backgroundAssetKey: String? = null,
    val foregroundAssetKeys: List<String> = emptyList(),
    val effectKeys: List<String> = emptyList(),
    val motionKeys: List<String> = emptyList(),
    val audioKeys: List<String> = emptyList()
)

/**
 * Copy-on-write registry. Replacing or removing one package creates a new
 * snapshot and preserves the exact package instances owned by every other id.
 */
internal class ThemePackageRegistry private constructor(
    private val packages: Map<String, ThemePackageDefinition>
) {
    fun withPackage(definition: ThemePackageDefinition): ThemePackageRegistry =
        ThemePackageRegistry(packages + (definition.id to definition))

    fun withoutPackage(themeId: String): ThemePackageRegistry =
        ThemePackageRegistry(packages - themeId)

    fun packageFor(themeId: String): ThemePackageDefinition? = packages[themeId]

    fun resolve(themeId: String, fallbackThemeId: String): ThemePackageDefinition? =
        packages[themeId] ?: packages[fallbackThemeId]

    fun contains(themeId: String): Boolean = packages.containsKey(themeId)

    companion object {
        val Empty = ThemePackageRegistry(emptyMap())
    }
}


/** Converts the administrator-published catalog payload into a validated package. */
internal object ThemePackageParser {
    fun fromServerJson(theme: org.json.JSONObject): ThemePackageDefinition? = runCatching {
        val id = theme.getString("id")
        val tokensJson = theme.optJSONObject("design_tokens") ?: org.json.JSONObject()
        val palette = tokensJson.optJSONObject("palette").toStringMap()
        val typography = tokensJson.optJSONObject("typography").toStringMap()
        val spacing = tokensJson.optJSONObject("spacing").toFloatMap()
        val shapes = tokensJson.optJSONObject("corners").toFloatMap()
        val effects = tokensJson.optJSONObject("effects").toStringMap()
        val layouts = linkedMapOf<String, ThemeLayoutReference>()
        val layoutJson = tokensJson.optJSONObject("layouts") ?: org.json.JSONObject()
        layoutJson.keys().forEach { key ->
            val item = layoutJson.optJSONObject(key) ?: org.json.JSONObject()
            layouts[key] = ThemeLayoutReference(
                screenKey = item.optString("screen", key),
                assetKey = item.optString("asset").takeIf { it.isNotBlank() },
                componentKeys = item.optJSONArray("components").toStringList()
            )
        }
        val components = linkedMapOf<String, ThemeComponentReference>()
        val componentJson = tokensJson.optJSONObject("components") ?: org.json.JSONObject()
        componentJson.keys().forEach { key ->
            val item = componentJson.optJSONObject(key) ?: org.json.JSONObject()
            components[key] = ThemeComponentReference(item.optString("asset"), item.optString("variant", "default"))
        }
        val motion = linkedMapOf<String, ThemeMotionReference>()
        val motionJson = tokensJson.optJSONObject("motion") ?: org.json.JSONObject()
        motionJson.keys().forEach { key ->
            val item = motionJson.optJSONObject(key) ?: org.json.JSONObject()
            motion[key] = ThemeMotionReference(item.optInt("duration_ms", 300), item.optString("curve", "standard"), item.optBoolean("loop"))
        }
        val audio = linkedMapOf<String, ThemeAudioReference>()
        val audioJson = tokensJson.optJSONObject("audio") ?: org.json.JSONObject()
        audioJson.keys().forEach { key ->
            val item = audioJson.optJSONObject(key) ?: org.json.JSONObject()
            audio[key] = ThemeAudioReference(item.optString("asset"), item.optBoolean("loop"), item.optDouble("volume", 1.0).toFloat())
        }
        val scenes = linkedMapOf<String, ThemeSceneReference>()
        val sceneJson = tokensJson.optJSONObject("scenes") ?: org.json.JSONObject()
        sceneJson.keys().forEach { key ->
            val item = sceneJson.optJSONObject(key) ?: org.json.JSONObject()
            scenes[key] = ThemeSceneReference(
                layoutKey = item.optString("layout"),
                backgroundAssetKey = item.optString("background").takeIf { it.isNotBlank() },
                foregroundAssetKeys = item.optJSONArray("foreground").toStringList(),
                effectKeys = item.optJSONArray("effects").toStringList(),
                motionKeys = item.optJSONArray("motion").toStringList(),
                audioKeys = item.optJSONArray("audio").toStringList()
            )
        }
        val assets = linkedMapOf<String, ThemeAssetReference>()
        val assetJson = theme.optJSONObject("assets") ?: org.json.JSONObject()
        assetJson.keys().forEach { role ->
            val path = assetJson.optString(role)
            if (path.isNotBlank()) {
                val extension = path.substringAfterLast('.', "").lowercase()
                val contentType = when (extension) {
                    "jpg", "jpeg" -> "image/jpeg"
                    "png" -> "image/png"
                    "webp" -> "image/webp"
                    "avif" -> "image/avif"
                    "woff2" -> "font/woff2"
                    "mp3" -> "audio/mpeg"
                    "ogg" -> "audio/ogg"
                    "wav" -> "audio/wav"
                    "m4a", "mp4" -> "audio/mp4"
                    "aac" -> "audio/aac"
                    else -> throw IllegalArgumentException("Unsupported theme asset extension")
                }
                assets[role] = ThemeAssetReference(path, contentType)
            }
        }
        ThemePackageDefinition(
            id = id,
            version = theme.optInt("version", 1).coerceAtLeast(1),
            displayName = theme.optString("display_name", id),
            description = theme.optString("description", ""),
            tokens = ThemePackageTokens(palette, typography, spacing, shapes, effects),
            assets = assets,
            layouts = layouts,
            components = components,
            motion = motion,
            audio = audio,
            scenes = scenes,
            structure = ThemeStructure.fromJson(if (tokensJson.has("structure")) tokensJson.getJSONObject("structure") else null)
        )
    }.getOrNull()

    private fun org.json.JSONObject?.toStringMap(): Map<String, String> {
        if (this == null) return emptyMap()
        val result = linkedMapOf<String, String>()
        keys().forEach { key -> optString(key).takeIf { it.isNotBlank() }?.let { result[key] = it } }
        return result
    }

    private fun org.json.JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { optString(it).takeIf { value -> value.isNotBlank() } }
    }

    private fun org.json.JSONObject?.toFloatMap(): Map<String, Float> {
        if (this == null) return emptyMap()
        val result = linkedMapOf<String, Float>()
        keys().forEach { key ->
            val value = optDouble(key, Double.NaN).toFloat()
            if (value.isFinite()) result[key] = value
        }
        return result
    }
}


/** Process-wide immutable snapshots; registration of one id never mutates another. */
internal object ThemePackageCatalog {
    private val lock = Any()
    @Volatile
    private var registry: ThemePackageRegistry = ThemePackageRegistry.Empty

    fun register(definition: ThemePackageDefinition) {
        synchronized(lock) { registry = registry.withPackage(definition) }
    }

    fun unregister(themeId: String) {
        synchronized(lock) { registry = registry.withoutPackage(themeId) }
    }

    fun packageFor(themeId: String): ThemePackageDefinition? = registry.packageFor(themeId)

    fun resolve(themeId: String, fallbackThemeId: String = WorldThemeState.DEFAULT_THEME_ID): ThemePackageDefinition? =
        registry.resolve(themeId, fallbackThemeId)

    fun contains(themeId: String): Boolean = registry.contains(themeId)
}


/**
 * Read-only presentation lookups for app screens. Returned values are data
 * references only; feature destinations, state, and callbacks remain in the app.
 */
internal object ThemePackageRuntime {
    fun packageFor(themeId: String = WorldThemeState.selectedId): ThemePackageDefinition? =
        ThemePackageCatalog.resolve(themeId)

    fun asset(assetKey: String, themeId: String = WorldThemeState.selectedId): ThemeAssetReference? =
        packageFor(themeId)?.assets?.get(assetKey)

    fun layout(screenKey: String, themeId: String = WorldThemeState.selectedId): ThemeLayoutReference? =
        packageFor(themeId)?.layouts?.get(screenKey)

    fun component(componentKey: String, themeId: String = WorldThemeState.selectedId): ThemeComponentReference? =
        packageFor(themeId)?.components?.get(componentKey)

    fun motion(motionKey: String, themeId: String = WorldThemeState.selectedId): ThemeMotionReference? =
        packageFor(themeId)?.motion?.get(motionKey)

    fun audio(audioKey: String, themeId: String = WorldThemeState.selectedId): ThemeAudioReference? =
        packageFor(themeId)?.audio?.get(audioKey)

    fun scene(sceneKey: String, themeId: String = WorldThemeState.selectedId): ThemeSceneReference? =
        packageFor(themeId)?.scenes?.get(sceneKey)
}
