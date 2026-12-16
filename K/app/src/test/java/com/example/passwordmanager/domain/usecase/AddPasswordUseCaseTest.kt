package com.example.passwordmanager.domain.usecase

import com.example.passwordmanager.domain.model.PasswordEntry
import com.example.passwordmanager.domain.repository.PasswordRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

private class FakeAddPasswordRepository : PasswordRepository {
    val addedPasswords = mutableListOf<PasswordEntry>()

    override fun observePasswords(): Flow<List<PasswordEntry>> = flowOf(addedPasswords)
    override fun observePassword(id: Int): Flow<PasswordEntry?> =
        flowOf(addedPasswords.firstOrNull { it.id == id })
    override suspend fun addPassword(password: PasswordEntry) {
        addedPasswords += password
    }
    override suspend fun setMarked(id: Int, marked: Boolean) = Unit
    override suspend fun changePassword(id: Int, newPassword: String) = Unit
}

class AddPasswordUseCaseTest {
    private val repository = FakeAddPasswordRepository()
    private val useCase = AddPasswordUseCase(repository)

    @Test
    fun trimsUserFacingFieldsAndKeepsPasswordUnchanged() = runTest {
        useCase(
            serviceName = "  Пошта  ",
            username = "  користувач@example.test ",
            password = " пароль із пробілами ",
            website = " https://example.test ",
            category = "  ",
            notes = "  робочий обліковий запис  "
        )

        assertEquals(
            PasswordEntry(
                id = 0,
                serviceName = "Пошта",
                username = "користувач@example.test",
                password = " пароль із пробілами ",
                website = "https://example.test",
                category = "Інше",
                notes = "робочий обліковий запис"
            ),
            repository.addedPasswords.single()
        )
    }

    @Test
    fun rejectsServiceNameShorterThanTwoCharacters() = runTest {
        assertInvalid {
            useCase(
                serviceName = " ",
                username = "користувач",
                password = "таємниця",
                website = "",
                category = "",
                notes = ""
            )
        }
    }

    @Test
    fun rejectsMissingUsernameOrPassword() = runTest {
        assertInvalid {
            useCase("Пошта", " ", "таємниця", "", "", "")
        }
        assertInvalid {
            useCase("Пошта", "користувач", " ", "", "", "")
        }
        assertEquals(emptyList<PasswordEntry>(), repository.addedPasswords)
    }

    private suspend fun assertInvalid(action: suspend () -> Unit) {
        try {
            action()
            fail("Очікувалося повідомлення про хибні дані")
        } catch (_: IllegalArgumentException) {
        }
    }
}
