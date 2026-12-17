
package com.phytotick.mobile.ui.identification

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.phytotick.mobile.domain.model.identification.IdentificationCandidate
import com.phytotick.mobile.ui.components.PhytoButton
import com.phytotick.mobile.ui.components.PhytoButtonStyle
import com.phytotick.mobile.ui.components.PhytoCard
import com.phytotick.mobile.ui.components.PlantIllustration
import com.phytotick.mobile.ui.theme.LocalPhytoColors

@Composable
fun IdentificationResultScreen(
    photoPath: String,
    uiState: IdentificationUiState,
    onBack: () -> Unit,
    onRetakePhoto: () -> Unit,
    onRetry: () -> Unit,
    onAddToCollection: (IdentificationCandidate, String) -> Unit,
) {
    val colors = LocalPhytoColors.current

    val photo =
        remember(photoPath) {
            runCatching {
                val bounds =
                    BitmapFactory.Options().apply {
                        inJustDecodeBounds = true
                    }
                BitmapFactory.decodeFile(photoPath, bounds)
                val largestSide = maxOf(bounds.outWidth, bounds.outHeight)
                val sampleSize =
                    if (largestSide > 1800) {
                        (largestSide / 1800).coerceAtLeast(1)
                    } else {
                        1
                    }
                BitmapFactory.decodeFile(
                    photoPath,
                    BitmapFactory.Options().apply {
                        inSampleSize = sampleSize
                    },
                )
            }.getOrNull()
        }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(colors.background)
                .verticalScroll(rememberScrollState()),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .background(colors.hero),
        ) {
            if (photo != null) {
                Image(
                    bitmap = photo.asImageBitmap(),
                    contentDescription = "Фотография растения",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            } else {
                PlantIllustration(
                    modifier =
                        Modifier
                            .size(270.dp)
                            .align(Alignment.Center),
                )
            }

            IconButton(
                onClick = onBack,
                modifier =
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .clip(CircleShape)
                        .background(colors.surface.copy(alpha = 0.88f)),
            ) {
                Icon(
                    Icons.Filled.ArrowBack,
                    contentDescription = "Назад",
                    tint = colors.text,
                )
            }

            IconButton(
                onClick = onRetakePhoto,
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .clip(CircleShape)
                        .background(colors.surface.copy(alpha = 0.88f)),
            ) {
                Icon(
                    Icons.Filled.CameraAlt,
                    contentDescription = "Сделать другое фото",
                    tint = colors.text,
                )
            }
        }

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(
                        RoundedCornerShape(
                            topStart = 24.dp,
                            topEnd = 24.dp,
                        ),
                    ).background(colors.background)
                    .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (val state = uiState) {
                IdentificationUiState.Idle,
                IdentificationUiState.Loading,
                -> LoadingContent()

                is IdentificationUiState.Error ->
                    ErrorContent(
                        message = state.message,
                        onRetry = onRetry,
                        onRetakePhoto = onRetakePhoto,
                    )

                is IdentificationUiState.Success -> {
                    val candidate = state.result.bestCandidate
                    if (candidate == null) {
                        ErrorContent(
                            message = "Не удалось определить растение.",
                            onRetry = onRetry,
                            onRetakePhoto = onRetakePhoto,
                        )
                    } else {
                        IdentificationSuccessContent(
                            candidate = candidate,
                            allCandidates = state.result.candidates,
                            photoPath = photoPath,
                            onAddToCollection = onAddToCollection,
                            onRetakePhoto = onRetakePhoto,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingContent() {
    val colors = LocalPhytoColors.current
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        CircularProgressIndicator(color = colors.accent)
        Text(
            text = "Определяем растение...",
            style = MaterialTheme.typography.titleMedium,
            color = colors.text,
        )
        Text(
            text = "Анализируем фотографию и загружаем рекомендации по уходу.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
        )
    }
}

@Composable
private fun ErrorContent(
    message: String,
    onRetry: () -> Unit,
    onRetakePhoto: () -> Unit,
) {
    val colors = LocalPhytoColors.current
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Не удалось распознать растение",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.text,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )
        PhytoButton(text = "Повторить", onClick = onRetry)
        PhytoButton(
            text = "Сделать другое фото",
            onClick = onRetakePhoto,
            style = PhytoButtonStyle.OUTLINED,
        )
    }
}

@Composable
private fun IdentificationSuccessContent(
    candidate: IdentificationCandidate,
    allCandidates: List<IdentificationCandidate>,
    photoPath: String,
    onAddToCollection: (IdentificationCandidate, String) -> Unit,
    onRetakePhoto: () -> Unit,
) {
    val colors = LocalPhytoColors.current
    val percentage =
        candidate.probability?.let {
            (it * 100).coerceIn(0.0, 100.0)
        }

    Row(
        modifier =
            Modifier
                .clip(RoundedCornerShape(50))
                .background(colors.tint)
                .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = colors.accent,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text =
                percentage?.let {
                    "Совпадение ${it.toInt()}%"
                } ?: "Растение распознано",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.text,
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text =
                candidate.commonName
                    ?.takeIf { it.isNotBlank() }
                    ?: candidate.scientificName,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colors.text,
        )
        Text(
            text = candidate.scientificName,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
        )
    }

    val otherCandidates = allCandidates.drop(1)
    if (otherCandidates.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Также похоже",
                style = MaterialTheme.typography.labelLarge,
                color = colors.textSecondary,
            )
            otherCandidates.forEach { item ->
                val percent = item.probability?.let { (it * 100).toInt() }
                Text(
                    text =
                        buildString {
                            append(
                                item.commonName?.takeIf { it.isNotBlank() }
                                    ?: item.scientificName,
                            )
                            if (percent != null) append(" $percent%")
                        },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.text,
                )
            }
        }
    }

    Text(
        text = "Рекомендуемый уход",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = colors.text,
    )

    val care = candidate.speciesInfo
    if (care == null) {
        PhytoCard {
            Text(
                text = "Справочная информация об этом виде пока недоступна. Результат распознавания Pl@ntNet сохранён.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CareFact(
                    title = "Полив",
                    value = care.watering ?: "Нет данных",
                    symbol = "💧",
                    modifier = Modifier.weight(1f),
                )
                CareFact(
                    title = "Свет",
                    value = care.light ?: "Нет данных",
                    symbol = "☀️",
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CareFact(
                    title = "Влажность",
                    value = "Нет данных",
                    symbol = "◌",
                    modifier = Modifier.weight(1f),
                )
                CareFact(
                    title = "Температура",
                    value = care.temperature ?: "Нет данных",
                    symbol = "🌡",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        care.description?.takeIf { it.isNotBlank() }?.let { description ->
            PhytoCard {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.text,
                )
            }
        }
    }

    PhytoButton(
        text = "Добавить в коллекцию",
        onClick = { onAddToCollection(candidate, photoPath) },
    )
    PhytoButton(
        text = "Сделать другое фото",
        onClick = onRetakePhoto,
        style = PhytoButtonStyle.OUTLINED,
    )
    Spacer(modifier = Modifier.height(8.dp))
}

@Composable
private fun CareFact(
    title: String,
    value: String,
    symbol: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPhytoColors.current
    PhytoCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(text = symbol)
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary,
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = colors.text,
            )
        }
    }
}
