package com.phytotick.mobile.data.remote.interceptor

import com.phytotick.mobile.data.remote.auth.FirebaseTokenProvider
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class FirebaseTokenInterceptor
    @Inject
    constructor(
        private val tokenProvider: FirebaseTokenProvider,
    ) : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val token =
                try {
                    tokenProvider.getIdToken()
                } catch (exception: Exception) {
                    throw FirebaseTokenException(exception)
                }

            val request =
                chain
                    .request()
                    .newBuilder()
                    .apply {
                        if (!token.isNullOrBlank()) {
                            header("Authorization", "Bearer $token")
                        }
                    }.build()

            return chain.proceed(request)
        }
    }
