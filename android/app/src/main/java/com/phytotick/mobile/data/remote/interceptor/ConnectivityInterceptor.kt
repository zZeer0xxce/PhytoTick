package com.phytotick.mobile.data.remote.interceptor

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.phytotick.mobile.data.remote.network.NoInternetException
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class ConnectivityInterceptor
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) : Interceptor {
        private val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        override fun intercept(chain: Interceptor.Chain): Response {
            val network =
                connectivityManager.activeNetwork
                    ?: throw NoInternetException()

            val capabilities =
                connectivityManager.getNetworkCapabilities(network)
                    ?: throw NoInternetException()

            val hasInternet =
                capabilities.hasCapability(
                    NetworkCapabilities.NET_CAPABILITY_INTERNET,
                )

            val isValidated =
                capabilities.hasCapability(
                    NetworkCapabilities.NET_CAPABILITY_VALIDATED,
                )

            if (!hasInternet || !isValidated) {
                throw NoInternetException()
            }

            return chain.proceed(chain.request())
        }
    }
