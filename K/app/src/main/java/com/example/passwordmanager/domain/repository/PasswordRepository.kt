package com.example.passwordmanager.domain.repository

import com.example.passwordmanager.domain.model.PasswordEntry
import kotlinx.coroutines.flow.Flow

interface PasswordRepository {
    fun observePasswords(): Flow<List<PasswordEntry>>

    fun observePassword(id: Int): Flow<PasswordEntry?>

    suspend fun addPassword(password: PasswordEntry)

    suspend fun setMarked(id: Int, marked: Boolean)

    /**
     * Замінює пароль запису та фіксує дату останньої зміни.
     * Використовується лише для підтримуваної автоматичної ротації.
     */
    suspend fun changePassword(id: Int, newPassword: String)
}
