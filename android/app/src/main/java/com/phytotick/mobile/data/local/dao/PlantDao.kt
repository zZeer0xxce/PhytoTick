
package com.phytotick.mobile.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.phytotick.mobile.data.local.entity.PlantEntity

@Dao
interface PlantDao {
    @Query(
        "SELECT * FROM plants " +
            "WHERE ownerUid = :ownerUid " +
            "ORDER BY addedAt DESC",
    )
    suspend fun getAll(ownerUid: String): List<PlantEntity>

    @Query(
        "SELECT * FROM plants " +
            "WHERE id = :plantId AND ownerUid = :ownerUid LIMIT 1",
    )
    suspend fun getById(
        plantId: String,
        ownerUid: String,
    ): PlantEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(plant: PlantEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(plants: List<PlantEntity>)

    @Query(
        "DELETE FROM plants " +
            "WHERE id = :plantId AND ownerUid = :ownerUid",
    )
    suspend fun deleteById(
        plantId: String,
        ownerUid: String,
    )

    @Query("DELETE FROM plants WHERE ownerUid = :ownerUid")
    suspend fun deleteAll(ownerUid: String)

    @Transaction
    suspend fun replaceAll(
        ownerUid: String,
        plants: List<PlantEntity>,
    ) {
        deleteAll(ownerUid)

        if (plants.isNotEmpty()) {
            insertAll(plants)
        }
    }
}
