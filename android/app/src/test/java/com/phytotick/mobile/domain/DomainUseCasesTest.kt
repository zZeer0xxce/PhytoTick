package com.phytotick.mobile.domain

import com.phytotick.mobile.domain.error.DomainError
import com.phytotick.mobile.domain.fake.FakeCareRecordRepository
import com.phytotick.mobile.domain.fake.FakeCareScheduleRepository
import com.phytotick.mobile.domain.fake.FakePlantRepository
import com.phytotick.mobile.domain.fake.FakeUserRepository
import com.phytotick.mobile.domain.model.CareRecord
import com.phytotick.mobile.domain.model.CareType
import com.phytotick.mobile.domain.model.Plant
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.usecase.care.AddCareRecordUseCase
import com.phytotick.mobile.domain.usecase.care.DeleteCareRecordUseCase
import com.phytotick.mobile.domain.usecase.care.GetCareRecordsUseCase
import com.phytotick.mobile.domain.usecase.care.UpdateCareRecordUseCase
import com.phytotick.mobile.domain.usecase.plant.AddPlantUseCase
import com.phytotick.mobile.domain.usecase.plant.DeletePlantUseCase
import com.phytotick.mobile.domain.usecase.plant.GetPlantUseCase
import com.phytotick.mobile.domain.usecase.plant.GetPlantsUseCase
import com.phytotick.mobile.domain.usecase.plant.UpdatePlantUseCase
import com.phytotick.mobile.domain.usecase.schedule.DisableCareScheduleUseCase
import com.phytotick.mobile.domain.usecase.schedule.GetCareScheduleUseCase
import com.phytotick.mobile.domain.usecase.schedule.SaveCareScheduleUseCase
import com.phytotick.mobile.domain.usecase.user.GetCurrentUserUseCase
import com.phytotick.mobile.domain.usecase.user.UpdateDisplayNameUseCase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class DomainUseCasesTest {
    private val time =
        Instant.parse("2026-12-13T10:00:00Z")

    private fun createPlant() =
        Plant(
            id = "plant-1",
            speciesId = null,
            name = "Monstera",
            notes = "Near window",
            photoKey = null,
            addedAt = time,
            updatedAt = time,
            version = 1,
        )

    private fun createCareRecord() =
        CareRecord(
            id = "record-1",
            plantId = "plant-1",
            type = CareType.WATERING,
            occurredAt = time,
            note = "Regular watering",
            createdAt = time,
            updatedAt = time,
            version = 1,
        )

    private fun <T> DomainResult<T>.successData(): T = (this as DomainResult.Success<T>).data

    // Plant Use Cases

    @Test
    fun addPlantRejectsBlankName() =
        runBlocking {
            val useCase =
                AddPlantUseCase(FakePlantRepository())

            val result = useCase("   ")

            assertEquals(
                DomainResult.Failure(
                    DomainError.InvalidPlantName,
                ),
                result,
            )
        }

    @Test
    fun addPlantRejectsTooShortName() =
        runBlocking {
            val useCase =
                AddPlantUseCase(FakePlantRepository())

            val result = useCase("A")

            assertEquals(
                DomainResult.Failure(
                    DomainError.InvalidPlantName,
                ),
                result,
            )
        }

    @Test
    fun addPlantTrimsInput() =
        runBlocking {
            val useCase =
                AddPlantUseCase(FakePlantRepository())

            val result =
                useCase(
                    name = "  Monstera  ",
                    notes = "  Near window  ",
                )

            val plant = result.successData()

            assertEquals("Monstera", plant.name)
            assertEquals("Near window", plant.notes)
        }

    @Test
    fun getPlantsReturnsRepositoryData() =
        runBlocking {
            val repository = FakePlantRepository()
            val plant = createPlant()

            repository.seed(plant)

            val result =
                GetPlantsUseCase(repository)()

            assertEquals(
                listOf(plant),
                result.successData(),
            )
        }

    @Test
    fun getPlantReturnsNotFoundWhenPlantDoesNotExist() =
        runBlocking {
            val useCase =
                GetPlantUseCase(FakePlantRepository())

            val result = useCase("missing-id")

            assertEquals(
                DomainResult.Failure(
                    DomainError.PlantNotFound,
                ),
                result,
            )
        }

    @Test
    fun updatePlantChangesPlantData() =
        runBlocking {
            val repository = FakePlantRepository()

            repository.seed(createPlant())

            val result =
                UpdatePlantUseCase(repository)(
                    plantId = "plant-1",
                    name = "  Monstera Deliciosa  ",
                    notes = "  New notes  ",
                )

            val plant = result.successData()

            assertEquals(
                "Monstera Deliciosa",
                plant.name,
            )

            assertEquals(
                "New notes",
                plant.notes,
            )

            assertEquals(
                2,
                plant.version,
            )
        }

    @Test
    fun deletePlantRemovesPlant() =
        runBlocking {
            val repository = FakePlantRepository()

            repository.seed(createPlant())

            val result =
                DeletePlantUseCase(repository)("plant-1")

            assertEquals(
                DomainResult.Success(Unit),
                result,
            )

            assertTrue(
                repository.getPlants().isEmpty(),
            )
        }

    // Care Record Use Cases

    @Test
    fun getCareRecordsReturnsPlantRecords() =
        runBlocking {
            val repository = FakeCareRecordRepository()
            val record = createCareRecord()

            repository.seed(record)

            val result =
                GetCareRecordsUseCase(repository)("plant-1")

            assertEquals(
                listOf(record),
                result.successData(),
            )
        }

    @Test
    fun addCareRecordCreatesRecord() =
        runBlocking {
            val useCase =
                AddCareRecordUseCase(
                    FakeCareRecordRepository(),
                )

            val result =
                useCase(
                    plantId = "plant-1",
                    type = CareType.WATERING,
                    occurredAt = time,
                    note = "  Watered  ",
                )

            val record = result.successData()

            assertEquals(
                "plant-1",
                record.plantId,
            )

            assertEquals(
                CareType.WATERING,
                record.type,
            )

            assertEquals(
                "Watered",
                record.note,
            )
        }

    @Test
    fun updateCareRecordChangesRecord() =
        runBlocking {
            val repository = FakeCareRecordRepository()

            repository.seed(createCareRecord())

            val result =
                UpdateCareRecordUseCase(repository)(
                    careRecordId = "record-1",
                    type = CareType.FERTILIZING,
                    occurredAt = time,
                    note = "Fertilized",
                )

            val record = result.successData()

            assertEquals(
                CareType.FERTILIZING,
                record.type,
            )

            assertEquals(
                "Fertilized",
                record.note,
            )

            assertEquals(
                2,
                record.version,
            )
        }

    @Test
    fun deleteCareRecordRemovesRecord() =
        runBlocking {
            val repository = FakeCareRecordRepository()

            repository.seed(createCareRecord())

            val result =
                DeleteCareRecordUseCase(repository)(
                    "record-1",
                )

            assertEquals(
                DomainResult.Success(Unit),
                result,
            )

            assertTrue(
                repository.getCareRecords("plant-1").isEmpty(),
            )
        }

    // Care Schedule Use Cases

    @Test
    fun getCareScheduleReturnsNullWhenNotConfigured() =
        runBlocking {
            val result =
                GetCareScheduleUseCase(
                    FakeCareScheduleRepository(),
                )("plant-1")

            assertEquals(
                null,
                result.successData(),
            )
        }

    @Test
    fun saveCareScheduleRejectsInvalidInterval() =
        runBlocking {
            val useCase =
                SaveCareScheduleUseCase(
                    FakeCareScheduleRepository(),
                )

            val result =
                useCase(
                    plantId = "plant-1",
                    wateringIntervalDays = 0,
                    fertilizingIntervalDays = 14,
                )

            assertEquals(
                DomainResult.Failure(
                    DomainError.InvalidCareSchedule,
                ),
                result,
            )
        }

    @Test
    fun saveCareScheduleCreatesSchedule() =
        runBlocking {
            val useCase =
                SaveCareScheduleUseCase(
                    FakeCareScheduleRepository(),
                )

            val result =
                useCase(
                    plantId = "plant-1",
                    wateringIntervalDays = 7,
                    fertilizingIntervalDays = 30,
                )

            val schedule = result.successData()

            assertEquals(
                7,
                schedule.wateringIntervalDays,
            )

            assertEquals(
                30,
                schedule.fertilizingIntervalDays,
            )

            assertTrue(schedule.enabled)
        }

    @Test
    fun disableCareScheduleDisablesSchedule() =
        runBlocking {
            val repository = FakeCareScheduleRepository()

            repository.saveCareSchedule(
                plantId = "plant-1",
                wateringIntervalDays = 7,
                fertilizingIntervalDays = 30,
                enabled = true,
            )

            val result =
                DisableCareScheduleUseCase(repository)(
                    "plant-1",
                )

            assertEquals(
                false,
                result.successData().enabled,
            )
        }

    // User Use Cases

    @Test
    fun getCurrentUserReturnsProfile() =
        runBlocking {
            val repository = FakeUserRepository()

            val result =
                GetCurrentUserUseCase(repository)()

            assertEquals(
                repository.profile,
                result.successData(),
            )
        }

    @Test
    fun updateDisplayNameRejectsBlankName() =
        runBlocking {
            val useCase =
                UpdateDisplayNameUseCase(
                    FakeUserRepository(),
                )

            val result = useCase("   ")

            assertEquals(
                DomainResult.Failure(
                    DomainError.InvalidDisplayName,
                ),
                result,
            )
        }

    @Test
    fun updateDisplayNameRejectsTooShortName() =
        runBlocking {
            val useCase =
                UpdateDisplayNameUseCase(
                    FakeUserRepository(),
                )

            val result = useCase("A")

            assertEquals(
                DomainResult.Failure(
                    DomainError.InvalidDisplayName,
                ),
                result,
            )
        }

    @Test
    fun updateDisplayNameTrimsInput() =
        runBlocking {
            val useCase =
                UpdateDisplayNameUseCase(
                    FakeUserRepository(),
                )

            val result =
                useCase("  PhytoTick User  ")

            assertEquals(
                "PhytoTick User",
                result.successData().displayName,
            )
        }
}
