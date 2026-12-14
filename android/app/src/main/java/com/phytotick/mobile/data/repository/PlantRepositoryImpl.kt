
package com.phytotick.mobile.data.repository

import androidx.room.withTransaction
import com.phytotick.mobile.data.local.dao.CareRecordDao
import com.phytotick.mobile.data.local.dao.CareScheduleDao
import com.phytotick.mobile.data.local.dao.PlantDao
import com.phytotick.mobile.data.local.database.PhytoDatabase
import com.phytotick.mobile.data.local.mapper.toEntity
import com.phytotick.mobile.data.remote.api.PlantApi
import com.phytotick.mobile.data.remote.auth.FirebaseTokenProvider
import com.phytotick.mobile.data.remote.dto.plant.CreatePlantRequest
import com.phytotick.mobile.data.remote.dto.plant.UpdatePlantRequest
import com.phytotick.mobile.data.remote.network.NetworkErrorHandler
import com.phytotick.mobile.domain.error.DomainError
import com.phytotick.mobile.domain.error.DomainException
import com.phytotick.mobile.domain.error.NetworkFailureReason
import com.phytotick.mobile.domain.model.Plant
import com.phytotick.mobile.domain.repository.PlantRepository
import javax.inject.Inject
import com.phytotick.mobile.data.local.mapper.toDomain as toLocalDomain
import com.phytotick.mobile.data.mapper.toDomain as toRemoteDomain

class PlantRepositoryImpl
    @Inject
    constructor(
        private val api: PlantApi,
        private val errorHandler: NetworkErrorHandler,
        private val firebaseTokenProvider: FirebaseTokenProvider,
        private val plantDao: PlantDao,
        private val careRecordDao: CareRecordDao,
        private val careScheduleDao: CareScheduleDao,
        private val database: PhytoDatabase,
    ) : PlantRepository {
        override suspend fun getPlants(): List<Plant> {
            val ownerUid = firebaseTokenProvider.requireCurrentUserId()

            return try {
                val plants =
                    errorHandler.execute {
                        api.getPlants().items.map { it.toRemoteDomain() }
                    }

                plantDao.replaceAll(
                    ownerUid = ownerUid,
                    plants = plants.map { it.toEntity(ownerUid) },
                )

                plantDao.getAll(ownerUid).map { it.toLocalDomain() }
            } catch (exception: DomainException) {
                if (!exception.canUseCachedData()) {
                    throw exception
                }

                val cachedPlants = plantDao.getAll(ownerUid)

                if (cachedPlants.isEmpty()) {
                    throw exception
                }

                cachedPlants.map { it.toLocalDomain() }
            }
        }

        override suspend fun getPlant(plantId: String): Plant? {
            val ownerUid = firebaseTokenProvider.requireCurrentUserId()

            return try {
                val plant =
                    errorHandler.execute {
                        api.getPlant(plantId).toRemoteDomain()
                    }

                plantDao.insert(plant.toEntity(ownerUid))

                plantDao.getById(plantId, ownerUid)?.toLocalDomain()
            } catch (exception: DomainException) {
                val networkError =
                    exception.error as? DomainError.NetworkFailure

                if (networkError?.reason == NetworkFailureReason.NOT_FOUND) {
                    deleteCachedPlant(plantId, ownerUid)
                    return null
                }

                if (!exception.canUseCachedData()) {
                    throw exception
                }

                plantDao.getById(plantId, ownerUid)?.toLocalDomain()
                    ?: throw exception
            }
        }

        override suspend fun addPlant(
            name: String,
            notes: String?,
        ): Plant {
            val ownerUid = firebaseTokenProvider.requireCurrentUserId()

            val plant =
                errorHandler.execute {
                    api
                        .addPlant(
                            CreatePlantRequest(
                                name = name,
                                notes = notes,
                            ),
                        ).toRemoteDomain()
                }

            plantDao.insert(plant.toEntity(ownerUid))

            return plant
        }

        override suspend fun updatePlant(
            plantId: String,
            name: String,
            notes: String?,
        ): Plant {
            val ownerUid = firebaseTokenProvider.requireCurrentUserId()

            val plant =
                errorHandler.execute {
                    api
                        .updatePlant(
                            plantId = plantId,
                            request =
                                UpdatePlantRequest(
                                    name = name,
                                    notes = notes,
                                ),
                        ).toRemoteDomain()
                }

            plantDao.insert(plant.toEntity(ownerUid))

            return plant
        }

        override suspend fun deletePlant(plantId: String) {
            val ownerUid = firebaseTokenProvider.requireCurrentUserId()

            errorHandler.execute {
                api.deletePlant(plantId)
            }

            deleteCachedPlant(plantId, ownerUid)
        }

        private suspend fun deleteCachedPlant(
            plantId: String,
            ownerUid: String,
        ) {
            database.withTransaction {
                plantDao.deleteById(plantId, ownerUid)
                careRecordDao.deleteByPlantId(plantId, ownerUid)
                careScheduleDao.deleteByPlantId(plantId, ownerUid)
            }
        }
    }
