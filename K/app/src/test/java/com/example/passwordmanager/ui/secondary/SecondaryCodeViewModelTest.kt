package com.example.passwordmanager.ui.secondary

import com.example.passwordmanager.R
import com.example.passwordmanager.domain.security.OwnerAccessRequiredException
import com.example.passwordmanager.domain.security.SecondaryCodeConflictException
import com.example.passwordmanager.domain.security.SecondaryCodeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SecondaryCodeViewModelTest {
    @Test
    fun initialStateLoadsSecondaryCodeStatus() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val viewModel = SecondaryCodeViewModel(FakeSecondaryCodeRepository(enabled = true))

            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertFalse(state.isLoading)
            assertTrue(state.hasSecondaryCode)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun shortCodeIsRejectedWithoutCallingRepository() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeSecondaryCodeRepository()
            val viewModel = SecondaryCodeViewModel(repository)
            advanceUntilIdle()

            viewModel.saveCode("коротко", "коротко")
            advanceUntilIdle()

            assertEquals(R.string.secondary_error_too_short, viewModel.uiState.value.errorRes)
            assertEquals(0, repository.setCalls)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun mismatchedConfirmationIsRejected() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeSecondaryCodeRepository()
            val viewModel = SecondaryCodeViewModel(repository)
            advanceUntilIdle()

            viewModel.saveCode(VALID_CODE, VALID_CODE + "1")
            advanceUntilIdle()

            assertEquals(R.string.secondary_error_mismatch, viewModel.uiState.value.errorRes)
            assertEquals(0, repository.setCalls)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun validCodeIsSavedAndStatusUpdated() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeSecondaryCodeRepository()
            val viewModel = SecondaryCodeViewModel(repository)
            advanceUntilIdle()

            viewModel.saveCode(VALID_CODE, VALID_CODE)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(1, repository.setCalls)
            assertTrue(state.hasSecondaryCode)
            assertEquals(R.string.secondary_saved_message, state.messageRes)
            assertNull(state.errorRes)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun conflictWithPrimaryPassphraseShowsError() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeSecondaryCodeRepository(failure = SecondaryCodeConflictException())
            val viewModel = SecondaryCodeViewModel(repository)
            advanceUntilIdle()

            viewModel.saveCode(VALID_CODE, VALID_CODE)
            advanceUntilIdle()

            assertEquals(R.string.secondary_error_conflict, viewModel.uiState.value.errorRes)
            assertFalse(viewModel.uiState.value.hasSecondaryCode)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun secondarySessionCannotChangeCode() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeSecondaryCodeRepository(
                enabled = true,
                failure = OwnerAccessRequiredException()
            )
            val viewModel = SecondaryCodeViewModel(repository)
            advanceUntilIdle()

            viewModel.removeCode()
            advanceUntilIdle()

            assertEquals(R.string.secondary_error_owner_required, viewModel.uiState.value.errorRes)
            assertTrue(viewModel.uiState.value.hasSecondaryCode)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun removingCodeClearsStatus() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val viewModel = SecondaryCodeViewModel(FakeSecondaryCodeRepository(enabled = true))
            advanceUntilIdle()

            viewModel.removeCode()
            advanceUntilIdle()

            assertFalse(viewModel.uiState.value.hasSecondaryCode)
            assertEquals(R.string.secondary_removed_message, viewModel.uiState.value.messageRes)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private class FakeSecondaryCodeRepository(
        private var enabled: Boolean = false,
        private val failure: Exception? = null
    ) : SecondaryCodeRepository {
        var setCalls = 0

        override suspend fun hasSecondaryCode(): Boolean = enabled

        override suspend fun setSecondaryCode(code: CharArray) {
            setCalls++
            failure?.let { throw it }
            enabled = true
        }

        override suspend fun removeSecondaryCode() {
            failure?.let { throw it }
            enabled = false
        }
    }

    private companion object {
        const val VALID_CODE = "другий-код-доступу-123"
    }
}
