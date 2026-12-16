package com.example.passwordmanager.data.local.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface VaultSecurityDao {
    @Query("SELECT * FROM vault_security WHERE id = :id")
    suspend fun getById(id: Int): VaultSecurityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(entity: VaultSecurityEntity)
}
