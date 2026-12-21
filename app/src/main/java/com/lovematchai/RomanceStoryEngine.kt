package com.lovematchai

import kotlin.math.roundToInt

/**
 * Offline, deterministic romance simulation core.
 *
 * Only explicitly shared assessment traits should be passed to this engine.
 * Missing traits stay marked as creative defaults rather than inferred facts.
 */
enum class RomanceEvidence { SHARED_RESULT, ESTIMATED_RESULT, CREATIVE_DEFAULT }

data class RomanceTrait(
    val key: String,
    val value: Int,
    val evidence: RomanceEvidence
) {
    init { require(value in 0..100) }
}

data class RomanceCharacterProfile(
    val sourceMemberId: String,
    val displayName: String,
    val traits: Map<String, RomanceTrait>,
    val profileNotice: String = "공유에 동의한 검사 특성만 반영한 가상 캐릭터입니다."
) {
    fun trait(key: String): Int = traits[key]?.value ?: 50
    fun evidence(key: String): RomanceEvidence =
        traits[key]?.evidence ?: RomanceEvidence.CREATIVE_DEFAULT
}

data class RomanceCharacterSeed(
    val sourceMemberId: String,
    val displayName: String,
    val sharedTraits: Map<String, Pair<Int, RomanceEvidence>>
)

enum class RomancePlayerAction {
    LISTEN, EMPATHIZE, TEASE, DIRECT, GIVE_SPACE, APOLOGIZE, INVITE, REMEMBER_PROMISE
}

enum class RomanceMood { CALM, HAPPY, SHY, WORRIED, HURT, TRUSTING }
enum class RomanceStage { FIRST_MEETING, GETTING_CLOSER, DATING, DEEP_BOND, ENDING }

data class RomanceMemory(
    val id: String,
    val tag: String,
    val summary: String,
    val createdAt: Long
)

data class RomanceStoryState(
    val affection: Int = 0,
    val trust: Int = 0,
    val comfort: Int = 0,
    val mood: RomanceMood = RomanceMood.CALM,
    val stage: RomanceStage = RomanceStage.FIRST_MEETING,
    val turnCount: Int = 0,
    val memories: List<RomanceMemory> = emptyList(),
    val lastAction: RomancePlayerAction? = null
) {
    init {
        require(affection in 0..100 && trust in 0..100 && comfort in 0..100)
        require(turnCount >= 0)
    }
}

data class RomanceTurn(
    val reply: String,
    val mood: RomanceMood,
    val state: RomanceStoryState,
    val rememberedTags: List<String>,
    val explanation: String
)

object RomanceStoryEngine {
    const val ENGINE_VERSION = 1
    private val traitKeys = listOf(
        "warmth", "expression", "empathy", "independence",
        "playfulness", "planning", "conflictSensitivity"
    )

    fun createCharacter(seed: RomanceCharacterSeed): RomanceCharacterProfile {
        require(seed.sourceMemberId.isNotBlank()) { "친구 연결 정보가 필요합니다." }
        require(seed.displayName.isNotBlank()) { "캐릭터 이름이 필요합니다." }
        val traits = traitKeys.associateWith { key ->
            val shared = seed.sharedTraits[key]
            if (shared == null) RomanceTrait(key, defaultFor(key), RomanceEvidence.CREATIVE_DEFAULT)
            else RomanceTrait(key, shared.first.coerceIn(0, 100), shared.second)
        }
        return RomanceCharacterProfile(
            sourceMemberId = seed.sourceMemberId,
            displayName = seed.displayName.trim().take(30),
            traits = traits
        )
    }

