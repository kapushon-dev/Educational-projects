package com.example.passwordmanager.core.security.crypto

import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import java.security.KeyStore
import java.security.UnrecoverableKeyException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Ключ Android Keystore відсутній або став недійсним після зміни біометрії. */
class VaultKeystoreKeyUnavailableException(cause: Throwable? = null) : Exception(cause)

/**
 * Захищає 256-бітний ключ сховища ключем Android Keystore (AES-256-GCM).
 * Для роботи з ключем на API 30+ потрібна біометрія класу 3 або PIN/графічний ключ пристрою.
 */
class AndroidKeystoreVaultKeyProtector {
    fun createEncryptionCipher(): Cipher {
        val key = getOrCreateKey()
        return try {
            initEncryptionCipher(key)
        } catch (error: KeyPermanentlyInvalidatedException) {
            recreateKeyAndCreateCipher(error)
        } catch (error: UnrecoverableKeyException) {
            recreateKeyAndCreateCipher(error)
        }
    }

    fun createDecryptionCipher(nonce: ByteArray): Cipher {
        val key = getExistingKey() ?: throw VaultKeystoreKeyUnavailableException()
        return try {
            initDecryptionCipher(key, nonce)
        } catch (error: KeyPermanentlyInvalidatedException) {
            throw VaultKeystoreKeyUnavailableException(error)
        }
    }

    /** Видаляє ключ Keystore, щоб вимкнена біометрія не залишала придатних ключів. */
    fun deleteKey() {
        try {
            val keyStore = loadKeyStore()
            if (keyStore.containsAlias(KEY_ALIAS)) {
                keyStore.deleteEntry(KEY_ALIAS)
            }
        } catch (_: Exception) {
            // Якщо ключ уже відсутній або недоступний, достатньо очищених метаданих сховища.
        }
    }

    private fun recreateKeyAndCreateCipher(cause: Throwable): Cipher {
        deleteKey()
        val key = getOrCreateKey()
        return try {
            initEncryptionCipher(key)
        } catch (error: KeyPermanentlyInvalidatedException) {
            throw VaultKeystoreKeyUnavailableException(error)
        } catch (error: UnrecoverableKeyException) {
            throw VaultKeystoreKeyUnavailableException(error)
        }
    }

    private fun initEncryptionCipher(key: SecretKey): Cipher =
        Cipher.getInstance(TRANSFORMATION).apply {
            init(Cipher.ENCRYPT_MODE, key)
        }

    private fun initDecryptionCipher(key: SecretKey, nonce: ByteArray): Cipher =
        Cipher.getInstance(TRANSFORMATION).apply {
            init(
                Cipher.DECRYPT_MODE,
                key,
                GCMParameterSpec(VaultSecurityConstants.GCM_TAG_SIZE_BITS, nonce)
            )
        }

    private fun getExistingKey(): SecretKey? {
        val keyStore = try {
            loadKeyStore()
        } catch (error: Exception) {
            throw VaultKeystoreKeyUnavailableException(error)
        }
        return try {
            keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        } catch (error: UnrecoverableKeyException) {
            throw VaultKeystoreKeyUnavailableException(error)
        }
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = loadKeyStore()
        val existing = try {
            keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        } catch (_: UnrecoverableKeyException) {
            null
        }
        if (existing != null) return existing
        if (keyStore.containsAlias(KEY_ALIAS)) {
            keyStore.deleteEntry(KEY_ALIAS)
        }

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            KEYSTORE_PROVIDER
        )
        keyGenerator.init(buildKeySpec())
        return keyGenerator.generateKey()
    }

    private fun buildKeySpec(): KeyGenParameterSpec {
        val builder = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(VaultSecurityConstants.VAULT_KEY_SIZE_BYTES * BITS_PER_BYTE)
            .setUserAuthenticationRequired(true)
            .setInvalidatedByBiometricEnrollment(true)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setUserAuthenticationParameters(
                AUTHENTICATION_PER_OPERATION_SECONDS,
                KeyProperties.AUTH_BIOMETRIC_STRONG or KeyProperties.AUTH_DEVICE_CREDENTIAL
            )
        } else {
            builder.setUserAuthenticationValidityDurationSeconds(
                AUTHENTICATED_PER_OPERATION_LEGACY
            )
        }
        return builder.build()
    }

    private fun loadKeyStore(): KeyStore =
        KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }

    private companion object {
        const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        const val KEY_ALIAS = "password_manager_vault_key"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val AUTHENTICATION_PER_OPERATION_SECONDS = 0
        const val AUTHENTICATED_PER_OPERATION_LEGACY = -1
        const val BITS_PER_BYTE = 8
    }
}
