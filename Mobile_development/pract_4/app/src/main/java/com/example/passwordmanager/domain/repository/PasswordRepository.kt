package com.example.passwordmanager.domain.repository

import com.example.passwordmanager.domain.model.PasswordEntry

interface PasswordRepository {
    suspend fun getPasswords(): List<PasswordEntry>
}