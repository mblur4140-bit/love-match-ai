package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RelationshipGrowthEngineTest {
    @Test fun createsSevenDayFriendshipPlan() {
        val plan = RelationshipGrowthEngine.create(GrowthPlanInput(
            RelationshipContext.FRIENDSHIP, GrowthFocus.LISTENING, 7, 10, "서로의 이야기를 잘 듣기"
        ))
        assertEquals(7, plan.tasks.size)
        assertTrue(plan.title.contains("친구"))
        assertTrue(plan.introduction.contains("서로의 이야기를 잘 듣기"))
    }
    @Test fun createsThirtyDayWorkplacePlanAndClampsTime() {
        val plan = RelationshipGrowthEngine.create(GrowthPlanInput(
            RelationshipContext.WORKPLACE, GrowthFocus.TRUST, 30, 99
        ))
        assertEquals(30, plan.tasks.size)
        assertEquals(30, plan.tasks.first().estimatedMinutes)
        assertTrue(plan.title.contains("직장"))
    }
    @Test fun durationIsBoundedToSupportedOptions() {
        val plan = RelationshipGrowthEngine.create(GrowthPlanInput(
            RelationshipContext.FAMILY, GrowthFocus.BOUNDARIES, 1
        ))
        assertEquals(7, plan.durationDays)
        assertEquals(7, plan.tasks.size)
    }
    @Test fun includesConsentAndSafetyLimitations() {
        val plan = RelationshipGrowthEngine.create(GrowthPlanInput(
            RelationshipContext.ROMANTIC, GrowthFocus.QUALITY_TIME
        ))
        assertTrue(plan.limitation.contains("동의"))
        assertTrue(plan.limitation.contains("안전"))
    }
}
