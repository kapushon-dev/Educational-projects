package com.example.passwordmanager.core.security.crypto

import java.nio.charset.StandardCharsets
import java.util.Base64

class InvalidEncryptedFieldException(cause: Throwable? = null) : IllegalArgumentException(cause)

/** Шифрує та розшифровує текстові поля записів у форматі `v1:nonce:ciphertext`. */
class VaultFieldCipher(
    private val session: VaultSession
) {
    fun encrypt(value: String): String = session.withKey { key -> encrypt(value, key) }

    fun decrypt(value: String): String = session.withKey { key -> decrypt(value, key) }

    fun encrypt(value: String, key: ByteArray): String {
        val plaintext = value.toByteArray(StandardCharsets.UTF_8)
        return try {
            val encrypted = AesGcmCipher.encrypt(key, plaintext)
            listOf(
                VaultSecurityConstants.ENCRYPTED_FIELD_VERSION,
                Base64.getEncoder().encodeToString(encrypted.nonce),
                Base64.getEncoder().encodeToString(encrypted.ciphertext)
            ).joinToString(FIELD_SEPARATOR)
        } finally {
            plaintext.fill(0)
        }
    }

    fun decrypt(value: String, key: ByteArray): String {
        val parts = value.split(FIELD_SEPARATOR)
        if (
            parts.size != ENCRYPTED_FIELD_PART_COUNT ||
                parts[FIELD_VERSION_INDEX] != VaultSecurityConstants.ENCRYPTED_FIELD_VERSION
        ) {
            throw InvalidEncryptedFieldException()
        }
        val encryptedField = try {
            AesGcmCiphertext(
                nonce = Base64.getDecoder().decode(parts[FIELD_NONCE_INDEX]),
                ciphertext = Base64.getDecoder().decode(parts[FIELD_CIPHERTEXT_INDEX])
            )
        } catch (error: IllegalArgumentException) {
            throw InvalidEncryptedFieldException(error)
        }
        val plaintext = AesGcmCipher.decrypt(key, encryptedField)
        return try {
            String(plaintext, StandardCharsets.UTF_8)
        } finally {
            plaintext.fill(0)
        }
    }

    private companion object {
        const val FIELD_SEPARATOR = ":"
        const val ENCRYPTED_FIELD_PART_COUNT = 3
        const val FIELD_VERSION_INDEX = 0
        const val FIELD_NONCE_INDEX = 1
        const val FIELD_CIPHERTEXT_INDEX = 2
    }
}
