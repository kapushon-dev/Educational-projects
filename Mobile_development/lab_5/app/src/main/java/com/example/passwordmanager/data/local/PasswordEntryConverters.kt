package com.example.passwordmanager.data.local

import androidx.room.TypeConverter

class PasswordEntryConverters {
    @TypeConverter
    fun fromSyncStatus(status: SyncStatus): String = status.name

    @TypeConverter
    fun toSyncStatus(value: String): SyncStatus = SyncStatus.valueOf(value)
}
