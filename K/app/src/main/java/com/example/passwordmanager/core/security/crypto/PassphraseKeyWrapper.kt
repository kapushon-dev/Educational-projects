package com.example.passwordmanager.core.security.crypto

import java.security.SecureRandom
import javax.crypto.AEADBadTagException
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class WrappedVaultKey(
    val salt: ByteArray,
    val nonce: ByteArray,
    val ciphertext: ByteArray
)

class InvalidVaultPassphraseException(cause: Throwable? = null) : Exception(cause)

class PassphraseKeyWrapper(
    private val random: SecureRandom = SecureRandom()
) {
    fun wrap(passphrase: CharArray, vaultKey: ByteArray): WrappedVaultKey {
        val salt = ByteArray(VaultSecurityConstants.PASSPHRASE_SALT_SIZE_BYTES)
        random.nextBytes(salt)
        val wrappingKey = deriveKey(passphrase, salt)
        return try {
            val encrypted = AesGcmCipher.encrypt(wrappingKey, vaultKey)
            WrappedVaultKey(salt, encrypted.nonce, encrypted.ciphertext)
        } finally {
            wrappingKey.fill(0)
        }
    }

    @Throws(InvalidVaultPassphraseException::class)
    fun unwrap(passphrase: CharArray, wrappedKey: WrappedVaultKey): ByteArray {
        val wrappingKey = deriveKey(passphrase, wrappedKey.salt)
        return try {
            AesGcmCipher.decrypt(
                wrappingKey,
                AesGcmCiphertext(wrappedKey.nonce, wrappedKey.ciphertext)
            )
        } catch (error: AEADBadTagException) {
            throw InvalidVaultPassphraseException(error)
        } finally {
            wrappingKey.fill(0)
        }
    }

    private fun deriveKey(passphrase: CharArray, salt: ByteArray): ByteArray {
        val keySpec = PBEKeySpec(
            passphrase,
            salt,
            VaultSecurityConstants.PASSPHRASE_DERIVATION_ITERATIONS,
            VaultSecurityConstants.VAULT_KEY_SIZE_BYTES * BITS_PER_BYTE
        )
        return try {
            SecretKeyFactory.getInstance(KEY_DERIVATION_ALGORITHM)
                .generateSecret(keySpec)
                .encoded
        } finally {
            keySpec.clearPassword()
        }
    }

    private companion object {
        const val KEY_DERIVATION_ALGORITHM = "PBKDF2WithHmacSHA256"
        const val BITS_PER_BYTE = 8
    }
}
