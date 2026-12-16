package com.example.passwordmanager.ui.security

import androidx.annotation.StringRes
import com.example.passwordmanager.R

@StringRes
internal fun BiometricAvailability.statusMessageRes(): Int = when (this) {
    BiometricAvailability.AVAILABLE -> R.string.vault_biometric_status_available
    BiometricAvailability.NOT_CONFIGURED -> R.string.vault_biometric_status_not_configured
    BiometricAvailability.WEAK_ONLY -> R.string.vault_biometric_status_weak_only
    BiometricAvailability.LOCKED_OUT -> R.string.vault_biometric_status_locked_out
    BiometricAvailability.SECURITY_UPDATE_REQUIRED ->
        R.string.vault_biometric_status_security_update
    BiometricAvailability.UNAVAILABLE -> R.string.vault_biometric_status_unavailable
}

@StringRes
internal fun BiometricAvailability.blockingErrorRes(): Int = when (this) {
    BiometricAvailability.NOT_CONFIGURED -> R.string.vault_error_biometric_not_enrolled
    BiometricAvailability.WEAK_ONLY -> R.string.vault_error_biometric_weak_only
    BiometricAvailability.LOCKED_OUT -> R.string.vault_error_biometric_lockout
    BiometricAvailability.SECURITY_UPDATE_REQUIRED ->
        R.string.vault_error_biometric_security_update
    BiometricAvailability.UNAVAILABLE -> R.string.vault_error_biometric_unavailable
    BiometricAvailability.AVAILABLE -> R.string.vault_error_biometric_failed
}

@StringRes
internal fun BiometricAuthError.messageRes(): Int = when (this) {
    BiometricAuthError.LOCKED_OUT -> R.string.vault_error_biometric_lockout
    BiometricAuthError.PERMANENTLY_LOCKED_OUT ->
        R.string.vault_error_biometric_permanent_lockout
    BiometricAuthError.NOT_CONFIGURED -> R.string.vault_error_biometric_not_enrolled
    BiometricAuthError.UNAVAILABLE -> R.string.vault_error_biometric_unavailable
    BiometricAuthError.SECURITY_UPDATE_REQUIRED ->
        R.string.vault_error_biometric_security_update
    BiometricAuthError.NO_DEVICE_CREDENTIAL -> R.string.vault_error_biometric_no_device_credential
    BiometricAuthError.FAILED -> R.string.vault_error_biometric_failed
}

internal fun BiometricAuthError.availabilityOrNull(): BiometricAvailability? = when (this) {
    BiometricAuthError.NOT_CONFIGURED -> BiometricAvailability.NOT_CONFIGURED
    BiometricAuthError.LOCKED_OUT,
    BiometricAuthError.PERMANENTLY_LOCKED_OUT -> BiometricAvailability.LOCKED_OUT
    BiometricAuthError.UNAVAILABLE -> BiometricAvailability.UNAVAILABLE
    BiometricAuthError.SECURITY_UPDATE_REQUIRED ->
        BiometricAvailability.SECURITY_UPDATE_REQUIRED
    BiometricAuthError.NO_DEVICE_CREDENTIAL,
    BiometricAuthError.FAILED -> null
}
