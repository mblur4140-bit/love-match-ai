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


class PushTokenOperationGateTest {
    @Test
    fun tokenRegistrationAndUnregistrationOperationsAreSerialized() = runBlocking {
        val firstEntered = kotlinx.coroutines.CompletableDeferred<Unit>()
        val releaseFirst = kotlinx.coroutines.CompletableDeferred<Unit>()
        val secondEntered = kotlinx.coroutines.CompletableDeferred<Unit>()

        val first = kotlinx.coroutines.async(kotlin.coroutines.EmptyCoroutineContext) {
            PushTokenOperationGate.run {
                firstEntered.complete(Unit)
                releaseFirst.await()
            }
        }
        firstEntered.await()
        val second = kotlinx.coroutines.async(kotlin.coroutines.EmptyCoroutineContext) {
            PushTokenOperationGate.run { secondEntered.complete(Unit) }
        }
        kotlinx.coroutines.yield()
        assertTrue(!secondEntered.isCompleted)
        releaseFirst.complete(Unit)
        first.await()
        second.await()
        assertTrue(secondEntered.isCompleted)
    }
}
