package com.phytotick.mobile.domain.usecase.auth

import com.phytotick.mobile.domain.error.DomainError
import com.phytotick.mobile.domain.repository.AuthRepository
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.result.runDomainCall
import com.phytotick.mobile.domain.validation.RegistrationValidator
import javax.inject.Inject

class RegisterUseCase
    @Inject
    constructor(
        private val repository: AuthRepository,
    ) {
        suspend operator fun invoke(
            name: String,
            email: String,
            password: String,
            termsAccepted: Boolean,
        ): DomainResult<Unit> {
            val errors =
                RegistrationValidator.validate(
                    name = name,
                    email = email,
                    password = password,
                    termsAccepted = termsAccepted,
                )

            if (errors.hasErrors) {
                return DomainResult.Failure(
                    DomainError.InvalidRegistration,
                )
            }

            return runDomainCall {
                repository.register(
                    name = name.trim(),
                    email = email.trim(),
                    password = password,
                )
            }
        }
    }
