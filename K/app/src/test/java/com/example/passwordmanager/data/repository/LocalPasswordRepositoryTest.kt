package com.example.passwordmanager.data.repository

import com.example.passwordmanager.data.local.database.PasswordEntryDao
import com.example.passwordmanager.data.local.database.PasswordEntryEntity
import com.example.passwordmanager.core.security.crypto.VaultFieldCipher
import com.example.passwordmanager.core.security.crypto.VaultSession
import com.example.passwordmanager.core.security.crypto.VaultSecurityConstants
import com.example.passwordmanager.domain.model.PasswordEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalPasswordRepositoryTest {
    private val dao = FakePasswordEntryDao()
    private val session = VaultSession()
    private val fieldCipher = VaultFieldCipher(session)
    private var currentTime = INITIAL_TIMESTAMP
    private val repository = LocalPasswordRepository(
        dao,
        fieldCipher,
        session
    ) { currentTime++ }

    init {
        session.unlock(ByteArray(VaultSecurityConstants.VAULT_KEY_SIZE_BYTES) { 7 })
    }

    @Test
    fun addingPasswordStoresItLocallyAndPublishesIt() = runTest {
        repository.addPassword(testPassword())

        val saved = dao.getById(FIRST_LOCAL_ID)
        assertTrue(saved?.serviceName?.startsWith("v1:") == true)
        assertFalse(saved?.serviceName?.contains(SERVICE_NAME) == true)
        assertTrue(saved?.password?.startsWith("v1:") == true)
        assertFalse(saved?.password?.contains("тестовий-пароль") == true)
        assertFalse(saved?.username?.contains("користувач") == true)
        assertTrue(saved?.notes?.startsWith("v1:") == true)
        assertEquals(INITIAL_TIMESTAMP, saved?.updatedAt)
        assertEquals(INITIAL_TIMESTAMP, saved?.lastChangedAtMillis)
        val published = repository.observePasswords().first().single()
        assertEquals(SERVICE_NAME, published.serviceName)
    }

    @Test
    fun lockedVaultDoesNotPublishDecryptedEntries() = runTest {
        repository.addPassword(testPassword())
        assertEquals(1, repository.observePasswords().first().size)

        session.lock()

        assertTrue(repository.observePasswords().first().isEmpty())
        assertNull(repository.observePassword(FIRST_LOCAL_ID).first())
    }

    @Test
    fun changingPasswordUpdatesTimestampAndKeepsOtherFields() = runTest {
        repository.addPassword(testPassword())
        repository.setMarked(FIRST_LOCAL_ID, true)

        repository.changePassword(FIRST_LOCAL_ID, NEW_PASSWORD)

        val saved = dao.getById(FIRST_LOCAL_ID)
        assertTrue(saved?.password?.startsWith("v1:") == true)
        assertEquals(INITIAL_TIMESTAMP + 2 * TIMESTAMP_INCREMENT, saved?.updatedAt)
        assertEquals(INITIAL_TIMESTAMP + 2 * TIMESTAMP_INCREMENT, saved?.lastChangedAtMillis)
        val restored = repository.observePasswords().first().single()
        assertEquals(NEW_PASSWORD, restored.password)
        assertTrue(restored.isMarked)
        assertEquals(SERVICE_NAME, restored.serviceName)
    }

    @Test
    fun changingUnknownPasswordDoesNotCreateRecord() = runTest {
        repository.changePassword(UNKNOWN_PASSWORD_ID, NEW_PASSWORD)

        assertTrue(dao.observeAll().first().isEmpty())
    }

    @Test
    fun toStringDoesNotRevealPassword() {
        assertTrue(!testPassword().toString().contains(testPassword().password))
    }

    @Test
    fun markingPasswordUpdatesLocalRecord() = runTest {
        repository.addPassword(testPassword())

        repository.setMarked(FIRST_LOCAL_ID, true)

        val saved = dao.getById(FIRST_LOCAL_ID)
        assertTrue(saved?.isMarked == true)
        assertEquals(INITIAL_TIMESTAMP + TIMESTAMP_INCREMENT, saved?.updatedAt)
    }

    @Test
    fun markingUnknownPasswordDoesNotChangeStoredRecords() = runTest {
        repository.setMarked(UNKNOWN_PASSWORD_ID, true)

        assertTrue(dao.observeAll().first().isEmpty())
    }

    @Test
    fun newPasswordsReceiveDistinctLocalIdentifiers() = runTest {
        repository.addPassword(testPassword())
        repository.addPassword(testPassword().copy(serviceName = "Сховище"))

        val savedIds = dao.observeAll().first().map(PasswordEntryEntity::id)
        assertEquals(listOf(FIRST_LOCAL_ID - 1, FIRST_LOCAL_ID), savedIds)
        assertEquals(savedIds.size, savedIds.distinct().size)
    }

    private fun testPassword() = PasswordEntry(
        id = NEW_PASSWORD_ID,
        serviceName = SERVICE_NAME,
        username = "користувач",
        password = "тестовий-пароль",
        website = "",
        category = "Інше",
        notes = ""
    )

    private companion object {
        const val INITIAL_TIMESTAMP = 100L
        const val TIMESTAMP_INCREMENT = 1L
        const val FIRST_LOCAL_ID = -1
        const val NEW_PASSWORD_ID = 0
        const val UNKNOWN_PASSWORD_ID = 42
        const val SERVICE_NAME = "Сховище"
        const val NEW_PASSWORD = "оновлений-тестовий-пароль"
    }
}

private class FakePasswordEntryDao : PasswordEntryDao {
    private val rows = MutableStateFlow<Map<Int, PasswordEntryEntity>>(emptyMap())

    override fun observeAll(): Flow<List<PasswordEntryEntity>> =
        rows.map { entries -> entries.values.sortedByDescending(PasswordEntryEntity::updatedAt) }

    override fun observeById(id: Int): Flow<PasswordEntryEntity?> =
        rows.map { entries -> entries[id] }

    override suspend fun getById(id: Int): PasswordEntryEntity? = rows.value[id]

    override suspend fun getAll(): List<PasswordEntryEntity> = rows.value.values.toList()

    override suspend fun nextLocalId(): Int =
        (rows.value.keys.filter { it < NEW_PASSWORD_ID }.minOrNull() ?: NEW_PASSWORD_ID) -
            IDENTIFIER_INCREMENT

    override suspend fun upsert(password: PasswordEntryEntity) {
        rows.update { entries -> entries + (password.id to password) }
    }

    override suspend fun upsertAll(passwords: List<PasswordEntryEntity>) {
        rows.update { entries ->
            entries + passwords.associateBy(PasswordEntryEntity::id)
        }
    }

    private companion object {
        const val NEW_PASSWORD_ID = 0
        const val IDENTIFIER_INCREMENT = 1
    }
}
