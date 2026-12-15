package com.example.passwordmanager.domain.usecase

import com.example.passwordmanager.domain.repository.PasswordRepository

class SetPasswordMarkedUseCase(
    private val passwordRepository: PasswordRepository
) {
    suspend operator fun invoke(id: Int, marked: Boolean) {
        passwordRepository.setMarked(id, marked)
    }
}
