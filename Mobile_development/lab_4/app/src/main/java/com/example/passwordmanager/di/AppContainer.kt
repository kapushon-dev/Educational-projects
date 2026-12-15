package com.example.passwordmanager.di

import com.example.passwordmanager.data.repository.InMemoryPasswordRepository
import com.example.passwordmanager.domain.usecase.AddPasswordUseCase
import com.example.passwordmanager.domain.usecase.ObservePasswordUseCase
import com.example.passwordmanager.domain.usecase.ObservePasswordsUseCase
import com.example.passwordmanager.domain.usecase.SearchPasswordsUseCase
import com.example.passwordmanager.domain.usecase.SetPasswordMarkedUseCase

class AppContainer {
    val passwordRepository = InMemoryPasswordRepository()
    val observePasswords = ObservePasswordsUseCase(passwordRepository)
    val observePassword = ObservePasswordUseCase(passwordRepository)
    val setPasswordMarked = SetPasswordMarkedUseCase(passwordRepository)
    val addPassword = AddPasswordUseCase(passwordRepository)
    val searchPasswords = SearchPasswordsUseCase(passwordRepository)
}
