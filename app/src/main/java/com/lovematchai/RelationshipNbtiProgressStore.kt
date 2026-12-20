package com.lovematchai

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.security.KeyStore
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Private, encrypted on-device checkpoint for relationship NBTI.
 * Stores only question IDs and numeric answers; no profile or contact data.
 */
internal object RelationshipNbtiProgressStore {
    data class Progress(
        val questionIds: List<String>,
        val answers: Map<String, Int>,
        val completedLevel: Int,
        val showResult: Boolean
    )

    private const val KEY_ALIAS = "love_match_relationship_nbti_v1"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"

    private fun preferences(context: Context) =
        context.getSharedPreferences("relationship_nbti_progress", Context.MODE_PRIVATE)

    // Use Supabase's stable JWT subject (user UUID), never an email address, as the account namespace.
    private fun key(accessToken: String, relationship: RelationshipContext, level: Int): String? {
        val subject = runCatching {
            val payload = accessToken.split(".").getOrNull(1) ?: error("JWT payload missing")
            val decoded = Base64.decode(
                payload,
                Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP
            )
            JSONObject(String(decoded, Charsets.UTF_8)).optString("sub")
        }.getOrDefault("").takeIf { it.isNotBlank() } ?: return null
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(subject.toByteArray(Charsets.UTF_8))
        val accountHash = digest.take(12).joinToString("") { "%02x".format(it) }
        return "progress_${accountHash}_${relationship.name.lowercase()}_$level"
    }

    private fun secretKey(createIfMissing: Boolean): SecretKey? {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        if (!createIfMissing) return null
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }

    private fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey(createIfMissing = true)
            ?: error("Unable to create local encryption key"))
        val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        return JSONObject()
            .put("iv", Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .put("data", Base64.encodeToString(encrypted, Base64.NO_WRAP))
            .toString()
    }

    private fun decrypt(envelope: String): String {
        val json = JSONObject(envelope)
        val iv = Base64.decode(json.getString("iv"), Base64.NO_WRAP)
        val encrypted = Base64.decode(json.getString("data"), Base64.NO_WRAP)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            secretKey(createIfMissing = false) ?: error("Local encryption key is unavailable"),
            GCMParameterSpec(128, iv)
        )
        return String(cipher.doFinal(encrypted), Charsets.UTF_8)
    }

    private fun parseProgress(raw: String): Progress {
        val json = JSONObject(raw)
        val idsJson = json.optJSONArray("questionIds") ?: JSONArray()
        val ids = (0 until idsJson.length()).map { idsJson.getString(it) }.distinct()
        val answersJson = json.optJSONObject("answers") ?: JSONObject()
        val answers = buildMap {
            val iterator = answersJson.keys()
            while (iterator.hasNext()) {
                val id = iterator.next()
                val value = answersJson.optInt(id, 0)
                if (id in ids && value in 1..5) put(id, value)
            }
        }
        return Progress(
            questionIds = ids,
            answers = answers,
            completedLevel = json.optInt("completedLevel", 0).coerceIn(0, 3),
            showResult = json.optBoolean("showResult", false)
        )
    }

    suspend fun load(
        context: Context,
        accessToken: String,
        relationship: RelationshipContext,
        level: Int
    ): Progress? = withContext(Dispatchers.IO) {
        val storageKey = key(accessToken, relationship, level) ?: return@withContext null
        val raw = preferences(context).getString(storageKey, null) ?: return@withContext null

        // Read legacy plaintext checkpoints once, then migrate them to encrypted storage.
        val encryptedProgress = runCatching { parseProgress(decrypt(raw)) }.getOrNull()
        if (encryptedProgress != null) return@withContext encryptedProgress

        // The encrypted envelope is also JSON, so only treat data with the legacy
        // questionIds field as plaintext. Never overwrite an undecryptable ciphertext.
        val isLegacyPayload = runCatching { JSONObject(raw).has("questionIds") }.getOrDefault(false)
        if (!isLegacyPayload) return@withContext null
        val legacyProgress = runCatching { parseProgress(raw) }.getOrNull()
            ?: return@withContext null
        val migrated = runCatching { encrypt(raw) }.getOrNull()
        if (migrated != null) preferences(context).edit().putString(storageKey, migrated).commit()
        legacyProgress
    }

    suspend fun save(
        context: Context,
        accountScope: String,
        relationship: RelationshipContext,
        level: Int,
        questionIds: List<String>,
        answers: Map<String, Int>,
        completedLevel: Int,
        showResult: Boolean
    ): Boolean = withContext(Dispatchers.IO) {
        if (questionIds.isEmpty()) return@withContext false
        val storageKey = key(accountScope, relationship, level) ?: return@withContext false
        val ids = questionIds.distinct()
        val answerJson = JSONObject().apply {
            answers.filterKeys { it in ids }.forEach { (id, value) ->
                if (value in 1..5) put(id, value)
            }
        }
        val json = JSONObject()
            .put("questionIds", JSONArray(ids))
            .put("answers", answerJson)
            .put("completedLevel", completedLevel.coerceIn(0, 3))
            .put("showResult", showResult)
        val encrypted = runCatching { encrypt(json.toString()) }.getOrNull()
            ?: return@withContext false
        preferences(context).edit().putString(storageKey, encrypted).commit()
    }

    fun clear(context: Context, accountScope: String, relationship: RelationshipContext, level: Int) {
        val storageKey = key(accountScope, relationship, level) ?: return
        preferences(context).edit().remove(storageKey).commit()
    }
}

/** Returns the number of consecutively completed levels (1-based completion count). */
internal fun completedRelationshipNbtiLevels(
    progressByLevel: Map<Int, RelationshipNbtiProgressStore.Progress>,
    expectedQuestionCount: (Int) -> Int
): Int {
    val completed = progressByLevel.filter { (level, progress) ->
        val ids = progress.questionIds
        level in 0..2 &&
            ids.size == expectedQuestionCount(level) &&
            ids.distinct().size == ids.size &&
            progress.answers.size == ids.size &&
            progress.answers.keys.all { it in ids } &&
            progress.answers.values.all { it in 1..5 } &&
            progress.showResult
    }.keys
    var count = 0
    while (count in completed) count++
    return count
}
