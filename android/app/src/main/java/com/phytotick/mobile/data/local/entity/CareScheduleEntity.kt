
package com.phytotick.mobile.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant

@Entity(
    tableName = "care_schedules",
    indices = [
        Index(
            value = ["ownerUid", "plantId"],
            unique = true,
        ),
    ],
)
data class CareScheduleEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(defaultValue = "''")
    val ownerUid: String,
    val plantId: String,
    val wateringIntervalDays: Int?,
    val fertilizingIntervalDays: Int?,
    val nextWateringAt: Instant?,
    val nextFertilizingAt: Instant?,
    val enabled: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant,
    val version: Int,
)
