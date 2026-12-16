package com.example.passwordmanager.ui.rotation

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.passwordmanager.R
import com.example.passwordmanager.domain.model.PasswordEntry
import com.example.passwordmanager.domain.rotation.EvaluateRotationUseCase
import com.example.passwordmanager.domain.rotation.PasswordRotationState
import com.example.passwordmanager.domain.rotation.RotatePasswordUseCase
import com.example.passwordmanager.domain.rotation.RotationConstants
import com.example.passwordmanager.domain.rotation.RotationOutcome
import com.example.passwordmanager.domain.rotation.RotationPolicy
import com.example.passwordmanager.domain.rotation.RotationPolicyError
import com.example.passwordmanager.domain.rotation.RotationRepository
import com.example.passwordmanager.domain.rotation.SiteRotationCapability
import com.example.passwordmanager.domain.rotation.RotationSiteRegistry
import com.example.passwordmanager.domain.rotation.UpdateRotationPolicyUseCase
import com.example.passwordmanager.domain.usecase.ObservePasswordsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RotationUiState(
    val intervalInput: String = RotationConstants.DEFAULT_INTERVAL_DAYS.toString(),
    val remindersEnabled: Boolean = true,
    val statuses: List<PasswordRotationState> = emptyList(),
    val automaticEntryIds: Set<Int> = emptySet(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isRotating: Boolean = false,
    @StringRes val errorRes: Int? = null,
    @StringRes val messageRes: Int? = null
)

/** Керує екраном строку дії; оцінка та ротація виконуються доменними сценаріями. */
class RotationViewModel(
    private val rotationRepository: RotationRepository,
    observePasswords: ObservePasswordsUseCase,
    private val evaluateRotation: EvaluateRotationUseCase,
    private val updateRotationPolicy: UpdateRotationPolicyUseCase,
    private val rotatePassword: RotatePasswordUseCase,
    private val siteRegistry: RotationSiteRegistry
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(RotationUiState())
    val uiState: StateFlow<RotationUiState> = mutableUiState.asStateFlow()

    private var entries: List<PasswordEntry> = emptyList()
    private var policyEdited: Boolean = false

    init {
        viewModelScope.launch {
            try {
                combine(
                    rotationRepository.observePolicy(),
                    observePasswords()
                ) { policy, passwordEntries -> policy to passwordEntries }
                    .collect { (policy, passwordEntries) ->
                        entries = passwordEntries
                        val statuses = evaluateRotation.evaluate(passwordEntries, policy)
                        val automaticIds = passwordEntries
                            .filter { entry ->
                                siteRegistry.capabilityFor(entry.website) is
                                    SiteRotationCapability.Automatic
                            }
                            .map(PasswordEntry::id)
                            .toSet()
                        mutableUiState.update { state ->
                            val edited = policyEdited
                            state.copy(
                                intervalInput = if (edited) {
                                    state.intervalInput
                                } else {
                                    policy.intervalDays.toString()
                                },
                                remindersEnabled = if (edited) {
                                    state.remindersEnabled
                                } else {
                                    policy.remindersEnabled
                                },
                                statuses = statuses,
                                automaticEntryIds = automaticIds,
                                isLoading = false
                            )
                        }
                    }
            } catch (_: Exception) {
                mutableUiState.update {
                    it.copy(
                        isLoading = false,
                        errorRes = R.string.rotation_error_load
                    )
                }
            }
        }
    }

    fun onIntervalChange(value: String) {
        val digits = value.filter(Char::isDigit).take(MAX_INTERVAL_INPUT_LENGTH)
        policyEdited = true
        mutableUiState.update {
            it.copy(
                intervalInput = digits,
                errorRes = null,
                messageRes = null
            )
        }
    }

    fun onRemindersChange(enabled: Boolean) {
        policyEdited = true
        mutableUiState.update {
            it.copy(
                remindersEnabled = enabled,
                errorRes = null,
                messageRes = null
            )
        }
    }

    fun onSavePolicyClick() {
        if (mutableUiState.value.isSaving) return
        val intervalDays = mutableUiState.value.intervalInput.toIntOrNull()
        if (intervalDays == null) {
            mutableUiState.update {
                it.copy(errorRes = R.string.rotation_policy_error_required)
            }
            return
        }
        val policy = RotationPolicy(
            intervalDays = intervalDays,
            remindersEnabled = mutableUiState.value.remindersEnabled
        )
        viewModelScope.launch {
            mutableUiState.update {
                it.copy(isSaving = true, errorRes = null, messageRes = null)
            }
            try {
                val error = updateRotationPolicy(policy)
                if (error != null) {
                    mutableUiState.update {
                        it.copy(
                            errorRes = error.toMessageRes(),
                            messageRes = null
                        )
                    }
                } else {
                    policyEdited = false
                    mutableUiState.update {
                        it.copy(
                            intervalInput = policy.intervalDays.toString(),
                            remindersEnabled = policy.remindersEnabled,
                            errorRes = null,
                            messageRes = R.string.rotation_policy_saved
                        )
                    }
                }
            } catch (_: Exception) {
                mutableUiState.update {
                    it.copy(
                        errorRes = R.string.rotation_error_update,
                        messageRes = null
                    )
                }
            } finally {
                mutableUiState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun onRotateClick(entryId: Int) {
        if (mutableUiState.value.isRotating) return
        val entry = entries.firstOrNull { it.id == entryId } ?: return
        viewModelScope.launch {
            mutableUiState.update {
                it.copy(isRotating = true, errorRes = null, messageRes = null)
            }
            try {
                when (rotatePassword.rotate(entry)) {
                    is RotationOutcome.AutomaticallyRotated -> mutableUiState.update {
                        it.copy(messageRes = R.string.rotation_rotated_success)
                    }
                    is RotationOutcome.RetryLater -> mutableUiState.update {
                        it.copy(errorRes = R.string.rotation_rotate_retry_later)
                    }
                    is RotationOutcome.ManualActionRequired,
                    is RotationOutcome.Failed -> mutableUiState.update {
                        it.copy(errorRes = R.string.rotation_rotate_failed)
                    }
                }
            } catch (_: Exception) {
                mutableUiState.update {
                    it.copy(errorRes = R.string.rotation_rotate_failed)
                }
            } finally {
                mutableUiState.update { it.copy(isRotating = false) }
            }
        }
    }

    private fun RotationPolicyError.toMessageRes(): Int = when (this) {
        RotationPolicyError.INTERVAL_TOO_SHORT ->
            R.string.rotation_policy_error_too_short
        RotationPolicyError.INTERVAL_TOO_LONG ->
            R.string.rotation_policy_error_too_long
    }

    private companion object {
        const val MAX_INTERVAL_INPUT_LENGTH = 3
    }
}
