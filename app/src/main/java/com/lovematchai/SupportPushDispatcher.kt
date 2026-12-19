package com.lovematchai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Sends a best-effort push after a support message has been committed. */
internal object SupportPushDispatcher {
    suspend fun notifyLatestMessage(connection: SupabaseConnection, ticketId: String) = withContext(Dispatchers.IO) {
        runCatching {
            val messageIdResponse = request(
                connection.baseUrl.trimEnd('/') + "/rest/v1/rpc/support_latest_message_id",
                connection.anonKey,
                connection.accessToken,
                JSONObject().put("p_ticket_id", ticketId)
            )
            val messageId = messageIdResponse.trim().removeSurrounding("\"")
            require(messageId.matches(Regex("[0-9a-fA-F-]{36}"))) { "최신 문의 메시지 ID를 확인하지 못했습니다." }
            request(
                connection.baseUrl.trimEnd('/') + "/functions/v1/send-support-push",
                connection.anonKey,
                connection.accessToken,
                JSONObject().put("message_id", messageId)
            )
        }
    }

    private fun request(url: String, key: String, accessToken: String, body: JSONObject): String {
        val http = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 12000
            readTimeout = 12000
            setRequestProperty("apikey", key)
            setRequestProperty("Authorization", "Bearer $accessToken")
            setRequestProperty("Content-Type", "application/json")
            doOutput = true
        }
        return try {
            http.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = http.responseCode
            val stream = if (code in 200..299) http.inputStream else http.errorStream
            val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) throw IllegalStateException("푸시 전송 요청 실패 ($code): ${response.take(120)}")
            response
        } finally { http.disconnect() }
    }
}
