package com.example.passwordmanager.data.repository

import com.example.passwordmanager.data.model.Password
import com.example.passwordmanager.data.sampleItems
import com.example.passwordmanager.domain.model.PasswordEntry
import com.example.passwordmanager.domain.repository.PasswordRepository

class InMemoryPasswordRepository(
    private val passwords: List<Password> = sampleItems
) : PasswordRepository {
    override suspend fun getPasswords(): List<PasswordEntry> = passwords.map { password ->
        PasswordEntry(
            id = password.id,
            serviceName = password.serviceName,
            username = password.username,
            category = password.category
        )
    }
}