package com.example.passwordmanager.domain.model

data class PasswordEntry(
    val id: Int,
    val serviceName: String,
    val username: String,
    val category: String
)