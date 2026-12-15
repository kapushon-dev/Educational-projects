package com.example.passwordmanager.data.remote

import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class DataErrorTest {
    @Test
    fun mapsSocketTimeoutBeforeIOException() {
        assertTrue(SocketTimeoutException().toDataError() is DataError.Timeout)
        assertTrue(IOException().toDataError() is DataError.NoConnection)
    }

    @Test
    fun safeCallRethrowsCancellation() = runTest {
        val cancellation = CancellationException("Скасування корутини")
        val thrown = try {
            safeCall<Int> { throw cancellation }
            null
        } catch (error: CancellationException) {
            error
        }

        assertSame(cancellation, thrown)
    }
}
