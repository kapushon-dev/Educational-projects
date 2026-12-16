package com.example.passwordmanager.core.security.crypto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.crypto.AEADBadTagException

class VaultFieldCipherTest {
    private val session = VaultSession()
    private val key = ByteArray(VaultSecurityConstants.VAULT_KEY_SIZE_BYTES) { 7 }
    private val cipher = VaultFieldCipher(session)

    init {
        session.unlock(key)
    }

    @Test
    fun encryptedFieldRoundTripsThroughSessionKey() {
        val plaintext = "дуже-секретний-пароль"

        val encrypted = cipher.encrypt(plaintext)
        val decrypted = cipher.decrypt(encrypted)

        assertEquals(plaintext, decrypted)
        assertTrue(encrypted.startsWith(VaultSecurityConstants.ENCRYPTED_FIELD_VERSION + ":"))
        assertEquals(3, encrypted.split(":").size)
        assertFalse(encrypted.contains(plaintext))
    }

    @Test
    fun sameValueEncryptsWithDifferentNonce() {
        val first = cipher.encrypt("повторюване значення")
        val second = cipher.encrypt("повторюване значення")

        assertNotEquals(first, second)
        assertEquals("повторюване значення", cipher.decrypt(first))
        assertEquals("повторюване значення", cipher.decrypt(second))
    }

    @Test
    fun malformedVersionOrPartsAreRejected() {
        assertThrows(InvalidEncryptedFieldException::class.java) {
            cipher.decrypt("plain-text")
        }
        assertThrows(InvalidEncryptedFieldException::class.java) {
            cipher.decrypt("v0:AAAA:BBBB")
        }
        assertThrows(InvalidEncryptedFieldException::class.java) {
            cipher.decrypt("v1:не-base64:BBBB")
        }
    }

    @Test
    fun tamperedCiphertextIsRejectedByGcmTag() {
        val encrypted = cipher.encrypt("запис")
        val parts = encrypted.split(":")
        val ciphertext = java.util.Base64.getDecoder().decode(parts[2])
        ciphertext[0] = (ciphertext[0].toInt() xor 1).toByte()
        val corrupted = listOf(
            parts[0],
            parts[1],
            java.util.Base64.getEncoder().encodeToString(ciphertext)
        ).joinToString(":")

        assertThrows(AEADBadTagException::class.java) {
            cipher.decrypt(corrupted)
        }
    }

    @Test
    fun lockedSessionRejectsEncryption() {
        session.lock()

        assertThrows(IllegalStateException::class.java) {
            cipher.encrypt("секрет")
        }
        assertThrows(IllegalStateException::class.java) {
            cipher.decrypt("v1:AAAA:BBBB")
        }
    }
}
