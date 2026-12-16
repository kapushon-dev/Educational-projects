package com.example.passwordmanager.ui.security

import com.example.passwordmanager.R
import com.example.passwordmanager.core.security.crypto.InvalidVaultPassphraseException
import com.example.passwordmanager.domain.security.BiometricKeyInvalidatedException
import com.example.passwordmanager.domain.security.VaultAccessRepository
import com.example.passwordmanager.domain.security.VaultAvailability
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

@OptIn(ExperimentalCoroutinesApi::class)
class VaultAccessViewModelTest {
    @Test
    fun initialStateUsesNeutralIndicatorAndLoadsAvailability() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeVaultAccessRepository(
                availability = VaultAvailability(
                    isConfigured = true,
                    hasBiometricUnlock = true
                )
            )
            val viewModel = VaultAccessViewModel(repository)

            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertFalse(state.isLoading)
            assertTrue(state.isConfigured)
            assertTrue(state.hasBiometricUnlock)
            assertEquals(VaultUnlockStatus.NEUTRAL, state.unlockStatus)
            assertNull(state.errorMessage)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun wrongPassphraseShowsErrorAndNextInputResetsIndicator() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeVaultAccessRepository(
                onUnlock = { throw InvalidVaultPassphraseException() }
            )
            val viewModel = VaultAccessViewModel(repository)
            advanceUntilIdle()

            viewModel.unlockWithPassphrase("wrong-passphrase")
            advanceUntilIdle()

            val errorState = viewModel.uiState.value
            assertEquals(VaultUnlockStatus.ERROR, errorState.unlockStatus)
            assertEquals(R.string.vault_error_incorrect_passphrase, errorState.errorMessage)
            assertFalse(errorState.isProcessing)

            viewModel.onPassphraseInputChanged()

            val neutralState = viewModel.uiState.value
            assertEquals(VaultUnlockStatus.NEUTRAL, neutralState.unlockStatus)
            assertNull(neutralState.errorMessage)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun correctPassphraseShowsSuccessBeforeUnlockEffect() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeVaultAccessRepository()
            val viewModel = VaultAccessViewModel(repository)
            advanceUntilIdle()

            viewModel.unlockWithPassphrase("correct-passphrase")
            runCurrent()

            val successState = viewModel.uiState.value
            assertEquals(VaultUnlockStatus.SUCCESS, successState.unlockStatus)
            assertTrue(successState.isProcessing)

            advanceUntilIdle()

            assertEquals(VaultAccessEffect.Unlocked, viewModel.effects.first())
            assertFalse(viewModel.uiState.value.isProcessing)
            assertEquals(1, repository.unlockCalls)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun emptyPassphraseMarksErrorWithoutRepositoryCall() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeVaultAccessRepository()
            val viewModel = VaultAccessViewModel(repository)
            advanceUntilIdle()

            viewModel.unlockWithPassphrase("")

            val state = viewModel.uiState.value
            assertEquals(VaultUnlockStatus.ERROR, state.unlockStatus)
            assertEquals(R.string.vault_error_passphrase_required, state.errorMessage)
            assertEquals(0, repository.unlockCalls)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun mismatchedConfirmationMarksErrorAndInputResetsIt() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeVaultAccessRepository(
                availability = VaultAvailability(
                    isConfigured = false,
                    hasBiometricUnlock = false
                )
            )
            val viewModel = VaultAccessViewModel(repository)
            advanceUntilIdle()

            viewModel.createVault(
                passphrase = "valid-passphrase-1",
                confirmation = "valid-passphrase-2",
                biometricAvailable = false
            )

            val errorState = viewModel.uiState.value
            assertEquals(VaultUnlockStatus.ERROR, errorState.unlockStatus)
            assertEquals(R.string.vault_error_passphrase_mismatch, errorState.errorMessage)
            assertEquals(0, repository.createCalls)

            viewModel.onPassphraseInputChanged()

            val neutralState = viewModel.uiState.value
            assertEquals(VaultUnlockStatus.NEUTRAL, neutralState.unlockStatus)
            assertNull(neutralState.errorMessage)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun biometricSetupStartsPromptAndSuccessfulSetupUnlocksVault() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val setupCipher = testCipher()
            val repository = FakeVaultAccessRepository(
                availability = VaultAvailability(
                    isConfigured = false,
                    hasBiometricUnlock = false
                ),
                biometricSetupCipher = setupCipher
            )
            val viewModel = VaultAccessViewModel(repository)
            advanceUntilIdle()

