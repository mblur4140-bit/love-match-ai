package com.lovematchai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Network adapter for the server-authoritative world-lobby RPC contract.
 *
 * The matching SQL RPCs and Realtime authorization remain a reviewed draft and must
 * be deployed before this adapter can connect successfully. HomeScreen retries safely
 * and retains the existing visitor fallback while the server contract is unavailable.
 * The existing AuthGate remains responsible for refreshing the access token.
 */
internal data class WorldLobbyAssignment(
    val lobbyId: String,
    val memberCount: Int,
    val capacity: Int
) {
    val hasValidCapacity: Boolean
        get() = capacity == WorldLobbyContract.MAX_PLAYERS_PER_LOBBY &&
            memberCount in 1..capacity &&
            lobbyId.isNotBlank()
}

internal class WorldLobbyApiException(
    message: String,
    val httpStatus: Int? = null
) : IllegalStateException(message)

internal object WorldLobbyApi {
    private const val ALLOCATE_RPC = "allocate_world_lobby"
    private const val HEARTBEAT_RPC = "heartbeat_world_lobby"
    private const val RELEASE_RPC = "release_world_lobby"

    private suspend fun rpc(
        connection: SupabaseConnection,
        functionName: String,
        body: JSONObject = JSONObject()
    ): String = withContext(Dispatchers.IO) {
        if (connection.accessToken.isBlank()) {
            throw WorldLobbyApiException("로그인이 필요해요.")
        }

        val http = (URL(
            connection.baseUrl.trimEnd('/') + "/rest/v1/rpc/" + functionName
        ).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 10_000
            readTimeout = 10_000
            doOutput = true
            setRequestProperty("apikey", connection.anonKey)
            setRequestProperty("Authorization", "Bearer ${connection.accessToken}")
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
        }

        try {
            http.outputStream.use {
                it.write(body.toString().toByteArray(Charsets.UTF_8))
            }
            val status = http.responseCode
            val response = (if (status in 200..299) http.inputStream else http.errorStream)
                ?.bufferedReader()?.use { it.readText() }.orEmpty()

            if (status !in 200..299) {
                throw WorldLobbyApiException(
                    "월드 로비 서버 요청에 실패했어요. ($status)",
                    status
                )
            }
            response
        } catch (error: WorldLobbyApiException) {
            throw error
        } catch (_: Exception) {
            throw WorldLobbyApiException("네트워크 연결을 확인한 뒤 다시 시도해 주세요.")
        } finally {
            http.disconnect()
        }
    }

    /**
     * The server derives the member identity from auth.uid(). The client never
     * supplies a user ID or chooses a lobby UUID.
     */
    suspend fun allocate(
        connection: SupabaseConnection,
        partyId: String? = null
    ): WorldLobbyAssignment {
        val body = JSONObject()
        if (!partyId.isNullOrBlank()) body.put("p_party_id", partyId)
        val raw = rpc(connection, ALLOCATE_RPC, body)
        val row = parseSingleObject(raw)
        val assignment = WorldLobbyAssignment(
            lobbyId = row.optString("lobby_id"),
            memberCount = row.optInt("member_count", -1),
            capacity = row.optInt("capacity", -1)
        )
        if (!assignment.hasValidCapacity) {
            throw WorldLobbyApiException("서버가 올바르지 않은 로비 배정 정보를 반환했어요.")
        }
        return assignment
    }

    suspend fun heartbeat(connection: SupabaseConnection): Boolean {
        return rpc(connection, HEARTBEAT_RPC).trim().toBooleanStrictOrNull()
            ?: throw WorldLobbyApiException("월드 접속 갱신 응답이 올바르지 않아요.")
    }

    suspend fun release(connection: SupabaseConnection) {
        rpc(connection, RELEASE_RPC)
    }

    private fun parseSingleObject(raw: String): JSONObject {
        return try {
            when {
                raw.trimStart().startsWith("{") -> JSONObject(raw)
                raw.trimStart().startsWith("[") -> {
                    val rows = JSONArray(raw)
                    if (rows.length() != 1) error("Expected one allocation row.")
                    rows.getJSONObject(0)
                }
                else -> error("Unexpected allocation response.")
            }
        } catch (_: Exception) {
            throw WorldLobbyApiException("로비 배정 응답을 해석할 수 없어요.")
        }
    }
}
