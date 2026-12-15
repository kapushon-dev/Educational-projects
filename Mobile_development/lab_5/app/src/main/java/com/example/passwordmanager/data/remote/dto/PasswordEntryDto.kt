package com.example.passwordmanager.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PasswordEntryDto(
    val id: Int? = null,
    @SerialName("service_name") val serviceName: String? = null,
    val username: String? = null,
    val password: String? = null,
    val website: String? = null,
    val category: String? = null,
    val notes: String? = null,
    @SerialName("is_marked") val isMarked: Boolean = false,
    @SerialName("updated_at") val updatedAt: Long = 0L
)
