package com.phytotick.mobile.ui.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.phytotick.mobile.ui.components.PlantIllustration
import com.phytotick.mobile.ui.theme.LocalPhytoColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@Composable
fun CameraScreen(
    onBack: () -> Unit,
    onPhotoSelected: (String) -> Unit,
) {
    val colors = LocalPhytoColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showTips by rememberSaveable { mutableStateOf(false) }
    var isProcessing by rememberSaveable { mutableStateOf(false) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    val cameraLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.TakePicturePreview(),
        ) { bitmap ->
            if (bitmap == null) {
                errorMessage = null
            } else {
                scope.launch {
                    isProcessing = true
                    errorMessage = null

                    val path = saveBitmap(context, bitmap)

                    isProcessing = false

                    if (path != null) {
                        onPhotoSelected(path)
                    } else {
                        errorMessage = "Не удалось сохранить фотографию."
                    }
                }
            }
        }

    val galleryLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent(),
        ) { uri: Uri? ->
            if (uri != null) {
                scope.launch {
                    isProcessing = true
                    errorMessage = null

                    val bitmap = loadBitmap(context, uri)
                    val path =
                        bitmap?.let {
                            saveBitmap(context, it)
                        }

                    isProcessing = false

                    if (path != null) {
                        onPhotoSelected(path)
                    } else {
                        errorMessage =
                            "Не удалось открыть выбранное изображение."
                    }
                }
            }
        }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(colors.background),
    ) {
        Box(
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(colors.hero),
            contentAlignment = Alignment.Center,
        ) {
            PlantIllustration(
                modifier = Modifier.size(280.dp),
            )

            CameraFrame(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .padding(horizontal = 34.dp),
            )

            Row(
                modifier =
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CameraRoundButton(
                    onClick = onBack,
                    contentDescription = "Закрыть камеру",
                ) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = null,
                    )
                }

                Text(
                    text = "Определить растение",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.text,
                )

                CameraRoundButton(
                    onClick = { showTips = true },
                    contentDescription = "Советы по съёмке",
                ) {
                    Icon(
                        Icons.Filled.Lightbulb,
                        contentDescription = null,
                    )
                }
            }
        }

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(
                        RoundedCornerShape(
                            topStart = 28.dp,
                            topEnd = 28.dp,
                        ),
                    ).background(colors.surface2)
                    .padding(
                        horizontal = 20.dp,
                        vertical = 18.dp,
                    ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Наведите камеру на растение",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.text,
            )

            Text(
                text = "Старайтесь захватить листья целиком и избегайте резких теней.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )

            errorMessage?.let { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.danger,
                )
            }

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CameraAction(
                    label = "Галерея",
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.PhotoLibrary,
                            contentDescription = null,
                        )
                    },
                    onClick = {
                        runCatching {
                            galleryLauncher.launch("image/*")
                        }.onFailure {
                            errorMessage = "Не удалось открыть галерею."
                        }
                    },
                    enabled = !isProcessing,
                )

                Box(
                    modifier =
                        Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(colors.primary)
                            .clickable(enabled = !isProcessing) {
                                errorMessage = null

                                runCatching {
                                    cameraLauncher.launch(null)
                                }.onFailure {
                                    errorMessage =
                                        "Не удалось открыть камеру на этом устройстве."
                                }
                            },
                    contentAlignment = Alignment.Center,
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp),
                            color = colors.onPrimary,
                            strokeWidth = 3.dp,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = "Сделать фото",
                            tint = colors.onPrimary,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }

                CameraAction(
                    label = "Советы",
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = null,
                        )
                    },
                    onClick = { showTips = true },
                    enabled = !isProcessing,
                )
            }
        }
    }

    if (showTips) {
        AlertDialog(
            onDismissRequest = {
                showTips = false
            },
            title = {
                Text("Как сделать хорошее фото")
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("• Снимайте растение целиком или крупный план листьев.")
                    Text("• Выберите естественное освещение без сильных бликов.")
                    Text("• Не закрывайте листья руками и другими предметами.")
                    Text("• По возможности используйте однотонный фон.")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showTips = false },
                ) {
                    Text("Понятно")
                }
            },
        )
    }
}

@Composable
private fun CameraRoundButton(
    onClick: () -> Unit,
    contentDescription: String,
    content: @Composable () -> Unit,
) {
    val colors = LocalPhytoColors.current

    IconButton(
        onClick = onClick,
        modifier =
            Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(colors.surface.copy(alpha = 0.85f))
                .semantics {
                    this.contentDescription = contentDescription
                },
    ) {
        content()
    }
}