            viewModel.createVault(
                passphrase = "valid-passphrase-1",
                confirmation = "valid-passphrase-1",
                biometricAvailable = true
            )
            advanceUntilIdle()

            val effect = viewModel.effects.first()
            assertEquals(
                VaultAccessEffect.Authenticate(setupCipher, BiometricAuthPurpose.NEW_VAULT_SETUP),
                effect
            )
            assertTrue(viewModel.uiState.value.isConfigured)
            assertTrue(viewModel.uiState.value.isProcessing)

            viewModel.onBiometricAuthenticated(setupCipher, BiometricAuthPurpose.NEW_VAULT_SETUP)
            runCurrent()

            assertEquals(VaultUnlockStatus.SUCCESS, viewModel.uiState.value.unlockStatus)
            assertEquals(1, repository.finishSetupCalls)
            assertTrue(viewModel.uiState.value.hasBiometricUnlock)

            advanceUntilIdle()

            assertEquals(VaultAccessEffect.Unlocked, viewModel.effects.first())
            assertFalse(viewModel.uiState.value.isProcessing)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun biometricSetupCancelledDiscardsPendingKeyAndKeepsVaultConfigured() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeVaultAccessRepository(
                availability = VaultAvailability(
                    isConfigured = false,
                    hasBiometricUnlock = false
                ),
                biometricSetupCipher = testCipher()
            )
            val viewModel = VaultAccessViewModel(repository)
            advanceUntilIdle()

            viewModel.createVault(
                passphrase = "valid-passphrase-1",
                confirmation = "valid-passphrase-1",
                biometricAvailable = true
            )
            advanceUntilIdle()
            viewModel.effects.first()

            viewModel.onBiometricCancelled(BiometricAuthPurpose.NEW_VAULT_SETUP)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(1, repository.discardPendingSetupCalls)
            assertTrue(state.isConfigured)
            assertFalse(state.hasBiometricUnlock)
            assertFalse(state.isProcessing)
            assertEquals(VaultUnlockStatus.NEUTRAL, state.unlockStatus)
            assertEquals(R.string.vault_error_biometric_cancelled, state.errorMessage)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun biometricSetupFailureDiscardsPendingKeyAndMapsErrorState() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeVaultAccessRepository(
                availability = VaultAvailability(
                    isConfigured = false,
                    hasBiometricUnlock = false
                ),
                biometricSetupCipher = testCipher()
            )
            val viewModel = VaultAccessViewModel(repository)
            advanceUntilIdle()

            viewModel.createVault(
                passphrase = "valid-passphrase-1",
                confirmation = "valid-passphrase-1",
                biometricAvailable = true
            )
            advanceUntilIdle()
            viewModel.effects.first()

            viewModel.onBiometricError(
                BiometricAuthError.PERMANENTLY_LOCKED_OUT,
                BiometricAuthPurpose.NEW_VAULT_SETUP
            )
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(1, repository.discardPendingSetupCalls)
            assertFalse(state.isProcessing)
            assertEquals(VaultUnlockStatus.ERROR, state.unlockStatus)
            assertEquals(R.string.vault_error_biometric_permanent_lockout, state.errorMessage)
            assertEquals(BiometricAvailability.LOCKED_OUT, state.biometricAvailability)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun biometricUnlockRequiresConfiguredAndAvailableBiometrics() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeVaultAccessRepository(
                availability = VaultAvailability(
                    isConfigured = true,
                    hasBiometricUnlock = false
                )
            )
            val viewModel = VaultAccessViewModel(repository)
            advanceUntilIdle()

            viewModel.requestBiometricUnlock()
            assertEquals(R.string.vault_error_biometric_not_configured, viewModel.uiState.value.errorMessage)

            repository.availability = VaultAvailability(
                isConfigured = true,
                hasBiometricUnlock = true
            )
            viewModel.refreshAvailability()
            viewModel.updateBiometricAvailability(BiometricAvailability.NOT_CONFIGURED)
            advanceUntilIdle()

            viewModel.requestBiometricUnlock()

            assertEquals(R.string.vault_error_biometric_not_enrolled, viewModel.uiState.value.errorMessage)
            assertEquals(VaultUnlockStatus.ERROR, viewModel.uiState.value.unlockStatus)
            assertEquals(0, repository.prepareUnlockCalls)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun biometricUnlockShowsSuccessThenUnlocksVault() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val unlockCipher = testCipher()
            val repository = FakeVaultAccessRepository(
                availability = VaultAvailability(
                    isConfigured = true,
                    hasBiometricUnlock = true
                ),
                biometricUnlockCipher = unlockCipher
            )
            val viewModel = VaultAccessViewModel(repository)
            viewModel.updateBiometricAvailability(BiometricAvailability.AVAILABLE)
            advanceUntilIdle()

