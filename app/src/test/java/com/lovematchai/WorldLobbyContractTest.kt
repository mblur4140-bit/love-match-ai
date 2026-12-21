package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WorldLobbyContractTest {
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

    @Test fun allocationResponseMustRespectTheThirtySeatContract() {
        assertTrue(WorldLobbyAssignment("lobby-a", 30, 30).hasValidCapacity)
        assertTrue(WorldLobbyAssignment("lobby-b", 1, 30).hasValidCapacity)
        assertFalse(WorldLobbyAssignment("lobby-c", 31, 30).hasValidCapacity)
        assertFalse(WorldLobbyAssignment("", 1, 30).hasValidCapacity)
        assertFalse(WorldLobbyAssignment("lobby-d", 1, 40).hasValidCapacity)
    }
}
