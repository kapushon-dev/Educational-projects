package com.example.passwordmanager.data.repository

import com.example.passwordmanager.data.local.sampleItems
import com.example.passwordmanager.domain.model.PasswordEntry
import com.example.passwordmanager.domain.repository.PasswordRepository
import java.io.IOException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class InMemoryPasswordRepository(
    initialPasswords: List<PasswordEntry> = sampleItems
) : PasswordRepository {
    private val passwords = MutableStateFlow(initialPasswords.toList())
    private val writeMutex = Mutex()
    private var nextId = (initialPasswords.maxOfOrNull { it.id } ?: 0) + 1

    @Volatile
    var shouldFail: Boolean = false

    override fun observePasswords(): Flow<List<PasswordEntry>> = passwords
        .onStart {
            delay(400)
            if (shouldFail) throw IOException("Не вдалося завантажити список паролів")
        }

    override fun observePassword(id: Int): Flow<PasswordEntry?> = passwords
        .map { entries -> entries.firstOrNull { it.id == id } }
        .onStart { delay(300) }

    override suspend fun addPassword(password: PasswordEntry) {
        delay(400)
        writeMutex.withLock {
            val newPassword = password.copy(id = nextId++)
            passwords.update { current -> current + newPassword }
        }
    }

    override suspend fun setMarked(id: Int, marked: Boolean) {
        passwords.update { entries ->
            entries.map { password ->
                if (password.id == id) password.copy(isMarked = marked) else password
            }
        }
    }
}