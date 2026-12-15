package com.example.passwordmanager.di

import android.content.Context
import androidx.room.Room
import com.example.passwordmanager.BuildConfig
import com.example.passwordmanager.data.local.PasswordDatabase
import com.example.passwordmanager.data.remote.DataError
import com.example.passwordmanager.data.remote.PasswordRemoteDataSource
import com.example.passwordmanager.data.remote.dto.PasswordEntryDto
import com.example.passwordmanager.data.remote.supabase.SupabasePasswordRemoteDataSource
import com.example.passwordmanager.data.repository.OfflineFirstPasswordRepository
import com.example.passwordmanager.data.sync.PasswordSyncWorker
import com.example.passwordmanager.domain.repository.PasswordRepository
import com.example.passwordmanager.domain.usecase.AddPasswordUseCase
import com.example.passwordmanager.domain.usecase.ObservePasswordUseCase
import com.example.passwordmanager.domain.usecase.ObservePasswordsUseCase
import com.example.passwordmanager.domain.usecase.SearchPasswordsUseCase
import com.example.passwordmanager.domain.usecase.SetPasswordMarkedUseCase
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.serializer.KotlinXSerializer
import kotlinx.serialization.json.Json

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val database by lazy {
        Room.databaseBuilder(
            appContext,
            PasswordDatabase::class.java,
            DATABASE_NAME
        ).build()
    }

    val offlineFirstPasswordRepository by lazy {
        OfflineFirstPasswordRepository(
            dao = database.passwordEntryDao(),
            remote = createRemoteDataSource(),
            scheduleSync = { PasswordSyncWorker.enqueue(appContext) }
        )
    }

    val passwordRepository: PasswordRepository by lazy { offlineFirstPasswordRepository }

    val observePasswords by lazy { ObservePasswordsUseCase(passwordRepository) }
    val observePassword by lazy { ObservePasswordUseCase(passwordRepository) }
    val setPasswordMarked by lazy { SetPasswordMarkedUseCase(passwordRepository) }
    val addPassword by lazy { AddPasswordUseCase(passwordRepository) }
    val searchPasswords by lazy { SearchPasswordsUseCase(passwordRepository) }

    private fun createRemoteDataSource(): PasswordRemoteDataSource {
        val url = BuildConfig.SUPABASE_URL
        val key = BuildConfig.SUPABASE_ANON_KEY
        if (url.isBlank() || key.isBlank()) {
            return object : PasswordRemoteDataSource {
                private fun configurationError() = DataError.Unknown(
                    cause = IllegalStateException(
                        "Налаштуйте SUPABASE_URL і SUPABASE_ANON_KEY у local.properties"
                    ),
                    message = "Додайте SUPABASE_URL і SUPABASE_ANON_KEY у local.properties"
                )

                override suspend fun fetchPasswords(): List<PasswordEntryDto> =
                    throw configurationError()

                override suspend fun pushPassword(password: PasswordEntryDto) {
                    throw configurationError()
                }
            }
        }

        val client = createSupabaseClient(
            supabaseUrl = url,
            supabaseKey = key
        ) {
            defaultSerializer = KotlinXSerializer(
                Json {
                    ignoreUnknownKeys = true
                    encodeDefaults = true
                }
            )
            install(Postgrest)
        }
        return SupabasePasswordRemoteDataSource(client)
    }

    private companion object {
        const val DATABASE_NAME = "passwords.db"
    }
}
