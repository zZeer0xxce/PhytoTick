
package com.phytotick.mobile.domain.repository

import com.phytotick.mobile.domain.model.identification.IdentificationResult

interface IdentificationRepository {
    suspend fun identifyPlant(photoPath: String): IdentificationResult
}
