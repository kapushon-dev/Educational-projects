package com.example.passwordmanager.core.security.crypto

import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

internal data class AesGcmCiphertext(
    val nonce: ByteArray,
    val ciphertext: ByteArray
)

/** Виконує автентифіковане шифрування AES-256-GCM із 128-бітним тегом. */
internal object AesGcmCipher {
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val KEY_ALGORITHM = "AES"
    private val secureRandom = SecureRandom()

    fun encrypt(key: ByteArray, plaintext: ByteArray): AesGcmCiphertext {
        requireSecureKey(key)
        val nonce = ByteArray(VaultSecurityConstants.GCM_NONCE_SIZE_BYTES)
        secureRandom.nextBytes(nonce)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.ENCRYPT_MODE,
            SecretKeySpec(key, KEY_ALGORITHM),
            GCMParameterSpec(VaultSecurityConstants.GCM_TAG_SIZE_BITS, nonce)
        )
        return AesGcmCiphertext(nonce, cipher.doFinal(plaintext))
    }

    fun decrypt(key: ByteArray, encrypted: AesGcmCiphertext): ByteArray {
        requireSecureKey(key)
        require(encrypted.nonce.size == VaultSecurityConstants.GCM_NONCE_SIZE_BYTES) {
            INVALID_NONCE_MESSAGE
        }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            SecretKeySpec(key, KEY_ALGORITHM),
            GCMParameterSpec(VaultSecurityConstants.GCM_TAG_SIZE_BITS, encrypted.nonce)
        )
        return cipher.doFinal(encrypted.ciphertext)
    }

    private fun requireSecureKey(key: ByteArray) {
        require(key.size == VaultSecurityConstants.VAULT_KEY_SIZE_BYTES) {
            INVALID_KEY_SIZE_MESSAGE
        }
    }

    private const val INVALID_KEY_SIZE_MESSAGE = "Ключ AES має містити 32 байти (256 біт)"
    private const val INVALID_NONCE_MESSAGE = "Nonce AES-GCM має містити 12 байт"
}
