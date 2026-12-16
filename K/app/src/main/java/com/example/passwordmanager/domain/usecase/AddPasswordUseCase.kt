package com.example.passwordmanager.domain.usecase

import com.example.passwordmanager.domain.model.PasswordEntry
import com.example.passwordmanager.domain.repository.PasswordRepository

/** Види помилок перевірки полів нового запису. */
enum class AddPasswordValidationError {
    SERVICE_NAME,
    USERNAME,
    PASSWORD
}

/** Правила перевірки та значення за замовчуванням для нового запису. */
object AddPasswordConstants {
    const val MIN_SERVICE_LENGTH = 2
    const val MAX_SERVICE_LENGTH = 50
    const val DEFAULT_CATEGORY = "Інше"
}

/** Повідомляє, яке поле нового запису не пройшло перевірку. */
class AddPasswordValidationException(
    val reason: AddPasswordValidationError
) : IllegalArgumentException()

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
        if (normalizedServiceName.length !in AddPasswordConstants.MIN_SERVICE_LENGTH..
            AddPasswordConstants.MAX_SERVICE_LENGTH
        ) {
            throw AddPasswordValidationException(AddPasswordValidationError.SERVICE_NAME)
        }
        if (normalizedUsername.isEmpty()) {
            throw AddPasswordValidationException(AddPasswordValidationError.USERNAME)
        }
        if (password.isBlank()) {
            throw AddPasswordValidationException(AddPasswordValidationError.PASSWORD)
        }

        passwordRepository.addPassword(
            PasswordEntry(
                id = 0,
                serviceName = normalizedServiceName,
                username = normalizedUsername,
                password = password,
                website = website.trim(),
                category = category.trim().ifEmpty { AddPasswordConstants.DEFAULT_CATEGORY },
                notes = notes.trim()
            )
        )
    }
}
