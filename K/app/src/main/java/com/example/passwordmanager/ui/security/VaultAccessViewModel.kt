package com.example.passwordmanager.ui.security

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.passwordmanager.R
import com.example.passwordmanager.core.security.crypto.InvalidVaultPassphraseException
import com.example.passwordmanager.domain.security.BiometricKeyInvalidatedException
import com.example.passwordmanager.domain.security.VaultAccessRepository
import com.example.passwordmanager.domain.security.VaultAlreadyConfiguredException
import com.example.passwordmanager.domain.security.VaultNotConfiguredException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.crypto.Cipher

/** Візуальний стан індикатора замка на екрані розблокування. */
enum class VaultUnlockStatus {
    NEUTRAL,
    SUCCESS,
    ERROR
}

/** Причина системного біометричного підтвердження. */
enum class BiometricAuthPurpose {
    NEW_VAULT_SETUP,
    UNLOCK
}

data class VaultAccessUiState(
    val isLoading: Boolean = true,
    val isProcessing: Boolean = false,
    val isConfigured: Boolean = false,
    val hasBiometricUnlock: Boolean = false,
    val biometricAvailability: BiometricAvailability = BiometricAvailability.UNAVAILABLE,
    val unlockStatus: VaultUnlockStatus = VaultUnlockStatus.NEUTRAL,
    @param:StringRes val errorMessage: Int? = null
)

sealed interface VaultAccessEffect {
    data class Authenticate(
        val cipher: Cipher,
        val purpose: BiometricAuthPurpose
    ) : VaultAccessEffect

    data object Unlocked : VaultAccessEffect
}

