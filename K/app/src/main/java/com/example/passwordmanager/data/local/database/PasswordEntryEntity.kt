package com.example.passwordmanager.data.local.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "password_entries")
data class PasswordEntryEntity(
    @PrimaryKey val id: Int,
    val serviceName: String,
    val username: String,
    val password: String,
    val website: String,
    val category: String,
    val notes: String,
    val isMarked: Boolean,
    val updatedAt: Long,
    val lastChangedAtMillis: Long
)
