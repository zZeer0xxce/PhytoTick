
package com.phytotick.mobile.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant

@Entity(
    tableName = "care_records",
    indices = [
        Index(value = ["ownerUid", "plantId", "occurredAt"]),
    ],
)
data class CareRecordEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(defaultValue = "''")
    val ownerUid: String,
    val plantId: String,
    val type: String,
    val occurredAt: Instant,
    val note: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
    val version: Int,
)
