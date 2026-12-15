package com.example.passwordmanager.domain.usecase

import com.example.passwordmanager.domain.model.PasswordEntry
import com.example.passwordmanager.domain.repository.PasswordRepository
import kotlinx.coroutines.flow.Flow

class ObservePasswordsUseCase(
    private val passwordRepository: PasswordRepository
) {
    operator fun invoke(): Flow<List<PasswordEntry>> =
        passwordRepository.observePasswords()
}
