package com.example.passwordmanager.domain.usecase

import com.example.passwordmanager.domain.model.PasswordEntry
import com.example.passwordmanager.domain.model.PasswordSearchCriteria
import com.example.passwordmanager.domain.repository.PasswordRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

private class FakePasswordRepository(
    var passwords: List<PasswordEntry> = emptyList()
) : PasswordRepository {
    override suspend fun getPasswords(): List<PasswordEntry> = passwords
}

class SearchPasswordsUseCaseTest {
    private val repository = FakePasswordRepository()
    private val useCase = SearchPasswordsUseCase(repository)

    @Test
    fun filtersCaseInsensitivelySortsAndAppliesLimit() = runTest {
        repository.passwords = listOf(
            PasswordEntry(1, "Zeta", "user", "Other"),
            PasswordEntry(2, "amazon", "shopper", "Shopping"),
            PasswordEntry(3, "Apple", "a.user", "Shopping"),
            PasswordEntry(4, "GitHub", "developer", "A"),
            PasswordEntry(5, "Beta", "alan", "Other")
        )

        val result = useCase(PasswordSearchCriteria(query = "  A  "), limit = 3)

        assertEquals(listOf(2, 3, 5), result.map { it.id })
    }

    @Test
    fun appliesOptionalCategoryFilter() = runTest {
        repository.passwords = listOf(
            PasswordEntry(1, "Amazon", "shopper", "Shopping"),
            PasswordEntry(2, "GitHub", "developer", "Development")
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
        repository.passwords = listOf(PasswordEntry(1, "Google", "user", "Mail"))

        assertEquals(
            emptyList<PasswordEntry>(),
            useCase(PasswordSearchCriteria(query = "missing"))
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsZeroLimit() = runTest {
        useCase(PasswordSearchCriteria(), limit = 0)
    }
}
