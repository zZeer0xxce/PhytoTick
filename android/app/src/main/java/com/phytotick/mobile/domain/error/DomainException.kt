package com.phytotick.mobile.domain.error

class DomainException(
    val error: DomainError,
    cause: Throwable? = null,
) : Exception(cause)
