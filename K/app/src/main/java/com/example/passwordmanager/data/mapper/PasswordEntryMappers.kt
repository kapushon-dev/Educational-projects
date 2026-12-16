package com.example.passwordmanager.data.mapper

import com.example.passwordmanager.data.local.database.PasswordEntryEntity
import com.example.passwordmanager.domain.model.PasswordEntry

fun PasswordEntryEntity.toDomain(): PasswordEntry = PasswordEntry(
    id = id,
    serviceName = serviceName,
    username = username,
    password = password,
    website = website,
    category = category,
    notes = notes,
    isMarked = isMarked,
    lastChangedAtMillis = lastChangedAtMillis
)

fun PasswordEntry.toEntity(updatedAt: Long): PasswordEntryEntity =
    PasswordEntryEntity(
        id = id,
        serviceName = serviceName,
        username = username,
        password = password,
        website = website,
        category = category,
        notes = notes,
        isMarked = isMarked,
        updatedAt = updatedAt,
        lastChangedAtMillis = lastChangedAtMillis
    )
