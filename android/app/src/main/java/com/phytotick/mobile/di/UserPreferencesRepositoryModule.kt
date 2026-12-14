
package com.phytotick.mobile.di

import com.phytotick.mobile.data.preferences.datastore.UserPreferencesRepositoryImpl
import com.phytotick.mobile.domain.repository.UserPreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class UserPreferencesRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(implementation: UserPreferencesRepositoryImpl): UserPreferencesRepository
}