@Composable
private fun CameraAction(
    label: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    enabled: Boolean,
) {
    val colors = LocalPhytoColors.current

    Column(
        modifier =
            Modifier
                .clip(RoundedCornerShape(16.dp))
                .clickable(
                    enabled = enabled,
                    onClick = onClick,
                ).padding(
                    horizontal = 10.dp,
                    vertical = 6.dp,
                ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier.size(30.dp),
            contentAlignment = Alignment.Center,
        ) {
            icon()
        }

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color =
                if (enabled) {
                    colors.text
                } else {
                    colors.textSecondary
                },
        )
    }
}

@Composable
private fun CameraFrame(modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(
        modifier = modifier,
    ) {
        val lineLength = 42.dp.toPx()
        val stroke = 4.dp.toPx()
        val inset = 2.dp.toPx()

        val right = size.width - inset
        val bottom = size.height - inset

        val cornerColor = Color.White.copy(alpha = 0.9f)

        drawLine(
            cornerColor,
            androidx.compose.ui.geometry
                .Offset(inset, inset),
            androidx.compose.ui.geometry.Offset(
                inset + lineLength,
                inset,
            ),
            stroke,
        )

        drawLine(
            cornerColor,
            androidx.compose.ui.geometry
                .Offset(inset, inset),
            androidx.compose.ui.geometry.Offset(
                inset,
                inset + lineLength,
            ),
            stroke,
        )

        drawLine(
            cornerColor,
            androidx.compose.ui.geometry.Offset(
                right - lineLength,
                inset,
            ),
            androidx.compose.ui.geometry
                .Offset(right, inset),
            stroke,
        )

        drawLine(
            cornerColor,
            androidx.compose.ui.geometry
                .Offset(right, inset),
            androidx.compose.ui.geometry.Offset(
                right,
                inset + lineLength,
            ),
            stroke,
        )

        drawLine(
            cornerColor,
            androidx.compose.ui.geometry.Offset(
                inset,
                bottom - lineLength,
            ),
            androidx.compose.ui.geometry
                .Offset(inset, bottom),
            stroke,
        )

        drawLine(
            cornerColor,
            androidx.compose.ui.geometry
                .Offset(inset, bottom),
            androidx.compose.ui.geometry.Offset(
                inset + lineLength,
                bottom,
            ),
            stroke,
        )

        drawLine(
            cornerColor,
            androidx.compose.ui.geometry.Offset(
                right - lineLength,
                bottom,
            ),
            androidx.compose.ui.geometry
                .Offset(right, bottom),
            stroke,
        )

        drawLine(
            cornerColor,
            androidx.compose.ui.geometry.Offset(
                right,
                bottom - lineLength,
            ),
            androidx.compose.ui.geometry
                .Offset(right, bottom),
            stroke,
        )
    }
}

private suspend fun saveBitmap(
    context: Context,
    bitmap: Bitmap,
): String? =
    withContext(Dispatchers.IO) {
        runCatching {
            val file =
                File(
                    context.cacheDir,
                    "phytotick_${System.currentTimeMillis()}.jpg",
                )

            FileOutputStream(file).use { output ->
                bitmap.compress(
                    Bitmap.CompressFormat.JPEG,
                    90,
                    output,
                )
            }

            file.absolutePath
        }.getOrNull()
    }

private suspend fun loadBitmap(
    context: Context,
    uri: Uri,
): Bitmap? =
    withContext(Dispatchers.IO) {
        runCatching {
            val bounds =
                BitmapFactory.Options().apply {
                    inJustDecodeBounds = true
                }

            context.contentResolver
                .openInputStream(uri)
                ?.use { input ->
                    BitmapFactory.decodeStream(
                        input,
                        null,
                        bounds,
                    )
                }

            val largestSide =
                maxOf(
                    bounds.outWidth,
                    bounds.outHeight,
                )

            val sampleSize =
                if (largestSide > 2000) {
                    (largestSide / 2000).coerceAtLeast(1)
                } else {
                    1
                }

            val options =
                BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                }

            context.contentResolver
                .openInputStream(uri)
                ?.use { input ->
                    BitmapFactory.decodeStream(
                        input,
                        null,
                        options,
                    )
                }
        }.getOrNull()
    }
