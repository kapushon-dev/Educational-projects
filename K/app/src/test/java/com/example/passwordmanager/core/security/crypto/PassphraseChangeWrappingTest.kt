package com.example.passwordmanager.core.security.crypto

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test

class PassphraseChangeWrappingTest {
    @Test
    fun changingOwnerPassphraseKeepsSecondaryCodeWrappingValid() {
        val wrapper = PassphraseKeyWrapper()
        val vaultKey = ByteArray(VaultSecurityConstants.VAULT_KEY_SIZE_BYTES) { index ->
            (index * 7 + 3).toByte()
        }
        val oldPassphrase = "стара довга кодова фраза власника".toCharArray()
        val newPassphrase = "нова довга кодова фраза власника".toCharArray()
        val secondaryCode = "другий код доступу".toCharArray()

        val ownerWrapping = wrapper.wrap(oldPassphrase, vaultKey)
        val secondaryWrapping = wrapper.wrap(secondaryCode, vaultKey)

        val unwrappedForChange = wrapper.unwrap(oldPassphrase, ownerWrapping)
        val newOwnerWrapping = wrapper.wrap(newPassphrase, unwrappedForChange)
        unwrappedForChange.fill(0)

        assertThrows(InvalidVaultPassphraseException::class.java) {
            wrapper.unwrap(oldPassphrase, newOwnerWrapping)
        }
        val ownerRestored = wrapper.unwrap(newPassphrase, newOwnerWrapping)
        val secondaryRestored = wrapper.unwrap(secondaryCode, secondaryWrapping)
        assertArrayEquals(vaultKey, ownerRestored)
        assertArrayEquals(vaultKey, secondaryRestored)
        assertFalse(vaultKey.contentEquals(secondaryWrapping.ciphertext))
        assertFalse(ownerWrapping.ciphertext.contentEquals(newOwnerWrapping.ciphertext))
    }
}