            viewModel.requestBiometricUnlock()
            advanceUntilIdle()

            assertEquals(
                VaultAccessEffect.Authenticate(unlockCipher, BiometricAuthPurpose.UNLOCK),
                viewModel.effects.first()
            )
            viewModel.onBiometricAuthenticated(unlockCipher, BiometricAuthPurpose.UNLOCK)
            runCurrent()

            assertEquals(VaultUnlockStatus.SUCCESS, viewModel.uiState.value.unlockStatus)
            assertEquals(1, repository.unlockWithBiometricsCalls)

            advanceUntilIdle()

            assertEquals(VaultAccessEffect.Unlocked, viewModel.effects.first())
            assertFalse(viewModel.uiState.value.isProcessing)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun invalidatedBiometricKeyShowsErrorAndRefreshesAvailability() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeVaultAccessRepository(
                availability = VaultAvailability(
                    isConfigured = true,
                    hasBiometricUnlock = true
                ),
                prepareUnlockError = BiometricKeyInvalidatedException()
            )
            val viewModel = VaultAccessViewModel(repository)
            viewModel.updateBiometricAvailability(BiometricAvailability.AVAILABLE)
            advanceUntilIdle()

            viewModel.requestBiometricUnlock()
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(VaultUnlockStatus.ERROR, state.unlockStatus)
            assertEquals(R.string.vault_error_biometric_invalidated, state.errorMessage)
            assertFalse(state.hasBiometricUnlock)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun biometricCancellationResetsIndicatorAndShowsFallbackMessage() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeVaultAccessRepository()
            val viewModel = VaultAccessViewModel(repository)
            advanceUntilIdle()

            viewModel.onBiometricCancelled(BiometricAuthPurpose.UNLOCK)

            val state = viewModel.uiState.value
            assertEquals(VaultUnlockStatus.NEUTRAL, state.unlockStatus)
            assertEquals(R.string.vault_error_biometric_cancelled, state.errorMessage)
            assertEquals(0, repository.discardPendingSetupCalls)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun testCipher(): Cipher =
        Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(
                Cipher.ENCRYPT_MODE,
                SecretKeySpec(ByteArray(32) { 1 }, "AES")
            )
        }

    private class FakeVaultAccessRepository(
        var availability: VaultAvailability = VaultAvailability(
            isConfigured = true,
            hasBiometricUnlock = false
        ),
        private val onUnlock: suspend (CharArray) -> Unit = {},
        private val onCreate: suspend (CharArray) -> Unit = {},
        private val biometricSetupCipher: Cipher? = null,
        private val biometricUnlockCipher: Cipher? = null,
        private val prepareUnlockError: Exception? = null
    ) : VaultAccessRepository {
        var unlockCalls = 0
        var createCalls = 0
        var finishSetupCalls = 0
        var discardPendingSetupCalls = 0
        var prepareUnlockCalls = 0
        var unlockWithBiometricsCalls = 0

        override suspend fun getAvailability(): VaultAvailability = availability

        override suspend fun createVault(passphrase: CharArray) {
            createCalls++
            onCreate(passphrase)
            availability = availability.copy(isConfigured = true)
        }

        override fun createBiometricSetupCipher(): Cipher =
            biometricSetupCipher ?: error("Біометричний шифр не налаштовано в тесті")

        override suspend fun finishBiometricSetup(cipher: Cipher) {
            finishSetupCalls++
            availability = availability.copy(
                isConfigured = true,
                hasBiometricUnlock = true
            )
        }

        override suspend fun prepareBiometricUnlockCipher(): Cipher? {
            prepareUnlockCalls++
            prepareUnlockError?.let { error ->
                if (error is BiometricKeyInvalidatedException) {
                    availability = availability.copy(hasBiometricUnlock = false)
                }
                throw error
            }
            return biometricUnlockCipher
        }

        override suspend fun unlockWithBiometrics(cipher: Cipher) {
            unlockWithBiometricsCalls++
        }

        override suspend fun unlockWithPassphrase(passphrase: CharArray) {
            unlockCalls++
            onUnlock(passphrase)
        }

        override suspend fun changePassphrase(
            currentPassphrase: CharArray,
            newPassphrase: CharArray
        ) = Unit

        override suspend fun disableBiometricUnlock() {
            availability = availability.copy(hasBiometricUnlock = false)
        }

        override fun discardPendingSetup() {
            discardPendingSetupCalls++
        }

        override fun lock() = Unit
    }
}
