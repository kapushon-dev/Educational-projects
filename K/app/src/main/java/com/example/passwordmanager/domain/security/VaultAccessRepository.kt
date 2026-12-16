package com.example.passwordmanager.domain.security

import javax.crypto.Cipher

data class VaultAvailability(
    val isConfigured: Boolean,
    val hasBiometricUnlock: Boolean,
    val hasSecondaryCode: Boolean = false
)

interface VaultAccessRepository {
    suspend fun getAvailability(): VaultAvailability

    suspend fun createVault(passphrase: CharArray)

    /** Створює шифр для захисту ключа сховища біометрією під час створення або в налаштуваннях. */
    fun createBiometricSetupCipher(): Cipher

    /** Завершує налаштування біометрії: зберігає зашифрований ключ і відкриває сесію для нового сховища. */
    suspend fun finishBiometricSetup(cipher: Cipher)

    suspend fun prepareBiometricUnlockCipher(): Cipher?

    suspend fun unlockWithBiometrics(cipher: Cipher)

    /**
     * Відкриває сховище основною кодовою фразою або, якщо її не підібрано,
     * другим кодом доступу (тоді сесія має обмежений режим).
     */
    suspend fun unlockWithPassphrase(passphrase: CharArray)

    /**
     * Змінює кодову фразу власника, переобгортаючи той самий 256-бітний ключ сховища.
     * Обгортка другого коду залишається чинною, бо ключ сховища не змінюється.
     */
    suspend fun changePassphrase(currentPassphrase: CharArray, newPassphrase: CharArray)

    /** Вимикає біометричне розблокування та видаляє пов'язаний ключ Keystore. */
    suspend fun disableBiometricUnlock()

    fun discardPendingSetup()

    fun lock()
}
