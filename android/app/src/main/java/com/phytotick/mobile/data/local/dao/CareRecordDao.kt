
package com.phytotick.mobile.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.phytotick.mobile.data.local.entity.CareRecordEntity

@Dao
interface CareRecordDao {
    @Query(
        """
        SELECT * FROM care_records
        WHERE plantId = :plantId AND ownerUid = :ownerUid
        ORDER BY occurredAt DESC
        """,
    )
    suspend fun getByPlantId(
        plantId: String,
        ownerUid: String,
    ): List<CareRecordEntity>

    @Query(
        """
        SELECT * FROM care_records
        WHERE id = :recordId AND ownerUid = :ownerUid
        LIMIT 1
        """,
    )
    suspend fun getById(
        recordId: String,
        ownerUid: String,
    ): CareRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: CareRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<CareRecordEntity>)

    @Query(
        """
        DELETE FROM care_records
        WHERE id = :recordId AND ownerUid = :ownerUid
        """,
    )
    suspend fun deleteById(
        recordId: String,
        ownerUid: String,
    )

    @Query(
        """
        DELETE FROM care_records
        WHERE plantId = :plantId AND ownerUid = :ownerUid
        """,
    )
    suspend fun deleteByPlantId(
        plantId: String,
        ownerUid: String,
    )

    @Transaction
    suspend fun replaceForPlant(
        plantId: String,
        ownerUid: String,
        records: List<CareRecordEntity>,
    ) {
        deleteByPlantId(plantId, ownerUid)

        if (records.isNotEmpty()) {
            insertAll(records)
        }
    }
}
