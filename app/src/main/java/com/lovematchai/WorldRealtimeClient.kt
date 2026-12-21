package com.lovematchai

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.realtime.decodeJoinsAs
import io.github.jan.supabase.realtime.decodeLeavesAs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.util.UUID

/** Authenticated private-channel transport for one server-allocated lobby. */
internal object WorldRealtimeClientFactory {
    fun create(connection: SupabaseConnection) = createSupabaseClient(
        supabaseUrl = connection.baseUrl,
        supabaseKey = connection.anonKey
    ) {
        install(Realtime) { jwtToken = connection.accessToken }
    }
}

@Serializable
private data class WorldPresenceState(
    val playerId: String,
    val nickname: String,
    val avatarGender: String,
    val avatarStyle: Int,
    val x: Float,
    val y: Float,
    val facing: String,
    val sequence: Long
)

/**
 * Presence maintains the low-frequency roster. Movement is sent over Broadcast
 * and is never written to the database for each position update.
 */
internal class WorldLobbyRealtimeSession private constructor(
    private val client: io.github.jan.supabase.SupabaseClient,
    private val channel: io.github.jan.supabase.realtime.RealtimeChannel,
    private val localPlayerId: String,
    private val sessionId: String,
    private val sessionScope: CoroutineScope
) {
    private val reducer = WorldMovementReducer()
    private val remote = linkedMapOf<String, WorldRemotePlayer>()
    private val _remotePlayers = MutableStateFlow<List<WorldRemotePlayer>>(emptyList())
    val remotePlayers: StateFlow<List<WorldRemotePlayer>> = _remotePlayers.asStateFlow()
    private val jobs = mutableListOf<Job>()
    private var sequence = 0L
    private val rateLimiter = WorldMovementRateLimiter()

    private fun publishRoster() { _remotePlayers.value = remote.values.toList() }

    private fun facing(value: String): WorldFacing = when (value) {
        "↑", "UP" -> WorldFacing.UP
        "←", "LEFT" -> WorldFacing.LEFT
        "→", "RIGHT" -> WorldFacing.RIGHT
        else -> WorldFacing.DOWN
    }

    private fun acceptPresence(state: WorldPresenceState) {
        if (state.playerId == localPlayerId || state.playerId.isBlank() ||
            state.nickname.isBlank() || state.nickname.length > 20 ||
            state.avatarGender !in setOf("female", "male") ||
            state.avatarStyle !in 0..7 ||
            !WorldLobbyContract.isValidCoordinate(state.x) ||
            !WorldLobbyContract.isValidCoordinate(state.y) ||
            state.sequence < 0L
        ) return
        val player = WorldRemotePlayer(
            playerId = state.playerId,
            nickname = state.nickname,
            x = state.x,
            y = state.y,
            facing = facing(state.facing),
            appearance = SharedCharacterAppearance(
                avatarGender = state.avatarGender,
                avatarStyle = state.avatarStyle
            ),
            sequence = state.sequence
        )
        if (player.isValid()) {
            remote[state.playerId] = player
            reducer.accept(WorldPlayerMove(state.playerId, state.x, state.y, player.facing, state.sequence))
            publishRoster()
        }
    }

    private fun acceptMovement(payload: JsonObject) {
        val playerId = payload["player_id"]?.jsonPrimitive?.contentOrNull ?: return
        if (playerId == localPlayerId || playerId.isBlank()) return
        val x = payload["x"]?.jsonPrimitive?.contentOrNull?.toFloatOrNull() ?: return
        val y = payload["y"]?.jsonPrimitive?.contentOrNull?.toFloatOrNull() ?: return
        val direction = payload["facing"]?.jsonPrimitive?.contentOrNull ?: return
        val seq = payload["sequence"]?.jsonPrimitive?.contentOrNull?.toLongOrNull() ?: return
        val move = WorldPlayerMove(playerId, x, y, facing(direction), seq)
        if (!reducer.accept(move)) return
        val previous = remote[playerId] ?: return
        remote[playerId] = previous.copy(x = move.x, y = move.y, facing = move.facing, sequence = move.sequence)
        publishRoster()
    }

    suspend fun sendMovement(x: Float, y: Float, facing: String) {
        if (!WorldLobbyContract.isValidCoordinate(x) ||
            !WorldLobbyContract.isValidCoordinate(y) ||
            !rateLimiter.shouldSend(android.os.SystemClock.elapsedRealtime())
        ) return
        sequence += 1L
        val normalizedFacing = when (facing) {
            "↑" -> "UP"
            "←" -> "LEFT"
            "→" -> "RIGHT"
            else -> "DOWN"
        }
        channel.broadcast(
            event = "player_move",
            payload = buildJsonObject {
                put("player_id", localPlayerId)
                put("session_id", sessionId)
                put("x", x)
                put("y", y)
                put("facing", normalizedFacing)
                put("sequence", sequence)
            }
        )
    }

    suspend fun close() {
        jobs.forEach { it.cancel() }
        jobs.clear()
        sessionScope.cancel()
        runCatching { channel.untrack() }
        runCatching { client.realtime.removeChannel(channel) }
        remote.clear()
        reducer.clear()
        publishRoster()
    }

    companion object {
        suspend fun connect(
            connection: SupabaseConnection,
            assignment: WorldLobbyAssignment,
            nickname: String,
            avatarGender: String,
            avatarStyle: Int,
            x: Float,
            y: Float,
            facing: String
        ): WorldLobbyRealtimeSession {
            val playerId = runCatching {
                val encoded = connection.accessToken.split(".").getOrNull(1) ?: error("JWT payload missing")
                val decoded = android.util.Base64.decode(
                    encoded,
                    android.util.Base64.URL_SAFE or android.util.Base64.NO_PADDING or android.util.Base64.NO_WRAP
                )
                UUID.fromString(org.json.JSONObject(String(decoded, Charsets.UTF_8)).getString("sub")).toString()
            }.getOrElse { throw IllegalStateException("로그인 사용자 정보를 확인할 수 없어요.") }

            require(assignment.hasValidCapacity) { "유효하지 않은 월드 로비 배정입니다." }
            val client = WorldRealtimeClientFactory.create(connection)
            client.realtime.connect()
            val channel = client.realtime.createChannel("world:lobby:${assignment.lobbyId}") {
                isPrivate = true
                presence { key = playerId }
            }
            val sessionScope = CoroutineScope(SupervisorJob() + kotlinx.coroutines.Dispatchers.Default)
            val session = WorldLobbyRealtimeSession(client, channel, playerId, assignment.sessionId, sessionScope)

            session.jobs += sessionScope.launch {
                channel.presenceChangeFlow().collect { action ->
                    action.decodeJoinsAs<WorldPresenceState>().forEach(session::acceptPresence)
                    action.decodeLeavesAs<WorldPresenceState>().forEach { left ->
                        session.remote.remove(left.playerId)
                        session.reducer.forget(left.playerId)
                        session.publishRoster()
                    }
                }
            }
            session.jobs += sessionScope.launch {
                channel.broadcastFlow<JsonObject>(event = "player_move").collect(session::acceptMovement)
            }

            try {
                channel.join(blockUntilJoined = true)
                channel.track(
                    WorldPresenceState(
                        playerId = playerId,
                        nickname = nickname.trim().take(20).ifBlank { "모험가" },
                        avatarGender = avatarGender,
                        avatarStyle = avatarStyle.coerceIn(0, 7),
                        x = x.coerceIn(0f, 10_000f),
                        y = y.coerceIn(0f, 10_000f),
                        facing = facing,
                        sequence = 0L
                    )
                )
            } catch (error: Exception) {
                session.close()
                throw error
            }
            return session
        }
    }
}
