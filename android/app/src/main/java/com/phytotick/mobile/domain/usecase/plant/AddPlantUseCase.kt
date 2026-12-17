
package com.phytotick.mobile.domain.usecase.plant

import com.phytotick.mobile.domain.error.DomainError
import com.phytotick.mobile.domain.model.Plant
import com.phytotick.mobile.domain.repository.PlantRepository
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.result.runDomainCall
import com.phytotick.mobile.domain.validation.PlantNameValidator
import javax.inject.Inject

class AddPlantUseCase
    @Inject
    constructor(
        private val repository: PlantRepository,
    ) {
        suspend operator fun invoke(
            name: String,
            notes: String? = null,
            speciesId: String? = null,
            photoPath: String? = null,
        ): DomainResult<Plant> {
            if (PlantNameValidator.validate(name) != null) {
                return DomainResult.Failure(
                    DomainError.InvalidPlantName,
                )
            }

            return runDomainCall {
                repository.addPlant(
                    name = name.trim(),
                    notes =
                        notes
                            ?.trim()
                            ?.takeIf { it.isNotEmpty() },
                    speciesId = speciesId,
                    photoPath = photoPath,
                )
            }
        }
    }
