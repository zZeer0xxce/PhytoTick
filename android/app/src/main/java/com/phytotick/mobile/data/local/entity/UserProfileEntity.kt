
package com.phytotick.mobile.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey
    val id: String,
    val email: String,
    val displayName: String,
    val createdAt: Instant,
    val updatedAt: Instant,
)
