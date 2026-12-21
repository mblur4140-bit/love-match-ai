package com.lovematchai

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.realtime.broadcast
import io.github.jan.supabase.realtime.broadcastFlow
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.presenceDataFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import android.os.SystemClock
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
internal data class WorldPresenceMarker(val online: Boolean = true)

@Serializable
internal data class WorldPlayerStateWire(
    @SerialName("player_id") val playerId: String,
    val nickname: String,
    @SerialName("avatar_gender") val avatarGender: String,
    @SerialName("avatar_style") val avatarStyle: Int,
    val x: Float,
    val y: Float,
    val facing: String,
    val sequence: Long
)

@Serializable
internal data class WorldPlayerMoveWire(
    @SerialName("player_id") val playerId: String,
    val x: Float,
    val y: Float,
    val facing: String,
    val sequence: Long
)

@Serializable
internal data class WorldPlayerLeaveWire(
    @SerialName("player_id") val playerId: String
)

/**
 * Ephemeral world transport. Character positions are Broadcast-only; no movement
 * packet is written to Postgres. Lobby membership/lease operations remain RPC-only.
 */
internal class WorldRealtimeSession(
    connection: SupabaseConnection,
    lobbyId: String,
    private val playerId: String
) {
    private val client = createSupabaseClient(
        supabaseUrl = connection.baseUrl,
        supabaseKey = connection.anonKey
    ) {
        install(Realtime) { jwtToken = connection.accessToken }
    }

    private val channel = client.channel("world:lobby:$lobbyId") {
        isPrivate = true
        presence { key = java.util.UUID.randomUUID().toString() }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val states = MutableStateFlow<Map<String, WorldPlayerStateWire>>(emptyMap())
    private val remoteState = MutableStateFlow<List<WorldPlayerStateWire>>(emptyList())
    private val online = MutableStateFlow(0)
    private val lastSeenAt = mutableMapOf<String, Long>()
    private var collectorsStarted = false

    val remotePlayers: StateFlow<List<WorldPlayerStateWire>> = remoteState.asStateFlow()
    val onlineCount: StateFlow<Int> = online.asStateFlow()

    private val stateFlow = channel.broadcastFlow<WorldPlayerStateWire>(event = "player_state")
    private val moveFlow = channel.broadcastFlow<WorldPlayerMoveWire>(event = "player_move")
    private val leaveFlow = channel.broadcastFlow<WorldPlayerLeaveWire>(event = "player_leave")
    private val presenceFlow = channel.presenceDataFlow<WorldPresenceMarker>()

    private fun publishRemoteState() {
        remoteState.value = states.value.values
            .filter { it.playerId != playerId }
            .sortedBy { it.playerId }
    }

    private fun startCollectors() {
        if (collectorsStarted) return
        collectorsStarted = true
        scope.launch {
            stateFlow.collect { state ->
                if (state.playerId.isBlank() || state.playerId == playerId ||
                    state.nickname.isBlank() || state.nickname.length > 20 ||
                    !WorldLobbyContract.isValidCoordinate(state.x) ||
                    !WorldLobbyContract.isValidCoordinate(state.y)) return@collect
                val previous = states.value[state.playerId]
                if (previous != null && state.sequence < previous.sequence) return@collect
                if (state.facing !in setOf("UP", "DOWN", "LEFT", "RIGHT") ||
                    state.avatarStyle !in 0..7) return@collect
                states.value = states.value + (state.playerId to state)
                lastSeenAt[state.playerId] = SystemClock.elapsedRealtime()
                publishRemoteState()
            }
        }
        scope.launch {
            moveFlow.collect { move ->
                val old = states.value[move.playerId] ?: return@collect
                if (move.playerId == playerId || move.sequence <= old.sequence ||
                    !WorldLobbyContract.isValidCoordinate(move.x) ||
                    !WorldLobbyContract.isValidCoordinate(move.y)) return@collect
                states.value = states.value + (move.playerId to old.copy(
                    x = move.x, y = move.y, facing = move.facing, sequence = move.sequence
                ))
                lastSeenAt[move.playerId] = SystemClock.elapsedRealtime()
                publishRemoteState()
            }
        }
        scope.launch {
            leaveFlow.collect { leave ->
                if (leave.playerId.isNotBlank() && leave.playerId != playerId) {
                    states.value = states.value - leave.playerId
                    lastSeenAt.remove(leave.playerId)
                    publishRemoteState()
                }
            }
        }
        scope.launch {
            presenceFlow.collect { presences -> online.value = presences.size.coerceAtMost(WorldLobbyContract.MAX_PLAYERS_PER_LOBBY) }
        }
        scope.launch {
            while (true) {
                delay(15_000L)
                val cutoff = SystemClock.elapsedRealtime() - 75_000L
                val expired = lastSeenAt.filterValues { it < cutoff }.keys
                if (expired.isNotEmpty()) {
                    expired.forEach { lastSeenAt.remove(it) }
                    states.value = states.value - expired
                    publishRemoteState()
                }
            }
        }
    }

    suspend fun connect(initialState: WorldPlayerStateWire) {
        require(initialState.playerId == playerId) { "Player identity mismatch." }
        startCollectors()
        channel.subscribe(blockUntilSubscribed = true)
        channel.track(buildJsonObject { put("online", true) })
        announce(initialState)
    }

    suspend fun announce(state: WorldPlayerStateWire) {
        require(state.playerId == playerId) { "A client may announce only its own player identity." }
        channel.broadcast(event = "player_state", message = state)
    }

    suspend fun move(x: Float, y: Float, facing: String, sequence: Long) {
        if (!WorldLobbyContract.isValidCoordinate(x) ||
            !WorldLobbyContract.isValidCoordinate(y) || sequence < 0L) return
        channel.broadcast(
            event = "player_move",
            message = WorldPlayerMoveWire(playerId, x, y, facing, sequence)
        )
    }

    suspend fun close() {
        runCatching { channel.broadcast("player_leave", WorldPlayerLeaveWire(playerId)) }
        runCatching { channel.untrack() }
        runCatching { channel.unsubscribe() }
        scope.cancel()
        runCatching { client.realtime.disconnect() }
    }
}

/** Extracts the authenticated member UUID from the signed access-token subject. */
internal fun worldPlayerIdFromAccessToken(accessToken: String): String {
    val payload = accessToken.split('.').getOrNull(1) ?: return ""
    return runCatching {
        val decoded = android.util.Base64.decode(
            payload.replace('-', '+').replace('_', '/'),
            android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING
        )
        org.json.JSONObject(String(decoded, Charsets.UTF_8)).optString("sub")
    }.getOrDefault("")
}
