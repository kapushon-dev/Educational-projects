package com.example.passwordmanager.domain.model

data class PasswordEntry(
    val id: Int,
    val serviceName: String,
    val username: String,
    val password: String,
    val website: String,
    val category: String,
    val notes: String,
    val isMarked: Boolean = false
) {
    fun maskedPassword(): String = "••••••••"

    override fun toString(): String =
        "PasswordEntry(id=$id, serviceName=$serviceName, username=$username, " +
            "password=••••••••, website=$website, category=$category, notes=$notes, " +
            "isMarked=$isMarked)"
}