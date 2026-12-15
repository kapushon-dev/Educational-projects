package com.example.passwordmanager.data.remote

import java.io.IOException
import java.util.concurrent.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class SafeRemoteCallTest {
    @Test
    fun returnsSuccessfulValue() = runTest {
        assertEquals(Result.success(listOf(1, 2, 3)), safeRemoteCall { listOf(1, 2, 3) })
    }

    @Test
    fun wrapsOrdinaryFailure() = runTest {
        val failure = IOException("Мережа недоступна")

        assertSame(failure, safeRemoteCall<Int> { throw failure }.exceptionOrNull())
    }

    @Test
    fun rethrowsCancellation() = runTest {
        val cancellation = CancellationException("Корутину скасовано")
        val thrown = try {
            safeRemoteCall<Int> { throw cancellation }
            null
        } catch (error: CancellationException) {
            error
        }

        assertSame(cancellation, thrown)
    }
}
