
package com.phytotick.mobile.data.repository

import com.phytotick.mobile.data.remote.api.IdentificationApi
import com.phytotick.mobile.data.remote.api.SpeciesApi
import com.phytotick.mobile.data.remote.network.NetworkErrorHandler
import com.phytotick.mobile.domain.model.identification.IdentificationCandidate
import com.phytotick.mobile.domain.model.identification.IdentificationResult
import com.phytotick.mobile.domain.model.identification.IdentifiedSpeciesInfo
import com.phytotick.mobile.domain.repository.IdentificationRepository
import kotlinx.coroutines.CancellationException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import javax.inject.Inject

class IdentificationRepositoryImpl
    @Inject
    constructor(
        private val identificationApi: IdentificationApi,
        private val speciesApi: SpeciesApi,
        private val errorHandler: NetworkErrorHandler,
    ) : IdentificationRepository {
        override suspend fun identifyPlant(photoPath: String): IdentificationResult {
            val photoFile = File(photoPath)

            require(photoFile.exists() && photoFile.isFile) {
                "Фотография не найдена."
            }

            require(photoFile.length() > 0L) {
                "Фотография пустая."
            }

            val mimeType =
                when (photoFile.extension.lowercase()) {
                    "png" -> "image/png"
                    "webp" -> "image/webp"
                    else -> "image/jpeg"
                }

            val requestBody =
                photoFile.asRequestBody(
                    mimeType.toMediaType(),
                )

            val photoPart =
                MultipartBody.Part.createFormData(
                    name = "photo",
                    filename = photoFile.name,
                    body = requestBody,
                )

            // Распознавание через Pl@ntNet.
            val response =
                errorHandler.execute {
                    identificationApi.identify(photoPart)
                }

            // Сортируем кандидатов по вероятности.
            val candidates =
                response.candidates
                    .sortedByDescending { it.probability ?: 0.0 }

            // Дополняем результат справочными данными Perenual.

            val enrichedCandidates =
                candidates.mapIndexed { index, candidate ->
                    val speciesInfo =
                        if (index == 0) {
                            try {
                                val searchResult =
                                    errorHandler.execute {
                                        speciesApi.searchSpecies(
                                            query = candidate.scientificName,
                                            limit = 20,
                                        )
                                    }

                                val matchingSpecies =
                                    searchResult.items.firstOrNull {
                                        it.scientificName.equals(
                                            candidate.scientificName,
                                            ignoreCase = true,
                                        )
                                    }

                                matchingSpecies
                                    ?.let { species ->
                                        errorHandler.execute {
                                            speciesApi.getSpecies(species.speciesId)
                                        }
                                    }?.let { details ->
                                        IdentifiedSpeciesInfo(
                                            speciesId = details.speciesId,
                                            description = details.description,
                                            light = details.light,
                                            watering = details.watering,
                                            temperature = details.temperature,
                                        )
                                    }
                            } catch (exception: CancellationException) {
                                throw exception
                            } catch (_: Exception) {
                                null
                            }
                        } else {
                            null
                        }

                    IdentificationCandidate(
                        scientificName = candidate.scientificName,
                        commonName = candidate.commonName,
                        probability = candidate.probability,
                        speciesInfo = speciesInfo,
                    )
                }

            return IdentificationResult(
                candidates = enrichedCandidates,
            )
        }
    }
