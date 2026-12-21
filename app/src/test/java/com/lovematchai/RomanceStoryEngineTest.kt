package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class RomanceStoryEngineTest {
    private fun character(vararg traits: Pair<String, Int>) =
        RomanceStoryEngine.createCharacter(
            RomanceCharacterSeed(
                sourceMemberId = "friend-1",
                displayName = "하린",
                sharedTraits = traits.associate { it.first to (it.second to RomanceEvidence.SHARED_RESULT) }
            )
        )

    @Test fun missingTraitsAreExplicitlyCreativeDefaults() {
        val profile = character("empathy" to 82)
        assertEquals(82, profile.trait("empathy"))
        assertEquals(RomanceEvidence.SHARED_RESULT, profile.evidence("empathy"))
        assertEquals(RomanceEvidence.CREATIVE_DEFAULT, profile.evidence("warmth"))
    }

    @Test fun profileClampsTraitValuesAndKeepsSourceIdentity() {
        val profile = character("warmth" to 140)
        assertEquals(100, profile.trait("warmth"))
        assertEquals("friend-1", profile.sourceMemberId)
        assertEquals("하린", profile.displayName)
    }

    @Test fun empatheticCharacterRespondsDifferentlyToListening() {
        val profile = character("empathy" to 90, "expression" to 70)
        val turn = RomanceStoryEngine.respond(profile, RomanceStoryState(), RomancePlayerAction.LISTEN, 100L)
        assertTrue(turn.reply.contains("고마워"))
        assertEquals(RomanceMood.TRUSTING, turn.mood)
        assertTrue(turn.state.trust > 0)
        assertEquals(1, turn.state.turnCount)
    }

    @Test fun sensitiveCharacterCanFeelHurtByTeasing() {
        val profile = character("playfulness" to 20, "conflictSensitivity" to 90)
        val turn = RomanceStoryEngine.respond(profile, RomanceStoryState(), RomancePlayerAction.TEASE, 200L)
        assertEquals(RomanceMood.HURT, turn.mood)
        assertTrue(turn.state.comfort < 0 + 50)
    }

    @Test fun apologyAfterHurtBuildsTrustAndComfort() {
        val profile = character()
        val hurt = RomanceStoryState(mood = RomanceMood.HURT, trust = 10, comfort = 20)
        val turn = RomanceStoryEngine.respond(profile, hurt, RomancePlayerAction.APOLOGIZE, 300L)
        assertEquals(15, turn.state.trust)
        assertEquals(23, turn.state.comfort)
        assertEquals(RomanceMood.TRUSTING, turn.mood)
    }

    @Test fun promiseMemoryChangesLaterResponseAndIsPersistableAsState() {
        val profile = character()
        val first = RomanceStoryEngine.respond(profile, RomanceStoryState(), RomancePlayerAction.INVITE, 400L)
        val second = RomanceStoryEngine.respond(profile, first.state, RomancePlayerAction.REMEMBER_PROMISE, 500L)
        assertTrue(second.reply.contains("기억하고"))
        assertTrue(second.state.memories.any { it.tag == "promise" })
        assertTrue(second.state.trust > first.state.trust)
    }

    @Test fun freeTextIsClassifiedOfflineAndChangesRelationshipState() {
        val profile = character("empathy" to 85)
        val turn = RomanceStoryEngine.respondToText(
            profile, RomanceStoryState(), "오늘 많이 힘들었지? 네 이야기를 듣고 싶어.", 600L
        )
        assertTrue(turn.state.affection >= 0)
        assertTrue(turn.reply.contains("내 감정을 알아주려고"))
        assertEquals(1, turn.state.turnCount)
    }

    @Test fun episodeProgressesAsStoryTurnsAdvance() {
        val first = RomanceStoryEngine.episode(RomanceStoryState())
        val later = RomanceStoryEngine.episode(RomanceStoryState(turnCount = 9))
        assertEquals("first-meeting", first.id)
        assertEquals("misunderstanding", later.id)
    }

    @Test fun episodeBranchesBasedOnTrustAndMood() {
        val hurt = RomanceStoryEngine.episode(
            RomanceStoryState(turnCount = 9, mood = RomanceMood.HURT)
        )
        val trusting = RomanceStoryEngine.episode(
            RomanceStoryState(turnCount = 9, trust = 30)
        )
        assertEquals("misunderstanding-repair", hurt.id)
        assertEquals("trusting-secret", trusting.id)
    }

    @Test fun finalEpisodeReflectsRelationshipProgress() {
        val strong = RomanceStoryEngine.episode(
            RomanceStoryState(turnCount = 15, affection = 60, trust = 45)
        )
        val cautious = RomanceStoryEngine.episode(RomanceStoryState(turnCount = 15))
        assertEquals("confession", strong.id)
        assertEquals("open-ending", cautious.id)
    }

    @Test fun endingDependsOnRelationshipState() {
        assertTrue(RomanceStoryEngine.ending(RomanceStoryState(80, 70, 60)).contains("깊은 사랑"))
        assertTrue(RomanceStoryEngine.ending(RomanceStoryState(10, 60, 60)).contains("우정"))
    }
}
