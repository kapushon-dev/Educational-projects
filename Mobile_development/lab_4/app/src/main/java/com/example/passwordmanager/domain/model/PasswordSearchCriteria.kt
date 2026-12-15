package com.example.passwordmanager.domain.model

data class PasswordSearchCriteria(
    val query: String = "",
    val category: String? = null
)