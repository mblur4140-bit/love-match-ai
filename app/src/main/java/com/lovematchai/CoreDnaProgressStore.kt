package com.lovematchai

import android.content.Context
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

/**
 * Account-scoped local checkpoint for CORE DNA.
 * Keeps only question IDs, numeric answers and stage navigation state.
 */
internal object CoreDnaProgressStore {
    data class Progress(
        val questionIds: List<String>,
        val answers: Map<String, Int>,
        val depth: Int,
        val completedDepth: Int,
        val scenarioMode: Boolean,
        val started: Boolean,
        val showReport: Boolean,
        val currentQuestionIndex: Int
    )

    private fun storageKey(accessToken: String): String? {
        val subject = runCatching {
            val payload = accessToken.split(".").getOrNull(1) ?: error("JWT payload missing")
            val decoded = Base64.decode(payload, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
            JSONObject(String(decoded, Charsets.UTF_8)).optString("sub")
        }.getOrDefault("").takeIf { it.isNotBlank() } ?: return null
        val digest = MessageDigest.getInstance("SHA-256").digest(subject.toByteArray(Charsets.UTF_8))
        val accountHash = digest.take(12).joinToString("") { "%02x".format(it) }
        return "core_dna_progress_v2_$accountHash"
    }

    private fun preferences(context: Context) =
        context.getSharedPreferences("core_dna_progress", Context.MODE_PRIVATE)

    fun clear(context: Context, accessToken: String) {
        val key = storageKey(accessToken) ?: return
        preferences(context).edit().remove(key).apply()
    }

    fun load(context: Context, accessToken: String): Progress? {
        val key = storageKey(accessToken) ?: return null
        val raw = preferences(context).getString(key, null) ?: return null
        return runCatching {
            val json = JSONObject(raw)
            val idsJson = json.optJSONArray("questionIds") ?: JSONArray()
            val ids = (0 until idsJson.length()).map { idsJson.getString(it) }
            val answersJson = json.optJSONObject("answers") ?: JSONObject()
            val answers = buildMap {
                val keys = answersJson.keys()
                while (keys.hasNext()) {
                    val id = keys.next()
                    val value = answersJson.optInt(id, 0)
                    if (value in 1..5 && id in ids) put(id, value)
                }
            }
            Progress(
                questionIds = ids,
                answers = answers,
                depth = json.optInt("depth", 0).coerceIn(0, 2),
                completedDepth = json.optInt("completedDepth", -1).coerceIn(-1, 2),
                scenarioMode = json.optBoolean("scenarioMode", false),
                started = json.optBoolean("started", false),
                showReport = json.optBoolean("showReport", false),
                currentQuestionIndex = json.optInt("currentQuestionIndex", 0).coerceAtLeast(0)
            )
        }.getOrNull()
    }

    fun save(
        context: Context,
        accessToken: String,
        questionIds: List<String>,
        answers: Map<String, Int>,
        depth: Int,
        completedDepth: Int,
        scenarioMode: Boolean,
        started: Boolean,
        showReport: Boolean,
        currentQuestionIndex: Int
    ) {
        val key = storageKey(accessToken) ?: return
        if (questionIds.isEmpty()) {
            preferences(context).edit().remove(key).apply()
            return
        }
        val validIds = questionIds.toSet()
        val answerJson = JSONObject().apply {
            answers.filter { (id, value) -> id in validIds && value in 1..5 }
                .forEach { (id, value) -> put(id, value) }
        }
        val json = JSONObject()
            .put("questionIds", JSONArray(questionIds))
            .put("answers", answerJson)
            .put("depth", depth.coerceIn(0, 2))
            .put("completedDepth", completedDepth.coerceIn(-1, 2))
            .put("scenarioMode", scenarioMode)
            .put("started", started)
            .put("showReport", showReport)
            .put("currentQuestionIndex", currentQuestionIndex.coerceAtLeast(0))
        preferences(context).edit().putString(key, json.toString()).apply()
    }
}
