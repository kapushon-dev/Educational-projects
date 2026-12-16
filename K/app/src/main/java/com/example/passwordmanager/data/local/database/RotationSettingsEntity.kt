package com.example.passwordmanager.data.local.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Єдиний локальний рядок із політикою строку дії паролів. */
@Entity(tableName = "rotation_settings")
data class RotationSettingsEntity(
    @PrimaryKey val id: Int,
    val intervalDays: Int,
    val remindersEnabled: Boolean
)
