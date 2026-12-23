package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Test

class LoveTrainingPartnerGenderTest {
    @Test fun femalePlayerGetsMaleTrainingPartner() {
        assertEquals("male", loveTrainingPartnerGender("female"))
        assertEquals("👨🏻", loveTrainingPartnerAvatar("female"))
    }

    @Test fun malePlayerGetsFemaleTrainingPartner() {
        assertEquals("female", loveTrainingPartnerGender("male"))
        assertEquals("👩🏻", loveTrainingPartnerAvatar("male"))
    }

    @Test fun partnerNameMatchesSelectedPlayerGender() {
        assertEquals("하준", loveTrainingPartnerName("ENFP", "female"))
        assertEquals("하린", loveTrainingPartnerName("ENFP", "male"))
        assertEquals("도윤", loveTrainingPartnerName("ENTP", "female"))
        assertEquals("다은", loveTrainingPartnerName("ENTP", "male"))
    }

    @Test fun partnerExpressionReflectsConversationMood() {
        assertEquals("🥰 👨🏻", loveTrainingPartnerExpression("female", "warm"))
        assertEquals("🤔 👩🏻", loveTrainingPartnerExpression("male", "thinking"))
        assertEquals("🙂 👨🏻", loveTrainingPartnerExpression("female", "gentle"))
    }


    @Test fun episodeRepliesReflectDifferentNbtiStyles() {
        val enfp=loveTrainingEpisodeReply("ENFP","spark",0,"하린")
        val intj=loveTrainingEpisodeReply("INTJ","spark",0,"서현")
        val infp=loveTrainingEpisodeReply("INFP","spark",0,"나린")
        assertEquals(true,enfp.contains("설렘"))
        assertEquals(true,intj.contains("기준"))
        assertEquals(true,infp.contains("진심"))
        assertEquals(false,enfp==intj)
        assertEquals(false,intj==infp)
    }

    @Test fun episodeReplyIncludesRelationshipStageAndPartnerName() {
        val reply=loveTrainingEpisodeReply("ISFJ","promise",1,"수아")
        assertEquals(true,reply.startsWith("수아:"))
        assertEquals(true,reply.contains("약속"))
    }

    @Test fun episodeRepliesInviteAStageAppropriateNextTurn() {
        val first=loveTrainingEpisodeReply("ENFP","first_meet",0,"상대")
        val spark=loveTrainingEpisodeReply("ENFP","spark",0,"상대")
        val understanding=loveTrainingEpisodeReply("ENFP","understanding",0,"상대")
        val promise=loveTrainingEpisodeReply("ENFP","promise",0,"상대")
        listOf(first,spark,understanding,promise).forEach { reply ->
            assertEquals(true,reply.contains("?"))
            assertEquals(true,reply.startsWith("상대:"))
        }
        assertEquals(false,first==spark)
        assertEquals(false,spark==understanding)
        assertEquals(false,understanding==promise)
        assertEquals(true,promise.contains("약속"))
    }

    @Test fun everyNbtiTypeHasAnEpisodeReply() {
        val types=listOf("ENFP","ENFJ","ENTP","ENTJ","ESFP","ESFJ","ESTP","ESTJ","INFP","INFJ","INTP","INTJ","ISFP","ISFJ","ISTP","ISTJ")
        types.forEach { type ->
            assertEquals(true,loveTrainingEpisodeReply(type,"first_meet",0,"상대").startsWith("상대:"))
        }
    }

    @Test fun everyNbtiTypeHasDistinctCharacterOpeningLine() {
        val types=listOf("ENFP","ENFJ","ENTP","ENTJ","ESFP","ESFJ","ESTP","ESTJ","INFP","INFJ","INTP","INTJ","ISFP","ISFJ","ISTP","ISTJ")
        val letters=types.map { loveTrainingCharacterOpeningLine(it,"spark","상대") }
        assertEquals(16,letters.toSet().size)
        letters.forEach { assertEquals(true,it.startsWith("상대:")) }
    }

    @Test fun letterRepliesArePersonalizedAndRespectSlowPace() {
        val types=listOf("ENFP","ENFJ","ENTP","ENTJ","ESFP","ESFJ","ESTP","ESTJ","INFP","INFJ","INTP","INTJ","ISFP","ISFJ","ISTP","ISTJ")
        val replies=types.map { loveTrainingLetterReply(it,0,"상대") }
        assertEquals(16,replies.toSet().size)
        val slowReply=loveTrainingLetterReply("INFP",3,"나린")
        assertEquals(true,slowReply.contains("기다릴게요"))
        assertEquals(true,slowReply.startsWith("나린:"))
    }