    fun respond(
        character: RomanceCharacterProfile,
        state: RomanceStoryState,
        action: RomancePlayerAction,
        now: Long = System.currentTimeMillis()
    ): RomanceTurn {
        val empathy = character.trait("empathy")
        val warmth = character.trait("warmth")
        val expression = character.trait("expression")
        val independence = character.trait("independence")
        val playful = character.trait("playfulness")
        val planning = character.trait("planning")
        val sensitivity = character.trait("conflictSensitivity")

        var affectionDelta = 0
        var trustDelta = 0
        var comfortDelta = 0
        var mood = state.mood

        val reply = when (action) {
            RomancePlayerAction.LISTEN -> {
                trustDelta = 3 + empathy / 25
                comfortDelta = 2
                mood = if (expression < 40) RomanceMood.SH Y else RomanceMood.TRUSTING
                if (empathy >= 65) "내 이야기를 끝까지 들어줘서 고마워. 덕분에 조금 편해졌어."
                else "응, 네가 어떻게 생각하는지 천천히 이야기해 줘."
            }
            RomancePlayerAction.EMPATHIZE -> {
                affectionDelta = 2 + warmth / 30
                trustDelta = 2 + empathy / 30
                mood = RomanceMood.HAPPY
                if (warmth >= 65) "그렇게 말해 주니까 마음이 따뜻해진다. 네 마음도 더 듣고 싶어."
                else "고마워. 내 입장을 이해하려고 해줘서 좋았어."
            }
            RomancePlayerAction.TEASE -> {
                if (playful >= 60 && state.trust >= 15) {
                    affectionDelta = 3
                    mood = RomanceMood.HAPPY
                    "정말 장난꾸러기네. 그래도 조금 웃었어."
                } else if (sensitivity >= 65) {
                    comfortDelta = -2
                    mood = RomanceMood.HURT
                    "그 말은 조금 신경 쓰였어. 어떤 뜻이었는지 알려줄래?"
                } else {
                    affectionDelta = 1
                    mood = RomanceMood.SHY
                    "갑자기 그렇게 말하면 조금 쑥스럽잖아."
                }
            }
            RomancePlayerAction.DIRECT -> {
                trustDelta = 2
                mood = if (expression >= 60) RomanceMood.TRUSTING else RomanceMood.CALM
                if (expression >= 60) "솔직하게 말해줘서 고마워. 나도 내 생각을 이야기할게."
                else "조금 생각할 시간이 필요하지만, 솔직하게 말해줘서 고마워."
            }
            RomancePlayerAction.GIVE_SPACE -> {
                trustDelta = 3
                comfortDelta = 3
                mood = RomanceMood.CALM
                if (independence >= 65) "내 시간을 존중해 줘서 고마워. 준비되면 내가 먼저 이야기할게."
                else "서두르지 않아도 된다고 해줘서 마음이 놓여."
            }
            RomancePlayerAction.APOLOGIZE -> {
                trustDelta = if (state.mood == RomanceMood.HURT) 5 else 2
                comfortDelta = 3
                mood = RomanceMood.TRUSTING
                "미안하다는 말보다 앞으로 어떻게 달라질지 함께 이야기해 보자."
            }
            RomancePlayerAction.INVITE -> {
                if (planning >= 60) {
                    affectionDelta = 2
                    mood = RomanceMood.HAPPY
                    "좋아. 언제, 어디서 만날지 같이 정해 보자."
                } else {
                    affectionDelta = 2
                    mood = RomanceMood.SHY
                    "좋아. 어떤 곳에 가면 즐거울까?"
                }
            }
            RomancePlayerAction.REMEMBER_PROMISE -> {
                trustDelta = if (state.memories.any { it.tag == "promise" }) 5 else 1
                affectionDelta = 2
                mood = RomanceMood.HAPPY
                if (state.memories.any { it.tag == "promise" }) "그때 했던 약속 기억하고 있었구나. 나도 기다리고 있었어."
                else "우리 함께 기억할 약속을 하나 만들어 볼까?"
            }
        }

        val nextAffection = (state.affection + affectionDelta).coerceIn(0, 100)
        val nextTrust = (state.trust + trustDelta).coerceIn(0, 100)
        val nextComfort = (state.comfort + comfortDelta).coerceIn(0, 100)
        val nextStage = stageFor(nextAffection, nextTrust)
        val tag = when (action) {
            RomancePlayerAction.INVITE -> "date"
            RomancePlayerAction.REMEMBER_PROMISE -> "promise"
            RomancePlayerAction.APOLOGIZE -> "repair"
            RomancePlayerAction.GIVE_SPACE -> "boundary"
            else -> action.name.lowercase()
        }
        val memory = RomanceMemory(
            id = "$now-${state.turnCount + 1}",
            tag = tag,
            summary = actionSummary(action),
            createdAt = now
        )
        val nextState = state.copy(
            affection = nextAffection,
            trust = nextTrust,
            comfort = nextComfort,
            mood = mood,
            stage = nextStage,
            turnCount = state.turnCount + 1,
            memories = (state.memories + memory).takeLast(100),
            lastAction = action
        )
        val evidenceNote = if (character.traits.values.any { it.evidence == RomanceEvidence.CREATIVE_DEFAULT }) {
            "일부 성격 요소는 검사 근거가 없어 게임용 창작 설정으로 처리했어요."
        } else {
            "공유된 검사 특성을 참고한 가상 캐릭터 반응이에요."
        }
        return RomanceTurn(
            reply = reply,
            mood = mood,
            state = nextState,
            rememberedTags = nextState.memories.map { it.tag }.distinct(),
            explanation = evidenceNote
        )
    }

    fun ending(state: RomanceStoryState): String = when {
        state.affection >= 75 && state.trust >= 65 -> "서로의 마음을 확인한 깊은 사랑 엔딩"
        state.affection >= 55 && state.trust >= 40 -> "천천히 마음을 맞춰 가는 해피 엔딩"
        state.trust >= 55 -> "소중한 친구로 남는 우정 엔딩"
        state.affection >= 30 -> "아직 가능성이 남아 있는 열린 결말"
        else -> "각자의 길을 응원하는 새로운 시작 엔딩"
    }

    private fun stageFor(affection: Int, trust: Int): RomanceStage = when {
        affection >= 75 && trust >= 65 -> RomanceStage.DEEP_BOND
        affection >= 55 && trust >= 40 -> RomanceStage.DATING
        affection >= 20 || trust >= 20 -> RomanceStage.GETTING_CLOSER
        else -> RomanceStage.FIRST_MEETING
    }

    private fun actionSummary(action: RomancePlayerAction): String = when (action) {
        RomancePlayerAction.LISTEN -> "상대의 이야기를 차분히 들었다."
        RomancePlayerAction.EMPATHIZE -> "상대의 감정을 공감했다."
        RomancePlayerAction.TEASE -> "가벼운 장난으로 분위기를 나눴다."
        RomancePlayerAction.DIRECT -> "자신의 생각을 솔직하게 전했다."
        RomancePlayerAction.GIVE_SPACE -> "상대에게 생각할 시간을 존중했다."
        RomancePlayerAction.APOLOGIZE -> "갈등을 풀기 위해 사과했다."
        RomancePlayerAction.INVITE -> "함께하는 약속을 제안했다."
        RomancePlayerAction.REMEMBER_PROMISE -> "함께한 약속을 기억했다."
    }

    private fun defaultFor(key: String): Int = when (key) {
        "warmth", "empathy" -> 55
        "expression" -> 45
        "independence", "planning" -> 50
        "playfulness" -> 45
        "conflictSensitivity" -> 50
        else -> 50
    }
}
