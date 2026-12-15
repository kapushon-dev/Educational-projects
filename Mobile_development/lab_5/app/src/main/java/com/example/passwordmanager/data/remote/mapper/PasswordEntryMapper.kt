package com.example.passwordmanager.data.remote.mapper

import com.example.passwordmanager.data.remote.dto.PasswordEntryDto
import com.example.passwordmanager.domain.model.PasswordEntry

fun PasswordEntryDto.toDomain(): PasswordEntry = PasswordEntry(
    id = id ?: 0,
    serviceName = serviceName?.takeIf(String::isNotBlank) ?: "Без назви",
    username = username.orEmpty(),
    password = password.orEmpty(),
    website = website.orEmpty(),
    category = category?.takeIf(String::isNotBlank) ?: "Інше",
    notes = notes.orEmpty(),
    isMarked = isMarked
)