    @Test fun allSixteenNbtiTypesHaveDistinctThoughtfulDialogueReplies() {
        val types=listOf("ENFP","ENFJ","ENTP","ENTJ","ESFP","ESFJ","ESTP","ESTJ","INFP","INFJ","INTP","INTJ","ISFP","ISFJ","ISTP","ISTJ")
        val replies=types.map { loveTrainingDialogueReply(it,true,false,"상대") }
        assertEquals(16,replies.toSet().size)
        replies.forEach { assertEquals(true,it.startsWith("상대:")) }
    }

    @Test fun allSixteenNbtiTypesHaveDistinctAlternativeDialogueReplies() {
        val types=listOf("ENFP","ENFJ","ENTP","ENTJ","ESFP","ESFJ","ESTP","ESTJ","INFP","INFJ","INTP","INTJ","ISFP","ISFJ","ISTP","ISTJ")
        val replies=types.map { loveTrainingDialogueReply(it,false,false,"상대") }
        assertEquals(16,replies.toSet().size)
    }

    @Test fun unsureDialogueNeverPressuresThePlayerToGuess() {
        val types=listOf("ENFP","ENFJ","ENTP","ENTJ","ESFP","ESFJ","ESTP","ESTJ","INFP","INFJ","INTP","INTJ","ISFP","ISFJ","ISTP","ISTJ")
        types.forEach { type ->
            val reply=loveTrainingDialogueReply(type,false,true,"상대")
            assertEquals(true,reply.contains("추측하지 않아도"))
            assertEquals(true,reply.startsWith("상대:"))
        }
    }

    @Test fun everyNbtiTrainingScenarioAllowsThePlayerNotToGuess() {
        val trainingQuestIds=loveTrainingTalkQuestIds
        trainingQuestIds.forEach { id ->
            val quest=RelationshipQuestBook.allQuests.single { it.id==id && it.realm=="romantic" }
            assertEquals(true,quest.options.contains("잘 모르겠어요"))
            assertEquals(quest.options.indexOf("잘 모르겠어요"),quest.unsureOption)
            assertEquals(true,quest.thoughtfulOption in quest.options.indices)
            assertEquals(false,quest.thoughtfulOption==quest.unsureOption)
        }
    }
    @Test fun loveTalkAndNbtiTrainingUseDifferentScenarios() {
        assertEquals(9,loveTrainingTalkQuestIds.size)
        assertEquals(6,loveTrainingChatQuestIds.size)
        assertEquals(0,loveTrainingTalkQuestIds.toSet().intersect(loveTrainingChatQuestIds.toSet()).size)
        assertEquals(0,loveTrainingStoryQuestIds.toSet().intersect(loveTrainingChatQuestIds.toSet()).size)
        assertEquals(0,loveTrainingTalkQuestIds.toSet().intersect(loveTrainingStoryQuestIds.toSet()).size)
        val allIds=(loveTrainingTalkQuestIds+loveTrainingChatQuestIds+loveTrainingStoryQuestIds).toSet()
        assertEquals(22,allIds.size)
        allIds.forEach { id ->
            assertEquals(true,RelationshipQuestBook.allQuests.any { it.id==id && it.realm=="romantic" })
        }
    }

    @Test fun allDedicatedLoveTalkScenariosHaveExactlyThreeMessageChoices() {
        val quests=loveTrainingChatQuestIds.map { id ->
            RelationshipQuestBook.allQuests.single { it.id==id && it.realm=="romantic" }
        }
        assertEquals(6,quests.map { it.title }.toSet().size)
        quests.forEach { quest ->
            val choices=loveTrainingChatOptions(quest)
            assertEquals(3,choices.size)
            assertEquals(false,choices.any { it.contains("잘 모르겠어요") })
            assertEquals(true,quest.thoughtfulOption in choices.indices)
        }
    }

