
package com.phytotick.mobile.ui.identification

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.phytotick.mobile.domain.model.identification.IdentificationCandidate
import com.phytotick.mobile.domain.model.identification.IdentificationResult
import kotlinx.coroutines.CancellationException

@Composable
fun LocalizedIdentificationResultScreen(
    photoPath: String,
    uiState: IdentificationUiState,
    language: String,
    onBack: () -> Unit,
    onRetakePhoto: () -> Unit,
    onRetry: () -> Unit,
    onAddToCollection: (IdentificationCandidate, String) -> Unit,
) {
    val russian =
        PlantTranslationManager.isRussian(language)

    var localizedState by remember(
        photoPath,
        uiState,
        language,
    ) {
        mutableStateOf(uiState)
    }

    LaunchedEffect(photoPath, uiState, language) {
        if (!russian || uiState !is IdentificationUiState.Success) {
            localizedState = uiState
            return@LaunchedEffect
        }

        val originalResult = uiState.result

        localizedState =
            IdentificationUiState.Success(
                result = localizeCare(originalResult),
            )

        val translationManager =
            PlantTranslationManager(language)

        try {
            translationManager.prepare()

            val translatedCandidates =
                originalResult.candidates.map { candidate ->
                    val species = candidate.speciesInfo

                    candidate.copy(
                        speciesInfo =
                            species?.copy(
                                watering = localizeWatering(species.watering),
                                light = localizeLight(species.light),
                                temperature = species.temperature,
                                description =
                                    translationManager.translate(
                                        species.description,
                                    ),
                            ),
                    )
                }

            localizedState =
                IdentificationUiState.Success(
                    result =
                        originalResult.copy(
                            candidates = translatedCandidates,
                        ),
                )
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.e(
                "PhytoTranslation",
                "Plant localization failed",
                exception,
            )
        } finally {
            translationManager.close()
        }
    }

    IdentificationResultScreen(
        photoPath = photoPath,
        uiState = localizedState,
        onBack = onBack,
        onRetakePhoto = onRetakePhoto,
        onRetry = onRetry,
        onAddToCollection = onAddToCollection,
    )
}

private fun localizeCare(result: IdentificationResult): IdentificationResult =
    result.copy(
        candidates =
            result.candidates.map { candidate ->
                val species = candidate.speciesInfo

                candidate.copy(
                    speciesInfo =
                        species?.copy(
                            watering = localizeWatering(species.watering),
                            light = localizeLight(species.light),
                        ),
                )
            },
    )

private fun localizeWatering(value: String?): String? =
    when (value?.trim()?.lowercase()) {
        "none" -> "Не требуется"
        "minimum" -> "Минимальный"
        "low" -> "Редкий"
        "average" -> "Умеренный"
        "moderate" -> "Умеренный"
        "medium" -> "Умеренный"
        "frequent" -> "Частый"
        "high" -> "Обильный"
        "maximum" -> "Обильный"
        else -> value
    }

private fun localizeLight(value: String?): String? =
    when (value?.trim()?.lowercase()) {
        "full sun" -> "Прямой солнечный свет"
        "part sun" -> "Частичное солнце"
        "partial sun" -> "Частичное солнце"
        "part shade" -> "Полутень"
        "partial shade" -> "Полутень"
        "full shade" -> "Тень"
        "shade" -> "Тень"
        "filtered shade" -> "Рассеянный свет"
        "indirect light" -> "Рассеянный свет"
        "bright indirect light" -> "Яркий рассеянный свет"
        "low light" -> "Слабое освещение"
        else -> value
    }
