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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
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
import com.phytotick.mobile.ui.components.PhytoButton
import com.phytotick.mobile.ui.components.PhytoButtonStyle
import com.phytotick.mobile.ui.components.PhytoCard
import com.phytotick.mobile.ui.components.PlantIllustration
import com.phytotick.mobile.ui.theme.LocalPhytoColors

private const val IDENTIFIED_PLANT_NAME =
    "Эпипремнум золотистый"

@Composable
fun IdentificationResultScreen(
    photoPath: String,
    onBack: () -> Unit,
    onRetakePhoto: () -> Unit,
    onAddToCollection: (String) -> Unit,
) {
    val colors = LocalPhytoColors.current

    val photo =
        remember(photoPath) {
            runCatching {
                val bounds =
                    BitmapFactory.Options().apply {
                        inJustDecodeBounds = true
                    }

                BitmapFactory.decodeFile(
                    photoPath,
                    bounds,
                )

                val largestSide =
                    maxOf(
                        bounds.outWidth,
                        bounds.outHeight,
                    )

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
            contentAlignment = Alignment.Center,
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
                    modifier = Modifier.size(270.dp),
                )
            }

            IconButton(
                onClick = onBack,
                modifier =
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .clip(CircleShape)
                        .background(
                            colors.surface.copy(alpha = 0.88f),
                        ),
            ) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Назад",
                    tint = colors.text,
                )
            }

            Row(
                modifier =
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            colors.surface.copy(alpha = 0.92f),
                        ).padding(
                            horizontal = 10.dp,
                            vertical = 7.dp,
                        ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(16.dp),
                )

                Text(
                    text = "Совпадение 94%",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.text,
                )
            }
        }

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 16.dp,
                    ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier =
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(colors.tint)
                        .padding(
                            horizontal = 10.dp,
                            vertical = 6.dp,
                        ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(15.dp),
                )

                Text(
                    text = "Демонстрационный результат",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.text,
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = IDENTIFIED_PLANT_NAME,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.text,
                )

                Text(
                    text = "Epipremnum aureum · Семейство Ароидные",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }

            Text(
                text = "Рекомендуемый уход",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.text,
            )

            PhytoCard {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CareFact(
                        title = "Полив",
                        value = "Раз в 7 дней",
                        symbol = "💧",
                    )

                    CareFact(
                        title = "Свет",
                        value = "Яркий рассеянный",
                        symbol = "☀️",
                    )

                    CareFact(
                        title = "Влажность",
                        value = "50–60%",
                        symbol = "◌",
                    )

                    CareFact(
                        title = "Температура",
                        value = "18–27 °C",
                        symbol = "🌡",
                    )
                }
            }

            PhytoCard {
                Text(
                    text =
                        "Эпипремнум любит яркий рассеянный свет и умеренный полив. " +
                            "Давайте верхнему слою грунта немного просохнуть между поливами " +
                            "и периодически протирайте листья от пыли.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.text,
                )
            }

            Text(
                text = "Результат показан в демонстрационном режиме: автоматическое распознавание фотографии пока не подключено.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )

            PhytoButton(
                text = "Добавить в коллекцию",
                onClick = {
                    onAddToCollection(IDENTIFIED_PLANT_NAME)
                },
            )

            PhytoButton(
                text = "Сделать другое фото",
                onClick = onRetakePhoto,
                style = PhytoButtonStyle.OUTLINED,
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun CareFact(
    title: String,
    value: String,
    symbol: String,
) {
    val colors = LocalPhytoColors.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(colors.tint),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = symbol,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Column(
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
            )

            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = colors.text,
            )
        }
    }
}
