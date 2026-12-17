
package com.phytotick.mobile.data.repository

import com.phytotick.mobile.data.local.dao.UserProfileDao
import com.phytotick.mobile.data.local.mapper.toEntity
import com.phytotick.mobile.data.remote.api.UserApi
import com.phytotick.mobile.data.remote.auth.FirebaseTokenProvider
import com.phytotick.mobile.data.remote.dto.user.UpdateDisplayNameRequest
import com.phytotick.mobile.data.remote.network.NetworkErrorHandler
import com.phytotick.mobile.domain.error.DomainError
import com.phytotick.mobile.domain.error.DomainException
import com.phytotick.mobile.domain.error.NetworkFailureReason
import com.phytotick.mobile.domain.model.UserProfile
import com.phytotick.mobile.domain.repository.UserRepository
import javax.inject.Inject
import com.phytotick.mobile.data.local.mapper.toDomain as toLocalDomain
import com.phytotick.mobile.data.mapper.toDomain as toRemoteDomain

class UserRepositoryImpl
    @Inject
    constructor(
        private val api: UserApi,
        private val errorHandler: NetworkErrorHandler,
        private val firebaseTokenProvider: FirebaseTokenProvider,
        private val userProfileDao: UserProfileDao,
    ) : UserRepository {
        override suspend fun getCurrentUser(): UserProfile {
            val ownerUid = firebaseTokenProvider.requireCurrentUserId()

            val profile =
                try {
                    errorHandler.execute {
                        api.getCurrentUser().toRemoteDomain()
                    }
                } catch (exception: DomainException) {
                    if (!exception.canUseCachedData()) {
                        throw exception
                    }

                    return userProfileDao.getById(ownerUid)?.toLocalDomain()
                        ?: throw exception
                }

            verifyProfileOwner(profile, ownerUid)

            userProfileDao.insert(profile.toEntity())

            return profile
        }

        override suspend fun updateDisplayName(displayName: String): UserProfile {
            val ownerUid = firebaseTokenProvider.requireCurrentUserId()

            val profile =
                errorHandler.execute {
                    api
                        .updateDisplayName(
                            UpdateDisplayNameRequest(displayName),
                        ).toRemoteDomain()
                }

            verifyProfileOwner(profile, ownerUid)

            userProfileDao.insert(profile.toEntity())

            return profile
        }

        private fun verifyProfileOwner(
            profile: UserProfile,
            ownerUid: String,
        ) {
            if (profile.id != ownerUid) {
                throw DomainException(
                    error =
                        DomainError.NetworkFailure(
                            reason = NetworkFailureReason.FORBIDDEN,
                        ),
                )
            }
        }
    }
