
package com.phytotick.mobile.data.local.mapper

import com.phytotick.mobile.data.local.entity.UserProfileEntity
import com.phytotick.mobile.domain.model.UserProfile

fun UserProfileEntity.toDomain(): UserProfile =
    UserProfile(
        id = id,
        email = email,
        displayName = displayName,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

fun UserProfile.toEntity(): UserProfileEntity =
    UserProfileEntity(
        id = id,
        email = email,
        displayName = displayName,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
