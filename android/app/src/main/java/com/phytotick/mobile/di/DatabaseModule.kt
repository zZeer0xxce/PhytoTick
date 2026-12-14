
package com.phytotick.mobile.di

import android.content.Context
import androidx.room.Room
import com.phytotick.mobile.data.local.dao.CareRecordDao
import com.phytotick.mobile.data.local.dao.CareScheduleDao
import com.phytotick.mobile.data.local.dao.PlantDao
import com.phytotick.mobile.data.local.dao.UserProfileDao
import com.phytotick.mobile.data.local.database.DatabaseMigrations.MIGRATION_1_2
import com.phytotick.mobile.data.local.database.PhytoDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): PhytoDatabase =
        Room
            .databaseBuilder(
                context,
                PhytoDatabase::class.java,
                "phytotick_database",
            ).addMigrations(MIGRATION_1_2)
            .build()

    @Provides
    fun providePlantDao(database: PhytoDatabase): PlantDao = database.plantDao()

    @Provides
    fun provideCareRecordDao(database: PhytoDatabase): CareRecordDao = database.careRecordDao()

    @Provides
    fun provideCareScheduleDao(database: PhytoDatabase): CareScheduleDao = database.careScheduleDao()

    @Provides
    fun provideUserProfileDao(database: PhytoDatabase): UserProfileDao = database.userProfileDao()
}
