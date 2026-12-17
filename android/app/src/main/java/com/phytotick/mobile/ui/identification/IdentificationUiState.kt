
package com.phytotick.mobile.ui.identification

import com.phytotick.mobile.domain.model.identification.IdentificationResult

sealed interface IdentificationUiState {
    data object Idle : IdentificationUiState

    data object Loading : IdentificationUiState

    data class Success(
        val result: IdentificationResult,
    ) : IdentificationUiState

    data class Error(
        val message: String,
    ) : IdentificationUiState
}