    @Test fun loveTalkScenariosStartWithNaturalChatMessages() {
        val messages=loveTrainingChatQuestIds.map { id ->
            val quest=RelationshipQuestBook.allQuests.single { it.id==id && it.realm=="romantic" }
            loveTrainingChatIncomingMessage(quest)
        }
        assertEquals(6,messages.toSet().size)
        messages.forEach { assertEquals(true,it.isNotBlank()) }
        assertEquals(true,messages.none { it.contains("어떻게 할까요") })
    }


    @Test fun growthSnapshotAdvancesEveryTenPoints() {
        assertEquals(1,loveTrainingGrowthSnapshot(0).level)
        assertEquals(0f,loveTrainingGrowthSnapshot(0).progress)
        assertEquals(10,loveTrainingGrowthSnapshot(0).pointsToNextLevel)
        assertEquals(1,loveTrainingGrowthSnapshot(9).level)
        assertEquals(0.9f,loveTrainingGrowthSnapshot(9).progress)
        assertEquals(2,loveTrainingGrowthSnapshot(10).level)
        assertEquals(10,loveTrainingGrowthSnapshot(10).pointsToNextLevel)
    }

    @Test fun growthSnapshotNeverAcceptsNegativePoints() {
        assertEquals(loveTrainingGrowthSnapshot(0),loveTrainingGrowthSnapshot(-20))
    }
    @Test fun relationshipSkillScoreRequiresAReflectiveKnownAnswer() {
        assertEquals(true,loveTrainingGrowthScore(thoughtful=true,unsure=false))
        assertEquals(false,loveTrainingGrowthScore(thoughtful=false,unsure=false))
        assertEquals(false,loveTrainingGrowthScore(thoughtful=true,unsure=true))
        assertEquals(false,loveTrainingGrowthScore(thoughtful=false,unsure=true))
    }


    @Test fun everyRelationshipSkillHasPracticalGrowthGuidance() {
        listOf("empathy","boundaries","trust","insight","pattern","evidence").forEach { key ->
            assertEquals(true,loveTrainingGrowthTip(key).isNotBlank())
        }
    }

    @Test fun storyAndChatEpisodesKeepTheirDesignedOrder() {
        assertEquals(
            listOf("rom_11","rom_12","rom_13","rom_14","rom_15","rom_16","rom_08"),
            loveTrainingQuestSequence(loveTrainingStoryQuestIds).map { it.id }
        )
        assertEquals(
            listOf("rom_chat_01","rom_chat_02","rom_chat_03","rom_chat_04","rom_chat_05","rom_chat_06"),
            loveTrainingQuestSequence(loveTrainingChatQuestIds).map { it.id }
        )
    }

    @Test fun everyLoveTrainingStoryScenarioHasChapterMetadata() {
        loveTrainingStoryQuestIds.forEach { id ->
            val quest=RelationshipQuestBook.allQuests.single { it.id==id && it.realm=="romantic" }
            assertEquals(true,quest.chapter.isNotBlank())
            assertEquals(true,quest.chapterOrder>0)
            assertEquals(true,quest.difficulty in 1..3)
        }
    }

    @Test fun genderMatchingIsCaseInsensitive() {
        assertEquals("male", loveTrainingPartnerGender("FEMALE"))
        assertEquals("female", loveTrainingPartnerGender("Male"))
    }
    @Test fun allThreeQuestionDrivenRoomsResolveEveryScenarioWithoutSilentDrops() {
        listOf(loveTrainingTalkQuestIds,loveTrainingChatQuestIds,loveTrainingStoryQuestIds).forEach { ids ->
            assertEquals(emptyList<String>(),loveTrainingMissingQuestIds(ids))
            assertEquals(ids.size,loveTrainingQuestSequence(ids).size)
        }
        assertEquals(listOf("not_a_real_quest"),loveTrainingMissingQuestIds(listOf("not_a_real_quest")))
    }

    @Test fun allThreePracticeRoomsContainEveryAssignedRomanticScenario() {
        val roomIds=listOf(loveTrainingTalkQuestIds,loveTrainingChatQuestIds,loveTrainingStoryQuestIds)
        roomIds.forEach { ids ->
            assertEquals(if(ids==loveTrainingTalkQuestIds) 9 else if(ids==loveTrainingStoryQuestIds) 7 else 6,ids.size)
            assertEquals(ids.size,ids.toSet().size)
            ids.forEach { id -> assertEquals(true,RelationshipQuestBook.allQuests.any { it.id==id && it.realm=="romantic" }) }
        }
        assertEquals(22,roomIds.flatten().toSet().size)
    }

