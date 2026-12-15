package com.example.passwordmanager.data.remote.supabase

import com.example.passwordmanager.data.remote.PasswordRemoteDataSource
import com.example.passwordmanager.data.remote.dto.PasswordEntryDto
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from

class SupabasePasswordRemoteDataSource(
    private val client: SupabaseClient
) : PasswordRemoteDataSource {
    override suspend fun fetchPasswords(): List<PasswordEntryDto> =
        client.from(TABLE_NAME).select().decodeList<PasswordEntryDto>()

    private companion object {
        const val TABLE_NAME = "password_entries"
    }
}
