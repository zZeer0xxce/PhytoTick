
package com.phytotick.mobile.ui.plants

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phytotick.mobile.domain.model.Plant
import com.phytotick.mobile.ui.components.PhytoButton
import com.phytotick.mobile.ui.components.PhytoCard
import com.phytotick.mobile.ui.components.PhytoChip
import com.phytotick.mobile.ui.theme.LocalPhytoColors

@Composable
fun PlantsScreen(
    uiState: PlantsUiState,
    onRetry: () -> Unit,
    onCareClick: () -> Unit,
    onAddClick: () -> Unit,
    onPlantClick: (String) -> Unit,
) {
    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    var selectedFilter by rememberSaveable {
        mutableStateOf("Все")
    }

    var infoDialog by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val colors = LocalPhytoColors.current

    val plants =
        (uiState as? PlantsUiState.Content)
            ?.plants
            .orEmpty()

    val indoorPlants = plants.filterNot(::isGardenPlant)
    val gardenPlants = plants.filter(::isGardenPlant)

    val searchFiltered =
        plants.filter {
            it.name.contains(searchQuery.trim(), ignoreCase = true) ||
                it.notes.orEmpty().contains(searchQuery.trim(), ignoreCase = true)
        }

    val filteredPlants =
        when (selectedFilter) {
            "Комнатные" -> searchFiltered.filterNot(::isGardenPlant)
            "Садовые" -> searchFiltered.filter(::isGardenPlant)
            else -> searchFiltered
        }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .background(colors.background)
                .padding(horizontal = 16.dp)
                .padding(top = 24.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "Дома становится зелено",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textSecondary,
                )

                Text(
                    text = "Мои растения",
                    style =
                        MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                    color = colors.text,
                )
            }

            Box(
                modifier =
                    Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.surface)
                        .border(1.dp, colors.outline, CircleShape)
                        .clickable {
                            infoDialog = "Уведомления"
                        },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Notifications,
                    contentDescription = "Уведомления",
                    tint = colors.text,
                )

                Box(
                    modifier =
                        Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 7.dp, end = 7.dp)
                            .size(9.dp)
                            .background(colors.danger, CircleShape),
                )
            }
        }

        // Search
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Найти растение")
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Поиск",
                    tint = colors.textSecondary,
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            colors =
                OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.outlineField,
                    unfocusedBorderColor = colors.outlineField,
                    focusedContainerColor = colors.surface,
                    unfocusedContainerColor = colors.surface,
                    focusedTextColor = colors.text,
                    unfocusedTextColor = colors.text,
                    cursorColor = colors.accent,
                ),
        )

        // Filters
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PhytoChip(
                text = "Все ${plants.size}",
                selected = selectedFilter == "Все",
                onClick = { selectedFilter = "Все" },
            )

            PhytoChip(
                text = "Комнатные",
                selected = selectedFilter == "Комнатные",
                onClick = { selectedFilter = "Комнатные" },
            )

            PhytoChip(
                text = "Садовые",
                selected = selectedFilter == "Садовые",
                onClick = { selectedFilter = "Садовые" },
            )
        }

        // Care banner
        Card(
            onClick = onCareClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors =
                CardDefaults.cardColors(
                    containerColor = colors.tint,
                ),
        ) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(colors.waterContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.WaterDrop,
                        contentDescription = null,
                        tint = colors.accent,
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = "Уход на сегодня",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.text,
                    )

                    Text(
                        text =
                            if (plants.isEmpty()) {
                                "Добавьте своё первое растение"
                            } else {
                                "Настройте расписание ухода за растениями"
                            },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                }

                Text(
                    text = "›",
                    fontSize = 27.sp,
                    color = colors.textSecondary,
                )
            }
        }

        // UI states
        when (uiState) {
            is PlantsUiState.Loading -> {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(
                            color = colors.primary,
                        )

                        Text(
                            text = "Загружаем растения...",
                            color = colors.textSecondary,
                        )
                    }
                }
            }

            is PlantsUiState.Error -> {
                PhytoCard {
                    Text(
                        text = "Не удалось загрузить растения",
                        style = MaterialTheme.typography.titleMedium,
                    )

                    Text(
                        text = uiState.message,
                        color = colors.textSecondary,
                    )

                    PhytoButton(
                        text = "Повторить",
                        onClick = onRetry,
                    )
                }
            }

            is PlantsUiState.Empty -> {
                PhytoCard {
                    Icon(
                        imageVector = Icons.Filled.Eco,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(36.dp),
                    )

                    Text(
                        text = "Здесь пока пусто",
                        style = MaterialTheme.typography.titleMedium,
                    )

                    Text(
                        text = "Добавьте первое растение в свою коллекцию.",
                        color = colors.textSecondary,
                    )
                }
            }

            is PlantsUiState.Content -> {
                uiState.message?.let { message ->
                    Text(
                        text = message,
                        color =
                            if (uiState.messageIsError) {
                                colors.danger
                            } else {
                                colors.accent
                            },
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                if (filteredPlants.isEmpty()) {
                    PhytoCard {
                        Text(
                            text = "Ничего не найдено",
                            style = MaterialTheme.typography.titleMedium,
                        )

                        Text(
                            text = "Попробуйте изменить поисковый запрос или фильтр.",
                            color = colors.textSecondary,
                        )
                    }
                } else {
                    // Two-column plant grid
                    filteredPlants.chunked(2).forEachIndexed { rowIndex, rowPlants ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            rowPlants.forEachIndexed { columnIndex, plant ->
                                PlantCard(
                                    plant = plant,
                                    variant = rowIndex * 2 + columnIndex,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        onPlantClick(plant.id)
                                    },
                                )
                            }

                            if (rowPlants.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Text(
                    text = "Комнатные: ${indoorPlants.size} · Садовые: ${gardenPlants.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }
        }

        // Identify button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            PhytoButton(
                text = "Распознать",
                modifier = Modifier.width(210.dp),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = null,
                    )
                },
                onClick = onAddClick,
            )
        }
    }

    infoDialog?.let { title ->
        AlertDialog(
            onDismissRequest = {
                infoDialog = null
            },
            title = {
                Text(title)
            },
            text = {
                Text(
                    when (title) {
                        "Уведомления" ->
                            "Уведомления о поливе появятся после реализации расписания ухода."

                        else ->
                            "Функция определения растений будет подключена на следующем этапе."
                    },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        infoDialog = null
                    },
                ) {
                    Text("Понятно")
                }
            },
        )
    }
}

