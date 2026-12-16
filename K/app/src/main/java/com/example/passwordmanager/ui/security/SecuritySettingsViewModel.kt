package com.example.passwordmanager.ui.security

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.passwordmanager.R
import com.example.passwordmanager.domain.security.VaultAccessRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.crypto.Cipher

data class SecuritySettingsUiState(
    val isLoading: Boolean = true,
    val isBiometricConfigured: Boolean = false,
    val biometricAvailability: BiometricAvailability = BiometricAvailability.UNAVAILABLE,
    val isProcessing: Boolean = false,
    @param:StringRes val statusMessage: Int? = null,
    @param:StringRes val errorMessage: Int? = null
)

sealed interface SecuritySettingsEffect {
    data class AuthenticateBiometricSetup(val cipher: Cipher) : SecuritySettingsEffect
}

/** Керує станом біометричного захисту на екрані налаштувань. */
class SecuritySettingsViewModel(
    private val repository: VaultAccessRepository
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(SecuritySettingsUiState())
    val uiState = mutableUiState.asStateFlow()

    private val effectChannel = Channel<SecuritySettingsEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()

    init {
        refreshAvailability()
    }

    fun updateBiometricAvailability(availability: BiometricAvailability) {
        mutableUiState.update { it.copy(biometricAvailability = availability) }
    }

    fun refreshAvailability() {
        viewModelScope.launch {
            try {
                val availability = repository.getAvailability()
                mutableUiState.update {
                    it.copy(
                        isLoading = false,
                        isBiometricConfigured = availability.hasBiometricUnlock
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                mutableUiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = R.string.vault_error_storage_unavailable
                    )
                }
            }
        }
    }

    fun requestEnableBiometricUnlock() {
        val state = mutableUiState.value
        if (state.isProcessing || state.isBiometricConfigured) return
        if (state.biometricAvailability != BiometricAvailability.AVAILABLE) {
            mutableUiState.update {
                it.copy(errorMessage = state.biometricAvailability.blockingErrorRes())
            }
            return
        }
        viewModelScope.launch {
            mutableUiState.update {
                it.copy(
                    isProcessing = true,
                    statusMessage = null,
                    errorMessage = null
                )
            }
            try {
                val cipher = repository.createBiometricSetupCipher()
                effectChannel.send(SecuritySettingsEffect.AuthenticateBiometricSetup(cipher))
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                mutableUiState.update {
                    it.copy(
                        isProcessing = false,
                        errorMessage = R.string.settings_biometric_error_update
                    )
                }
            }
        }
    }

    fun onBiometricSetupAuthenticated(cipher: Cipher) {
        viewModelScope.launch {
            try {
                repository.finishBiometricSetup(cipher)
                val availability = repository.getAvailability()
                mutableUiState.update {
                    it.copy(
                        isLoading = false,
                        isBiometricConfigured = availability.hasBiometricUnlock,
                        isProcessing = false,
                        statusMessage = R.string.settings_biometric_enabled_message,
                        errorMessage = null
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                repository.discardPendingSetup()
                mutableUiState.update {
                    it.copy(
                        isProcessing = false,
                        statusMessage = null,
                        errorMessage = R.string.settings_biometric_error_update
                    )
                }
                refreshAvailability()
            }
        }
    }

    fun onBiometricSetupCancelled() {
        repository.discardPendingSetup()
        mutableUiState.update {
            it.copy(
                isProcessing = false,
                statusMessage = null,
                errorMessage = R.string.vault_error_biometric_cancelled
            )
        }
    }

    fun onBiometricSetupError(error: BiometricAuthError) {
        repository.discardPendingSetup()
        mutableUiState.update { current ->
            current.copy(
                isProcessing = false,
                statusMessage = null,
                errorMessage = error.messageRes(),
                biometricAvailability =
                    error.availabilityOrNull() ?: current.biometricAvailability
            )
        }
    }

    fun onBiometricSetupBlocked(availability: BiometricAvailability) {
        repository.discardPendingSetup()
        mutableUiState.update {
            it.copy(
                isProcessing = false,
                statusMessage = null,
                errorMessage = availability.blockingErrorRes(),
                biometricAvailability = availability
            )
        }
    }

    fun disableBiometricUnlock() {
        if (mutableUiState.value.isProcessing) return
        viewModelScope.launch {
            mutableUiState.update {
                it.copy(
                    isProcessing = true,
                    statusMessage = null,
                    errorMessage = null
                )
            }
            try {
                repository.disableBiometricUnlock()
                val availability = repository.getAvailability()
                mutableUiState.update {
                    it.copy(
                        isLoading = false,
                        isBiometricConfigured = availability.hasBiometricUnlock,
                        isProcessing = false,
                        statusMessage = R.string.settings_biometric_disabled_message,
                        errorMessage = null
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                mutableUiState.update {
                    it.copy(
                        isProcessing = false,
                        statusMessage = null,
                        errorMessage = R.string.settings_biometric_error_update
                    )
                }
            }
        }
    }
}
