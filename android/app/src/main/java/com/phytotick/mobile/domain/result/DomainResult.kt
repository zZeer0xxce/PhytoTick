
package com.phytotick.mobile.domain.result

import com.phytotick.mobile.domain.error.DomainError
import com.phytotick.mobile.domain.error.DomainException
import kotlinx.coroutines.CancellationException

sealed class DomainResult<out T> {
    data class Success<T>(
        val data: T,
    ) : DomainResult<T>()

    data class Failure(
        val error: DomainError,
    ) : DomainResult<Nothing>()
}

suspend fun <T> runDomainCall(action: suspend () -> T): DomainResult<T> =
    try {
        DomainResult.Success(action())
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: DomainException) {
        DomainResult.Failure(exception.error)
    } catch (exception: Exception) {
        DomainResult.Failure(DomainError.OperationFailed)
    }
