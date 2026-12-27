package com.lovematchai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

internal data class AdRuntimeConfig(
    val globalEnabled: Boolean = false,
    val testMode: Boolean = true,
    val pointsEnabled: Boolean = true,
    val reportsEnabled: Boolean = true,
    val pointsAdUnitId: String = "ca-app-pub-3940256099942544/5224354917",
    val reportAdUnitId: String = "ca-app-pub-3940256099942544/5224354917"
)

internal object AdRuntimeConfigApi {
    private suspend fun post(
        connection: SupabaseConnection,
        rpc: String,
        requestBody: String
    ): String {
        val response = connection.authorizedRequest { bearerToken ->
            withContext(Dispatchers.IO) {
                val http = (URL(connection.baseUrl.trimEnd('/') + "/rest/v1/rpc/" + rpc)
                    .openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 12000
                    readTimeout = 12000
                    setRequestProperty("apikey", connection.anonKey)
                    setRequestProperty("Authorization", "Bearer $bearerToken")
                    setRequestProperty("Content-Type", "application/json")
                    doOutput = true
                }
                try {
                    http.outputStream.use { it.write(requestBody.toByteArray(Charsets.UTF_8)) }
                    val code = http.responseCode
                    val body = (if (code in 200..299) http.inputStream else http.errorStream)
                        ?.bufferedReader()?.use { it.readText() }.orEmpty()
                    SupabaseHttpResponse(code, body)
                } finally {
                    http.disconnect()
                }
            }
        }
        check(response.statusCode in 200..299) {
            "광고 설정 요청에 실패했습니다. (${response.statusCode}): ${response.body}"
        }
        return response.body
    }

    suspend fun refresh(connection: SupabaseConnection): AdRuntimeConfig {
        val json = JSONObject(post(connection, "get_ad_runtime_config", "{}"))
        return AdRuntimeConfig(
            globalEnabled = json.optBoolean("global_enabled", false),
            testMode = json.optBoolean("test_mode", true),
            pointsEnabled = json.optBoolean("points_enabled", true),
            reportsEnabled = json.optBoolean("reports_enabled", true),
            pointsAdUnitId = json.optString("points_ad_unit_id", "ca-app-pub-3940256099942544/5224354917"),
            reportAdUnitId = json.optString("report_ad_unit_id", "ca-app-pub-3940256099942544/5224354917")
        ).also { AppFeatureFlags.updateAdRuntimeConfig(it) }
    }

    suspend fun adminUpdate(connection: SupabaseConnection, config: AdRuntimeConfig): AdRuntimeConfig {
        val body = JSONObject().apply {
            put("p_global_enabled", config.globalEnabled)
            put("p_test_mode", config.testMode)
            put("p_points_enabled", config.pointsEnabled)
            put("p_reports_enabled", config.reportsEnabled)
            put("p_points_ad_unit_id", config.pointsAdUnitId)
            put("p_report_ad_unit_id", config.reportAdUnitId)
        }.toString()
        val json = JSONObject(post(connection, "admin_update_ad_runtime_config", body))
        return AdRuntimeConfig(
            globalEnabled = json.optBoolean("global_enabled", false),
            testMode = json.optBoolean("test_mode", true),
            pointsEnabled = json.optBoolean("points_enabled", true),
            reportsEnabled = json.optBoolean("reports_enabled", true),
            pointsAdUnitId = json.optString("points_ad_unit_id", "ca-app-pub-3940256099942544/5224354917"),
            reportAdUnitId = json.optString("report_ad_unit_id", "ca-app-pub-3940256099942544/5224354917")
        ).also { AppFeatureFlags.updateAdRuntimeConfig(it) }
    }
}}