class VaultAccessViewModel(
    private val repository: VaultAccessRepository
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(VaultAccessUiState())
    val uiState = mutableUiState.asStateFlow()

    private val effectChannel = Channel<VaultAccessEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()

    init {
        refreshAvailability()
    }

    fun updateBiometricAvailability(availability: BiometricAvailability) {
        mutableUiState.update { it.copy(biometricAvailability = availability) }
    }

    fun createVault(passphrase: String, confirmation: String, biometricAvailable: Boolean) {
        if (passphrase.length < VaultAccessUiConstants.MIN_PASSPHRASE_LENGTH) {
            showError(R.string.vault_error_passphrase_too_short)
            return
        }
        if (passphrase.length > VaultAccessUiConstants.MAX_PASSPHRASE_LENGTH) {
            showError(R.string.vault_error_passphrase_too_long)
            return
        }
        if (passphrase != confirmation) {
            showError(R.string.vault_error_passphrase_mismatch)
            return
        }

        viewModelScope.launch {
            mutableUiState.update {
                it.copy(
                    isProcessing = true,
                    unlockStatus = VaultUnlockStatus.NEUTRAL,
                    errorMessage = null
                )
            }
            val phrase = passphrase.toCharArray()
            val failure = try {
                repository.createVault(phrase)
                null
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                error
            } finally {
                phrase.fill('\u0000')
            }
            if (failure != null) {
                mutableUiState.update {
                    it.copy(
                        isProcessing = false,
                        unlockStatus = VaultUnlockStatus.ERROR,
                        errorMessage = failure.toMessageResource()
                    )
                }
                return@launch
            }

            mutableUiState.update {
                it.copy(
                    isConfigured = true,
                    hasBiometricUnlock = false
                )
            }
            if (biometricAvailable) {
                startBiometricSetup()
            } else {
                unlockWithPassphrase(passphrase)
            }
        }
    }

    private suspend fun startBiometricSetup() {
        try {
            val cipher = repository.createBiometricSetupCipher()
            effectChannel.send(
                VaultAccessEffect.Authenticate(
                    cipher = cipher,
                    purpose = BiometricAuthPurpose.NEW_VAULT_SETUP
                )
            )
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            repository.discardPendingSetup()
            mutableUiState.update {
                it.copy(
                    isProcessing = false,
                    unlockStatus = VaultUnlockStatus.ERROR,
                    errorMessage = R.string.vault_error_biometric_setup_failed
                )
            }
            refreshAvailability()
        }
    }

    fun onPassphraseInputChanged() {
        mutableUiState.update {
            it.copy(
                unlockStatus = VaultUnlockStatus.NEUTRAL,
                errorMessage = null
            )
        }
    }

    fun unlockWithPassphrase(passphrase: String) {
        if (passphrase.isEmpty()) {
            showError(R.string.vault_error_passphrase_required)
            return
        }
        viewModelScope.launch {
            mutableUiState.update {
                it.copy(
                    isProcessing = true,
                    unlockStatus = VaultUnlockStatus.NEUTRAL,
                    errorMessage = null
                )
            }
            val phrase = passphrase.toCharArray()
            val failure = try {
                repository.unlockWithPassphrase(phrase)
                null
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                error
            } finally {
                phrase.fill('\u0000')
            }
            if (failure != null) {
                mutableUiState.update {
                    it.copy(
                        isProcessing = false,
                        unlockStatus = VaultUnlockStatus.ERROR,
                        errorMessage = failure.toMessageResource()
                    )
                }
                return@launch
            }
            completeUnlock()
        }
    }

    fun requestBiometricUnlock() {
        val currentState = mutableUiState.value
        if (!currentState.hasBiometricUnlock) {
            showError(R.string.vault_error_biometric_not_configured)
            return
        }
        if (currentState.biometricAvailability != BiometricAvailability.AVAILABLE) {
            showError(currentState.biometricAvailability.blockingErrorRes())
            return
        }
        viewModelScope.launch {
            mutableUiState.update {
                it.copy(
                    isProcessing = true,
                    unlockStatus = VaultUnlockStatus.NEUTRAL,
                    errorMessage = null
                )
            }
            try {
                val cipher = repository.prepareBiometricUnlockCipher()
                if (cipher == null) {
                    mutableUiState.update {
                        it.copy(
                            isProcessing = false,
                            unlockStatus = VaultUnlockStatus.ERROR,
                            errorMessage = R.string.vault_error_biometric_not_configured
                        )
                    }
                    refreshAvailability()
                } else {
                    effectChannel.send(
                        VaultAccessEffect.Authenticate(
                            cipher = cipher,
                            purpose = BiometricAuthPurpose.UNLOCK
                        )
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableUiState.update {
                    it.copy(
                        isProcessing = false,
                        unlockStatus = VaultUnlockStatus.ERROR,
                        errorMessage = error.toMessageResource()
                    )
                }
                if (error is BiometricKeyInvalidatedException) {
                    refreshAvailability()
                }
            }
        }
    }

    fun onBiometricAuthenticated(cipher: Cipher, purpose: BiometricAuthPurpose) {
        viewModelScope.launch {
            try {
                when (purpose) {
                    BiometricAuthPurpose.NEW_VAULT_SETUP -> {
                        repository.finishBiometricSetup(cipher)
                        mutableUiState.update {
                            it.copy(
                                isConfigured = true,
                                hasBiometricUnlock = true
                            )
                        }
                    }
                    BiometricAuthPurpose.UNLOCK -> repository.unlockWithBiometrics(cipher)
                }
                completeUnlock()
                if (purpose == BiometricAuthPurpose.NEW_VAULT_SETUP) {
                    refreshAvailability()
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                if (purpose == BiometricAuthPurpose.NEW_VAULT_SETUP) {
                    repository.discardPendingSetup()
                }
                mutableUiState.update {
                    it.copy(
                        isProcessing = false,
                        unlockStatus = VaultUnlockStatus.ERROR,
                        errorMessage = error.toMessageResource()
                    )
                }
                if (purpose == BiometricAuthPurpose.NEW_VAULT_SETUP) {
                    refreshAvailability()
                }
            }
        }
    }

    fun onBiometricCancelled(purpose: BiometricAuthPurpose) {
        if (purpose == BiometricAuthPurpose.NEW_VAULT_SETUP) {
            repository.discardPendingSetup()
            refreshAvailability()
        }
        mutableUiState.update {
            it.copy(
                isProcessing = false,
                unlockStatus = VaultUnlockStatus.NEUTRAL,
                errorMessage = R.string.vault_error_biometric_cancelled
            )
        }
    }

    fun onBiometricError(error: BiometricAuthError, purpose: BiometricAuthPurpose) {
        if (purpose == BiometricAuthPurpose.NEW_VAULT_SETUP) {
            repository.discardPendingSetup()
            refreshAvailability()
        }
        val availabilityUpdate = when (error) {
            BiometricAuthError.NOT_CONFIGURED -> BiometricAvailability.NOT_CONFIGURED
            BiometricAuthError.LOCKED_OUT,
            BiometricAuthError.PERMANENTLY_LOCKED_OUT -> BiometricAvailability.LOCKED_OUT
            BiometricAuthError.UNAVAILABLE -> BiometricAvailability.UNAVAILABLE
            BiometricAuthError.SECURITY_UPDATE_REQUIRED ->
                BiometricAvailability.SECURITY_UPDATE_REQUIRED
            BiometricAuthError.NO_DEVICE_CREDENTIAL,
            BiometricAuthError.FAILED -> null
        }
        mutableUiState.update {
            it.copy(
                isProcessing = false,
                unlockStatus = VaultUnlockStatus.ERROR,
                errorMessage = error.messageRes(),
                biometricAvailability = availabilityUpdate ?: it.biometricAvailability
            )
        }
    }

    fun onBiometricBlocked(availability: BiometricAvailability, purpose: BiometricAuthPurpose) {
        if (purpose == BiometricAuthPurpose.NEW_VAULT_SETUP) {
            repository.discardPendingSetup()
            refreshAvailability()
        }
        mutableUiState.update {
            it.copy(
                isProcessing = false,
                unlockStatus = VaultUnlockStatus.ERROR,
                errorMessage = availability.blockingErrorRes(),
                biometricAvailability = availability
            )
        }
    }

    fun refreshAvailability() {
        viewModelScope.launch {
            try {
                val availability = repository.getAvailability()
                mutableUiState.update {
                    it.copy(
                        isLoading = false,
                        isConfigured = availability.isConfigured,
                        hasBiometricUnlock = availability.hasBiometricUnlock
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

    private suspend fun completeUnlock() {
        mutableUiState.update {
            it.copy(unlockStatus = VaultUnlockStatus.SUCCESS, errorMessage = null)
        }
        delay(VaultAccessUiConstants.SUCCESS_FEEDBACK_MILLIS)
        effectChannel.send(VaultAccessEffect.Unlocked)
        mutableUiState.update { it.copy(isProcessing = false) }
    }

    private fun showError(@StringRes message: Int) {
        mutableUiState.update {
            it.copy(
                unlockStatus = VaultUnlockStatus.ERROR,
                errorMessage = message
            )
        }
    }

    private fun Exception.toMessageResource(): Int = when (this) {
        is InvalidVaultPassphraseException ->
            R.string.vault_error_incorrect_passphrase
        is VaultAlreadyConfiguredException ->
            R.string.vault_error_already_configured
        is VaultNotConfiguredException ->
            R.string.vault_error_not_configured
        is BiometricKeyInvalidatedException ->
            R.string.vault_error_biometric_invalidated
        else -> R.string.vault_error_operation_failed
    }
}

object VaultAccessUiConstants {
    const val MIN_PASSPHRASE_LENGTH = 12
    const val MAX_PASSPHRASE_LENGTH = 128
    const val SUCCESS_FEEDBACK_MILLIS = 1000L
}
