package com.example.passwordmanager.data.model

data class Password(
    val id: Int,
    val serviceName: String,
    val username: String,
    private val password: String,
    val website: String,
    val category: String,
    val notes: String
) {
    fun maskedPassword(): String = "••••••••"

    override fun toString(): String =
        "Password(id=$id, serviceName=$serviceName, username=$username, " +
            "password=••••••••, website=$website, category=$category, notes=$notes)"
}
