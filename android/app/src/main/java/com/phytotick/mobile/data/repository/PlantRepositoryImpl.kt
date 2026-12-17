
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
import java.io.File
import java.io.IOException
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
        @dagger.hilt.android.qualifiers.ApplicationContext
        private val context: android.content.Context,
    ) : PlantRepository {
        override suspend fun getPlants(): List<Plant> {
            val ownerUid = firebaseTokenProvider.requireCurrentUserId()

            return try {
                val plants =
                    errorHandler.execute {
                        api.getPlants().items.map { it.toRemoteDomain() }
                    }

                val cachedPlants =
                    plantDao
                        .getAll(ownerUid)
                        .associateBy { it.id }

                val mergedPlants =
                    plants.map { remotePlant ->
                        val cached = cachedPlants[remotePlant.id]

                        remotePlant.copy(
                            speciesId =
                                remotePlant.speciesId
                                    ?: cached?.speciesId,
                            photoKey =
                                remotePlant.photoKey
                                    ?: cached?.photoKey,
                        )
                    }

                plantDao.replaceAll(
                    ownerUid = ownerUid,
                    plants =
                        mergedPlants.map {
                            it.toEntity(ownerUid)
                        },
                )

                plantDao.getAll(ownerUid).map {
                    it.toLocalDomain()
                }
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
                val remotePlant =
                    errorHandler.execute {
                        api.getPlant(plantId).toRemoteDomain()
                    }

                val cached =
                    plantDao.getById(
                        plantId = plantId,
                        ownerUid = ownerUid,
                    )

                val mergedPlant =
                    remotePlant.copy(
                        speciesId =
                            remotePlant.speciesId
                                ?: cached?.speciesId,
                        photoKey =
                            remotePlant.photoKey
                                ?: cached?.photoKey,
                    )

                plantDao.insert(mergedPlant.toEntity(ownerUid))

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

                plantDao
                    .getById(plantId, ownerUid)
                    ?.toLocalDomain()
                    ?: throw exception
            }
        }

        override suspend fun addPlant(
            name: String,
            notes: String?,
            speciesId: String?,
            photoPath: String?,
        ): Plant {
            val ownerUid = firebaseTokenProvider.requireCurrentUserId()

            val remotePlant =
                errorHandler.execute {
                    api
                        .addPlant(
                            CreatePlantRequest(
                                name = name,
                                notes = notes,
                            ),
                        ).toRemoteDomain()
                }

            var savedPhotoPath: String? = null

            try {
                if (photoPath != null) {
                    val source = File(photoPath)

                    if (!source.exists() || !source.isFile) {
                        throw IOException("Plant photo not found")
                    }

                    val directory =
                        File(
                            context.filesDir,
                            "plant_photos",
                        )

                    if (!directory.exists() && !directory.mkdirs()) {
                        throw IOException(
                            "Cannot create plant photo directory",
                        )
                    }

                    val extension =
                        source.extension
                            .takeIf { it.isNotBlank() }
                            ?: "jpg"

                    val destination =
                        File(
                            directory,
                            "${remotePlant.id}.$extension",
                        )

                    source.copyTo(
                        target = destination,
                        overwrite = true,
                    )

                    savedPhotoPath = destination.absolutePath
                }

                val savedPlant =
                    remotePlant.copy(
                        speciesId = speciesId,
                        photoKey = savedPhotoPath,
                    )

                plantDao.insert(savedPlant.toEntity(ownerUid))

                return savedPlant
            } catch (exception: Exception) {
                savedPhotoPath?.let {
                    File(it).delete()
                }
                throw exception
            }
        }

        override suspend fun updatePlant(
            plantId: String,
            name: String,
            notes: String?,
        ): Plant {
            val ownerUid = firebaseTokenProvider.requireCurrentUserId()

            val remotePlant =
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

            val cached = plantDao.getById(plantId, ownerUid)

            val mergedPlant =
                remotePlant.copy(
                    speciesId =
                        remotePlant.speciesId
                            ?: cached?.speciesId,
                    photoKey =
                        remotePlant.photoKey
                            ?: cached?.photoKey,
                )

            plantDao.insert(mergedPlant.toEntity(ownerUid))

            return mergedPlant
        }

        override suspend fun deletePlant(plantId: String) {
            val ownerUid = firebaseTokenProvider.requireCurrentUserId()

            errorHandler.execute {
                api.deletePlant(plantId)
            }

            val cached = plantDao.getById(plantId, ownerUid)

            deleteCachedPlant(plantId, ownerUid)

            cached?.photoKey?.let { path ->
                File(path).delete()
            }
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
