package com.example.passwordmanager.domain.usecase

import com.example.passwordmanager.domain.model.PasswordEntry
import com.example.passwordmanager.domain.repository.PasswordRepository
import kotlinx.coroutines.flow.Flow

class ObservePasswordUseCase(
    private val passwordRepository: PasswordRepository
) {
    operator fun invoke(id: Int): Flow<PasswordEntry?> =
        passwordRepository.observePassword(id)
}
