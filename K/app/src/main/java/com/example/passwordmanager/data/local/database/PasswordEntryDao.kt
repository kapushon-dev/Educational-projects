package com.example.passwordmanager.data.local.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PasswordEntryDao {
    @Query("SELECT * FROM password_entries ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<PasswordEntryEntity>>

    @Query("SELECT * FROM password_entries WHERE id = :id")
    fun observeById(id: Int): Flow<PasswordEntryEntity?>

    @Query("SELECT * FROM password_entries WHERE id = :id")
    suspend fun getById(id: Int): PasswordEntryEntity?

    @Query("SELECT * FROM password_entries")
    suspend fun getAll(): List<PasswordEntryEntity>

    @Query("SELECT COALESCE(MIN(id), 0) - 1 FROM password_entries WHERE id < 0")
    suspend fun nextLocalId(): Int

    @Upsert
    suspend fun upsert(password: PasswordEntryEntity)

    @Transaction
    @Upsert
    suspend fun upsertAll(passwords: List<PasswordEntryEntity>)
}
