package com.example.passwordmanager.data.repository

import androidx.room.withTransaction
import com.example.passwordmanager.core.security.crypto.AndroidKeystoreVaultKeyProtector
import com.example.passwordmanager.core.security.crypto.InvalidVaultPassphraseException
import com.example.passwordmanager.core.security.crypto.PassphraseKeyWrapper
import com.example.passwordmanager.core.security.crypto.VaultFieldCipher
import com.example.passwordmanager.core.security.crypto.VaultKeystoreKeyUnavailableException
import com.example.passwordmanager.core.security.crypto.VaultSecurityConstants
import com.example.passwordmanager.core.security.crypto.VaultAccessMode
import com.example.passwordmanager.core.security.crypto.VaultSession
import com.example.passwordmanager.core.security.crypto.WrappedVaultKey
import com.example.passwordmanager.data.local.database.PasswordDatabase
import com.example.passwordmanager.data.local.database.PasswordEntryEntity
import com.example.passwordmanager.data.local.database.VaultSecurityEntity
import com.example.passwordmanager.domain.security.BiometricKeyInvalidatedException
import com.example.passwordmanager.domain.security.OwnerAccessRequiredException
import com.example.passwordmanager.domain.security.SecondaryCodeConflictException
import com.example.passwordmanager.domain.security.SecondaryCodeRepository
import com.example.passwordmanager.domain.security.VaultAccessRepository
import com.example.passwordmanager.domain.security.VaultAlreadyConfiguredException
import com.example.passwordmanager.domain.security.VaultAvailability
import com.example.passwordmanager.domain.security.VaultNotConfiguredException
import java.security.SecureRandom
import javax.crypto.Cipher

/**
 * Локальна реалізація доступу до зашифрованого сховища.
 * Ключ сховища (256 біт) обгортається кодовою фразою через PBKDF2-HMAC-SHA256
 * та окремо ключем Android Keystore (AES-256-GCM) для біометричного розблокування.
 * Другий код доступу обгортає той самий ключ власною сіллю й nonce.
 */
