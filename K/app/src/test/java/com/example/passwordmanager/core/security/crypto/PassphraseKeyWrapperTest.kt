package com.example.passwordmanager.core.security.crypto

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test

class PassphraseKeyWrapperTest {
    @Test
    fun passphraseRoundTripsWrappedVaultKey() {
        val wrapper = PassphraseKeyWrapper()
        val vaultKey = ByteArray(VaultSecurityConstants.VAULT_KEY_SIZE_BYTES) { 3 }

        val wrapped = wrapper.wrap("довга українська кодова фраза".toCharArray(), vaultKey)
        val restored = wrapper.unwrap("довга українська кодова фраза".toCharArray(), wrapped)

        assertEquals(VaultSecurityConstants.PASSPHRASE_SALT_SIZE_BYTES, wrapped.salt.size)
        assertEquals(VaultSecurityConstants.GCM_NONCE_SIZE_BYTES, wrapped.nonce.size)
        assertEquals(
            VaultSecurityConstants.VAULT_KEY_SIZE_BYTES +
                VaultSecurityConstants.GCM_TAG_SIZE_BITS / BITS_PER_BYTE,
            wrapped.ciphertext.size
        )
        assertFalse(vaultKey.contentEquals(wrapped.ciphertext))
        assertArrayEquals(vaultKey, restored)
    }

    @Test
    fun incorrectPassphraseIsRejected() {
        val wrapper = PassphraseKeyWrapper()
        val wrapped = wrapper.wrap(
            "правильна кодова фраза".toCharArray(),
            ByteArray(VaultSecurityConstants.VAULT_KEY_SIZE_BYTES)
        )

        assertThrows(InvalidVaultPassphraseException::class.java) {
            wrapper.unwrap("неправильна кодова фраза".toCharArray(), wrapped)
        }
    }

    private companion object {
        const val BITS_PER_BYTE = 8
    }
}
