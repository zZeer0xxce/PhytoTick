
package com.phytotick.mobile.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.phytotick.mobile.data.local.entity.CareScheduleEntity

@Dao
interface CareScheduleDao {
    @Query(
        """
        SELECT * FROM care_schedules
        WHERE plantId = :plantId AND ownerUid = :ownerUid
        LIMIT 1
        """,
    )
    suspend fun getByPlantId(
        plantId: String,
        ownerUid: String,
    ): CareScheduleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(schedule: CareScheduleEntity)

    @Query(
        """
        DELETE FROM care_schedules
        WHERE plantId = :plantId AND ownerUid = :ownerUid
        """,
    )
    suspend fun deleteByPlantId(
        plantId: String,
        ownerUid: String,
    )
}
