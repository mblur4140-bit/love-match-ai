// App page: 공지사항(5)·고객센터(4) — 푸시 알림 진입 회귀 테스트
package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class PushNotificationRoutingTest {
    @Test
    fun announcementNotificationOpensAnnouncementPage() {
        assertEquals(5, pushNotificationOpenTab("announcement"))
    }

    @Test
    fun supportNotificationOpensCustomerSupportPage() {
        assertEquals(4, pushNotificationOpenTab("support"))
    }

    @Test
    fun unknownNotificationTypeUsesSupportFallback() {
        assertEquals(4, pushNotificationOpenTab(null))
        assertEquals(4, pushNotificationOpenTab("unknown"))
    }

    @Test
    fun announcementAndSupportPendingIntentsRemainDistinct() {
        assertNotEquals(
            pushNotificationRequestCode("announcement"),
            pushNotificationRequestCode("support")
        )
    }
}
