package com.lovematchai

import android.os.SystemClock
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private data class FriendPresence(val id: String, val nickname: String, val online: Boolean)

private object FriendPresenceApi {
    private suspend fun rpc(connection: SupabaseConnection, name: String, body: JSONObject = JSONObject()): String =
        withContext(Dispatchers.IO) {
            val http = (URL(connection.baseUrl.trimEnd('/') + "/rest/v1/rpc/" + name).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 10000
                readTimeout = 10000
                doOutput = true
                setRequestProperty("apikey", connection.anonKey)
                setRequestProperty("Authorization", "Bearer ${connection.accessToken}")
                setRequestProperty("Content-Type", "application/json")
            }
            try {
                http.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                val code = http.responseCode
                val response = (if (code in 200..299) http.inputStream else http.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code !in 200..299) throw IllegalStateException("친구 접속 상태를 확인하지 못했어요. ($code)")
                response
            } finally { http.disconnect() }
        }

    suspend fun setOnline(connection: SupabaseConnection, online: Boolean) {
        rpc(connection, "set_my_presence", JSONObject().put("p_online", online))
    }

    suspend fun friends(connection: SupabaseConnection): List<FriendPresence> {
        val rows = JSONArray(rpc(connection, "list_my_friend_presence"))
        return (0 until rows.length()).mapNotNull { index ->
            rows.optJSONObject(index)?.let { row ->
                FriendPresence(
                    row.optString("peer_id"),
                    row.optString("peer_nickname").ifBlank { "친구" },
                    row.optBoolean("is_online")
                )
            }
        }
    }
}

/**
 * Keeps presence alive only while the app is foregrounded. The server exposes
 * online state only to accepted friend connections; stale heartbeats expire.
 */
@Composable
internal fun FriendPresenceMonitor(
    connection: SupabaseConnection,
    appForeground: Boolean,
    modifier: Modifier = Modifier
) {
    val queue = remember(connection.accessToken) { mutableStateListOf<String>() }
    var visibleName by remember(connection.accessToken) { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            if (visibleName == null && queue.isNotEmpty()) {
                visibleName = queue.removeAt(0)
                delay(3600)
                visibleName = null
            } else {
                delay(100)
            }
        }
    }

    LaunchedEffect(connection.accessToken, appForeground) {
        if (connection.accessToken.isBlank()) return@LaunchedEffect
        if (!appForeground) {
            runCatching { FriendPresenceApi.setOnline(connection, false) }
            return@LaunchedEffect
        }

        var previous: Map<String, Boolean>? = null
        var lastHeartbeat = 0L
        try {
            while (isActive) {
                try {
                    val now = SystemClock.elapsedRealtime()
                    if (now - lastHeartbeat >= 30_000L) {
                        FriendPresenceApi.setOnline(connection, true)
                        lastHeartbeat = now
                    }
                    val current = FriendPresenceApi.friends(connection)
                    val old = previous
                    if (old != null) {
                        current.filter { it.online && old[it.id] == false }.forEach { friend ->
                            if (queue.size < 10 && friend.nickname !in queue && friend.nickname != visibleName) {
                                queue.add(friend.nickname)
                            }
                        }
                    }
                    previous = current.associate { it.id to it.online }
                } catch (_: Exception) {
                    // Keep polling after a temporary timeout or network interruption.
                }
                delay(15_000)
            }
        } catch (_: Exception) {
            // A transient network issue should not interrupt the app or assessment flow.
        } finally {
            withContext(NonCancellable) {
                runCatching { FriendPresenceApi.setOnline(connection, false) }
            }
        }
    }

    if (visibleName != null) {
        Card(
            modifier = modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF302747)),
            border = BorderStroke(1.dp, Color(0xFFD9B879)),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(color = Color(0xFF51436D), shape = RoundedCornerShape(13.dp)) {
                    Text("✦", Modifier.padding(horizontal = 11.dp, vertical = 8.dp), color = Color(0xFFFFD6A5), fontSize = 21.sp)
                }
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("별빛 친구 알림", color = Color(0xFFFFD6A5), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    Text("${visibleName}님이 접속했어요!", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("함께 LOVE MATCH WORLD를 탐험해 보세요.", color = Color(0xFFD8CFE3), fontSize = 10.sp)
                }
            }
        }
    }
}
