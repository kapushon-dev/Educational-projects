package com.example.passwordmanager.data.repository

import com.example.passwordmanager.data.local.database.PasswordEntryDao
import com.example.passwordmanager.data.local.database.PasswordEntryEntity
import com.example.passwordmanager.data.local.database.RotationSettingsDao
import com.example.passwordmanager.data.local.database.RotationSettingsEntity
import com.example.passwordmanager.domain.rotation.RotationPolicy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalRotationRepositoryTest {
    private val settingsDao = FakeRotationSettingsDao()
    private val passwordDao = FakeTimestampPasswordDao()
    private val repository = LocalRotationRepository(passwordDao, settingsDao)

    @Test
    fun defaultPolicyIsThreeMonthsWhenNothingStored() = runTest {
        assertEquals(RotationPolicy(intervalDays = 90), repository.getPolicy())
        assertEquals(RotationPolicy(intervalDays = 90), repository.observePolicy().first())
    }

    @Test
    fun savedPolicyIsObservedBack() = runTest {
        val policy = RotationPolicy(intervalDays = 45, remindersEnabled = false)

        repository.savePolicy(policy)

        assertEquals(policy, repository.getPolicy())
        assertEquals(policy, repository.observePolicy().first())
    }

    @Test
    fun invalidPolicyIsRejected() = runTest {
        val result = runCatching {
            repository.savePolicy(RotationPolicy(intervalDays = 1))
        }

        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun timestampsDoNotRequireDecryptingSecrets() = runTest {
        passwordDao.rows.value = listOf(
            entity(id = 1, changedAt = 500L),
            entity(id = 2, changedAt = 900L)
        )

        val timestamps = repository.getTimestamps()

        assertEquals(listOf(1 to 500L, 2 to 900L), timestamps.map { it.entryId to it.lastChangedAtMillis })
        assertTrue(timestamps.all { it.lastChangedAtMillis > 0L })
    }

    private fun entity(id: Int, changedAt: Long) = PasswordEntryEntity(
        id = id,
        serviceName = "зашифровано",
        username = "зашифровано",
        password = "зашифровано",
        website = "зашифровано",
        category = "зашифровано",
        notes = "зашифровано",
        isMarked = false,
        updatedAt = changedAt,
        lastChangedAtMillis = changedAt
    )
}

private class FakeRotationSettingsDao : RotationSettingsDao {
    private val state = MutableStateFlow<RotationSettingsEntity?>(null)

    override fun observe(id: Int): Flow<RotationSettingsEntity?> =
        state.map { entity -> entity?.takeIf { it.id == id } }

    override suspend fun get(id: Int): RotationSettingsEntity? =
        state.value?.takeIf { it.id == id }

    override suspend fun save(settings: RotationSettingsEntity) {
        state.value = settings
    }
}

private class FakeTimestampPasswordDao : PasswordEntryDao {
    val rows = MutableStateFlow<List<PasswordEntryEntity>>(emptyList())

    override fun observeAll(): Flow<List<PasswordEntryEntity>> = rows

    override fun observeById(id: Int): Flow<PasswordEntryEntity?> =
        rows.map { entries -> entries.firstOrNull { it.id == id } }

    override suspend fun getById(id: Int): PasswordEntryEntity? =
        rows.value.firstOrNull { it.id == id }

    override suspend fun getAll(): List<PasswordEntryEntity> = rows.value

    override suspend fun nextLocalId(): Int = -1

    override suspend fun upsert(password: PasswordEntryEntity) {
        rows.value = rows.value.filterNot { it.id == password.id } + password
    }

    override suspend fun upsertAll(passwords: List<PasswordEntryEntity>) {
        rows.value = passwords
    }
}
