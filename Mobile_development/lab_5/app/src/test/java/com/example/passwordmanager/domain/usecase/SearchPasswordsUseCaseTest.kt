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
}

class SearchPasswordsUseCaseTest {
    private val repository = FakePasswordRepository()
    private val useCase = SearchPasswordsUseCase(repository)

    @Test
    fun filtersCaseInsensitivelySortsAndAppliesLimit() = runTest {
        repository.passwords = listOf(
            password(1, "Zeta", "user", "Other"),
            password(2, "amazon", "shopper", "Shopping"),
            password(3, "Apple", "a.user", "Shopping"),
            password(4, "GitHub", "developer", "A"),
            password(5, "Beta", "alan", "Other")
        )

        val result = useCase(PasswordSearchCriteria(query = "  A  "), limit = 3)

        assertEquals(listOf(2, 3, 5), result.map { it.id })
    }

    @Test
    fun appliesOptionalCategoryFilter() = runTest {
        repository.passwords = listOf(
            password(1, "Amazon", "shopper", "Shopping"),
            password(2, "GitHub", "developer", "Development")
        )

        val result = useCase(
            PasswordSearchCriteria(query = "", category = " shopping ")
        )

        assertEquals(listOf(1), result.map { it.id })
    }

    @Test
    fun returnsEmptyListWhenRepositoryHasNoPasswords() = runTest {
        assertEquals(emptyList<PasswordEntry>(), useCase(PasswordSearchCriteria()))
    }

    @Test
    fun returnsEmptyListWhenNothingMatches() = runTest {
        repository.passwords = listOf(password(1, "Google", "user", "Mail"))

        assertEquals(
            emptyList<PasswordEntry>(),
            useCase(PasswordSearchCriteria(query = "missing"))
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
        password = "password",
        website = "",
        category = category,
        notes = ""
    )
}
