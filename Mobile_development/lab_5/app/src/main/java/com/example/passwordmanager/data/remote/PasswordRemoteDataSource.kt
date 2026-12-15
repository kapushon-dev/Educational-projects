package com.example.passwordmanager.data.remote

import com.example.passwordmanager.data.remote.dto.PasswordEntryDto
import kotlinx.coroutines.CancellationException

interface PasswordRemoteDataSource {
    suspend fun fetchPasswords(): List<PasswordEntryDto>

    suspend fun pushPassword(password: PasswordEntryDto)
}

suspend fun <T> safeRemoteCall(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Result.failure(error)
    }
