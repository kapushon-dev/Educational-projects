package com.example.passwordmanager.domain.usecase

import com.example.passwordmanager.domain.model.PasswordEntry
import com.example.passwordmanager.domain.repository.PasswordRepository

class AddPasswordUseCase(
    private val passwordRepository: PasswordRepository
) {
    suspend operator fun invoke(
        serviceName: String,
        username: String,
        password: String,
        website: String,
        category: String,
        notes: String
    ) {
        val normalizedServiceName = serviceName.trim()
        val normalizedUsername = username.trim()
        require(normalizedServiceName.length in MIN_SERVICE_LENGTH..MAX_SERVICE_LENGTH) {
            "Назва сервісу має містити від $MIN_SERVICE_LENGTH до $MAX_SERVICE_LENGTH символів"
        }
        require(normalizedUsername.isNotEmpty()) {
            "Укажіть логін"
        }
        require(password.isNotBlank()) {
            "Укажіть пароль"
        }

        passwordRepository.addPassword(
            PasswordEntry(
                id = 0,
                serviceName = normalizedServiceName,
                username = normalizedUsername,
                password = password,
                website = website.trim(),
                category = category.trim().ifEmpty { DEFAULT_CATEGORY },
                notes = notes.trim()
            )
        )
    }

    private companion object {
        const val MIN_SERVICE_LENGTH = 2
        const val MAX_SERVICE_LENGTH = 50
        const val DEFAULT_CATEGORY = "Інше"
    }
}
