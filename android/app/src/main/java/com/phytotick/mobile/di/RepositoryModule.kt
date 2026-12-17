package com.phytotick.mobile.di

import com.phytotick.mobile.data.repository.CareRecordRepositoryImpl
import com.phytotick.mobile.data.repository.CareScheduleRepositoryImpl
import com.phytotick.mobile.data.repository.IdentificationRepositoryImpl
import com.phytotick.mobile.data.repository.PlantRepositoryImpl
import com.phytotick.mobile.data.repository.UserRepositoryImpl
import com.phytotick.mobile.domain.repository.CareRecordRepository
import com.phytotick.mobile.domain.repository.CareScheduleRepository
import com.phytotick.mobile.domain.repository.IdentificationRepository
import com.phytotick.mobile.domain.repository.PlantRepository
import com.phytotick.mobile.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindPlantRepository(implementation: PlantRepositoryImpl): PlantRepository

    @Binds
    @Singleton
    abstract fun bindCareRecordRepository(implementation: CareRecordRepositoryImpl): CareRecordRepository

    @Binds
    @Singleton
    abstract fun bindCareScheduleRepository(implementation: CareScheduleRepositoryImpl): CareScheduleRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(implementation: UserRepositoryImpl): UserRepository

    @Binds
    @Singleton
    abstract fun bindIdentificationRepository(implementation: IdentificationRepositoryImpl): IdentificationRepository
}
