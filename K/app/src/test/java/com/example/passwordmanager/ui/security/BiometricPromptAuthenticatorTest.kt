package com.example.passwordmanager.ui.security

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BiometricPromptAuthenticatorTest {
    @Test
    fun availabilityMapsStrongBiometricStates() {
        assertEquals(
            BiometricAvailability.AVAILABLE,
            mapAvailabilityStatus(BiometricManager.BIOMETRIC_SUCCESS)
        )
        assertEquals(
            BiometricAvailability.NOT_CONFIGURED,
            mapAvailabilityStatus(BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED)
        )
        assertEquals(
            BiometricAvailability.LOCKED_OUT,
            mapAvailabilityStatus(BiometricManager.BIOMETRIC_ERROR_LOCKOUT)
        )
        assertEquals(
            BiometricAvailability.SECURITY_UPDATE_REQUIRED,
            mapAvailabilityStatus(BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED)
        )
        assertEquals(
            BiometricAvailability.UNAVAILABLE,
            mapAvailabilityStatus(BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE)
        )
    }

    @Test
    fun weakOnlyBiometricsAreReportedSeparately() {
        assertEquals(
            BiometricAvailability.WEAK_ONLY,
            mapAvailabilityStatus(
                BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED,
                BiometricManager.BIOMETRIC_SUCCESS
            )
        )
        assertEquals(
            BiometricAvailability.NOT_CONFIGURED,
            mapAvailabilityStatus(
                BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED,
                BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED
            )
        )
    }

    @Test
    fun promptErrorsMapToTypedStates() {
        assertEquals(BiometricAuthError.LOCKED_OUT, mapErrorCode(BiometricPrompt.ERROR_LOCKOUT))
        assertEquals(
            BiometricAuthError.PERMANENTLY_LOCKED_OUT,
            mapErrorCode(BiometricPrompt.ERROR_LOCKOUT_PERMANENT)
        )
        assertEquals(
            BiometricAuthError.NOT_CONFIGURED,
            mapErrorCode(BiometricPrompt.ERROR_NO_BIOMETRICS)
        )
        assertEquals(
            BiometricAuthError.UNAVAILABLE,
            mapErrorCode(BiometricPrompt.ERROR_HW_UNAVAILABLE)
        )
        assertEquals(
            BiometricAuthError.NO_DEVICE_CREDENTIAL,
            mapErrorCode(BiometricPrompt.ERROR_NO_DEVICE_CREDENTIAL)
        )
        assertEquals(
            BiometricAuthError.SECURITY_UPDATE_REQUIRED,
            mapErrorCode(BiometricPrompt.ERROR_SECURITY_UPDATE_REQUIRED)
        )
        assertEquals(BiometricAuthError.FAILED, mapErrorCode(9999))
    }

    @Test
    fun cancellationErrorsAreDistinguishedFromFailures() {
        assertTrue(isCancellationError(BiometricPrompt.ERROR_NEGATIVE_BUTTON))
        assertTrue(isCancellationError(BiometricPrompt.ERROR_USER_CANCELED))
        assertTrue(isCancellationError(BiometricPrompt.ERROR_CANCELED))
        assertFalse(isCancellationError(BiometricPrompt.ERROR_LOCKOUT))
        assertFalse(isCancellationError(BiometricPrompt.ERROR_HW_UNAVAILABLE))
    }

    @Test
    fun onlyRecoverableErrorsChangeAvailabilityAutomatically() {
        assertEquals(
            BiometricAvailability.NOT_CONFIGURED,
            BiometricAuthError.NOT_CONFIGURED.availabilityOrNull()
        )
        assertEquals(
            BiometricAvailability.LOCKED_OUT,
            BiometricAuthError.PERMANENTLY_LOCKED_OUT.availabilityOrNull()
        )
        assertEquals(
            BiometricAvailability.SECURITY_UPDATE_REQUIRED,
            BiometricAuthError.SECURITY_UPDATE_REQUIRED.availabilityOrNull()
        )
        assertNull(BiometricAuthError.NO_DEVICE_CREDENTIAL.availabilityOrNull())
        assertNull(BiometricAuthError.FAILED.availabilityOrNull())
    }
}
