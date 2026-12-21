package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WorldLobbyContractTest {
    @Test fun worldNameplateLevelMatchesCharacterProgressionXp() {
        assertEquals(1, WorldLobbyContract.levelFor(0))
        assertEquals(1, WorldLobbyContract.levelFor(299))
        assertEquals(2, WorldLobbyContract.levelFor(300))
        assertEquals(3, WorldLobbyContract.levelFor(600))
        assertEquals(11, WorldLobbyContract.levelFor(3_000))
    }

    @Test(expected = IllegalArgumentException::class)
    fun worldLevelRejectsNegativeExperience() {
        WorldLobbyContract.levelFor(-1)
    }

    @Test fun lobbyCountScalesAtThirtyPlayerBoundaries() {
        assertEquals(0, WorldLobbyContract.lobbyCountFor(0))
        assertEquals(1, WorldLobbyContract.lobbyCountFor(1))
        assertEquals(1, WorldLobbyContract.lobbyCountFor(30))
        assertEquals(2, WorldLobbyContract.lobbyCountFor(31))
        assertEquals(2, WorldLobbyContract.lobbyCountFor(60))
        assertEquals(5, WorldLobbyContract.lobbyCountFor(150))
        assertEquals(10, WorldLobbyContract.lobbyCountFor(300))
        assertEquals(17, WorldLobbyContract.lobbyCountFor(500))
    }

    @Test fun movementRejectsInvalidCoordinatesAndIdentity() {
        assertTrue(WorldPlayerMove("member-1", 12f, 20f, WorldFacing.DOWN, 1).isValid())
        assertFalse(WorldPlayerMove("", 12f, 20f, WorldFacing.DOWN, 1).isValid())
        assertFalse(WorldPlayerMove("member-1", -1f, 20f, WorldFacing.DOWN, 1).isValid())
        assertFalse(WorldPlayerMove("member-1", Float.NaN, 20f, WorldFacing.DOWN, 1).isValid())
        assertFalse(WorldPlayerMove("member-1", 12f, 20f, WorldFacing.DOWN, -1).isValid())
    }

    @Test fun reducerIgnoresDuplicateAndOutOfOrderPackets() {
        val reducer = WorldMovementReducer()
        assertTrue(reducer.accept(WorldPlayerMove("a", 1f, 1f, WorldFacing.RIGHT, 5)))
        assertFalse(reducer.accept(WorldPlayerMove("a", 2f, 2f, WorldFacing.RIGHT, 5)))
        assertFalse(reducer.accept(WorldPlayerMove("a", 2f, 2f, WorldFacing.RIGHT, 4)))
        assertTrue(reducer.accept(WorldPlayerMove("a", 3f, 3f, WorldFacing.RIGHT, 6)))
        reducer.forget("a")
        assertTrue(reducer.accept(WorldPlayerMove("a", 4f, 4f, WorldFacing.RIGHT, 1)))
    }

    @Test fun rateLimiterAllowsAtMostTenUpdatesPerSecond() {
        val limiter = WorldMovementRateLimiter()
        assertTrue(limiter.shouldSend(1_000L))
        assertFalse(limiter.shouldSend(1_050L))
        assertTrue(limiter.shouldSend(1_100L))
        limiter.reset()
        assertTrue(limiter.shouldSend(1_101L))
    }

    @Test fun remotePlayerSnapshotsValidateDisplaySafeFields() {
        val player = WorldRemotePlayer(
            playerId = "presence-1",
            nickname = "별빛모험가",
            level = 35,
            x = 25f,
            y = 40f,
            facing = WorldFacing.LEFT,
            appearance = SharedCharacterAppearance(avatarGender = "female", avatarStyle = 2),
            sequence = 3
        )
        assertTrue(player.isValid())
        assertEquals(35, player.level)
        assertFalse(player.copy(nickname = "").isValid())
        assertFalse(player.copy(level = 0).isValid())
        assertFalse(player.copy(nickname = "가".repeat(21)).isValid())
        assertFalse(player.copy(x = Float.POSITIVE_INFINITY).isValid())
    }


    @Test fun pendingMovementKeepsNewestPacketAndAppliesOnlyAuthorizedRoster() {
        val buffer = WorldPendingMovementBuffer()
        buffer.offer(WorldPlayerMove("member-a", 1f, 1f, WorldFacing.DOWN, 2))
        buffer.offer(WorldPlayerMove("member-a", 2f, 2f, WorldFacing.RIGHT, 1))
        buffer.offer(WorldPlayerMove("member-a", 3f, 3f, WorldFacing.LEFT, 3))
        buffer.offer(WorldPlayerMove("unlisted", 9f, 9f, WorldFacing.UP, 1))
        val drained = buffer.drain(setOf("member-a"))
        assertEquals(1, drained.size)
        assertEquals(3L, drained.single().sequence)
        assertEquals(0, buffer.size())
    }

    @Test fun pendingMovementBufferIsBoundedToLobbyCapacity() {
        val buffer = WorldPendingMovementBuffer(capacity = 2)
        buffer.offer(WorldPlayerMove("a", 1f, 1f, WorldFacing.DOWN, 1))
        buffer.offer(WorldPlayerMove("b", 1f, 1f, WorldFacing.DOWN, 1))
        buffer.offer(WorldPlayerMove("c", 1f, 1f, WorldFacing.DOWN, 1))
        assertEquals(2, buffer.size())
        val drained = buffer.drain(setOf("a", "b", "c"))
        assertEquals(listOf("b", "c"), drained.map { it.playerId })
    }

    @Test fun remoteMovementInterpolationClampsAndSmoothsSnapshots() {
        val from = WorldMapPosition(0f, 10f)
        val to = WorldMapPosition(100f, 50f)
        assertEquals(WorldMapPosition(0f, 10f), interpolateWorldPosition(from, to, -1f))
        assertEquals(WorldMapPosition(50f, 30f), interpolateWorldPosition(from, to, .5f))
        assertEquals(WorldMapPosition(100f, 50f), interpolateWorldPosition(from, to, 2f))
    }

    @Test fun broadcastPayloadCannotChooseItsOwnPlayerIdentity() {
        val payload = WorldMovementPayload(25f, 40f, WorldFacing.LEFT, 7)
        val move = payload.bindToTrustedPresenceKey("authenticated-presence-user")
        assertEquals("authenticated-presence-user", move?.playerId)
        assertEquals(7L, move?.sequence)
        assertEquals(null, WorldMovementPayload(-1f, 2f, WorldFacing.UP, 1)
            .bindToTrustedPresenceKey("authenticated-presence-user"))
        assertEquals(null, payload.bindToTrustedPresenceKey(""))
    }

    @Test fun lobbyNeverAcceptsMoreThanThirtyAsAValidSnapshot() {
        assertTrue(WorldLobbyContract.isValidPlayerCount(30))
        assertFalse(WorldLobbyContract.isValidPlayerCount(31))
    }

    @Test fun lobbyMemberSnapshotContainsOnlyValidDisplayFields() {
        val member = WorldLobbyMember(
            playerId = "member-1",
            nickname = "별빛모험가",
            avatarGender = "female",
            avatarStyle = 3
        )
        assertTrue(member.isValid())
        assertFalse(member.copy(nickname = "").isValid())
        assertFalse(member.copy(nickname = "가".repeat(21)).isValid())
        assertFalse(member.copy(avatarGender = "unknown").isValid())
        assertFalse(member.copy(avatarStyle = 8).isValid())
    }

    @Test fun allocationResponseMustRespectTheThirtySeatContract() {
        assertTrue(WorldLobbyAssignment("lobby-a", 30, 30, "session-a").hasValidCapacity)
        assertTrue(WorldLobbyAssignment("lobby-b", 1, 30, "session-b").hasValidCapacity)
        assertFalse(WorldLobbyAssignment("lobby-c", 31, 30, "session-c").hasValidCapacity)
        assertFalse(WorldLobbyAssignment("", 1, 30, "session-d").hasValidCapacity)
        assertFalse(WorldLobbyAssignment("lobby-d", 1, 40, "session-e").hasValidCapacity)
        assertFalse(WorldLobbyAssignment("lobby-e", 1, 30, "").hasValidCapacity)
    }
}
