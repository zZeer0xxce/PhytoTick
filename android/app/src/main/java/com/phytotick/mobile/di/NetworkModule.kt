package com.phytotick.mobile.di

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.phytotick.mobile.BuildConfig
import com.phytotick.mobile.data.remote.api.CareRecordApi
import com.phytotick.mobile.data.remote.api.CareScheduleApi
import com.phytotick.mobile.data.remote.api.IdentificationApi
import com.phytotick.mobile.data.remote.api.PlantApi
import com.phytotick.mobile.data.remote.api.SpeciesApi
import com.phytotick.mobile.data.remote.api.UserApi
import com.phytotick.mobile.data.remote.interceptor.ConnectivityInterceptor
import com.phytotick.mobile.data.remote.interceptor.FirebaseTokenInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideGson(): Gson =
        GsonBuilder()
            .serializeNulls()
            .create()

    @Provides
    @Singleton
    fun provideOkHttpClient(
        connectivityInterceptor: ConnectivityInterceptor,
        firebaseTokenInterceptor: FirebaseTokenInterceptor,
    ): OkHttpClient {
        val loggingInterceptor =
            HttpLoggingInterceptor().apply {
                redactHeader("Authorization")
                redactHeader("Cookie")

                level =
                    if (BuildConfig.DEBUG) {
                        HttpLoggingInterceptor.Level.BASIC
                    } else {
                        HttpLoggingInterceptor.Level.NONE
                    }
            }

        return OkHttpClient
            .Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .callTimeout(45, TimeUnit.SECONDS)
            .addInterceptor(connectivityInterceptor)
            .addInterceptor(firebaseTokenInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        gson: Gson,
    ): Retrofit =
        Retrofit
            .Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

    @Provides
    @Singleton
    fun providePlantApi(retrofit: Retrofit): PlantApi = retrofit.create(PlantApi::class.java)

    @Provides
    @Singleton
    fun provideCareRecordApi(retrofit: Retrofit): CareRecordApi = retrofit.create(CareRecordApi::class.java)

    @Provides
    @Singleton
    fun provideCareScheduleApi(retrofit: Retrofit): CareScheduleApi = retrofit.create(CareScheduleApi::class.java)

    @Provides
    @Singleton
    fun provideUserApi(retrofit: Retrofit): UserApi = retrofit.create(UserApi::class.java)

    @Provides
    @Singleton
    fun provideIdentificationApi(retrofit: Retrofit): IdentificationApi = retrofit.create(IdentificationApi::class.java)

    @Provides
    @Singleton
    fun provideSpeciesApi(retrofit: Retrofit): SpeciesApi = retrofit.create(SpeciesApi::class.java)
}
