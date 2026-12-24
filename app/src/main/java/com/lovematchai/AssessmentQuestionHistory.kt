package com.lovematchai

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.UUID

private val Context.assessmentHistoryDataStore by preferencesDataStore(name = "assessment_question_history_local")

/**
 * Cloud history is the source of truth across devices; DataStore is an offline safety net.
 * A question is marked seen when it is issued, so closing the app cannot make it repeat.
 */
internal object AssessmentQuestionHistory {
    private suspend fun localKey(
        context: Context,
        connection: SupabaseConnection,
        assessmentKey: String
    ) = stringSetPreferencesKey("seen_${accountNamespace(context, connection)}_$assessmentKey")

    private suspend fun accountNamespace(context: Context, connection: SupabaseConnection): String {
        // Prefer the stable Supabase user UUID so account switching never mixes local histories.
        val subject = runCatching {
            val payload = connection.accessToken.split(".").getOrNull(1) ?: error("JWT payload missing")
            val decoded = Base64.decode(payload, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
            JSONObject(String(decoded, Charsets.UTF_8)).optString("sub")
        }.getOrDefault("").takeIf { it.isNotBlank() }
        val identity = subject ?: context.authDataStore.data.first()[AuthEmailKey]
            .orEmpty().trim().lowercase().takeIf { it.isNotBlank() }
            ?: context.getSharedPreferences("assessment_history_identity", Context.MODE_PRIVATE).let { prefs ->
                prefs.getString("installation_id", null) ?: UUID.randomUUID().toString().also {
                    prefs.edit().putString("installation_id", it).apply()
                }
            }
        val digest = MessageDigest.getInstance("SHA-256").digest(identity.toByteArray(Charsets.UTF_8))
        return digest.take(12).joinToString("") { "%02x".format(it) }
    }

    suspend fun loadSeen(
        context: Context,
        connection: SupabaseConnection,
        assessmentKey: String
    ): Set<String> {
        val key = localKey(context, connection, assessmentKey)
        val local = context.assessmentHistoryDataStore.data.first()[key].orEmpty()
        val remote = runCatching { fetchRemote(connection, assessmentKey) }.getOrNull()
        if (remote == null) return local

        val merged = local + remote
        if (merged != local) {
            context.assessmentHistoryDataStore.edit { it[key] = merged }
        }
        val missingOnServer = local - remote
        if (missingOnServer.isNotEmpty()) {
            runCatching { recordRemote(connection, assessmentKey, missingOnServer) }
        }
        return merged
    }

    /**
     * Returns the active rotation key and questions already issued in that cycle.
     * Legacy history is treated as cycle zero; later cycles use isolated keys.
     */
    suspend fun loadCurrentCycle(
        context: Context, connection: SupabaseConnection, assessmentKey: String, allQuestionIds: Set<String>
    ): Pair<String, Set<String>> {
        val legacy = loadSeen(context, connection, assessmentKey)
        val prefix = "__rotation_cycle__:"
        val cycle = legacy.asSequence().filter { it.startsWith(prefix) }
            .mapNotNull { it.removePrefix(prefix).toIntOrNull() }.maxOrNull() ?: 0
        val legacyQuestions = legacy.filter { it in allQuestionIds }.toSet()
        val activeKey = if (cycle == 0) assessmentKey else "${assessmentKey}_cycle_${cycle}"
        var seen = if (cycle == 0) legacyQuestions else loadSeen(context, connection, activeKey).intersect(allQuestionIds)
        if (seen.containsAll(allQuestionIds)) {
            val nextCycle = cycle + 1
            recordSeen(context, connection, assessmentKey, setOf("$prefix$nextCycle"))
            val nextKey = "${assessmentKey}_cycle_${nextCycle}"
            seen = loadSeen(context, connection, nextKey).intersect(allQuestionIds)
            return nextKey to seen
        }
        return activeKey to seen
    }
    suspend fun recordSeen(
        context: Context,
        connection: SupabaseConnection,
        assessmentKey: String,
        questionIds: Collection<String>
    ) {
        if (questionIds.isEmpty()) return
        val key = localKey(context, connection, assessmentKey)
        context.assessmentHistoryDataStore.edit { preferences ->
            preferences[key] = preferences[key].orEmpty() + questionIds
        }
        runCatching { recordRemote(connection, assessmentKey, questionIds.toSet()) }
    }

    suspend fun clearLocal(
        context: Context,
        connection: SupabaseConnection,
        assessmentKey: String
    ) {
        val key = localKey(context, connection, assessmentKey)
        context.assessmentHistoryDataStore.edit { preferences ->
            preferences.remove(key)
        }
    }

    private suspend fun fetchRemote(connection: SupabaseConnection, assessmentKey: String): Set<String> =
        withContext(Dispatchers.IO) {
            val path = "/rest/v1/assessment_question_history?select=question_id&assessment_key=eq.$assessmentKey"
            val http = (URL(connection.baseUrl.trimEnd('/') + path).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 12000
                readTimeout = 12000
                setRequestProperty("apikey", connection.anonKey)
                setRequestProperty("Authorization", "Bearer ${connection.accessToken}")
            }
            try {
                val code = http.responseCode
                val body = (if (code in 200..299) http.inputStream else http.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code !in 200..299) throw IllegalStateException("질문 이력을 불러오지 못했습니다. ($code)")
                val rows = JSONArray(body)
                buildSet { for (i in 0 until rows.length()) add(rows.getJSONObject(i).optString("question_id")) }
            } finally {
                http.disconnect()
            }
        }

    private suspend fun recordRemote(
        connection: SupabaseConnection,
        assessmentKey: String,
        questionIds: Set<String>
    ) = withContext(Dispatchers.IO) {
        val rows = JSONArray()
        questionIds.forEach { id ->
            rows.put(JSONObject().put("assessment_key", assessmentKey).put("question_id", id))
        }
        val http = (URL(connection.baseUrl.trimEnd('/') + "/rest/v1/assessment_question_history").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 12000
            readTimeout = 12000
            doOutput = true
            setRequestProperty("apikey", connection.anonKey)
            setRequestProperty("Authorization", "Bearer ${connection.accessToken}")
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Prefer", "resolution=ignore-duplicates,return=minimal")
        }
        try {
            http.outputStream.use { it.write(rows.toString().toByteArray(Charsets.UTF_8)) }
            val code = http.responseCode
            val body = (if (code in 200..299) http.inputStream else http.errorStream)
                ?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) throw IllegalStateException("질문 이력을 저장하지 못했습니다. ($code): " + body.take(160))
        } finally {
            http.disconnect()
        }
    }
}
