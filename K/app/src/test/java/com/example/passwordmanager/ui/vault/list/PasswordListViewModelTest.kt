package com.example.passwordmanager.ui.vault.list

import androidx.lifecycle.ViewModelStore
import com.example.passwordmanager.domain.model.PasswordEntry
import com.example.passwordmanager.domain.repository.PasswordRepository
import com.example.passwordmanager.domain.usecase.ObservePasswordsUseCase
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PasswordListViewModelTest {
    @Test
    fun exposesLoadingThenRetriesFailureAndRetainsQuery() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val viewModelStore = ViewModelStore()
        try {
            val repository = FakePasswordRepository(listOf(testPassword))
            repository.shouldFail = true
            val viewModel = PasswordListViewModel(ObservePasswordsUseCase(repository))
            viewModelStore.put(VIEW_MODEL_KEY, viewModel)
            val collection = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.uiState.collect()
            }

            assertEquals(PasswordListUiState.Loading, viewModel.uiState.value)
            advanceUntilIdle()
            assertTrue(viewModel.uiState.value is PasswordListUiState.Error)

            viewModel.onQueryChange(SEARCH_QUERY)
            repository.shouldFail = false
            viewModel.onRetry()
            advanceUntilIdle()

            assertEquals(
                PasswordListUiState.Success(items = listOf(testPassword), query = SEARCH_QUERY),
                viewModel.uiState.value
            )
            collection.cancel()
        } finally {
            viewModelStore.clear()
            advanceUntilIdle()
            Dispatchers.resetMain()
        }
    }

    private companion object {
        const val VIEW_MODEL_KEY = "список-паролів"
        const val SEARCH_QUERY = "  пошта  "
        val testPassword = PasswordEntry(
            id = PASSWORD_ID,
            serviceName = "Пошта",
            username = "користувач",
            password = "тестовий-пароль",
            website = "",
            category = "Пошта",
            notes = ""
        )
        const val PASSWORD_ID = 1
    }
}

private class FakePasswordRepository(
    initialPasswords: List<PasswordEntry>
) : PasswordRepository {
    private val passwords = MutableStateFlow(initialPasswords)

    var shouldFail: Boolean = false

    override fun observePasswords(): Flow<List<PasswordEntry>> = passwords.map {
        if (shouldFail) throw IOException()
        it
    }

    override fun observePassword(id: Int): Flow<PasswordEntry?> =
        passwords.map { entries -> entries.firstOrNull { it.id == id } }

    override suspend fun addPassword(password: PasswordEntry) {
        passwords.value += password
    }

    override suspend fun setMarked(id: Int, marked: Boolean) {
        passwords.value = passwords.value.map { entry ->
            if (entry.id == id) entry.copy(isMarked = marked) else entry
        }
    }

    override suspend fun changePassword(id: Int, newPassword: String) {
        passwords.value = passwords.value.map { entry ->
            if (entry.id == id) entry.copy(password = newPassword) else entry
        }
    }
}
