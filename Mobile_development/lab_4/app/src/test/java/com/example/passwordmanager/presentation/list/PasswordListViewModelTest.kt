package com.example.passwordmanager.presentation.list

import androidx.lifecycle.ViewModelStore
import com.example.passwordmanager.data.repository.InMemoryPasswordRepository
import com.example.passwordmanager.domain.model.PasswordEntry
import com.example.passwordmanager.domain.usecase.ObservePasswordsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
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
            val repository = InMemoryPasswordRepository(listOf(testPassword))
            repository.shouldFail = true
            val viewModel = PasswordListViewModel(ObservePasswordsUseCase(repository))
            viewModelStore.put("password-list", viewModel)
            val collection = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.uiState.collect()
            }

            assertEquals(PasswordListUiState.Loading, viewModel.uiState.value)
            advanceUntilIdle()
            assertTrue(viewModel.uiState.value is PasswordListUiState.Error)

            viewModel.onQueryChange("  git  ")
            repository.shouldFail = false
            viewModel.onRetry()
            advanceUntilIdle()

            assertEquals(
                PasswordListUiState.Success(items = listOf(testPassword), query = "  git  "),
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
        val testPassword = PasswordEntry(
            id = 1,
            serviceName = "GitHub",
            username = "developer",
            password = "secret",
            website = "",
            category = "Development",
            notes = ""
        )
    }
}
