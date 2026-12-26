// App page: 설정·계정 정보(16) — 프로필 사진 보존 회귀 테스트
package com.lovematchai

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CloudProfilePhotoSaveTest {
    @Test
    fun missingLocalSelectionKeepsExistingRemotePhoto() {
        assertFalse(shouldClearRemoteProfilePhoto(null))
    }

    @Test
    fun selectedLocalPhotoDoesNotClearExistingRemotePhoto() {
        assertFalse(shouldClearRemoteProfilePhoto("content://profile/photo"))
    }

    @Test
    fun remotePhotoIsClearedOnlyAfterExplicitRemovalRequest() {
        assertTrue(shouldClearRemoteProfilePhoto(null, explicitRemovalRequested = true))
        assertFalse(shouldClearRemoteProfilePhoto("content://profile/photo", explicitRemovalRequested = true))
    }
}
