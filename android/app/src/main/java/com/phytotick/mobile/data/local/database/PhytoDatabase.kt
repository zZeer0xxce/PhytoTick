
package com.phytotick.mobile.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.phytotick.mobile.data.local.dao.CareRecordDao
import com.phytotick.mobile.data.local.dao.CareScheduleDao
import com.phytotick.mobile.data.local.dao.PlantDao
import com.phytotick.mobile.data.local.dao.UserProfileDao
import com.phytotick.mobile.data.local.entity.CareRecordEntity
import com.phytotick.mobile.data.local.entity.CareScheduleEntity
import com.phytotick.mobile.data.local.entity.PlantEntity
import com.phytotick.mobile.data.local.entity.UserProfileEntity

@Database(
    entities = [
        PlantEntity::class,
        CareRecordEntity::class,
        CareScheduleEntity::class,
        UserProfileEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
@TypeConverters(InstantConverters::class)
abstract class PhytoDatabase : RoomDatabase() {
    abstract fun plantDao(): PlantDao

    abstract fun careRecordDao(): CareRecordDao

    abstract fun careScheduleDao(): CareScheduleDao

    abstract fun userProfileDao(): UserProfileDao
}
