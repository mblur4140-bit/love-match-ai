package com.lovematchai

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Private, on-device checkpoint for relationship NBTI.
 * Stores only question IDs and numeric answers; no profile or contact data.
 */
internal object RelationshipNbtiProgressStore {
    data class Progress(
        val questionIds: List<String>,
        val answers: Map<String, Int>,
        val completedLevel: Int,
        val showResult: Boolean
    )

    private fun preferences(context: Context) =
        context.getSharedPreferences("relationship_nbti_progress", Context.MODE_PRIVATE)

    // Use Supabase's stable JWT subject (user UUID), never an email address, as the account namespace.
    private fun key(accessToken: String, relationship: RelationshipContext, level: Int): String? {
        val subject = runCatching {
            val payload = accessToken.split(".").getOrNull(1) ?: error("JWT payload missing")
            val decoded = android.util.Base64.decode(
                payload,
                android.util.Base64.URL_SAFE or android.util.Base64.NO_PADDING or android.util.Base64.NO_WRAP
            )
            JSONObject(String(decoded, Charsets.UTF_8)).optString("sub")
        }.getOrDefault("").takeIf { it.isNotBlank() } ?: return null
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest(subject.toByteArray(Charsets.UTF_8))
        val accountHash = digest.take(12).joinToString("") { "%02x".format(it) }
        return "progress_${accountHash}_${relationship.name.lowercase()}_$level"
    }

    private fun completionKey(accessToken: String, relationship: RelationshipContext): String? {
        val subject = runCatching {
            val payload = accessToken.split(".").getOrNull(1) ?: error("JWT payload missing")
            val decoded = android.util.Base64.decode(
                payload,
                android.util.Base64.URL_SAFE or android.util.Base64.NO_PADDING or android.util.Base64.NO_WRAP
            )
            JSONObject(String(decoded, Charsets.UTF_8)).optString("sub")
        }.getOrDefault("").takeIf { it.isNotBlank() } ?: return null
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest(subject.toByteArray(Charsets.UTF_8))
        val accountHash = digest.take(12).joinToString("") { "%02x".format(it) }
        return "completed_" + accountHash + "_" + relationship.name.lowercase()
    }

    fun loadCompletedLevel(context: Context, accessToken: String, relationship: RelationshipContext): Int {
        val key = completionKey(accessToken, relationship) ?: return 0
        return preferences(context).getInt(key, 0).coerceIn(0, 3)
    }

    fun saveCompletedLevel(
        context: Context, accessToken: String, relationship: RelationshipContext, completedLevel: Int
    ) {
        val key = completionKey(accessToken, relationship) ?: return
        preferences(context).edit()
            .putInt(key, maxOf(loadCompletedLevel(context, accessToken, relationship), completedLevel.coerceIn(0, 3)))
            .apply()
    }

    fun load(context: Context, accessToken: String, relationship: RelationshipContext, level: Int): Progress? {
        val storageKey = key(accessToken, relationship, level) ?: return null
        val raw = preferences(context).getString(storageKey, null) ?: return null
        return runCatching {
            val json = JSONObject(raw)
            val idsJson = json.optJSONArray("questionIds") ?: JSONArray()
            val ids = (0 until idsJson.length()).map { idsJson.getString(it) }
            val answersJson = json.optJSONObject("answers") ?: JSONObject()
            val answers = buildMap {
                val keys = answersJson.keys()
                while (keys.hasNext()) {
                    val id = keys.next()
                    put(id, answersJson.optInt(id).coerceIn(1, 5))
                }
            }
            Progress(
                questionIds = ids,
                answers = answers,
                completedLevel = json.optInt("completedLevel", 0).coerceIn(0, 3),
                showResult = json.optBoolean("showResult", false)
            )
        }.getOrNull()
    }

    fun save(
        context: Context,
        accountScope: String,
        relationship: RelationshipContext,
        level: Int,
        questionIds: List<String>,
        answers: Map<String, Int>,
        completedLevel: Int,
        showResult: Boolean
    ) {
        if (questionIds.isEmpty()) return
        val storageKey = key(accountScope, relationship, level) ?: return
        val ids = JSONArray().apply { questionIds.forEach(::put) }
        val answerJson = JSONObject().apply {
            answers.forEach { (id, value) -> put(id, value.coerceIn(1, 5)) }
        }
        val json = JSONObject()
            .put("questionIds", ids)
            .put("answers", answerJson)
            .put("completedLevel", completedLevel.coerceIn(0, 3))
            .put("showResult", showResult)
        preferences(context).edit().putString(storageKey, json.toString()).apply()
    }

    fun clear(context: Context, accountScope: String, relationship: RelationshipContext, level: Int) {
        val storageKey = key(accountScope, relationship, level) ?: return
        preferences(context).edit().remove(storageKey).apply()
    }
}
