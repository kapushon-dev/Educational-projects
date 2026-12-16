package com.example.passwordmanager.ui.security

import com.example.passwordmanager.R
import com.example.passwordmanager.domain.security.VaultAccessRepository
import com.example.passwordmanager.domain.security.VaultAvailability
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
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
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

@OptIn(ExperimentalCoroutinesApi::class)
class SecuritySettingsViewModelTest {
    @Test
    fun initialStateLoadsBiometricConfiguration() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeSecuritySettingsRepository(
                availability = VaultAvailability(
                    isConfigured = true,
                    hasBiometricUnlock = true
                )
            )
            val viewModel = SecuritySettingsViewModel(repository)

            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertFalse(state.isLoading)
            assertTrue(state.isBiometricConfigured)
            assertNull(state.errorMessage)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun enablingOnUnavailableDeviceShowsBlockingError() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeSecuritySettingsRepository()
            val viewModel = SecuritySettingsViewModel(repository)
            viewModel.updateBiometricAvailability(BiometricAvailability.NOT_CONFIGURED)
            advanceUntilIdle()

            viewModel.requestEnableBiometricUnlock()
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(R.string.vault_error_biometric_not_enrolled, state.errorMessage)
            assertFalse(state.isProcessing)
            assertEquals(0, repository.setupCipherCalls)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun enablingBiometricsAuthenticatesAndStoresWrappedKey() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val setupCipher = testCipher()
            val repository = FakeSecuritySettingsRepository(
                setupCipher = setupCipher
            )
            repository.availability = VaultAvailability(
                isConfigured = true,
                hasBiometricUnlock = false
            )
            val viewModel = SecuritySettingsViewModel(repository)
            viewModel.updateBiometricAvailability(BiometricAvailability.AVAILABLE)
            advanceUntilIdle()

            viewModel.requestEnableBiometricUnlock()
            advanceUntilIdle()

            assertEquals(
                SecuritySettingsEffect.AuthenticateBiometricSetup(setupCipher),
                viewModel.effects.first()
            )
            assertTrue(viewModel.uiState.value.isProcessing)

            viewModel.onBiometricSetupAuthenticated(setupCipher)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(1, repository.finishSetupCalls)
            assertTrue(state.isBiometricConfigured)
            assertFalse(state.isProcessing)
            assertEquals(R.string.settings_biometric_enabled_message, state.statusMessage)
            assertNull(state.errorMessage)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun cancellingEnrollmentShowsMessageAndDiscardsPendingSetup() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeSecuritySettingsRepository(
                setupCipher = testCipher(),
                availability = VaultAvailability(
                    isConfigured = true,
                    hasBiometricUnlock = false
                )
            )
            val viewModel = SecuritySettingsViewModel(repository)
            viewModel.updateBiometricAvailability(BiometricAvailability.AVAILABLE)
            advanceUntilIdle()

            viewModel.requestEnableBiometricUnlock()
            advanceUntilIdle()
            viewModel.effects.first()

            viewModel.onBiometricSetupCancelled()

            val state = viewModel.uiState.value
            assertFalse(state.isProcessing)
            assertEquals(R.string.vault_error_biometric_cancelled, state.errorMessage)
            assertEquals(1, repository.discardPendingSetupCalls)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun promptErrorMapsMessageAndAvailability() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeSecuritySettingsRepository(
                setupCipher = testCipher(),
                availability = VaultAvailability(
                    isConfigured = true,
                    hasBiometricUnlock = false
                )
            )
            val viewModel = SecuritySettingsViewModel(repository)
            viewModel.updateBiometricAvailability(BiometricAvailability.AVAILABLE)
            advanceUntilIdle()

            viewModel.onBiometricSetupError(BiometricAuthError.LOCKED_OUT)

            val state = viewModel.uiState.value
            assertEquals(R.string.vault_error_biometric_lockout, state.errorMessage)
            assertEquals(BiometricAvailability.LOCKED_OUT, state.biometricAvailability)
            assertFalse(state.isProcessing)
            assertEquals(1, repository.discardPendingSetupCalls)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun blockingBeforePromptShowsAvailabilityMessage() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeSecuritySettingsRepository()
            val viewModel = SecuritySettingsViewModel(repository)
            advanceUntilIdle()

            viewModel.onBiometricSetupBlocked(BiometricAvailability.WEAK_ONLY)

            val state = viewModel.uiState.value
            assertEquals(R.string.vault_error_biometric_weak_only, state.errorMessage)
            assertEquals(BiometricAvailability.WEAK_ONLY, state.biometricAvailability)
            assertFalse(state.isProcessing)
            assertEquals(1, repository.discardPendingSetupCalls)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun disablingBiometricsClearsStoredConfiguration() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeSecuritySettingsRepository(
                availability = VaultAvailability(
                    isConfigured = true,
                    hasBiometricUnlock = true
                )
            )
            val viewModel = SecuritySettingsViewModel(repository)
            advanceUntilIdle()

            viewModel.disableBiometricUnlock()
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(1, repository.disableCalls)
            assertFalse(state.isBiometricConfigured)
            assertEquals(R.string.settings_biometric_disabled_message, state.statusMessage)
            assertNull(state.errorMessage)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun testCipher(): Cipher =
        Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(
                Cipher.ENCRYPT_MODE,
                SecretKeySpec(ByteArray(32) { 2 }, "AES")
            )
        }

    private class FakeSecuritySettingsRepository(
        var availability: VaultAvailability = VaultAvailability(
            isConfigured = true,
            hasBiometricUnlock = false
        ),
        private val setupCipher: Cipher? = null
    ) : VaultAccessRepository {
        var setupCipherCalls = 0
        var finishSetupCalls = 0
        var discardPendingSetupCalls = 0
        var disableCalls = 0

        override suspend fun getAvailability(): VaultAvailability = availability

        override suspend fun createVault(passphrase: CharArray) = Unit

        override fun createBiometricSetupCipher(): Cipher {
            setupCipherCalls++
            return setupCipher ?: error("Біометричний шифр не налаштовано в тесті")
        }

        override suspend fun finishBiometricSetup(cipher: Cipher) {
            finishSetupCalls++
            availability = availability.copy(
                isConfigured = true,
                hasBiometricUnlock = true
            )
        }

        override suspend fun prepareBiometricUnlockCipher(): Cipher? = null

        override suspend fun unlockWithBiometrics(cipher: Cipher) = Unit

        override suspend fun unlockWithPassphrase(passphrase: CharArray) = Unit

        override suspend fun changePassphrase(
            currentPassphrase: CharArray,
            newPassphrase: CharArray
        ) = Unit

        override suspend fun disableBiometricUnlock() {
            disableCalls++
            availability = availability.copy(hasBiometricUnlock = false)
        }

        override fun discardPendingSetup() {
            discardPendingSetupCalls++
        }

        override fun lock() = Unit
    }
}
