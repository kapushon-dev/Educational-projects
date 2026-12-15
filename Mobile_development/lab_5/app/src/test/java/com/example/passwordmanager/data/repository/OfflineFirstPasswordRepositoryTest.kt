package com.example.passwordmanager.data.repository

import com.example.passwordmanager.data.local.PasswordEntryDao
import com.example.passwordmanager.data.local.PasswordEntryEntity
import com.example.passwordmanager.data.local.SyncStatus
import com.example.passwordmanager.data.remote.DataError
import com.example.passwordmanager.data.remote.PasswordRemoteDataSource
import com.example.passwordmanager.data.remote.dto.PasswordEntryDto
import com.example.passwordmanager.domain.model.PasswordEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineFirstPasswordRepositoryTest {
    private val dao = FakePasswordEntryDao()
    private val remote = FakePasswordRemoteDataSource()
    private var syncScheduled = false
    private val repository = OfflineFirstPasswordRepository(
        dao = dao,
        remote = remote,
        scheduleSync = { syncScheduled = true },
        clock = { 1L }
    )

    @Test
    fun addingWithoutNetworkKeepsPendingRecordAndSchedulesSync() = runTest {
        remote.shouldFail = true

        repository.addPassword(
            PasswordEntry(
                id = 0,
                serviceName = "Сховище",
                username = "користувач",
                password = "тестовий-пароль",
                website = "",
                category = "Інше",
                notes = ""
            )
        )

        val saved = dao.getById(-1)
        assertEquals(SyncStatus.PENDING, saved?.syncStatus)
        assertEquals("Сховище", saved?.serviceName)
        assertTrue(syncScheduled)
    }

    @Test
    fun addingWithNetworkMarksRecordAsSynced() = runTest {
        repository.addPassword(
            PasswordEntry(
                id = 0,
                serviceName = "Сховище",
                username = "користувач",
                password = "тестовий-пароль",
                website = "",
                category = "Інше",
                notes = ""
            )
        )

        assertEquals(SyncStatus.SYNCED, dao.getById(-1)?.syncStatus)
    }

    @Test
    fun emptyCacheWithoutNetworkEmitsNoConnection() = runTest {
        remote.shouldFail = true

        val error = runCatching { repository.observePasswords().first() }.exceptionOrNull()

        assertTrue(error is DataError.NoConnection)
    }

    @Test
    fun cachedPasswordsRemainAvailableWhenRefreshFails() = runTest {
        dao.upsert(
            PasswordEntryEntity(
                id = 7,
                serviceName = "Пошта",
                username = "користувач",
                password = "локальний-пароль",
                website = "",
                category = "Інше",
                notes = "",
                isMarked = false,
                updatedAt = 1L,
                syncStatus = SyncStatus.SYNCED
            )
        )
        remote.shouldFail = true

        val result = repository.observePasswords().first()

        assertEquals("Пошта", result.single().serviceName)
    }

    @Test
    fun markingWithoutNetworkKeepsLocalChangePending() = runTest {
        dao.upsert(
            PasswordEntryEntity(
                id = 7,
                serviceName = "Пошта",
                username = "користувач",
                password = "локальний-пароль",
                website = "",
                category = "Інше",
                notes = "",
                isMarked = false,
                updatedAt = 0L,
                syncStatus = SyncStatus.SYNCED
            )
        )
        remote.shouldFail = true

        repository.setMarked(7, true)

        val updated = dao.getById(7)
        assertEquals(true, updated?.isMarked)
        assertEquals(SyncStatus.PENDING, updated?.syncStatus)
        assertTrue(syncScheduled)
    }
}

private class FakePasswordEntryDao : PasswordEntryDao {
    private val rows = MutableStateFlow<Map<Int, PasswordEntryEntity>>(emptyMap())

    override fun observeAll(): Flow<List<PasswordEntryEntity>> = rows.map { entries ->
        entries.values.sortedByDescending(PasswordEntryEntity::updatedAt)
    }

    override fun observeById(id: Int): Flow<PasswordEntryEntity?> = rows.map { it[id] }

    override suspend fun getById(id: Int): PasswordEntryEntity? = rows.value[id]

    override suspend fun getPending(): List<PasswordEntryEntity> =
        rows.value.values.filter { it.syncStatus == SyncStatus.PENDING }

    override suspend fun nextLocalId(): Int =
        (rows.value.keys.filter { it < 0 }.minOrNull() ?: 0) - 1

    override suspend fun upsert(password: PasswordEntryEntity) {
        rows.update { it + (password.id to password) }
    }

    override suspend fun upsertAll(passwords: List<PasswordEntryEntity>) {
        rows.update { it + passwords.associateBy(PasswordEntryEntity::id) }
    }

    override suspend fun markSynced(id: Int, updatedAt: Long) {
        rows.update { entries ->
            val current = entries[id]
            if (current != null && current.updatedAt == updatedAt) {
                entries + (id to current.copy(syncStatus = SyncStatus.SYNCED))
            } else {
                entries
            }
        }
    }
}

private class FakePasswordRemoteDataSource : PasswordRemoteDataSource {
    var shouldFail = false
    private val passwords = mutableMapOf<Int, PasswordEntryDto>()

    override suspend fun fetchPasswords(): List<PasswordEntryDto> {
        if (shouldFail) throw DataError.NoConnection()
        return passwords.values.toList()
    }

    override suspend fun pushPassword(password: PasswordEntryDto) {
        if (shouldFail) throw DataError.NoConnection()
        passwords[checkNotNull(password.id)] = password
    }
}
