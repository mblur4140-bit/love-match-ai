package com.lovematchai

import android.content.Context
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Private, on-device recovery for the member's CORE DNA assessment.
 * It deliberately does not upload answers or reports to the cloud.
 * Cloud backup remains a separate paid entitlement enforced by the backend.
 */
internal object CoreAssessmentProgressStore {
    data class Progress(
        val questionIds: List<String>,
        val answers: Map<String, Int>,
        val depth: Int,
        val completedDepth: Int,
        val started: Boolean,
        val showReport: Boolean,
        val scenarioMode: Boolean,
        val currentQuestionIndex: Int
    )

    private const val KEY_ALIAS = "love_match_core_assessment_v1"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"

    private fun preferences(context: Context) =
        context.getSharedPreferences("core_assessment_progress", Context.MODE_PRIVATE)

    private fun secretKey(createIfMissing: Boolean): SecretKey? {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        if (!createIfMissing) return null

        val generator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )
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
        cipher.init(
            Cipher.ENCRYPT_MODE,
            secretKey(createIfMissing = true) ?: error("Unable to create local encryption key")
        )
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

    private fun storageKey(accessToken: String): String? {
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
        return "progress_$accountHash"
    }

    suspend fun load(context: Context, accessToken: String): Progress? = withContext(Dispatchers.IO) {
        val key = storageKey(accessToken) ?: return@withContext null
        val raw = preferences(context).getString(key, null) ?: return@withContext null
        runCatching {
            val json = JSONObject(decrypt(raw))
            val idsJson = json.optJSONArray("questionIds") ?: JSONArray()
            val ids = (0 until idsJson.length()).map { idsJson.getString(it) }.distinct()
            val answerJson = json.optJSONObject("answers") ?: JSONObject()
            val answers = buildMap {
                val iterator = answerJson.keys()
                while (iterator.hasNext()) {
                    val id = iterator.next()
                    val value = answerJson.optInt(id, 0)
                    if (id in ids && value in 1..5) put(id, value)
                }
            }
            Progress(
                questionIds = ids,
                answers = answers,
                depth = json.optInt("depth", 0).coerceIn(0, 2),
                completedDepth = json.optInt("completedDepth", -1).coerceIn(-1, 2),
                started = json.optBoolean("started", false),
                showReport = json.optBoolean("showReport", false),
                scenarioMode = json.optBoolean("scenarioMode", false),
                currentQuestionIndex = json.optInt("currentQuestionIndex", 0).coerceAtLeast(0)
            )
        }.getOrNull()
    }

    suspend fun save(context: Context, accessToken: String, progress: Progress): Boolean = withContext(Dispatchers.IO) {
        val key = storageKey(accessToken) ?: return@withContext false
        val ids = progress.questionIds.distinct()
        val answers = JSONObject().apply {
            progress.answers.filterKeys { it in ids }.forEach { (id, value) ->
                if (value in 1..5) put(id, value)
            }
        }
        val json = JSONObject()
            .put("questionIds", JSONArray(ids))
            .put("answers", answers)
            .put("depth", progress.depth.coerceIn(0, 2))
            .put("completedDepth", progress.completedDepth.coerceIn(-1, 2))
            .put("started", progress.started)
            .put("showReport", progress.showReport)
            .put("scenarioMode", progress.scenarioMode)
            .put("currentQuestionIndex", progress.currentQuestionIndex.coerceAtLeast(0))
        val encrypted = runCatching { encrypt(json.toString()) }.getOrNull()
            ?: return@withContext false
        // commit() is intentionally used on Dispatchers.IO so the latest answer is
        // durably written before this checkpoint operation reports completion.
        preferences(context).edit().putString(key, encrypted).commit()
    }

    fun clear(context: Context, accessToken: String) {
        storageKey(accessToken)?.let { preferences(context).edit().remove(it).apply() }
    }
}
