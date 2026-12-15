package com.example.passwordmanager.di

import com.example.passwordmanager.BuildConfig
import com.example.passwordmanager.data.remote.PasswordRemoteDataSource
import com.example.passwordmanager.data.remote.supabase.SupabasePasswordRemoteDataSource
import com.example.passwordmanager.data.repository.InMemoryPasswordRepository
import com.example.passwordmanager.domain.usecase.AddPasswordUseCase
import com.example.passwordmanager.domain.usecase.ObservePasswordUseCase
import com.example.passwordmanager.domain.usecase.ObservePasswordsUseCase
import com.example.passwordmanager.domain.usecase.SearchPasswordsUseCase
import com.example.passwordmanager.domain.usecase.SetPasswordMarkedUseCase
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.serializer.KotlinXSerializer
import kotlinx.serialization.json.Json

class AppContainer {
    val passwordRemoteDataSource: PasswordRemoteDataSource by lazy {
        val client = createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_ANON_KEY,
        ) {
            defaultSerializer = KotlinXSerializer(Json { ignoreUnknownKeys = true })
            install(Postgrest)
        }
        SupabasePasswordRemoteDataSource(client)
    }

    val passwordRepository = InMemoryPasswordRepository()
    val observePasswords = ObservePasswordsUseCase(passwordRepository)
    val observePassword = ObservePasswordUseCase(passwordRepository)
    val setPasswordMarked = SetPasswordMarkedUseCase(passwordRepository)
    val addPassword = AddPasswordUseCase(passwordRepository)
    val searchPasswords = SearchPasswordsUseCase(passwordRepository)
}
