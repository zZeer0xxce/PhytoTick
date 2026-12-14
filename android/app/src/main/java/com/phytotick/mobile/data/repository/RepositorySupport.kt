
package com.phytotick.mobile.data.repository

import com.phytotick.mobile.data.remote.auth.FirebaseTokenProvider
import com.phytotick.mobile.domain.error.DomainError
import com.phytotick.mobile.domain.error.DomainException
import com.phytotick.mobile.domain.error.NetworkFailureReason

internal fun FirebaseTokenProvider.requireCurrentUserId(): String =
    getCurrentUserId()
        ?.takeIf { it.isNotBlank() }
        ?: throw DomainException(
            error =
                DomainError.NetworkFailure(
                    reason = NetworkFailureReason.UNAUTHORIZED,
                ),
        )

internal fun DomainException.canUseCachedData(): Boolean {
    val networkError = error as? DomainError.NetworkFailure ?: return false

    return when (networkError.reason) {
        NetworkFailureReason.NO_CONNECTION,
        NetworkFailureReason.TIMEOUT,
        NetworkFailureReason.RATE_LIMITED,
        NetworkFailureReason.SERVER,
        NetworkFailureReason.IO,
        -> true

        else -> false
    }
}
