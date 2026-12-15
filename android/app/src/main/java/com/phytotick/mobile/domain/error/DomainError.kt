package com.phytotick.mobile.domain.error

sealed class DomainError {
    data object InvalidPlantName : DomainError()

    data object InvalidPlantId : DomainError()

    data object PlantNotFound : DomainError()

    data object InvalidCareRecordId : DomainError()

    data object CareRecordNotFound : DomainError()

    data object InvalidCareSchedule : DomainError()

    data object InvalidDisplayName : DomainError()

    data object OperationFailed : DomainError()

    data object InvalidCredentials : DomainError()

    data object InvalidRegistration : DomainError()

    data object RegistrationFailed : DomainError()

    data object AuthenticationFailed : DomainError()

    data class NetworkFailure(
        val reason: NetworkFailureReason,
        val httpStatusCode: Int? = null,
        val apiCode: String? = null,
        val serverMessage: String? = null,
    ) : DomainError()
}

enum class NetworkFailureReason {
    NO_CONNECTION,
    TIMEOUT,
    UNAUTHORIZED,
    FORBIDDEN,
    RATE_LIMITED,
    VALIDATION,
    NOT_FOUND,
    SERVER,
    HTTP_ERROR,
    TOKEN_UNAVAILABLE,
    INVALID_RESPONSE,
    IO,
    UNKNOWN,
}
