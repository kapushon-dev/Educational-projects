package com.example.passwordmanager.data.remote.supabase

import com.example.passwordmanager.data.remote.DataError
import com.example.passwordmanager.data.remote.PasswordRemoteDataSource
import com.example.passwordmanager.data.remote.dto.PasswordEntryDto
import com.example.passwordmanager.data.remote.toDataError
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.exceptions.UnauthorizedRestException
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.CancellationException

class SupabasePasswordRemoteDataSource(
    private val client: SupabaseClient
) : PasswordRemoteDataSource {
    override suspend fun fetchPasswords(): List<PasswordEntryDto> = mapSupabaseErrors {
        client.from(TABLE_NAME).select().decodeList<PasswordEntryDto>()
    }

    override suspend fun pushPassword(password: PasswordEntryDto) {
        mapSupabaseErrors {
            client.from(TABLE_NAME).upsert(value = password)
        }
    }

    private suspend fun <T> mapSupabaseErrors(block: suspend () -> T): T = try {
        block()
    } catch (error: CancellationException) {
        throw error
    } catch (error: UnauthorizedRestException) {
        throw DataError.Unauthorized(error)
    } catch (error: RestException) {
        if (error.statusCode == 401) {
            throw DataError.Unauthorized(error)
        }
        throw DataError.Server(error.statusCode, error)
    } catch (error: Exception) {
        throw error.toDataError()
    }

    private companion object {
        const val TABLE_NAME = "password_entries"
    }
}
