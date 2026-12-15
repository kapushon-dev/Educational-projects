package com.example.passwordmanager.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [PasswordEntryEntity::class], version = 1, exportSchema = true)
@TypeConverters(PasswordEntryConverters::class)
abstract class PasswordDatabase : RoomDatabase() {
    abstract fun passwordEntryDao(): PasswordEntryDao
}
