
package com.phytotick.mobile.domain.repository

import com.phytotick.mobile.domain.model.UserProfile

interface UserRepository {
    suspend fun getCurrentUser(): UserProfile

    suspend fun updateDisplayName(displayName: String): UserProfile
}
