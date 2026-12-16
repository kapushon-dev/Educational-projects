package com.example.passwordmanager.domain.usecase

import com.example.passwordmanager.domain.model.PasswordEntry
import com.example.passwordmanager.domain.model.PasswordSearchCriteria
import com.example.passwordmanager.domain.repository.PasswordRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

private class FakePasswordRepository(
    var passwords: List<PasswordEntry> = emptyList()
) : PasswordRepository {
    override fun observePasswords(): Flow<List<PasswordEntry>> = flowOf(passwords)
    override fun observePassword(id: Int): Flow<PasswordEntry?> =
        flowOf(passwords.firstOrNull { it.id == id })
    override suspend fun addPassword(password: PasswordEntry) = Unit
    override suspend fun setMarked(id: Int, marked: Boolean) = Unit
    override suspend fun changePassword(id: Int, newPassword: String) = Unit
}

class SearchPasswordsUseCaseTest {
    private val repository = FakePasswordRepository()
    private val useCase = SearchPasswordsUseCase(repository)

    @Test
    fun filtersCaseInsensitivelySortsAndAppliesLimit() = runTest {
        repository.passwords = listOf(
            password(1, "Якір", "користувач", "Інше"),
            password(2, "аптека", "покупець", "Покупки"),
            password(3, "Атлас", "а-користувач", "Покупки"),
            password(4, "Сховище", "розробник", "Цифри"),
            password(5, "Бета", "Алана", "Інше")
        )

        val result = useCase(PasswordSearchCriteria(query = "  а  "), limit = 3)

        assertEquals(listOf(2, 3, 5), result.map { it.id })
    }

    @Test
    fun appliesOptionalCategoryFilter() = runTest {
        repository.passwords = listOf(
            password(1, "Аптека", "покупець", "Покупки"),
            password(2, "Сховище", "розробник", "Розробка")
        )

        val result = useCase(
            PasswordSearchCriteria(query = "", category = " покупки ")
        )

        assertEquals(listOf(1), result.map { it.id })
    }

    @Test
    fun returnsEmptyListWhenRepositoryHasNoPasswords() = runTest {
        assertEquals(emptyList<PasswordEntry>(), useCase(PasswordSearchCriteria()))
    }

    @Test
    fun returnsEmptyListWhenNothingMatches() = runTest {
        repository.passwords = listOf(password(1, "Пошта", "користувач", "Особисте"))

        assertEquals(
            emptyList<PasswordEntry>(),
            useCase(PasswordSearchCriteria(query = "відсутнє"))
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsZeroLimit() = runTest {
        useCase(PasswordSearchCriteria(), limit = 0)
    }

    private fun password(
        id: Int,
        serviceName: String,
        username: String,
        category: String
    ) = PasswordEntry(
        id = id,
        serviceName = serviceName,
        username = username,
        password = "тестовий-пароль",
        website = "",
        category = category,
        notes = ""
    )
}
