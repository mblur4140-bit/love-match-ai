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
    suspend fun refresh(connection: SupabaseConnection): AdRuntimeConfig = withContext(Dispatchers.IO) {
        val http = (URL(connection.baseUrl.trimEnd('/') + "/rest/v1/rpc/get_ad_runtime_config")
            .openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 12000
            readTimeout = 12000
            setRequestProperty("apikey", connection.anonKey)
            setRequestProperty("Authorization", "Bearer ${connection.accessToken}")
            setRequestProperty("Content-Type", "application/json")
            doOutput = true
        }
        try {
            http.outputStream.use { it.write("{}".toByteArray(Charsets.UTF_8)) }
            val code = http.responseCode
            val body = (if (code in 200..299) http.inputStream else http.errorStream)
                ?.bufferedReader()?.use { it.readText() }.orEmpty()
            check(code in 200..299) { "광고 설정을 불러오지 못했습니다. ($code)" }
            val json = JSONObject(body)
            AdRuntimeConfig(
                globalEnabled = json.optBoolean("global_enabled", false),
                testMode = json.optBoolean("test_mode", true),
                pointsEnabled = json.optBoolean("points_enabled", true),
                reportsEnabled = json.optBoolean("reports_enabled", true),
                pointsAdUnitId = json.optString("points_ad_unit_id", "ca-app-pub-3940256099942544/5224354917"),
                reportAdUnitId = json.optString("report_ad_unit_id", "ca-app-pub-3940256099942544/5224354917")
            ).also { AppFeatureFlags.updateAdRuntimeConfig(it) }
        } finally { http.disconnect() }
    }
    suspend fun adminUpdate(connection: SupabaseConnection, config: AdRuntimeConfig): AdRuntimeConfig = withContext(Dispatchers.IO) {
        val http = (URL(connection.baseUrl.trimEnd('/') + "/rest/v1/rpc/admin_update_ad_runtime_config")
            .openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 12000
            readTimeout = 12000
            setRequestProperty("apikey", connection.anonKey)
            setRequestProperty("Authorization", "Bearer ${connection.accessToken}")
            setRequestProperty("Content-Type", "application/json")
            doOutput = true
        }
        try {
            val body = JSONObject().apply {
                put("p_global_enabled", config.globalEnabled)
                put("p_test_mode", config.testMode)
                put("p_points_enabled", config.pointsEnabled)
                put("p_reports_enabled", config.reportsEnabled)
                put("p_points_ad_unit_id", config.pointsAdUnitId)
                put("p_report_ad_unit_id", config.reportAdUnitId)
            }.toString()
            http.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = http.responseCode
            val response = (if (code in 200..299) http.inputStream else http.errorStream)
                ?.bufferedReader()?.use { it.readText() }.orEmpty()
            check(code in 200..299) { "광고 설정 저장 실패 ($code): $response" }
            val json = JSONObject(response)
            AdRuntimeConfig(
                globalEnabled = json.optBoolean("global_enabled", false),
                testMode = json.optBoolean("test_mode", true),
                pointsEnabled = json.optBoolean("points_enabled", true),
                reportsEnabled = json.optBoolean("reports_enabled", true),
                pointsAdUnitId = json.optString("points_ad_unit_id", "ca-app-pub-3940256099942544/5224354917"),
                reportAdUnitId = json.optString("report_ad_unit_id", "ca-app-pub-3940256099942544/5224354917")
            ).also { AppFeatureFlags.updateAdRuntimeConfig(it) }
        } finally { http.disconnect() }
    }

}
