package com.lovematchai

import android.os.SystemClock
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.realtime.broadcast
import io.github.jan.supabase.realtime.broadcastFlow
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.presenceDataFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.concurrent.ConcurrentHashMap

@Serializable
internal data class WorldPresenceMarker(val online: Boolean = true)

@Serializable
internal data class WorldPlayerStateWire(
    @SerialName("player_id") val playerId: String,
    @SerialName("session_id") val sessionId: String,
    val x: Float,
    val y: Float,
    val facing: String,
    val sequence: Long
)

@Serializable
internal data class WorldPlayerMoveWire(
    @SerialName("player_id") val playerId: String,
    @SerialName("session_id") val sessionId: String,
    val x: Float,
    val y: Float,
    val facing: String,
    val sequence: Long
)

@Serializable
internal data class WorldPlayerLeaveWire(
    @SerialName("player_id") val playerId: String,
    @SerialName("session_id") val sessionId: String
)

@Serializable
internal data class WorldPlayerPingWire(
    @SerialName("player_id") val playerId: String,
    @SerialName("session_id") val sessionId: String
)

internal data class WorldRemotePlayerWire(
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
 * Ephemeral world transport. Positions and facing are Broadcast-only. Display
 * identity is loaded separately from a server RPC that enforces profile visibility.
 */
internal class WorldRealtimeSession(
    private val connection: SupabaseConnection,
    lobbyId: String,
    private val playerId: String,
    private val sessionId: String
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
    private val stateLock = Any()
    private val profileRefreshMutex = Mutex()
    private val states = MutableStateFlow<Map<String, WorldPlayerStateWire>>(emptyMap())
    private val profiles = MutableStateFlow<Map<String, WorldLobbyProfile>>(emptyMap())
    private val remoteState = MutableStateFlow<List<WorldRemotePlayerWire>>(emptyList())
    private val online = MutableStateFlow(0)
    private val lastSeenAt = ConcurrentHashMap<String, Long>()
    private val profileLookupAttempted = mutableSetOf<String>()
    private val lastPingResponseAt = ConcurrentHashMap<String, Long>()
    private var localState: WorldPlayerStateWire? = null
    private var lastProfileRefreshAt = 0L
    private var collectorsStarted = false

    val remotePlayers: StateFlow<List<WorldRemotePlayerWire>> = remoteState.asStateFlow()
    val onlineCount: StateFlow<Int> = online.asStateFlow()

    private val stateFlow = channel.broadcastFlow<WorldPlayerStateWire>(event = "player_state")
    private val moveFlow = channel.broadcastFlow<WorldPlayerMoveWire>(event = "player_move")
    private val leaveFlow = channel.broadcastFlow<WorldPlayerLeaveWire>(event = "player_leave")
    private val pingFlow = channel.broadcastFlow<WorldPlayerPingWire>(event = "player_ping")
    private val presenceFlow = channel.presenceDataFlow<WorldPresenceMarker>()

    private fun publishRemoteState() {
        val profileMap = profiles.value
        remoteState.value = states.value.values
            .asSequence()
            .filter { it.playerId != playerId }
            .mapNotNull { state ->
                val profile = profileMap[state.playerId] ?: return@mapNotNull null
                if (profile.sessionId != state.sessionId) return@mapNotNull null
                WorldRemotePlayerWire(
                    playerId = state.playerId,
                    nickname = profile.nickname,
                    avatarGender = profile.avatarGender,
                    avatarStyle = profile.avatarStyle,
                    x = state.x,
                    y = state.y,
                    facing = state.facing,
                    sequence = state.sequence
                )
            }
            .sortedBy { it.playerId }
            .take(WorldLobbyContract.MAX_PLAYERS_PER_LOBBY - 1)
            .toList()
    }

    private suspend fun refreshProfiles(force: Boolean = false) {
        profileRefreshMutex.withLock {
            val hasUnresolvedMembers = synchronized(stateLock) {
                states.value.keys.any { it !in profileLookupAttempted }
            }
            if (!force && !hasUnresolvedMembers) return
            val now = SystemClock.elapsedRealtime()
            if (!force && now - lastProfileRefreshAt < 1_000L) return
            lastProfileRefreshAt = now
            val roster = WorldLobbyApi.profiles(connection)
            profiles.value = roster.associateBy { it.playerId }
            synchronized(stateLock) { profileLookupAttempted.addAll(states.value.keys) }
            publishRemoteState()
        }
    }

    private fun startCollectors() {
        if (collectorsStarted) return
        collectorsStarted = true
        scope.launch {
            stateFlow.collect { state ->
                if (state.playerId.isBlank() || state.playerId == playerId ||
                    state.sessionId.isBlank() || state.sequence < 0L ||
                    state.facing !in setOf("UP", "DOWN", "LEFT", "RIGHT") ||
                    !WorldLobbyContract.isValidCoordinate(state.x) ||
                    !WorldLobbyContract.isValidCoordinate(state.y)) return@collect
                synchronized(stateLock) {
                    val previous = states.value[state.playerId]
                    if (previous != null && previous.sessionId == state.sessionId &&
                        state.sequence < previous.sequence) return@collect
                    states.value = states.value + (state.playerId to state)
                }
                lastSeenAt[state.playerId] = SystemClock.elapsedRealtime()
                publishRemoteState()
                val profile = profiles.value[state.playerId]
                val shouldRefresh = if (profile == null) {
                    synchronized(stateLock) { state.playerId !in profileLookupAttempted }
                } else {
                    profile.sessionId != state.sessionId
                }
                if (shouldRefresh) {
                    synchronized(stateLock) { profileLookupAttempted.remove(state.playerId) }
                    scope.launch { runCatching { refreshProfiles() } }
                }
            }
        }
        scope.launch {
            moveFlow.collect { move ->
                val accepted = synchronized(stateLock) {
                    val old = states.value[move.playerId] ?: return@synchronized null
                    if (move.playerId == playerId || move.sessionId != old.sessionId ||
                        profiles.value[move.playerId]?.sessionId != move.sessionId ||
                        move.sequence <= old.sequence ||
                        move.facing !in setOf("UP", "DOWN", "LEFT", "RIGHT") ||
                        !WorldLobbyContract.isValidCoordinate(move.x) ||
                        !WorldLobbyContract.isValidCoordinate(move.y)) return@synchronized null
                    val updated = old.copy(
                        x = move.x, y = move.y, facing = move.facing, sequence = move.sequence
                    )
                    states.value = states.value + (move.playerId to updated)
                    updated
                } ?: return@collect
                lastSeenAt[move.playerId] = SystemClock.elapsedRealtime()
                publishRemoteState()
            }
        }
        scope.launch {
            leaveFlow.collect { leave ->
                if (leave.playerId.isNotBlank() && leave.playerId != playerId) {
                    val removed = synchronized(stateLock) {
                        val current = states.value[leave.playerId]
                        if (current?.sessionId != leave.sessionId) false
                        else {
                            states.value = states.value - leave.playerId
                            true
                        }
                    }
                    if (removed) {
                        lastSeenAt.remove(leave.playerId)
                        publishRemoteState()
                    }
                }
            }
        }
        scope.launch {
            pingFlow.collect { ping ->
                if (ping.playerId.isBlank() || ping.playerId == playerId) return@collect
                val pingKey = "${ping.playerId}:${ping.sessionId}"
                val shouldRespond = synchronized(stateLock) {
                    val now = SystemClock.elapsedRealtime()
                    val previous = lastPingResponseAt[pingKey] ?: 0L
                    if (now - previous < 500L) false
                    else {
                        lastPingResponseAt[pingKey] = now
                        true
                    }
                }
                if (!shouldRespond) return@collect
                if (profiles.value[ping.playerId]?.sessionId != ping.sessionId) {
                    synchronized(stateLock) { profileLookupAttempted.remove(ping.playerId) }
                    runCatching { refreshProfiles(force = true) }
                }
                if (profiles.value[ping.playerId]?.sessionId != ping.sessionId) return@collect
                val response = synchronized(stateLock) { localState } ?: return@collect
                runCatching { channel.broadcast(event = "player_state", message = response) }
            }
        }
        scope.launch {
            presenceFlow.collect { presences ->
                online.value = presences.size.coerceAtMost(WorldLobbyContract.MAX_PLAYERS_PER_LOBBY)
            }
        }
        scope.launch {
            while (true) {
                delay(15_000L)
                val cutoff = SystemClock.elapsedRealtime() - 75_000L
                val expired = lastSeenAt.filterValues { it < cutoff }.keys
                if (expired.isNotEmpty()) {
                    synchronized(stateLock) { states.value = states.value - expired }
                    expired.forEach { lastSeenAt.remove(it) }
                    publishRemoteState()
                }
            }
        }
    }

    suspend fun connect(initialState: WorldPlayerStateWire) {
        require(initialState.playerId == playerId && initialState.sessionId == sessionId) {
            "Player identity or session mismatch."
        }
        synchronized(stateLock) { localState = initialState }
        startCollectors()
        channel.subscribe(blockUntilSubscribed = true)
        channel.track(buildJsonObject { put("online", true) })
        announce(initialState)
        runCatching { channel.broadcast(event = "player_ping", message = WorldPlayerPingWire(playerId, sessionId)) }
        runCatching { refreshProfiles(force = true) }
    }

    suspend fun announce(state: WorldPlayerStateWire) {
        require(state.playerId == playerId && state.sessionId == sessionId) {
            "A client may announce only its own player identity and session."
        }
        synchronized(stateLock) { localState = state }
        channel.broadcast(event = "player_state", message = state)
    }

    suspend fun move(x: Float, y: Float, facing: String, sequence: Long) {
        if (!WorldLobbyContract.isValidCoordinate(x) ||
            !WorldLobbyContract.isValidCoordinate(y) || sequence < 0L ||
            facing !in setOf("UP", "DOWN", "LEFT", "RIGHT")) return
        val move = WorldPlayerMoveWire(playerId, sessionId, x, y, facing, sequence)
        synchronized(stateLock) {
            localState = localState?.copy(x = x, y = y, facing = facing, sequence = sequence)
        }
        channel.broadcast(event = "player_move", message = move)
    }

    suspend fun close() {
        runCatching { channel.broadcast("player_leave", WorldPlayerLeaveWire(playerId, sessionId)) }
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
            payload,
            android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING
        )
        org.json.JSONObject(String(decoded, Charsets.UTF_8)).optString("sub")
    }.getOrDefault("")
}