@Composable
private fun PlantCard(
    plant: Plant,
    variant: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = LocalPhytoColors.current

    // Загружаем сохранённую фотографию растения.
    val plantPhoto =
        remember(plant.photoKey) {
            plant.photoKey
                ?.takeIf { it.isNotBlank() }
                ?.let { path ->
                    runCatching {
                        BitmapFactory.decodeFile(path)
                    }.getOrNull()
                }
        }

    Column(
        modifier =
            modifier
                .clip(RoundedCornerShape(20.dp))
                .background(colors.surface)
                .border(1.dp, colors.outline, RoundedCornerShape(20.dp))
                .clickable(onClick = onClick)
                .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(118.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(colors.hero),
        ) {
            // Если фотография существует, показываем её.
            // Иначе используем прежнюю иллюстрацию.
            if (plantPhoto != null) {
                Image(
                    bitmap = plantPhoto.asImageBitmap(),
                    contentDescription = "Фотография ${plant.name}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            } else {
                PlantIllustration(
                    variant = variant,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Row(
                modifier =
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.navIndicator)
                        .padding(horizontal = 7.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "✦",
                    fontSize = 10.sp,
                    color = colors.accent,
                )

                Text(
                    text = "Уход не настроен",
                    fontSize = 9.sp,
                    color = colors.text,
                    maxLines = 1,
                )
            }
        }

        Text(
            text = plant.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Text(
            text =
                plant.notes
                    ?.takeIf { it.isNotBlank() }
                    ?: "Растение в вашей коллекции",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PlantIllustration(
    variant: Int,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPhytoColors.current

    Canvas(modifier = modifier.padding(8.dp)) {
        val w = size.width
        val h = size.height

        val stemColor = colors.accent
        val leafColor = colors.primaryStrong
        val lightLeaf = colors.navIndicator

        // Stems
        drawLine(
            stemColor,
            Offset(w * 0.5f, h * 0.72f),
            Offset(w * 0.5f, h * 0.20f),
            strokeWidth = 3.dp.toPx(),
        )

        drawLine(
            stemColor,
            Offset(w * 0.5f, h * 0.52f),
            Offset(w * 0.27f, h * 0.30f),
            strokeWidth = 2.dp.toPx(),
        )

        drawLine(
            stemColor,
            Offset(w * 0.5f, h * 0.47f),
            Offset(w * 0.73f, h * 0.26f),
            strokeWidth = 2.dp.toPx(),
        )

        // Leaves
        drawLeaf(
            w * 0.30f,
            h * 0.29f,
            w * 0.15f,
            h * 0.075f,
            -35f,
            leafColor,
        )

        drawLeaf(
            w * 0.70f,
            h * 0.25f,
            w * 0.15f,
            h * 0.075f,
            35f,
            lightLeaf,
        )

        when (variant % 4) {
            0 -> {
                drawLeaf(w * 0.43f, h * 0.20f, w * 0.12f, h * 0.10f, -25f, lightLeaf)
                drawLeaf(w * 0.58f, h * 0.43f, w * 0.13f, h * 0.07f, 25f, leafColor)
                drawLeaf(w * 0.35f, h * 0.48f, w * 0.12f, h * 0.07f, -25f, lightLeaf)
            }

            1 -> {
                drawLeaf(w * 0.35f, h * 0.19f, w * 0.15f, h * 0.09f, -20f, leafColor)
                drawLeaf(w * 0.65f, h * 0.18f, w * 0.15f, h * 0.09f, 20f, leafColor)
                drawLeaf(w * 0.50f, h * 0.39f, w * 0.16f, h * 0.09f, 0f, lightLeaf)
            }

            2 -> {
                drawLeaf(w * 0.22f, h * 0.42f, w * 0.13f, h * 0.07f, -40f, lightLeaf)
                drawLeaf(w * 0.78f, h * 0.42f, w * 0.13f, h * 0.07f, 40f, leafColor)
                drawLeaf(w * 0.45f, h * 0.17f, w * 0.12f, h * 0.08f, -15f, leafColor)
                drawLeaf(w * 0.60f, h * 0.31f, w * 0.12f, h * 0.08f, 25f, lightLeaf)
            }

            else -> {
                drawLeaf(w * 0.32f, h * 0.19f, w * 0.12f, h * 0.09f, -25f, lightLeaf)
                drawLeaf(w * 0.68f, h * 0.19f, w * 0.12f, h * 0.09f, 25f, leafColor)
                drawLeaf(w * 0.28f, h * 0.46f, w * 0.13f, h * 0.07f, -35f, leafColor)
                drawLeaf(w * 0.72f, h * 0.46f, w * 0.13f, h * 0.07f, 35f, lightLeaf)
            }
        }

        // Pot
        val pot =
            Path().apply {
                moveTo(w * 0.34f, h * 0.62f)
                lineTo(w * 0.66f, h * 0.62f)
                lineTo(w * 0.61f, h * 0.91f)
                lineTo(w * 0.39f, h * 0.91f)
                close()
            }

        drawPath(
            path = pot,
            color = Color(0xFFC47C55),
        )

        drawRoundRect(
            color = Color(0xFFD99A6B),
            topLeft = Offset(w * 0.32f, h * 0.59f),
            size = Size(w * 0.36f, h * 0.07f),
            cornerRadius = CornerRadius(5.dp.toPx()),
        )

        drawRoundRect(
            color = Color(0xFFA95E3E),
            topLeft = Offset(w * 0.40f, h * 0.87f),
            size = Size(w * 0.20f, h * 0.035f),
            cornerRadius = CornerRadius(3.dp.toPx()),
        )
    }
}

private fun DrawScope.drawLeaf(
    centerX: Float,
    centerY: Float,
    width: Float,
    height: Float,
    angle: Float,
    color: Color,
) {
    rotate(
        degrees = angle,
        pivot = Offset(centerX, centerY),
    ) {
        drawOval(
            color = color,
            topLeft =
                Offset(
                    centerX - width / 2,
                    centerY - height / 2,
                ),
            size = Size(width, height),
        )
    }
}

// Temporary classification until the API provides a plant category.
private fun isGardenPlant(plant: Plant): Boolean {
    val text = "${plant.name} ${plant.notes.orEmpty()}".lowercase()

    val gardenKeywords =
        listOf(
            "сад",
            "огород",
            "гряд",
            "улич",
            "роза",
            "петуния",
            "помидор",
            "томат",
            "огурец",
            "клубника",
            "виноград",
            "тюльпан",
            "пион",
            "лаванда",
            "смородина",
            "малина",
            "garden",
            "outdoor",
        )

    return gardenKeywords.any { text.contains(it) }
}
