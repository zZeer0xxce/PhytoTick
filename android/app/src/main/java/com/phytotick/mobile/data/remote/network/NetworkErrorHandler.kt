package com.phytotick.mobile.data.remote.network

import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.phytotick.mobile.data.remote.dto.common.ApiErrorResponse
import com.phytotick.mobile.data.remote.interceptor.FirebaseTokenException
import com.phytotick.mobile.domain.error.DomainError
import com.phytotick.mobile.domain.error.DomainException
import com.phytotick.mobile.domain.error.NetworkFailureReason
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject

class NetworkErrorHandler
    @Inject
    constructor(
        private val gson: Gson,
    ) {
        suspend fun <T> execute(request: suspend () -> T): T =
            try {
                request()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: DomainException) {
                throw exception
            } catch (exception: HttpException) {
                throw mapHttpException(exception)
            } catch (exception: NoInternetException) {
                throw networkException(
                    reason = NetworkFailureReason.NO_CONNECTION,
                    cause = exception,
                )
            } catch (exception: SocketTimeoutException) {
                throw networkException(
                    reason = NetworkFailureReason.TIMEOUT,
                    cause = exception,
                )
            } catch (exception: UnknownHostException) {
                throw networkException(
                    reason = NetworkFailureReason.NO_CONNECTION,
                    cause = exception,
                )
            } catch (exception: ConnectException) {
                throw networkException(
                    reason = NetworkFailureReason.NO_CONNECTION,
                    cause = exception,
                )
            } catch (exception: FirebaseTokenException) {
                throw networkException(
                    reason = NetworkFailureReason.TOKEN_UNAVAILABLE,
                    cause = exception,
                )
            } catch (exception: JsonParseException) {
                throw networkException(
                    reason = NetworkFailureReason.INVALID_RESPONSE,
                    cause = exception,
                )
            } catch (exception: IOException) {
                throw networkException(
                    reason = NetworkFailureReason.IO,
                    cause = exception,
                )
            } catch (exception: Exception) {
                throw networkException(
                    reason = NetworkFailureReason.UNKNOWN,
                    cause = exception,
                )
            }

        private fun mapHttpException(exception: HttpException): DomainException {
            val statusCode = exception.code()
            val apiError = readApiError(exception)

            val reason =
                when (statusCode) {
                    400, 422 -> NetworkFailureReason.VALIDATION
                    401 -> NetworkFailureReason.UNAUTHORIZED
                    403 -> NetworkFailureReason.FORBIDDEN
                    404 -> NetworkFailureReason.NOT_FOUND
                    429 -> NetworkFailureReason.RATE_LIMITED
                    in 500..599 -> NetworkFailureReason.SERVER
                    else -> NetworkFailureReason.HTTP_ERROR
                }

            return networkException(
                reason = reason,
                statusCode = statusCode,
                apiCode = apiError?.code,
                serverMessage = apiError?.message,
                cause = exception,
            )
        }

        private fun readApiError(exception: HttpException) =
            runCatching {
                val body =
                    exception.response()?.errorBody()?.string()
                        ?: return@runCatching null

                gson
                    .fromJson(
                        body,
                        ApiErrorResponse::class.java,
                    )?.error
            }.getOrNull()

        private fun networkException(
            reason: NetworkFailureReason,
            statusCode: Int? = null,
            apiCode: String? = null,
            serverMessage: String? = null,
            cause: Throwable,
        ): DomainException =
            DomainException(
                error =
                    DomainError.NetworkFailure(
                        reason = reason,
                        httpStatusCode = statusCode,
                        apiCode = apiCode,
                        serverMessage = serverMessage,
                    ),
                cause = cause,
            )
    }
