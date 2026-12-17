
package com.phytotick.mobile.domain.model.identification

data class IdentificationResult(
    val candidates: List<IdentificationCandidate>,
) {
    val bestCandidate: IdentificationCandidate?
        get() =
            candidates.maxByOrNull {
                it.probability ?: 0.0
            }
}
