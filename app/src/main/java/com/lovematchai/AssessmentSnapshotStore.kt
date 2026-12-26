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

    /**
     * Strictly decode the complete append-only store. A null result means the existing
     * data is unreadable; callers must not treat that state as an empty archive.
     */
    internal fun decode(raw: String): List<Snapshot>? = runCatching {
        val array = JSONArray(raw)
        (0 until array.length()).map { index ->
            val row = array.getJSONObject(index)
            val payload = if (row.has("payload")) row.getJSONObject("payload") else JSONObject()
            Snapshot(
                id = row.getString("id").also { require(it.isNotBlank()) },
                type = row.getString("type").also { require(it.isNotBlank()) },
                stage = row.getInt("stage"),
                title = row.getString("title"),
                description = row.optString("description"),
                createdAt = row.getLong("createdAt").also { require(it > 0L) },
                payload = JSONObject(payload.toString())
            )
        }.sortedByDescending { it.createdAt }
    }.getOrNull()

    /** Existing unreadable data is a hard stop, not an empty starting point. */
    internal fun recordsBeforeAppend(
        raw: String?, decoder: (String) -> List<Snapshot>? = { decode(it) }
    ): List<Snapshot>? = if (raw == null) emptyList() else decoder(raw)

    fun load(context: Context, accessToken: String): List<Snapshot> {
        val key = accountKey(accessToken) ?: return emptyList()
        val raw = prefs(context).getString(key, null) ?: return emptyList()
        return decode(raw).orEmpty()
    }

    /** Adds one new immutable record for every completed assessment event. */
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
        val raw = prefs(context).getString(key, null)
        val current = recordsBeforeAppend(raw) ?: run {
            android.util.Log.w("AssessmentSnapshotStore", "Unreadable snapshot archive preserved; append skipped")
            return
        }
        val snapshot = JSONObject()
            .put("id", UUID.randomUUID().toString())
            .put("type", type)
            .put("stage", stage)
            .put("title", title)
            .put("description", description)
            .put("createdAt", System.currentTimeMillis())
            .put("payload", JSONObject(payload.toString()))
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
