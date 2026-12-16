package com.example.passwordmanager.ui.secondary

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.passwordmanager.R
import com.example.passwordmanager.domain.security.OwnerAccessRequiredException
import com.example.passwordmanager.domain.security.SecondaryCodeConflictException
import com.example.passwordmanager.domain.security.SecondaryCodeRepository
import com.example.passwordmanager.ui.security.VaultAccessUiConstants
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SecondaryCodeUiState(
    val isLoading: Boolean = true,
    val hasSecondaryCode: Boolean = false,
    val isProcessing: Boolean = false,
    @param:StringRes val messageRes: Int? = null,
    @param:StringRes val errorRes: Int? = null
)

/** Керує станом екрана другого коду доступу: задати, замінити або видалити код. */
class SecondaryCodeViewModel(
    private val repository: SecondaryCodeRepository
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(SecondaryCodeUiState())
    val uiState = mutableUiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            try {
                val enabled = repository.hasSecondaryCode()
                mutableUiState.update {
                    it.copy(isLoading = false, hasSecondaryCode = enabled)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                mutableUiState.update {
                    it.copy(isLoading = false, errorRes = R.string.secondary_error_load)
                }
            }
        }
    }

    fun onInputChanged() {
        mutableUiState.update { it.copy(messageRes = null, errorRes = null) }
    }

    fun saveCode(code: String, confirmation: String) {
        if (mutableUiState.value.isProcessing) return
        val validationError = validate(code, confirmation)
        if (validationError != null) {
            mutableUiState.update { it.copy(messageRes = null, errorRes = validationError) }
            return
        }
        viewModelScope.launch {
            mutableUiState.update {
                it.copy(isProcessing = true, messageRes = null, errorRes = null)
            }
            val chars = code.toCharArray()
            val failure = try {
                repository.setSecondaryCode(chars)
                null
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                error
            } finally {
                chars.fill('\u0000')
            }
            mutableUiState.update {
                if (failure == null) {
                    it.copy(
                        isProcessing = false,
                        hasSecondaryCode = true,
                        messageRes = R.string.secondary_saved_message,
                        errorRes = null
                    )
                } else {
                    it.copy(isProcessing = false, errorRes = failure.toErrorRes())
                }
            }
        }
    }

    fun removeCode() {
        if (mutableUiState.value.isProcessing) return
        viewModelScope.launch {
            mutableUiState.update {
                it.copy(isProcessing = true, messageRes = null, errorRes = null)
            }
            try {
                repository.removeSecondaryCode()
                mutableUiState.update {
                    it.copy(
                        isProcessing = false,
                        hasSecondaryCode = false,
                        messageRes = R.string.secondary_removed_message
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableUiState.update {
                    it.copy(isProcessing = false, errorRes = error.toErrorRes())
                }
            }
        }
    }

    @StringRes
    private fun validate(code: String, confirmation: String): Int? = when {
        code.length < VaultAccessUiConstants.MIN_PASSPHRASE_LENGTH ->
            R.string.secondary_error_too_short
        code.length > VaultAccessUiConstants.MAX_PASSPHRASE_LENGTH ->
            R.string.secondary_error_too_long
        code != confirmation -> R.string.secondary_error_mismatch
        else -> null
    }

    @StringRes
    private fun Exception.toErrorRes(): Int = when (this) {
        is SecondaryCodeConflictException -> R.string.secondary_error_conflict
        is OwnerAccessRequiredException -> R.string.secondary_error_owner_required
        else -> R.string.secondary_error_operation_failed
    }
}
