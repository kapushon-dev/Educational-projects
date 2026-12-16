package com.example.passwordmanager.data.local.database

import androidx.room.Database
import androidx.room.migration.Migration
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

private const val PREVIOUS_SCHEMA_VERSION = 1
private const val CLOUD_SYNC_SCHEMA_VERSION = 2
private const val HEIR_SCHEMA_VERSION = 3
private const val VAULT_SECURITY_SCHEMA_VERSION = 4
private const val ROTATION_SETTINGS_SCHEMA_VERSION = 5
private const val HEIR_KEY_WRAPPING_SCHEMA_VERSION = 6
private const val SECONDARY_CODE_SCHEMA_VERSION = 7
private const val CURRENT_SCHEMA_VERSION = 7

/** Локальна база записів менеджера паролів. */
@Database(
    entities = [
        PasswordEntryEntity::class,
        VaultSecurityEntity::class,
        RotationSettingsEntity::class
    ],
    version = CURRENT_SCHEMA_VERSION,
    exportSchema = true
)
abstract class PasswordDatabase : RoomDatabase() {
    abstract fun passwordEntryDao(): PasswordEntryDao
    abstract fun vaultSecurityDao(): VaultSecurityDao
    abstract fun rotationSettingsDao(): RotationSettingsDao

    companion object {
        /** Прибирає поле синхронізації, зберігаючи локальні записи. */
        val MIGRATION_1_2 = object : Migration(
            PREVIOUS_SCHEMA_VERSION,
            CLOUD_SYNC_SCHEMA_VERSION
        ) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE password_entries_new (
                        id INTEGER NOT NULL,
                        serviceName TEXT NOT NULL,
                        username TEXT NOT NULL,
                        password TEXT NOT NULL,
                        website TEXT NOT NULL,
                        category TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        isMarked INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT INTO password_entries_new (
                        id, serviceName, username, password, website,
                        category, notes, isMarked, updatedAt
                    )
                    SELECT
                        id, serviceName, username, password, website,
                        category, notes, isMarked, updatedAt
                    FROM password_entries
                    """.trimIndent()
                )
                database.execSQL("DROP TABLE password_entries")
                database.execSQL(
                    "ALTER TABLE password_entries_new RENAME TO password_entries"
                )
            }
        }

        /** Додає обгортки ключа сховища (використовувались режимом спадкоємця). */
        val MIGRATION_5_6 = object : Migration(
            ROTATION_SETTINGS_SCHEMA_VERSION,
            HEIR_KEY_WRAPPING_SCHEMA_VERSION
        ) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `heir_key_wrappings` (
                        `heirId` TEXT NOT NULL,
                        `salt` BLOB NOT NULL,
                        `nonce` BLOB NOT NULL,
                        `wrappedKey` BLOB NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`heirId`)
                    )
                    """.trimIndent()
                )
            }
        }

        /**
         * Замінює режим спадкоємця другим кодом доступу: ключ сховища, обгорнутий
         * другим кодом, зберігається в метаданих сховища, а таблиці спадкоємців видаляються.
         */
        val MIGRATION_6_7 = object : Migration(
            HEIR_KEY_WRAPPING_SCHEMA_VERSION,
            SECONDARY_CODE_SCHEMA_VERSION
        ) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE vault_security ADD COLUMN secondarySalt BLOB")
                database.execSQL("ALTER TABLE vault_security ADD COLUMN secondaryNonce BLOB")
                database.execSQL("ALTER TABLE vault_security ADD COLUMN secondaryWrappedKey BLOB")
                database.execSQL("DROP TABLE IF EXISTS heir_key_wrappings")
                database.execSQL("DROP TABLE IF EXISTS heir_access_requests")
                database.execSQL("DROP TABLE IF EXISTS trusted_heirs")
            }
        }

        /** Додає локальні метадані захищеного сховища. */
        val MIGRATION_2_3 = object : Migration(
            CLOUD_SYNC_SCHEMA_VERSION,
            HEIR_SCHEMA_VERSION
        ) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE vault_security (
                        id INTEGER NOT NULL,
                        passphraseSalt BLOB NOT NULL,
                        passphraseNonce BLOB NOT NULL,
                        passphraseWrappedKey BLOB NOT NULL,
                        biometricNonce BLOB,
                        biometricWrappedKey BLOB,
                        isDataEncrypted INTEGER NOT NULL DEFAULT 0,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent()
                )
            }
        }

        /** Додає локальне налаштування довіреної особи та запити аварійного доступу. */
        val MIGRATION_3_4 = object : Migration(
            HEIR_SCHEMA_VERSION,
            VAULT_SECURITY_SCHEMA_VERSION
        ) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE trusted_heirs (
                        id TEXT NOT NULL,
                        displayName TEXT NOT NULL,
                        confirmationCodeHash TEXT NOT NULL,
                        createdAtMillis INTEGER NOT NULL,
                        isEnabled INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    CREATE TABLE heir_access_requests (
                        id TEXT NOT NULL,
                        heirId TEXT NOT NULL,
                        requestedAtMillis INTEGER NOT NULL,
                        delayEndsAtMillis INTEGER NOT NULL,
                        statusName TEXT NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent()
                )
            }
        }

        /**
         * Додає дату останньої зміни пароля та локальну політику строку дії.
         * Для наявних записів датою зміни стає час останнього оновлення.
         */
        val MIGRATION_4_5 = object : Migration(
            VAULT_SECURITY_SCHEMA_VERSION,
            ROTATION_SETTINGS_SCHEMA_VERSION
        ) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    ALTER TABLE password_entries
                    ADD COLUMN lastChangedAtMillis INTEGER NOT NULL DEFAULT 0
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    UPDATE password_entries
                    SET lastChangedAtMillis = updatedAt
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    CREATE TABLE rotation_settings (
                        id INTEGER NOT NULL,
                        intervalDays INTEGER NOT NULL,
                        remindersEnabled INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent()
                )
            }
        }
    }
}
