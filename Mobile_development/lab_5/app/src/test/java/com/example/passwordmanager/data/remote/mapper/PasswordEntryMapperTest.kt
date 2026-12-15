package com.example.passwordmanager.data.remote.mapper

import com.example.passwordmanager.data.remote.dto.PasswordEntryDto
import com.example.passwordmanager.domain.model.PasswordEntry
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import org.junit.Assert.assertEquals
import org.junit.Test

class PasswordEntryMapperTest {
    @Test
    fun decodesServerNamesAndMapsToDomainModel() {
        val dto = Json { ignoreUnknownKeys = true }.decodeFromString<PasswordEntryDto>(
            """{"id":7,"service_name":"Пошта","username":"demo","password":"test-only","unexpected":true}"""
        )

        assertEquals(
            PasswordEntry(
                id = 7,
                serviceName = "Пошта",
                username = "demo",
                password = "test-only",
                website = "",
                category = "Інше",
                notes = "",
                isMarked = false
            ),
            dto.toDomain()
        )
    }

    @Test
    fun missingFieldsUseSafeDefaults() {
        assertEquals(
            PasswordEntry(
                id = 0,
                serviceName = "Без назви",
                username = "",
                password = "",
                website = "",
                category = "Інше",
                notes = "",
                isMarked = false
            ),
            PasswordEntryDto().toDomain()
        )
    }
}
