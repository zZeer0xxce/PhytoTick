package com.phytotick.mobile.data.repository

import com.phytotick.mobile.data.mapper.toDomain
import com.phytotick.mobile.data.remote.api.UserApi
import com.phytotick.mobile.data.remote.dto.user.UpdateDisplayNameRequest
import com.phytotick.mobile.data.remote.network.NetworkErrorHandler
import com.phytotick.mobile.domain.model.UserProfile
import com.phytotick.mobile.domain.repository.UserRepository
import javax.inject.Inject

class UserRepositoryImpl
    @Inject
    constructor(
        private val api: UserApi,
        private val errorHandler: NetworkErrorHandler,
    ) : UserRepository {
        override suspend fun getCurrentUser(): UserProfile =
            errorHandler.execute {
                api.getCurrentUser().toDomain()
            }

        override suspend fun updateDisplayName(displayName: String): UserProfile =
            errorHandler.execute {
                api
                    .updateDisplayName(
                        UpdateDisplayNameRequest(displayName),
                    ).toDomain()
            }
    }