class LocalVaultAccessRepository(
    private val database: PasswordDatabase,
    private val session: VaultSession,
    private val fieldCipher: VaultFieldCipher,
    private val passphraseKeyWrapper: PassphraseKeyWrapper,
    private val keystoreProtector: AndroidKeystoreVaultKeyProtector,
    private val random: SecureRandom = SecureRandom(),
    private val clock: () -> Long = System::currentTimeMillis
) : VaultAccessRepository, SecondaryCodeRepository {
    private var pendingVaultKey: ByteArray? = null
    private val passwordDao = database.passwordEntryDao()
    private val securityDao = database.vaultSecurityDao()

    override suspend fun getAvailability(): VaultAvailability {
        val metadata = securityDao.getById(VAULT_METADATA_ID)
        return VaultAvailability(
            isConfigured = metadata != null,
            hasBiometricUnlock = metadata?.biometricNonce != null &&
                metadata.biometricWrappedKey != null,
            hasSecondaryCode = metadata?.hasSecondaryCode() == true
        )
    }

    override suspend fun createVault(passphrase: CharArray) {
        if (securityDao.getById(VAULT_METADATA_ID) != null) {
            throw VaultAlreadyConfiguredException()
        }

        val vaultKey = ByteArray(VaultSecurityConstants.VAULT_KEY_SIZE_BYTES)
        random.nextBytes(vaultKey)
        try {
            val wrappedKey = passphraseKeyWrapper.wrap(passphrase, vaultKey)
            database.withTransaction {
                if (securityDao.getById(VAULT_METADATA_ID) != null) {
                    throw VaultAlreadyConfiguredException()
                }
                encryptLegacyEntriesIfNeeded(vaultKey)
                securityDao.save(
                    VaultSecurityEntity(
                        id = VAULT_METADATA_ID,
                        passphraseSalt = wrappedKey.salt,
                        passphraseNonce = wrappedKey.nonce,
                        passphraseWrappedKey = wrappedKey.ciphertext,
                        biometricNonce = null,
                        biometricWrappedKey = null,
                        isDataEncrypted = true
                    )
                )
            }
            pendingVaultKey?.fill(0)
            pendingVaultKey = vaultKey.copyOf()
        } finally {
            vaultKey.fill(0)
        }
    }

    override fun createBiometricSetupCipher(): Cipher =
        keystoreProtector.createEncryptionCipher()

    override suspend fun finishBiometricSetup(cipher: Cipher) {
        val pendingKey = pendingVaultKey
        if (pendingKey != null) {
            finishNewVaultBiometricSetup(cipher, pendingKey)
        } else {
            finishExistingVaultBiometricSetup(cipher)
        }
    }

    private suspend fun finishNewVaultBiometricSetup(cipher: Cipher, pendingKey: ByteArray) {
        try {
            val encryptedKey = cipher.doFinal(pendingKey)
            val nonce = cipherIv(cipher)
            val current = securityDao.getById(VAULT_METADATA_ID)
                ?: throw VaultNotConfiguredException()
            securityDao.save(
                current.copy(
                    biometricNonce = nonce,
                    biometricWrappedKey = encryptedKey
                )
            )
            pendingVaultKey = null
            activateVault(pendingKey.copyOf())
        } finally {
            pendingKey.fill(0)
            if (pendingVaultKey === pendingKey) {
                pendingVaultKey = null
            }
        }
    }

    private suspend fun finishExistingVaultBiometricSetup(cipher: Cipher) {
        requireOwnerSession()
        val encrypted = session.withKey { activeKey ->
            val encryptedKey = cipher.doFinal(activeKey)
            EncryptedVaultKey(cipherIv(cipher), encryptedKey)
        }
        val current = securityDao.getById(VAULT_METADATA_ID)
            ?: throw VaultNotConfiguredException()
        securityDao.save(
            current.copy(
                biometricNonce = encrypted.nonce,
                biometricWrappedKey = encrypted.ciphertext
            )
        )
    }

    override suspend fun prepareBiometricUnlockCipher(): Cipher? {
        val metadata = securityDao.getById(VAULT_METADATA_ID)
            ?: throw VaultNotConfiguredException()
        val nonce = metadata.biometricNonce ?: return null
        if (metadata.biometricWrappedKey == null) return null
        return try {
            keystoreProtector.createDecryptionCipher(nonce)
        } catch (error: VaultKeystoreKeyUnavailableException) {
            clearBiometricMetadata(metadata)
            keystoreProtector.deleteKey()
            throw BiometricKeyInvalidatedException(error)
        }
    }

    override suspend fun unlockWithBiometrics(cipher: Cipher) {
        val metadata = securityDao.getById(VAULT_METADATA_ID)
            ?: throw VaultNotConfiguredException()
        val encryptedKey = metadata.biometricWrappedKey
            ?: throw VaultNotConfiguredException()
        val vaultKey = cipher.doFinal(encryptedKey)
        try {
            encryptLegacyDataIfNeeded(vaultKey)
            session.unlock(vaultKey)
        } finally {
            vaultKey.fill(0)
        }
    }

    override suspend fun unlockWithPassphrase(passphrase: CharArray) {
        val metadata = securityDao.getById(VAULT_METADATA_ID)
            ?: throw VaultNotConfiguredException()
        val ownerKey = unwrapPrimaryKey(metadata, passphrase)
        val key: ByteArray
        val mode: VaultAccessMode
        if (ownerKey != null) {
            key = ownerKey
            mode = VaultAccessMode.OWNER
        } else {
            key = unwrapSecondaryKey(metadata, passphrase)
                ?: throw InvalidVaultPassphraseException()
            mode = VaultAccessMode.SECONDARY
        }
        discardPendingSetup()
        activateVault(key, mode)
    }

    override suspend fun changePassphrase(
        currentPassphrase: CharArray,
        newPassphrase: CharArray
    ) {
        requireOwnerSession()
        val metadata = securityDao.getById(VAULT_METADATA_ID)
            ?: throw VaultNotConfiguredException()
        if (unwrapSecondaryKey(metadata, newPassphrase)?.also { it.fill(0) } != null) {
            throw SecondaryCodeConflictException()
        }
        val vaultKey = passphraseKeyWrapper.unwrap(
            currentPassphrase,
            WrappedVaultKey(
                salt = metadata.passphraseSalt,
                nonce = metadata.passphraseNonce,
                ciphertext = metadata.passphraseWrappedKey
            )
        )
        try {
            val rewrapped = passphraseKeyWrapper.wrap(newPassphrase, vaultKey)
            securityDao.save(
                metadata.copy(
                    passphraseSalt = rewrapped.salt,
                    passphraseNonce = rewrapped.nonce,
                    passphraseWrappedKey = rewrapped.ciphertext
                )
            )
        } finally {
            vaultKey.fill(0)
        }
    }

    override suspend fun hasSecondaryCode(): Boolean =
        securityDao.getById(VAULT_METADATA_ID)?.hasSecondaryCode() == true

    override suspend fun setSecondaryCode(code: CharArray) {
        requireOwnerSession()
        val metadata = securityDao.getById(VAULT_METADATA_ID)
            ?: throw VaultNotConfiguredException()
        if (unwrapPrimaryKey(metadata, code)?.also { it.fill(0) } != null) {
            throw SecondaryCodeConflictException()
        }
        val wrapped = session.withKey { key -> passphraseKeyWrapper.wrap(code, key) }
        securityDao.save(
            metadata.copy(
                secondarySalt = wrapped.salt,
                secondaryNonce = wrapped.nonce,
                secondaryWrappedKey = wrapped.ciphertext
            )
        )
    }

    override suspend fun removeSecondaryCode() {
        requireOwnerSession()
        val metadata = securityDao.getById(VAULT_METADATA_ID)
            ?: throw VaultNotConfiguredException()
        securityDao.save(
            metadata.copy(
                secondarySalt = null,
                secondaryNonce = null,
                secondaryWrappedKey = null
            )
        )
    }

    /** Розшифровує ключ основною кодовою фразою; null, якщо фраза неправильна. */
    private fun unwrapPrimaryKey(
        metadata: VaultSecurityEntity,
        passphrase: CharArray
    ): ByteArray? = try {
        passphraseKeyWrapper.unwrap(
            passphrase,
            WrappedVaultKey(
                salt = metadata.passphraseSalt,
                nonce = metadata.passphraseNonce,
                ciphertext = metadata.passphraseWrappedKey
            )
        )
    } catch (_: InvalidVaultPassphraseException) {
        null
    }

    /** Розшифровує ключ другим кодом; null, якщо коду немає або він неправильний. */
    private fun unwrapSecondaryKey(
        metadata: VaultSecurityEntity,
        code: CharArray
    ): ByteArray? {
        val salt = metadata.secondarySalt ?: return null
        val nonce = metadata.secondaryNonce ?: return null
        val wrappedKey = metadata.secondaryWrappedKey ?: return null
        return try {
            passphraseKeyWrapper.unwrap(code, WrappedVaultKey(salt, nonce, wrappedKey))
        } catch (_: InvalidVaultPassphraseException) {
            null
        }
    }

    private fun VaultSecurityEntity.hasSecondaryCode(): Boolean =
        secondarySalt != null && secondaryNonce != null && secondaryWrappedKey != null

    /** Дозволяє зміни безпеки лише сесії, відкритій основною фразою або біометрією. */
    private fun requireOwnerSession() {
        if (session.accessMode.value != VaultAccessMode.OWNER) {
            throw OwnerAccessRequiredException()
        }
    }

    override suspend fun disableBiometricUnlock() {
        requireOwnerSession()
        val current = securityDao.getById(VAULT_METADATA_ID)
            ?: throw VaultNotConfiguredException()
        if (current.biometricNonce != null || current.biometricWrappedKey != null) {
            clearBiometricMetadata(current)
        }
        keystoreProtector.deleteKey()
    }

    override fun discardPendingSetup() {
        pendingVaultKey?.fill(0)
        pendingVaultKey = null
    }

    override fun lock() {
        discardPendingSetup()
        session.lock()
    }

    private suspend fun activateVault(
        key: ByteArray,
        mode: VaultAccessMode = VaultAccessMode.OWNER
    ) {
        try {
            encryptLegacyDataIfNeeded(key)
            if (mode == VaultAccessMode.SECONDARY) {
                session.unlockSecondary(key)
            } else {
                session.unlock(key)
            }
        } finally {
            key.fill(0)
        }
    }

    /** Шифрує дані, створені до появи захищеного сховища, та позначає базу зашифрованою. */
    private suspend fun encryptLegacyDataIfNeeded(key: ByteArray) {
        database.withTransaction {
            val metadata = securityDao.getById(VAULT_METADATA_ID)
                ?: throw VaultNotConfiguredException()
            if (!metadata.isDataEncrypted) {
                encryptLegacyEntriesIfNeeded(key)
                securityDao.save(metadata.copy(isDataEncrypted = true))
            }
        }
    }

    private suspend fun encryptLegacyEntriesIfNeeded(key: ByteArray) {
        val entries = passwordDao.getAll()
        if (entries.isEmpty()) return
        val encryptedEntries = entries.map { entry -> encryptLegacyFields(entry, key) }
        passwordDao.upsertAll(encryptedEntries)
    }

    private suspend fun clearBiometricMetadata(metadata: VaultSecurityEntity) {
        securityDao.save(
            metadata.copy(
                biometricNonce = null,
                biometricWrappedKey = null
            )
        )
    }

    private fun cipherIv(cipher: Cipher): ByteArray =
        cipher.iv?.copyOf() ?: throw IllegalStateException(IV_UNAVAILABLE_MESSAGE)

    private fun encryptLegacyFields(entry: PasswordEntryEntity, key: ByteArray) = entry.copy(
        serviceName = fieldCipher.encrypt(entry.serviceName, key),
        username = fieldCipher.encrypt(entry.username, key),
        password = fieldCipher.encrypt(entry.password, key),
        website = fieldCipher.encrypt(entry.website, key),
        category = fieldCipher.encrypt(entry.category, key),
        notes = fieldCipher.encrypt(entry.notes, key)
    )

    private data class EncryptedVaultKey(
        val nonce: ByteArray,
        val ciphertext: ByteArray
    )

    private companion object {
        const val VAULT_METADATA_ID = 1
        const val IV_UNAVAILABLE_MESSAGE = "Не вдалося отримати вектор ініціалізації AES-GCM"
    }
}
