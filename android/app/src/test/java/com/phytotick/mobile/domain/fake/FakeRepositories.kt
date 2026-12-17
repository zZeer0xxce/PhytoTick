
package com.phytotick.mobile.domain.fake

import com.phytotick.mobile.domain.model.CareRecord
import com.phytotick.mobile.domain.model.CareSchedule
import com.phytotick.mobile.domain.model.CareType
import com.phytotick.mobile.domain.model.Plant
import com.phytotick.mobile.domain.model.UserProfile
import com.phytotick.mobile.domain.repository.CareRecordRepository
import com.phytotick.mobile.domain.repository.CareScheduleRepository
import com.phytotick.mobile.domain.repository.PlantRepository
import com.phytotick.mobile.domain.repository.UserRepository
import java.time.Instant

private val testTime: Instant = Instant.parse("2026-12-13T10:00:00Z")

class FakePlantRepository : PlantRepository {
    private val plants = linkedMapOf<String, Plant>()

    fun seed(plant: Plant) {
        plants[plant.id] = plant
    }

    override suspend fun getPlants(): List<Plant> = plants.values.toList()

    override suspend fun getPlant(plantId: String): Plant? = plants[plantId]

    override suspend fun addPlant(
        name: String,
        notes: String?,
        speciesId: String?,
        photoPath: String?,
    ): Plant {
        val plant =
            Plant(
                id = "plant-${plants.size + 1}",
                speciesId = speciesId,
                name = name,
                notes = notes,
                photoKey = photoPath,
                addedAt = testTime,
                updatedAt = testTime,
                version = 1,
            )

        plants[plant.id] = plant
        return plant
    }

    override suspend fun updatePlant(
        plantId: String,
        name: String,
        notes: String?,
    ): Plant {
        val existing =
            plants[plantId]
                ?: throw IllegalArgumentException("Plant not found")

        return existing
            .copy(
                name = name,
                notes = notes,
                updatedAt = testTime,
                version = existing.version + 1,
            ).also {
                plants[plantId] = it
            }
    }

    override suspend fun deletePlant(plantId: String) {
        plants.remove(plantId)
    }
}

class FakeCareRecordRepository : CareRecordRepository {
    private val records = linkedMapOf<String, CareRecord>()

    fun seed(record: CareRecord) {
        records[record.id] = record
    }

    override suspend fun getCareRecords(plantId: String): List<CareRecord> = records.values.filter { it.plantId == plantId }

    override suspend fun addCareRecord(
        plantId: String,
        type: CareType,
        occurredAt: Instant,
        note: String?,
    ): CareRecord {
        val record =
            CareRecord(
                id = "record-${records.size + 1}",
                plantId = plantId,
                type = type,
                occurredAt = occurredAt,
                note = note,
                createdAt = testTime,
                updatedAt = testTime,
                version = 1,
            )

        records[record.id] = record
        return record
    }

    override suspend fun updateCareRecord(
        careRecordId: String,
        type: CareType,
        occurredAt: Instant,
        note: String?,
    ): CareRecord {
        val existing =
            records[careRecordId]
                ?: throw IllegalArgumentException("Record not found")

        return existing
            .copy(
                type = type,
                occurredAt = occurredAt,
                note = note,
                updatedAt = testTime,
                version = existing.version + 1,
            ).also {
                records[careRecordId] = it
            }
    }

    override suspend fun deleteCareRecord(careRecordId: String) {
        records.remove(careRecordId)
    }
}

class FakeCareScheduleRepository : CareScheduleRepository {
    private val schedules = linkedMapOf<String, CareSchedule>()

    override suspend fun getCareSchedule(plantId: String): CareSchedule? = schedules[plantId]

    override suspend fun saveCareSchedule(
        plantId: String,
        wateringIntervalDays: Int?,
        fertilizingIntervalDays: Int?,
        enabled: Boolean,
    ): CareSchedule {
        val existing = schedules[plantId]

        val schedule =
            CareSchedule(
                id = existing?.id ?: "schedule-${schedules.size + 1}",
                plantId = plantId,
                wateringIntervalDays = wateringIntervalDays,
                fertilizingIntervalDays = fertilizingIntervalDays,
                nextWateringAt = existing?.nextWateringAt,
                nextFertilizingAt = existing?.nextFertilizingAt,
                enabled = enabled,
                createdAt = existing?.createdAt ?: testTime,
                updatedAt = testTime,
                version = (existing?.version ?: 0) + 1,
            )

        schedules[plantId] = schedule
        return schedule
    }

    override suspend fun disableCareSchedule(plantId: String): CareSchedule {
        val existing =
            schedules[plantId]
                ?: throw IllegalArgumentException("Schedule not found")

        return existing
            .copy(
                enabled = false,
                updatedAt = testTime,
                version = existing.version + 1,
            ).also {
                schedules[plantId] = it
            }
    }
}

class FakeUserRepository : UserRepository {
    var profile =
        UserProfile(
            id = "user-1",
            email = "test@phytotick.com",
            displayName = "Test User",
            createdAt = testTime,
            updatedAt = testTime,
        )

    override suspend fun getCurrentUser(): UserProfile = profile

    override suspend fun updateDisplayName(displayName: String): UserProfile {
        profile =
            profile.copy(
                displayName = displayName,
                updatedAt = testTime,
            )

        return profile
    }
}
