
package com.phytotick.mobile.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant

@Entity(
    tableName = "plants",
    indices = [
        Index(value = ["ownerUid"]),
        Index(value = ["ownerUid", "name"]),
    ],
)
data class PlantEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(defaultValue = "''")
    val ownerUid: String,
    val speciesId: String?,
    val name: String,
    val notes: String?,
    val photoKey: String?,
    val addedAt: Instant,
    val updatedAt: Instant,
    val version: Int,
)
