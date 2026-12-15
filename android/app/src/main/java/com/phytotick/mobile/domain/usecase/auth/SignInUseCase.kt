package com.phytotick.mobile.domain.usecase.auth

import com.phytotick.mobile.domain.error.DomainError
import com.phytotick.mobile.domain.repository.AuthRepository
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.result.runDomainCall
import com.phytotick.mobile.domain.validation.SignInValidator
import javax.inject.Inject

class SignInUseCase
    @Inject
    constructor(
        private val repository: AuthRepository,
    ) {
        suspend operator fun invoke(
            email: String,
            password: String,
        ): DomainResult<Unit> {
            if (!SignInValidator.isValid(email, password)) {
                return DomainResult.Failure(
                    DomainError.InvalidCredentials,
                )
            }

            return runDomainCall {
                repository.signIn(
                    email = email.trim(),
                    password = password,
                )
            }
        }
    }
