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

    // Hash the signed-in account identifier so raw email addresses are never stored in preference keys.
    private fun key(accountScope: String, relationship: RelationshipContext, level: Int): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest(accountScope.trim().lowercase().toByteArray(Charsets.UTF_8))
        val accountHash = digest.take(12).joinToString("") { "%02x".format(it) }
        return "progress_${accountHash}_${relationship.name.lowercase()}_$level"
    }

    fun load(context: Context, accountScope: String, relationship: RelationshipContext, level: Int): Progress? {
        val raw = preferences(context).getString(key(accountScope, relationship, level), null) ?: return null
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
        val ids = JSONArray().apply { questionIds.forEach(::put) }
        val answerJson = JSONObject().apply {
            answers.forEach { (id, value) -> put(id, value.coerceIn(1, 5)) }
        }
        val json = JSONObject()
            .put("questionIds", ids)
            .put("answers", answerJson)
            .put("completedLevel", completedLevel.coerceIn(0, 3))
            .put("showResult", showResult)
        preferences(context).edit().putString(key(accountScope, relationship, level), json.toString()).apply()
    }

    fun clear(context: Context, accountScope: String, relationship: RelationshipContext, level: Int) {
        preferences(context).edit().remove(key(accountScope, relationship, level)).apply()
    }
}
