package com.example.passwordmanager.data.local.database

import androidx.room.Entity
import androidx.room.ColumnInfo
import androidx.room.PrimaryKey

@Entity(tableName = "vault_security")
data class VaultSecurityEntity(
    @PrimaryKey val id: Int,
    val passphraseSalt: ByteArray,
    val passphraseNonce: ByteArray,
    val passphraseWrappedKey: ByteArray,
    val biometricNonce: ByteArray?,
    val biometricWrappedKey: ByteArray?,
    @ColumnInfo(defaultValue = "0") val isDataEncrypted: Boolean = false,
    /** Ключ сховища, обгорнутий другим кодом доступу; null, якщо другий код не задано. */
    val secondarySalt: ByteArray? = null,
    val secondaryNonce: ByteArray? = null,
    val secondaryWrappedKey: ByteArray? = null
)
