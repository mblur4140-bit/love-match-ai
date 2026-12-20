package com.lovematchai

import android.content.Context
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

private val Context.assessmentHistoryDataStore by preferencesDataStore(name = "assessment_question_history_local")

/**
 * Cloud history is the source of truth across devices; DataStore is an offline safety net.
 * A question is marked seen when it is issued, so closing the app cannot make it repeat.
 */
internal object AssessmentQuestionHistory {
    private fun localKey(assessmentKey: String) = stringSetPreferencesKey("seen_$assessmentKey")

    suspend fun loadSeen(
        context: Context,
        connection: SupabaseConnection,
        assessmentKey: String
    ): Set<String> {
        val local = context.assessmentHistoryDataStore.data.first()[localKey(assessmentKey)].orEmpty()
        val remote = runCatching { fetchRemote(connection, assessmentKey) }.getOrNull()
        if (remote == null) return local

        val merged = local + remote
        if (merged != local) {
            context.assessmentHistoryDataStore.edit { it[localKey(assessmentKey)] = merged }
        }
        val missingOnServer = local - remote
        if (missingOnServer.isNotEmpty()) {
            runCatching { recordRemote(connection, assessmentKey, missingOnServer) }
        }
        return merged
    }

    suspend fun recordSeen(
        context: Context,
        connection: SupabaseConnection,
        assessmentKey: String,
        questionIds: Collection<String>
    ) {
        if (questionIds.isEmpty()) return
        context.assessmentHistoryDataStore.edit { preferences ->
            val key = localKey(assessmentKey)
            preferences[key] = preferences[key].orEmpty() + questionIds
        }
        runCatching { recordRemote(connection, assessmentKey, questionIds.toSet()) }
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
