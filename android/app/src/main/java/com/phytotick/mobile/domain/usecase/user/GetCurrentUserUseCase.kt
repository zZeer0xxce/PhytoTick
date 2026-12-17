
package com.phytotick.mobile.domain.usecase.user

import com.phytotick.mobile.domain.model.UserProfile
import com.phytotick.mobile.domain.repository.UserRepository
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.result.runDomainCall
import javax.inject.Inject

class GetCurrentUserUseCase
    @Inject
    constructor(
        private val repository: UserRepository,
    ) {
        suspend operator fun invoke(): DomainResult<UserProfile> =
            runDomainCall {
                repository.getCurrentUser()
            }
    }
