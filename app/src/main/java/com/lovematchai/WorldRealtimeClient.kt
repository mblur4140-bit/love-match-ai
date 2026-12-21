package com.lovematchai

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.realtime
import io.github.jan.supabase.realtime.broadcast.BroadcastPayload
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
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

private data class WorldLocalSnapshot(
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
    private val connection: SupabaseConnection,
    private val sessionScope: CoroutineScope,
    initialX: Float,
    initialY: Float,
    initialFacing: String
) {
    private val reducer = WorldMovementReducer()
    private val pendingMovement = WorldPendingMovementBuffer()
    private val remote = linkedMapOf<String, WorldRemotePlayer>()
    private val _remotePlayers = MutableStateFlow<List<WorldRemotePlayer>>(emptyList())
    val remotePlayers: StateFlow<List<WorldRemotePlayer>> = _remotePlayers.asStateFlow()
    private val jobs = mutableListOf<Job>()
    private var sequence = 0L
    private var localX = initialX
    private var localY = initialY
    private var localFacing = when (initialFacing) {
        "↑" -> "UP"
        "←" -> "LEFT"
        "→" -> "RIGHT"
        else -> "DOWN"
    }
    private val rateLimiter = WorldMovementRateLimiter()
    private val rosterLock = Any()
    private val sendLock = Any()

    private fun publishRoster() = synchronized(rosterLock) { _remotePlayers.value = remote.values.toList() }

    private fun facing(value: String): WorldFacing = when (value) {
        "↑", "UP" -> WorldFacing.UP
        "←", "LEFT" -> WorldFacing.LEFT
        "→", "RIGHT" -> WorldFacing.RIGHT
        else -> WorldFacing.DOWN
    }

    /**
     * The roster identity comes from the membership-scoped server RPC, never from
     * client-controlled Presence metadata. Presence only signals that the roster
     * may have changed.
     */
    private suspend fun refreshRoster() {
        val members = WorldLobbyApi.profiles(connection)
        synchronized(rosterLock) {
            val next = members.asSequence()
                .filter { it.playerId != localPlayerId }
                .associate { member ->
                    val previous = remote[member.playerId]
                    member.playerId to (previous?.copy(
                        nickname = member.nickname,
                        appearance = SharedCharacterAppearance(
                            avatarGender = member.avatarGender,
                            avatarStyle = member.avatarStyle
                        )
                    ) ?: WorldRemotePlayer(
                        playerId = member.playerId,
                        nickname = member.nickname,
                        x = 120f,
                        y = 140f,
                        facing = WorldFacing.DOWN,
                        appearance = SharedCharacterAppearance(
                            avatarGender = member.avatarGender,
                            avatarStyle = member.avatarStyle
                        ),
                        sequence = 0L
                    ))
                }
            remote.keys.toList().filterNot { it in next }.forEach(reducer::forget)
            remote.clear()
            remote.putAll(next)
            // Reconcile early packets only after the server-authorized roster is known.
            pendingMovement.drain(next.keys).forEach { move ->
                if (reducer.accept(move)) {
                    val previous = remote[move.playerId] ?: return@forEach
                    remote[move.playerId] = previous.copy(
                        x = move.x,
                        y = move.y,
                        facing = move.facing,
                        sequence = move.sequence
                    )
                }
            }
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
        synchronized(rosterLock) {
            val previous = remote[playerId]
            if (previous == null) {
                // Broadcast can beat the profile RPC on a new join. Keep a bounded
                // latest snapshot; refreshRoster will authorize or discard it.
                pendingMovement.offer(move)
                return
            }
            if (!reducer.accept(move)) return
            remote[playerId] = previous.copy(
                x = move.x,
                y = move.y,
                facing = move.facing,
                sequence = move.sequence
            )
            publishRoster()
        }
    }

    suspend fun sendMovement(x: Float, y: Float, facing: String) {
        if (!WorldLobbyContract.isValidCoordinate(x) || !WorldLobbyContract.isValidCoordinate(y)) return
        val normalizedFacing = when (facing) {
            "↑" -> "UP"
            "←" -> "LEFT"
            "→" -> "RIGHT"
            else -> "DOWN"
        }
        val nextSequence = synchronized(sendLock) {
            localX = x
            localY = y
            localFacing = normalizedFacing
            if (!rateLimiter.shouldSend(android.os.SystemClock.elapsedRealtime())) return
            sequence += 1L
            sequence
        }
        channel.broadcast(
            event = "player_move",
            payload = BroadcastPayload.Json(movementEnvelope(x, y, normalizedFacing, nextSequence))
        )
    }

    private fun movementEnvelope(
        x: Float,
        y: Float,
        facing: String,
        sequence: Long
    ) = buildJsonObject {
        put("player_id", localPlayerId)
        put("session_id", sessionId)
        put("x", x)
        put("y", y)
        put("facing", facing)
        put("sequence", sequence)
    }

    /** Send a fresh position when another member joins, so newcomers do not see stale spawn points. */
    suspend fun sendState() {
        val snapshot = synchronized(sendLock) {
            sequence += 1L
            WorldLocalSnapshot(localX, localY, localFacing, sequence)
        }
        channel.broadcast(
            event = "player_state",
            payload = BroadcastPayload.Json(
                movementEnvelope(snapshot.x, snapshot.y, snapshot.facing, snapshot.sequence)
            )
        )
    }

    suspend fun close() {
        jobs.forEach { it.cancel() }
        jobs.clear()
        sessionScope.cancel()
        runCatching { channel.untrack() }
        runCatching { client.realtime.removeChannel(channel) }
        synchronized(rosterLock) {
            remote.clear()
            reducer.clear()
            pendingMovement.clear()
            publishRoster()
        }
    }

    companion object {
        suspend fun connect(
            connection: SupabaseConnection,
            assignment: WorldLobbyAssignment,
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
            val channel = client.channel("world:lobby:${assignment.lobbyId}") {
                isPrivate = true
                presence { key = playerId }
            }
            val sessionScope = CoroutineScope(SupervisorJob() + kotlinx.coroutines.Dispatchers.Default)
            val session = WorldLobbyRealtimeSession(
                client, channel, playerId, assignment.sessionId, connection, sessionScope, x, y, facing
            )

            session.jobs += sessionScope.launch(start = CoroutineStart.UNDISPATCHED) {
                channel.presenceChangeFlow().collectLatest {
                    kotlinx.coroutines.delay(300L)
                    runCatching {
                        session.refreshRoster()
                        session.sendState()
                    }
                }
            }
            session.jobs += sessionScope.launch {
                channel.broadcastFlow("player_move").collect { broadcast ->
                    val payload = broadcast.payload as? BroadcastPayload.Json ?: return@collect
                    val json = payload.value as? JsonObject ?: return@collect
                    session.acceptMovement(json)
                }
            }
            session.jobs += sessionScope.launch {
                channel.broadcastFlow("player_state").collect { broadcast ->
                    val payload = broadcast.payload as? BroadcastPayload.Json ?: return@collect
                    val json = payload.value as? JsonObject ?: return@collect
                    session.acceptMovement(json)
                }
            }

            try {
                channel.subscribe(blockUntilSubscribed = true)
                channel.track(buildJsonObject { put("online", true) })
                session.refreshRoster()
                session.sendState()
            } catch (error: Exception) {
                session.close()
                throw error
            }
            return session
        }
    }
}
