package com.lovematchai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Network adapter for the deployed server-authoritative world-lobby RPC contract.
 *
 * The existing AuthGate remains responsible for refreshing the access token.
 * Session IDs are lease credentials: keep the local assignment private and never
 * publish another member's session ID to Presence or Broadcast.
 */
internal data class WorldLobbyAssignment(
    val lobbyId: String,
    val memberCount: Int,
    val capacity: Int,
    val sessionId: String
) {
    val hasValidCapacity: Boolean
        get() = capacity == WorldLobbyContract.MAX_PLAYERS_PER_LOBBY &&
            memberCount in 1..capacity &&
            lobbyId.isNotBlank() &&
            sessionId.isNotBlank()
}

/** Public-safe fields returned by the membership-scoped profile RPC. */
internal data class WorldLobbyMember(
    val playerId: String,
    val nickname: String,
    val avatarGender: String,
    val avatarStyle: Int
) {
    fun isValid(): Boolean =
        playerId.isNotBlank() &&
            nickname.isNotBlank() &&
            nickname.length <= 20 &&
            avatarGender in setOf("female", "male") &&
            avatarStyle in 0..7
}

internal class WorldLobbyApiException(
    message: String,
    val httpStatus: Int? = null
) : IllegalStateException(message)

internal object WorldLobbyApi {
    private const val ALLOCATE_RPC = "allocate_world_lobby"
    private const val HEARTBEAT_RPC = "heartbeat_world_lobby"
    private const val RELEASE_RPC = "release_world_lobby"
    private const val PROFILES_RPC = "world_lobby_profiles"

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
            capacity = row.optInt("capacity", -1),
            sessionId = row.optString("session_id")
        )
        if (!assignment.hasValidCapacity) {
            throw WorldLobbyApiException("서버가 올바르지 않은 로비 배정 정보를 반환했어요.")
        }
        return assignment
    }

    /** Renew only this authenticated device/session's 90-second lease. */
    suspend fun heartbeat(connection: SupabaseConnection, sessionId: String): Boolean {
        require(sessionId.isNotBlank()) { "A lobby session is required." }
        return parseBoolean(rpc(
            connection,
            HEARTBEAT_RPC,
            JSONObject().put("p_session_id", sessionId)
        ))
    }

    /** Release only this session; a stale device cannot release a newer login. */
    suspend fun release(connection: SupabaseConnection, sessionId: String): Boolean {
        require(sessionId.isNotBlank()) { "A lobby session is required." }
        return parseBoolean(rpc(
            connection,
            RELEASE_RPC,
            JSONObject().put("p_session_id", sessionId)
        ))
    }

    /**
     * Returns only the display fields approved by the server's profile-visibility
     * policy. The RPC also returns session_id for compatibility, but this client
     * deliberately discards every member's session credential.
     */
    suspend fun profiles(connection: SupabaseConnection): List<WorldLobbyMember> {
        val raw = rpc(connection, PROFILES_RPC)
        return try {
            val rows = JSONArray(raw)
            buildList {
                for (index in 0 until rows.length()) {
                    val row = rows.optJSONObject(index) ?: continue
                    val member = WorldLobbyMember(
                        playerId = row.optString("player_id"),
                        nickname = row.optString("nickname"),
                        avatarGender = row.optString("avatar_gender"),
                        avatarStyle = row.optInt("avatar_style", -1)
                    )
                    if (member.isValid()) add(member)
                }
            }
        } catch (_: Exception) {
            throw WorldLobbyApiException("월드 회원 정보를 해석할 수 없어요.")
        }
    }

    private fun parseBoolean(raw: String): Boolean = when (raw.trim().lowercase()) {
        "true" -> true
        "false" -> false
        else -> throw WorldLobbyApiException("로비 세션 응답을 해석할 수 없어요.")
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
