package com.example.passwordmanager.ui.security

import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.passwordmanager.R
import javax.crypto.Cipher

/** Доступність біометричного захисту ключа на пристрої. */
enum class BiometricAvailability {
    AVAILABLE,
    NOT_CONFIGURED,
    WEAK_ONLY,
    LOCKED_OUT,
    SECURITY_UPDATE_REQUIRED,
    UNAVAILABLE
}

/** Типізовані помилки системного біометричного підтвердження. */
enum class BiometricAuthError {
    LOCKED_OUT,
    PERMANENTLY_LOCKED_OUT,
    NOT_CONFIGURED,
    UNAVAILABLE,
    SECURITY_UPDATE_REQUIRED,
    NO_DEVICE_CREDENTIAL,
    FAILED
}

/**
 * Обгортка над системним BiometricPrompt.
 * Використовує CryptoObject для прив'язки підтвердження до ключа Android Keystore:
 * на API 30+ дозволені надійна біометрія (відбиток, обличчя класу 3) і PIN/графічний ключ пристрою,
 * на старіших версіях — лише надійна біометрія з резервною кодовою фразою застосунку.
 */
class BiometricPromptAuthenticator(
    private val activity: FragmentActivity
) {
    fun getAvailability(): BiometricAvailability {
        val manager = try {
            BiometricManager.from(activity)
        } catch (_: Exception) {
            return BiometricAvailability.UNAVAILABLE
        }
        val strongStatus = try {
            manager.canAuthenticate(STRONG_AUTHENTICATORS)
        } catch (_: Exception) {
            return BiometricAvailability.UNAVAILABLE
        }
        val weakStatus = if (strongStatus == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED) {
            try {
                manager.canAuthenticate(WEAK_AUTHENTICATORS)
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }
        return mapAvailabilityStatus(strongStatus, weakStatus)
    }

    fun authenticate(
        cipher: Cipher,
        onSuccess: (Cipher) -> Unit,
        onCancelled: () -> Unit,
        onError: (BiometricAuthError) -> Unit
    ) {
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(
                result: BiometricPrompt.AuthenticationResult
            ) {
                val authenticatedCipher = result.cryptoObject?.cipher
                if (authenticatedCipher != null) {
                    onSuccess(authenticatedCipher)
                } else {
                    onError(BiometricAuthError.FAILED)
                }
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                if (isCancellationError(errorCode)) {
                    onCancelled()
                } else {
                    onError(mapErrorCode(errorCode))
                }
            }
        }
        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            callback
        )
        try {
            prompt.authenticate(buildPromptInfo(), BiometricPrompt.CryptoObject(cipher))
        } catch (_: Exception) {
            onError(BiometricAuthError.FAILED)
        }
    }

    private fun buildPromptInfo(): BiometricPrompt.PromptInfo {
        val builder = BiometricPrompt.PromptInfo.Builder()
            .setTitle(activity.getString(R.string.vault_biometric_prompt_title))
            .setSubtitle(activity.getString(R.string.vault_biometric_prompt_subtitle))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
        } else {
            builder
                .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                .setNegativeButtonText(activity.getString(R.string.vault_biometric_negative_button))
        }
        return builder.build()
    }

    private companion object {
        const val STRONG_AUTHENTICATORS = BiometricManager.Authenticators.BIOMETRIC_STRONG
        const val WEAK_AUTHENTICATORS = BiometricManager.Authenticators.BIOMETRIC_WEAK
    }
}

internal fun mapAvailabilityStatus(
    strongStatus: Int,
    weakStatus: Int? = null
): BiometricAvailability = when (strongStatus) {
    BiometricManager.BIOMETRIC_SUCCESS -> BiometricAvailability.AVAILABLE
    BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
        if (weakStatus == BiometricManager.BIOMETRIC_SUCCESS) {
            BiometricAvailability.WEAK_ONLY
        } else {
            BiometricAvailability.NOT_CONFIGURED
        }
    }
    BiometricManager.BIOMETRIC_ERROR_LOCKOUT -> BiometricAvailability.LOCKED_OUT
    BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED ->
        BiometricAvailability.SECURITY_UPDATE_REQUIRED
    else -> BiometricAvailability.UNAVAILABLE
}

internal fun isCancellationError(errorCode: Int): Boolean =
    errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
        errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
        errorCode == BiometricPrompt.ERROR_CANCELED

internal fun mapErrorCode(errorCode: Int): BiometricAuthError = when (errorCode) {
    BiometricPrompt.ERROR_LOCKOUT -> BiometricAuthError.LOCKED_OUT
    BiometricPrompt.ERROR_LOCKOUT_PERMANENT -> BiometricAuthError.PERMANENTLY_LOCKED_OUT
    BiometricPrompt.ERROR_NO_BIOMETRICS -> BiometricAuthError.NOT_CONFIGURED
    BiometricPrompt.ERROR_HW_UNAVAILABLE,
    BiometricPrompt.ERROR_HW_NOT_PRESENT -> BiometricAuthError.UNAVAILABLE
    BiometricPrompt.ERROR_SECURITY_UPDATE_REQUIRED ->
        BiometricAuthError.SECURITY_UPDATE_REQUIRED
    BiometricPrompt.ERROR_NO_DEVICE_CREDENTIAL -> BiometricAuthError.NO_DEVICE_CREDENTIAL
    else -> BiometricAuthError.FAILED
}
