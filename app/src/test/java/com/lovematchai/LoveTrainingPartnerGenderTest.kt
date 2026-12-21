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

    @Test fun genderMatchingIsCaseInsensitive() {
        assertEquals("male", loveTrainingPartnerGender("FEMALE"))
        assertEquals("female", loveTrainingPartnerGender("Male"))
    }
}
