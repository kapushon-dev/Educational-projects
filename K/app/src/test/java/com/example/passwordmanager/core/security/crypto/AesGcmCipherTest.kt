package com.example.passwordmanager.core.security.crypto

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import javax.crypto.AEADBadTagException

class AesGcmCipherTest {
    @Test
    fun encryptionUsesUniqueNonceAndRoundTripsData() {
        val key = ByteArray(VaultSecurityConstants.VAULT_KEY_SIZE_BYTES) { 5 }
        val plaintext = "надійний тестовий запис".toByteArray(Charsets.UTF_8)

        val first = AesGcmCipher.encrypt(key, plaintext)
        val second = AesGcmCipher.encrypt(key, plaintext)

        assertEquals(VaultSecurityConstants.GCM_NONCE_SIZE_BYTES, first.nonce.size)
        assertNotEquals(first.nonce.toList(), second.nonce.toList())
        assertArrayEquals(plaintext, AesGcmCipher.decrypt(key, first))
        assertArrayEquals(plaintext, AesGcmCipher.decrypt(key, second))
    }

    @Test
    fun ciphertextDoesNotExposePlaintextAndIncludesTag() {
        val key = ByteArray(VaultSecurityConstants.VAULT_KEY_SIZE_BYTES) { 6 }
        val plaintext = "унікальний-секрет-123".toByteArray(Charsets.UTF_8)

        val encrypted = AesGcmCipher.encrypt(key, plaintext)

        assertEquals(
            plaintext.size + VaultSecurityConstants.GCM_TAG_SIZE_BITS / BITS_PER_BYTE,
            encrypted.ciphertext.size
        )
        assertFalse(
            String(encrypted.ciphertext, Charsets.ISO_8859_1).contains(
                String(plaintext, Charsets.UTF_8)
            )
        )
    }

    @Test
    fun onlyAes256KeysAreAccepted() {
        val plaintext = "захищені дані".toByteArray(Charsets.UTF_8)

        assertThrows(IllegalArgumentException::class.java) {
            AesGcmCipher.encrypt(ByteArray(16), plaintext)
        }
        assertThrows(IllegalArgumentException::class.java) {
            AesGcmCipher.encrypt(ByteArray(24), plaintext)
        }
        assertThrows(IllegalArgumentException::class.java) {
            AesGcmCipher.decrypt(ByteArray(16), AesGcmCiphertext(ByteArray(12), ByteArray(0)))
        }
    }

    @Test
    fun tamperedCiphertextIsRejected() {
        val key = ByteArray(VaultSecurityConstants.VAULT_KEY_SIZE_BYTES) { 9 }
        val encrypted = AesGcmCipher.encrypt(key, "зашифровані дані".toByteArray(Charsets.UTF_8))
        encrypted.ciphertext[0] = (encrypted.ciphertext[0].toInt() xor 1).toByte()

        assertThrows(AEADBadTagException::class.java) {
            AesGcmCipher.decrypt(key, encrypted)
        }
    }

    @Test
    fun tamperedNonceIsRejected() {
        val key = ByteArray(VaultSecurityConstants.VAULT_KEY_SIZE_BYTES) { 11 }
        val encrypted = AesGcmCipher.encrypt(key, "дані".toByteArray(Charsets.UTF_8))
        encrypted.nonce[0] = (encrypted.nonce[0].toInt() xor 1).toByte()

        assertThrows(AEADBadTagException::class.java) {
            AesGcmCipher.decrypt(key, encrypted)
        }
    }

    private companion object {
        const val BITS_PER_BYTE = 8
    }
}
