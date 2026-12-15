package com.example.passwordmanager.data.mapper

import com.example.passwordmanager.data.local.PasswordEntryEntity
import com.example.passwordmanager.data.local.SyncStatus
import com.example.passwordmanager.data.remote.dto.PasswordEntryDto
import com.example.passwordmanager.domain.model.PasswordEntry

fun PasswordEntryDto.toEntity(): PasswordEntryEntity = PasswordEntryEntity(
    id = id ?: 0,
    serviceName = serviceName?.takeIf(String::isNotBlank) ?: "Без назви",
    username = username.orEmpty(),
    password = password.orEmpty(),
    website = website.orEmpty(),
    category = category?.takeIf(String::isNotBlank) ?: "Інше",
    notes = notes.orEmpty(),
    isMarked = isMarked,
    updatedAt = updatedAt,
    syncStatus = SyncStatus.SYNCED
)

fun PasswordEntryEntity.toDomain(): PasswordEntry = PasswordEntry(
    id = id,
    serviceName = serviceName,
    username = username,
    password = password,
    website = website,
    category = category,
    notes = notes,
    isMarked = isMarked
)

fun PasswordEntryEntity.toDto(): PasswordEntryDto = PasswordEntryDto(
    id = id,
    serviceName = serviceName,
    username = username,
    password = password,
    website = website,
    category = category,
    notes = notes,
    isMarked = isMarked,
    updatedAt = updatedAt
)

fun PasswordEntry.toEntity(status: SyncStatus, updatedAt: Long): PasswordEntryEntity =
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
        syncStatus = status
    )
