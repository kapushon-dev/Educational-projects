package com.example.passwordmanager.data.local.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface RotationSettingsDao {
    @Query("SELECT * FROM rotation_settings WHERE id = :id")
    fun observe(id: Int): Flow<RotationSettingsEntity?>

    @Query("SELECT * FROM rotation_settings WHERE id = :id")
    suspend fun get(id: Int): RotationSettingsEntity?

    @Upsert
    suspend fun save(settings: RotationSettingsEntity)
}
