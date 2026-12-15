package com.example.passwordmanager.data.repository

import com.example.passwordmanager.data.local.PasswordEntryDao
import com.example.passwordmanager.data.local.PasswordEntryEntity
import com.example.passwordmanager.data.local.SyncStatus
import com.example.passwordmanager.data.mapper.toDomain
import com.example.passwordmanager.data.mapper.toDto
import com.example.passwordmanager.data.mapper.toEntity
import com.example.passwordmanager.data.remote.PasswordRemoteDataSource
import com.example.passwordmanager.data.remote.safeCall
import com.example.passwordmanager.domain.model.PasswordEntry
import com.example.passwordmanager.domain.repository.PasswordRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class OfflineFirstPasswordRepository(
    private val dao: PasswordEntryDao,
    private val remote: PasswordRemoteDataSource,
    private val scheduleSync: () -> Unit,
    private val clock: () -> Long = System::currentTimeMillis
) : PasswordRepository {
    override fun observePasswords(): Flow<List<PasswordEntry>> = channelFlow {
        val refreshResult = MutableStateFlow<Result<Unit>?>(null)
        launch { refreshResult.value = refresh() }

        combine(dao.observeAll(), refreshResult) { entries, result ->
            when {
                entries.isNotEmpty() -> entries.map { it.toDomain() }
                result == null -> null
                result.isFailure -> throw checkNotNull(result.exceptionOrNull())
                else -> emptyList()
            }
        }.filterNotNull().collect { send(it) }
    }

    override fun observePassword(id: Int): Flow<PasswordEntry?> =
        dao.observeById(id).map { it?.toDomain() }

    override suspend fun addPassword(password: PasswordEntry) {
        val localPassword = password.copy(id = if (password.id == 0) dao.nextLocalId() else password.id)
        val entity = localPassword.toEntity(SyncStatus.PENDING, clock())
        dao.upsert(entity)
        pushOrSchedule(entity)
    }

    override suspend fun setMarked(id: Int, marked: Boolean) {
        val current = dao.getById(id) ?: return
        val updated = current.copy(
            isMarked = marked,
            updatedAt = clock(),
            syncStatus = SyncStatus.PENDING
        )
        dao.upsert(updated)
        pushOrSchedule(updated)
    }

    suspend fun refresh(): Result<Unit> {
        val result = safeCall {
            pushAllPending()
            val pendingIds = dao.getPending().map { it.id }.toSet()
            val fetched = remote.fetchPasswords()
                .map { it.toEntity() }
                .filterNot { it.id in pendingIds }
            dao.upsertAll(fetched)
        }

        if (result.isFailure && dao.getPending().isNotEmpty()) {
            scheduleSync()
        }
        return result
    }

    suspend fun syncPending(): Result<Unit> = safeCall { pushAllPending() }

    private suspend fun pushAllPending() {
        dao.getPending().forEach { entity ->
            remote.pushPassword(entity.toDto())
            dao.markSynced(entity.id, entity.updatedAt)
        }
    }

    private suspend fun pushOrSchedule(entity: PasswordEntryEntity) {
        safeCall { remote.pushPassword(entity.toDto()) }
            .onSuccess { dao.markSynced(entity.id, entity.updatedAt) }
            .onFailure { scheduleSync() }
    }
}
