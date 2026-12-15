package com.example.passwordmanager.data.repository

import com.example.passwordmanager.domain.model.PasswordEntry
import java.io.IOException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InMemoryPasswordRepositoryTest {
    @Test
    fun addingAndMarkingUpdatesObservedListAndDetails() = runTest {
        val initial = PasswordEntry(10, "Old", "user", "secret", "", "Other", "")
        val repository = InMemoryPasswordRepository(listOf(initial))
        repository.addPassword(initial.copy(id = 0, serviceName = "New"))

        val passwords = repository.observePasswords().first()
        val added = passwords.last()
        assertEquals(11, added.id)
        assertFalse(added.isMarked)

        repository.setMarked(added.id, true)

        assertTrue(repository.observePassword(added.id).first()?.isMarked == true)
        assertTrue(repository.observePasswords().first().last().isMarked)
    }

    @Test
    fun configuredFailureIsReportedByPasswordFlow() = runTest {
        val repository = InMemoryPasswordRepository()
        repository.shouldFail = true

        try {
            repository.observePasswords().first()
            throw AssertionError("Expected IOException")
        } catch (_: IOException) {
            assertTrue(true)
        }
    }

    @Test
    fun unknownPasswordIdEmitsNull() = runTest {
        val repository = InMemoryPasswordRepository()

        assertNull(repository.observePassword(-1).first())
    }
}
