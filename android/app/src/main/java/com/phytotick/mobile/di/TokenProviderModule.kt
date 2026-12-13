package com.phytotick.mobile.di

import com.phytotick.mobile.data.remote.auth.FirebaseTokenProvider
import com.phytotick.mobile.data.remote.auth.FirebaseTokenProviderImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TokenProviderModule {
    @Binds
    @Singleton
    abstract fun bindFirebaseTokenProvider(implementation: FirebaseTokenProviderImpl): FirebaseTokenProvider
}
