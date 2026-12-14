
package com.phytotick.mobile.data.local.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseMigrations {
    val MIGRATION_1_2 =
        object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Старый кеш не имеет привязки к Firebase UID.
                db.execSQL("DELETE FROM care_records")
                db.execSQL("DELETE FROM care_schedules")
                db.execSQL("DELETE FROM plants")

                // Добавляем владельца данных.
                db.execSQL(
                    """
                    ALTER TABLE plants
                    ADD COLUMN ownerUid TEXT NOT NULL DEFAULT ''
                    """.trimIndent(),
                )

                db.execSQL(
                    """
                    ALTER TABLE care_records
                    ADD COLUMN ownerUid TEXT NOT NULL DEFAULT ''
                    """.trimIndent(),
                )

                db.execSQL(
                    """
                    ALTER TABLE care_schedules
                    ADD COLUMN ownerUid TEXT NOT NULL DEFAULT ''
                    """.trimIndent(),
                )

                // Удаляем старые индексы.
                db.execSQL("DROP INDEX IF EXISTS index_plants_name")
                db.execSQL("DROP INDEX IF EXISTS index_care_records_plantId")
                db.execSQL("DROP INDEX IF EXISTS index_care_schedules_plantId")

                // Создаём новые индексы.
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_plants_ownerUid " +
                        "ON plants(ownerUid)",
                )

                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_plants_ownerUid_name " +
                        "ON plants(ownerUid, name)",
                )

                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS " +
                        "index_care_records_ownerUid_plantId_occurredAt " +
                        "ON care_records(ownerUid, plantId, occurredAt)",
                )

                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS " +
                        "index_care_schedules_ownerUid_plantId " +
                        "ON care_schedules(ownerUid, plantId)",
                )
            }
        }
}
