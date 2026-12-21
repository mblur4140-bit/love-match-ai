package com.lovematchai

/**
 * Client-side contract for the 30-player world lobby.
 *
 * This file deliberately contains no network or database calls. The server remains
 * authoritative for lobby allocation, membership and channel authorization.
 */
internal object WorldLobbyContract {
    const val MAX_PLAYERS_PER_LOBBY: Int = 30
    const val MOVE_UPDATES_PER_SECOND: Int = 10
    const val MIN_MOVE_INTERVAL_MILLIS: Long = 100L
    const val MAX_COORDINATE: Float = 10_000f
    const val MIN_COORDINATE: Float = 0f

    fun lobbyCountFor(players: Int): Int {
        require(players >= 0) { "Player count cannot be negative." }
        return players / MAX_PLAYERS_PER_LOBBY + if (players % MAX_PLAYERS_PER_LOBBY == 0) 0 else 1
    }

    fun isValidPlayerCount(count: Int): Boolean =
        count in 0..MAX_PLAYERS_PER_LOBBY

    /** Matches the existing character progression rule: every 300 XP grants one level. */
    fun levelFor(totalXp: Int): Int {
        require(totalXp >= 0) { "Total character XP cannot be negative." }
        return totalXp / 300 + 1
    }

    fun isValidCoordinate(value: Float): Boolean =
        value.isFinite() && value in MIN_COORDINATE..MAX_COORDINATE
}

internal enum class WorldFacing {
    UP, DOWN, LEFT, RIGHT
}

/** Movement payload sent through Realtime Broadcast, never persisted per movement packet. */
internal data class WorldPlayerMove(
    val playerId: String,
    val x: Float,
    val y: Float,
    val facing: WorldFacing,
    val sequence: Long
) {
    fun isValid(): Boolean =
        playerId.isNotBlank() &&
            WorldLobbyContract.isValidCoordinate(x) &&
            WorldLobbyContract.isValidCoordinate(y) &&
            sequence >= 0L
}

/**
 * Keeps the newest movement only. Old or duplicate packets are ignored so a delayed
 * network packet cannot move a character backwards in time.
 */
internal class WorldMovementReducer {
    private val lastSequenceByPlayer = mutableMapOf<String, Long>()

    fun accept(move: WorldPlayerMove): Boolean {
        if (!move.isValid()) return false
        val previous = lastSequenceByPlayer[move.playerId]
        if (previous != null && move.sequence <= previous) return false
        lastSequenceByPlayer[move.playerId] = move.sequence
        return true
    }

    fun forget(playerId: String) {
        lastSequenceByPlayer.remove(playerId)
    }

    fun clear() {
        lastSequenceByPlayer.clear()
    }
}

/** Simple monotonic-time gate for limiting outgoing movement broadcasts. */
internal class WorldMovementRateLimiter(
    private val minimumIntervalMillis: Long = WorldLobbyContract.MIN_MOVE_INTERVAL_MILLIS
) {
    private var lastSentAtMillis: Long? = null

    init {
        require(minimumIntervalMillis > 0L)
    }

    fun shouldSend(nowMillis: Long): Boolean {
        val previous = lastSentAtMillis
        if (previous != null && nowMillis - previous < minimumIntervalMillis) return false
        lastSentAtMillis = nowMillis
        return true
    }

    fun reset() {
        lastSentAtMillis = null
    }
}


/**
 * Wire payload for Broadcast. It intentionally omits playerId: the receiver
 * must obtain identity from the authenticated Presence key, never from payload.
 */
internal data class WorldMovementPayload(
    val x: Float,
    val y: Float,
    val facing: WorldFacing,
    val sequence: Long
) {
    fun isValid(): Boolean =
        WorldLobbyContract.isValidCoordinate(x) &&
            WorldLobbyContract.isValidCoordinate(y) &&
            sequence >= 0L

    fun bindToTrustedPresenceKey(presenceKey: String): WorldPlayerMove? {
        if (presenceKey.isBlank() || !isValid()) return null
        return WorldPlayerMove(
            playerId = presenceKey,
            x = x,
            y = y,
            facing = facing,
            sequence = sequence
        )
    }
}


/** A sanitized remote avatar snapshot. Private photo URIs are never part of this model. */
internal data class WorldRemotePlayer(
    val playerId: String,
    val nickname: String,
    val level: Int = 1,
    val x: Float,
    val y: Float,
    val facing: WorldFacing,
    val appearance: SharedCharacterAppearance,
    val sequence: Long
) {
    fun isValid(): Boolean =
        playerId.isNotBlank() &&
            nickname.isNotBlank() &&
            nickname.length <= 20 &&
            level >= 1 &&
            WorldLobbyContract.isValidCoordinate(x) &&
            WorldLobbyContract.isValidCoordinate(y) &&
            sequence >= 0L
}


/**
 * Holds the newest early movement packets until the authenticated profile roster
 * arrives. The buffer is bounded by the maximum lobby size and never trusts an
 * unknown identity as a visible player.
 */
internal class WorldPendingMovementBuffer(
    private val capacity: Int = WorldLobbyContract.MAX_PLAYERS_PER_LOBBY
) {
    private val pending = linkedMapOf<String, WorldPlayerMove>()

    init {
        require(capacity > 0)
    }

    @Synchronized
    fun offer(move: WorldPlayerMove) {
        if (!move.isValid()) return
        val previous = pending[move.playerId]
        if (previous != null && move.sequence <= previous.sequence) return
        if (previous == null && pending.size >= capacity) {
            val oldest = pending.keys.firstOrNull() ?: return
            pending.remove(oldest)
        }
        pending[move.playerId] = move
    }

    /** Returns buffered packets only for server-authorized roster members. */
    @Synchronized
    fun drain(authorizedPlayerIds: Set<String>): List<WorldPlayerMove> {
        val accepted = pending.values.filter { it.playerId in authorizedPlayerIds }
        pending.clear()
        return accepted
    }

    @Synchronized
    fun clear() {
        pending.clear()
    }

    @Synchronized
    fun size(): Int = pending.size
}

internal data class WorldMapPosition(val x: Float, val y: Float)

/** Linear interpolation used to smooth remote Broadcast snapshots between frames. */
internal fun interpolateWorldPosition(
    from: WorldMapPosition,
    to: WorldMapPosition,
    fraction: Float
): WorldMapPosition {
    val t = fraction.coerceIn(0f, 1f)
    return WorldMapPosition(
        x = from.x + (to.x - from.x) * t,
        y = from.y + (to.y - from.y) * t
    )
}
