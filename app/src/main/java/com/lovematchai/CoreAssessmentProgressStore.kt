package com.lovematchai

import android.content.Context
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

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

    private fun preferences(context: Context) =
        context.getSharedPreferences("core_assessment_progress", Context.MODE_PRIVATE)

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

    fun load(context: Context, accessToken: String): Progress? {
        val key = storageKey(accessToken) ?: return null
        val raw = preferences(context).getString(key, null) ?: return null
        return runCatching {
            val json = JSONObject(raw)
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

    fun save(context: Context, accessToken: String, progress: Progress) {
        val key = storageKey(accessToken) ?: return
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
        preferences(context).edit().putString(key, json.toString()).apply()
    }

    fun clear(context: Context, accessToken: String) {
        storageKey(accessToken)?.let { preferences(context).edit().remove(it).apply() }
    }
}
