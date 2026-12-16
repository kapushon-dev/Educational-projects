package com.example.passwordmanager.data.repository

import com.example.passwordmanager.core.security.crypto.VaultFieldCipher
import com.example.passwordmanager.core.security.crypto.VaultSession
import com.example.passwordmanager.data.local.database.PasswordEntryDao
import com.example.passwordmanager.data.local.database.PasswordEntryEntity
import com.example.passwordmanager.data.mapper.toDomain
import com.example.passwordmanager.data.mapper.toEntity
import com.example.passwordmanager.domain.model.PasswordEntry
import com.example.passwordmanager.domain.repository.PasswordRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

/** Реалізує сценарії сховища через локальну базу Room. */
class LocalPasswordRepository(
    private val dao: PasswordEntryDao,
    private val fieldCipher: VaultFieldCipher,
    private val session: VaultSession,
    private val clock: () -> Long = System::currentTimeMillis
) : PasswordRepository {
    override fun observePasswords(): Flow<List<PasswordEntry>> =
        combine(dao.observeAll(), session.isUnlocked) { entries, isUnlocked ->
            if (isUnlocked) entries.map { it.decryptEntry() } else emptyList()
        }

    override fun observePassword(id: Int): Flow<PasswordEntry?> =
        combine(dao.observeById(id), session.isUnlocked) { entry, isUnlocked ->
            if (isUnlocked) entry?.decryptEntry() else null
        }

    /** Додає запис у локальну базу та призначає йому локальний ідентифікатор. */
    override suspend fun addPassword(password: PasswordEntry) {
        val timestamp = clock()
        val localPassword = password.copy(
            id = if (password.id == 0) dao.nextLocalId() else password.id,
            lastChangedAtMillis = timestamp
        )
        val entity = localPassword.toEntity(timestamp)
        dao.upsert(entity.encrypted())
    }

    /** Оновлює позначку обраного запису в локальній базі. */
    override suspend fun setMarked(id: Int, marked: Boolean) {
        val current = dao.getById(id) ?: return
        dao.upsert(current.copy(isMarked = marked, updatedAt = clock()))
    }

    /** Зберігає новий пароль і дату зміни, не змінюючи інші поля запису. */
    override suspend fun changePassword(id: Int, newPassword: String) {
        val current = dao.getById(id) ?: return
        val timestamp = clock()
        dao.upsert(
            current.copy(
                password = fieldCipher.encrypt(newPassword),
                updatedAt = timestamp,
                lastChangedAtMillis = timestamp
            )
        )
    }

    private fun PasswordEntryEntity.encrypted() = copy(
        serviceName = fieldCipher.encrypt(serviceName),
        username = fieldCipher.encrypt(username),
        password = fieldCipher.encrypt(password),
        website = fieldCipher.encrypt(website),
        category = fieldCipher.encrypt(category),
        notes = fieldCipher.encrypt(notes)
    )

    private fun PasswordEntryEntity.decryptEntry() = copy(
        serviceName = fieldCipher.decrypt(serviceName),
        username = fieldCipher.decrypt(username),
        password = fieldCipher.decrypt(password),
        website = fieldCipher.decrypt(website),
        category = fieldCipher.decrypt(category),
        notes = fieldCipher.decrypt(notes)
    ).toDomain()
}