    @Test fun switchingPracticeRoomsDoesNotReuseScenarioIds() {
        val talk=loveTrainingQuestSequence(loveTrainingTalkQuestIds).map { it.id }.toSet()
        val chat=loveTrainingQuestSequence(loveTrainingChatQuestIds).map { it.id }.toSet()
        val story=loveTrainingQuestSequence(loveTrainingStoryQuestIds).map { it.id }.toSet()
        assertEquals(0,talk.intersect(chat).size)
        assertEquals(0,talk.intersect(story).size)
        assertEquals(0,chat.intersect(story).size)
    }
    @Test fun growthRoomExplainsEmptyAndDevelopingProgressWithoutJudgingPersonality() {
        assertEquals(true,loveTrainingGrowthStatus(0,0).contains("아직 훈련 기록이 없어요"))
        assertEquals(true,loveTrainingGrowthStatus(0,3).contains("훈련 기록은 있어요"))
        assertEquals(true,loveTrainingGrowthStatus(4,3).contains("실제 성격 판정이 아닌 연습 과정"))
    }

    @Test fun partnerMoodCaptionsMatchCharacterReactions() {
        assertEquals("기분이 좋아요",loveTrainingPartnerMoodCaption("happy"))
        assertEquals("마음이 따뜻해요",loveTrainingPartnerMoodCaption("warm"))
        assertEquals("조금 더 생각 중",loveTrainingPartnerMoodCaption("thinking"))
        assertEquals("편안하게 듣고 있어요",loveTrainingPartnerMoodCaption("gentle"))
        assertEquals("편안하게 듣고 있어요",loveTrainingPartnerMoodCaption("unknown"))
    }

    @Test fun nbtiPracticeOpensTypeSelectionByDefault() {
        assertEquals(true,loveTrainingCompanionPanelInitiallyExpanded("talk"))
        assertEquals(false,loveTrainingCompanionPanelInitiallyExpanded("chat"))
        assertEquals(false,loveTrainingCompanionPanelInitiallyExpanded("story"))
        assertEquals(false,loveTrainingCompanionPanelInitiallyExpanded("growth"))
    }

    @Test fun everyNbtiTypeHasOneHundredUniqueDialogueScenarios() {
        val types=listOf("ENFP","ENFJ","ENTP","ENTJ","ESFP","ESFJ","ESTP","ESTJ","INFP","INFJ","INTP","INTJ","ISFP","ISFJ","ISTP","ISTJ")
        types.forEach { type ->
            val pool=loveTrainingNbtiQuestionPool(type,loveTrainingTalkQuestIds)
            assertEquals(100,pool.size)
            assertEquals(100,pool.map { it.id }.toSet().size)
            assertEquals(100,pool.map { it.scene }.toSet().size)
            assertEquals(true,pool.all { it.id.startsWith("nbti_"+type.lowercase()+"_") })
            assertEquals(true,pool.all { it.options.contains("잘 모르겠어요") })
        }
    }

    @Test fun nbtiTypesReceiveDifferentQuestionContexts() {
        val enfp=loveTrainingNbtiQuestionPool("ENFP",loveTrainingTalkQuestIds)
        val istj=loveTrainingNbtiQuestionPool("ISTJ",loveTrainingTalkQuestIds)
        assertEquals(false,enfp.first().scene==istj.first().scene)
        assertEquals(false,enfp.first().id==istj.first().id)
        assertEquals(0,enfp.map { it.id }.toSet().intersect(istj.map { it.id }.toSet()).size)
    }

    @Test fun growthRoomHidesRomanceCompanionAndDatePanels() {
        assertEquals(true,loveTrainingShowsCompanionPanels("talk"))
        assertEquals(true,loveTrainingShowsCompanionPanels("chat"))
        assertEquals(true,loveTrainingShowsCompanionPanels("story"))
        assertEquals(false,loveTrainingShowsCompanionPanels("growth"))
    }

    @Test fun feedbackReviewCopyMatchesEachTrainingRoom() {
        val talk=loveTrainingFeedbackReview("talk")
        val chat=loveTrainingFeedbackReview("chat")
        val story=loveTrainingFeedbackReview("story")
        val growth=loveTrainingFeedbackReview("growth")
        assertEquals(true,talk.first.contains("NBTI"))
        assertEquals(true,chat.first.contains("LOVE TALK"))
        assertEquals(true,story.first.contains("상황극"))
        assertEquals(true,growth.first.contains("성장"))
        assertEquals(true,growth.second.contains("성격 판정이 아닌 연습 기록"))
        assertEquals(false,growth==story)
    }

