package com.example.passwordmanager.domain.model

/**
 * Запис сховища. Пароль ніколи не потрапляє у [toString], щоб випадкове
 * журналювання не розкрило секрет.
 */
data class PasswordEntry(
    val id: Int,
    val serviceName: String,
    val username: String,
    val password: String,
    val website: String,
    val category: String,
    val notes: String,
    val isMarked: Boolean = false,
    val lastChangedAtMillis: Long = 0L
) {
    fun maskedPassword(): String = PasswordEntryConstants.MASKED_PASSWORD

    override fun toString(): String =
        "PasswordEntry(id=$id, serviceName=$serviceName, username=$username, " +
            "password=${PasswordEntryConstants.MASKED_PASSWORD}, website=$website, " +
            "category=$category, notes=$notes, isMarked=$isMarked, " +
            "lastChangedAtMillis=$lastChangedAtMillis)"
}
