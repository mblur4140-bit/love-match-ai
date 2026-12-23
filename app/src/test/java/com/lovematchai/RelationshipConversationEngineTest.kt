package com.lovematchai

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RelationshipConversationEngineTest {
    @Test fun createsContextSpecificGuidanceForRomanticContactIssue() {
        val result = RelationshipConversationEngine.analyze(ConversationCoachInput(
            RelationshipContext.ROMANTIC, "연락이 늦어져서 서운했어",
            "연락 가능한 시간을 같이 정하고 싶어", ConversationGoal.REQUEST
        ))
        assertTrue(result.contextLens.contains("연인"))
        assertTrue(result.observedSignals.any { it.contains("연락") })
        assertTrue(result.suggestedMessage.contains("연락이 늦어져서"))
        assertTrue(result.nextSteps.isNotEmpty())
    }

    @Test fun workplaceGuidanceUsesWorkplaceLens() {
        val result = RelationshipConversationEngine.analyze(ConversationCoachInput(
            RelationshipContext.WORKPLACE, "업무 일정과 보고 방식이 맞지 않았어",
            "역할과 마감 기준을 합의하고 싶어", ConversationGoal.DECIDE, ConversationTone.CLEAR
        ))
        assertTrue(result.contextLens.contains("업무"))
        assertTrue(result.avoidExpressions.any { it.contains("사람들 앞에서") })
    }

    @Test fun apologyDoesNotDemandImmediateForgiveness() {
        val result = RelationshipConversationEngine.analyze(ConversationCoachInput(
            RelationshipContext.FRIENDSHIP, "친구에게 심한 말을 했어",
            "다시 신뢰를 쌓고 싶어", ConversationGoal.APOLOGIZE
        ))
        assertTrue(result.suggestedMessage.contains("받아들일 시간을"))
        assertTrue(result.nextSteps.any { it.contains("책임") })
    }

    @Test fun detectsSafetyConcernAndPrioritizesSafety() {
        val result = RelationshipConversationEngine.analyze(ConversationCoachInput(
            RelationshipContext.FAMILY, "상대가 나를 때리겠다고 위협해서 무서워",
            "안전하게 지내고 싶어", ConversationGoal.DEESCALATE
        ))
        assertTrue(result.safetyNote.contains("신체적 안전"))
        assertTrue(result.nextSteps.first().contains("안전"))
    }

    @Test fun emptyInputsStillProduceGuidance() {
        val result = RelationshipConversationEngine.analyze(ConversationCoachInput(
            RelationshipContext.FAMILY, "", "", ConversationGoal.UNDERSTAND
        ))
        assertTrue(result.suggestedMessage.isNotBlank())
        assertTrue(result.observedSignals.isNotEmpty())
        assertFalse(result.methodNote.isBlank())
    }
}
