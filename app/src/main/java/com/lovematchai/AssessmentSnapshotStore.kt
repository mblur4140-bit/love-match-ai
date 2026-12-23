package com.lovematchai

import android.content.Context
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.util.UUID

/**
 * Append-only, account-scoped archive of completed assessment sessions.
 * Each record owns its question/answer payload; later retakes never overwrite it.
 */
internal object AssessmentSnapshotStore {
    const val MAX_RECORDS = 100

    data class Snapshot(
        val id: String,
        val type: String,
        val stage: Int,
        val title: String,
        val description: String,
        val createdAt: Long,
        val payload: JSONObject
    )

    private fun accountKey(accessToken: String): String? {
        val subject = runCatching {
            val payload = accessToken.split(".").getOrNull(1) ?: error("JWT payload missing")
            val decoded = Base64.decode(payload, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
            JSONObject(String(decoded, Charsets.UTF_8)).optString("sub")
        }.getOrDefault("").takeIf { it.isNotBlank() } ?: return null
        val digest = MessageDigest.getInstance("SHA-256").digest(subject.toByteArray(Charsets.UTF_8))
        val hash = digest.take(12).joinToString("") { "%02x".format(it) }
        return "assessment_snapshots_$hash"
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences("assessment_snapshots", Context.MODE_PRIVATE)

    fun load(context: Context, accessToken: String): List<Snapshot> {
        val key = accountKey(accessToken) ?: return emptyList()
        val raw = prefs(context).getString(key, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val row = array.optJSONObject(index) ?: return@mapNotNull null
                Snapshot(
                    id = row.optString("id"),
                    type = row.optString("type"),
                    stage = row.optInt("stage"),
                    title = row.optString("title"),
                    description = row.optString("description"),
                    createdAt = row.optLong("createdAt"),
                    payload = row.optJSONObject("payload") ?: JSONObject()
                )
            }.sortedByDescending { it.createdAt }
        }.getOrDefault(emptyList())
    }

    /**
     * Adds a completed-session snapshot. An identical last completion is ignored
     * to protect against duplicate UI callbacks; changed answers create a new record.
     */
    fun add(
        context: Context,
        accessToken: String,
        type: String,
        stage: Int,
        title: String,
        description: String,
        payload: JSONObject
    ) {
        val key = accountKey(accessToken) ?: return
        val current = load(context, accessToken)
        val payloadText = payload.toString()
        val duplicate = current.firstOrNull { it.type == type && it.stage == stage }
        if (duplicate != null && duplicate.payload.toString() == payloadText) return

        val snapshot = JSONObject()
            .put("id", UUID.randomUUID().toString())
            .put("type", type)
            .put("stage", stage)
            .put("title", title)
            .put("description", description)
            .put("createdAt", System.currentTimeMillis())
            .put("payload", JSONObject(payloadText))
        val updated = JSONArray().apply {
            put(snapshot)
            current.take(MAX_RECORDS - 1).forEach { old ->
                put(JSONObject()
                    .put("id", old.id)
                    .put("type", old.type)
                    .put("stage", old.stage)
                    .put("title", old.title)
                    .put("description", old.description)
                    .put("createdAt", old.createdAt)
                    .put("payload", old.payload))
            }
        }
        prefs(context).edit().putString(key, updated.toString()).apply()
    }
}
