// App page: N/A — 공통 비동기 취소 처리 정책 회귀 테스트.
package com.lovematchai

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class CoroutineCancellationPolicyTest {
    @Test
    fun bestEffortOperationRethrowsCancellation() = runBlocking {
        val expected = CancellationException("scope cancelled")
        try {
            runBestEffortPreservingCancellation<Int> { throw expected }
            fail("CancellationException must not be converted into a best-effort failure")
        } catch (actual: CancellationException) {
            assertSame(expected, actual)
        }
    }

    @Test
    fun bestEffortOperationCapturesOrdinaryFailure() = runBlocking {
        val result = runBestEffortPreservingCancellation<Int> {
            throw IllegalStateException("network unavailable")
        }
        assertTrue(result.isFailure)
        assertEquals("network unavailable", result.exceptionOrNull()?.message)
    }
}
