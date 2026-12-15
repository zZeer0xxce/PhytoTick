package com.phytotick.mobile.domain.usecase.user

import com.phytotick.mobile.domain.error.DomainError
import com.phytotick.mobile.domain.model.UserProfile
import com.phytotick.mobile.domain.repository.UserRepository
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.result.runDomainCall
import com.phytotick.mobile.domain.validation.RegistrationValidator
import javax.inject.Inject

class UpdateDisplayNameUseCase
    @Inject
    constructor(
        private val repository: UserRepository,
    ) {
        suspend operator fun invoke(displayName: String): DomainResult<UserProfile> {
            if (
                RegistrationValidator.validateName(displayName) != null
            ) {
                return DomainResult.Failure(
                    DomainError.InvalidDisplayName,
                )
            }

            return runDomainCall {
                repository.updateDisplayName(
                    displayName.trim(),
                )
            }
        }
    }