    @Test fun partnerFollowUpChangesWithMoodAndPracticeRoom() {
        val warmTalk=loveTrainingPartnerFollowUp("warm","talk","하린")
        val warmChat=loveTrainingPartnerFollowUp("warm","chat","하린")
        val thinkingStory=loveTrainingPartnerFollowUp("thinking","story","하린")
        val thinkingTalk=loveTrainingPartnerFollowUp("thinking","talk","하린")
        val gentle=loveTrainingPartnerFollowUp("gentle","talk","하린")
        assertEquals(true,warmTalk.startsWith("하린:"))
        assertEquals(false,warmTalk==warmChat)
        assertEquals(false,thinkingStory==thinkingTalk)
        assertEquals(true,thinkingChatSafe(gentle))
    }

    @Test fun relationshipAffinityNeverExceedsItsTenPointDisplayScale() {
        assertEquals(0,loveTrainingNextAffinity(-5,0))
        assertEquals(2,loveTrainingNextAffinity(0,2))
        assertEquals(10,loveTrainingNextAffinity(9,2))
        assertEquals(10,loveTrainingNextAffinity(10,1))
        assertEquals(5,loveTrainingNextAffinity(5,-3))
    }

    @Test fun storyEpisodeUnlocksFollowAffinityMilestones() {
        assertEquals(1,loveTrainingUnlockedEpisodeCount(0))
        assertEquals(1,loveTrainingUnlockedEpisodeCount(1))
        assertEquals(2,loveTrainingUnlockedEpisodeCount(2))
        assertEquals(2,loveTrainingUnlockedEpisodeCount(5))
        assertEquals(3,loveTrainingUnlockedEpisodeCount(6))
        assertEquals(3,loveTrainingUnlockedEpisodeCount(9))
        assertEquals(4,loveTrainingUnlockedEpisodeCount(10))
        assertEquals(4,loveTrainingUnlockedEpisodeCount(100))
        assertEquals(1,loveTrainingUnlockedEpisodeCount(-10))
    }

    @Test fun loveTalkShowsAnExplicitSimulatedPartnerReplyAfterSending() {
        val reply=loveTrainingChatPracticeReply("하린","서로 편한 속도로 알아가고 싶어. 답장은 준비될 때 편하게 해줘.","첫 대화","INFP")
        assertEquals(true,reply.startsWith("하린:"))
        assertEquals(true,reply.removePrefix("하린:").trim().isNotEmpty())
    }

    private fun thinkingChatSafe(value:String):Boolean =
        value.contains("억지로 정하지 말고") && value.startsWith("하린:")


    @Test fun characterLevelUsesOneSharedThreeHundredXpPolicy() {
        assertEquals(LoveCharacterLevelSnapshot(1,0f,0,300),loveCharacterLevelSnapshot(0))
        assertEquals(LoveCharacterLevelSnapshot(1,0.5f,150,150),loveCharacterLevelSnapshot(150))
        assertEquals(LoveCharacterLevelSnapshot(1,299f/300f,299,1),loveCharacterLevelSnapshot(299))
        assertEquals(LoveCharacterLevelSnapshot(2,0f,0,300),loveCharacterLevelSnapshot(300))
        assertEquals(LoveCharacterLevelSnapshot(3,0f,0,300),loveCharacterLevelSnapshot(600))
    }

    @Test fun characterLevelClampsNegativeExperienceToLevelOne() {
        assertEquals(loveCharacterLevelSnapshot(0),loveCharacterLevelSnapshot(-100))
    }

    @Test fun assessmentAndQuestExperienceShareOneCharacterXpTotal() {
        assertEquals(0,characterTotalXp(0,0))
        assertEquals(100,characterTotalXp(1,0))
        assertEquals(260,characterTotalXp(1,160))
        assertEquals(300,characterTotalXp(1,200))
        assertEquals(1600,characterTotalXp(15,100))
    }

    @Test fun characterXpRejectsNegativeValuesAndCapsAssessmentStages() {
        assertEquals(0,characterTotalXp(-2,-50))
        assertEquals(1500,characterTotalXp(20,0))
    }
}
