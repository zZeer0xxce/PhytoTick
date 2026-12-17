package com.phytotick.mobile.data.mapper

import com.phytotick.mobile.data.remote.dto.user.UserProfileDto
import com.phytotick.mobile.domain.model.UserProfile
import java.time.Instant

fun UserProfileDto.toDomain(): UserProfile =
    UserProfile(
        id = userId,
        email = email,
        displayName = displayName,
        createdAt = Instant.parse(createdAt),
        updatedAt = Instant.parse(updatedAt),
    )
