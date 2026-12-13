
package com.phytotick.mobile.domain.error

sealed class DomainError {
    data object InvalidPlantName : DomainError()

    data object InvalidPlantId : DomainError()

    data object PlantNotFound : DomainError()

    data object InvalidCareRecordId : DomainError()

    data object CareRecordNotFound : DomainError()

    data object InvalidCareSchedule : DomainError()

    data object InvalidDisplayName : DomainError()

    data object OperationFailed : DomainError()
}
