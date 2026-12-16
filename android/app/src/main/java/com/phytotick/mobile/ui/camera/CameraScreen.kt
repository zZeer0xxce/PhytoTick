package com.phytotick.mobile.ui.camera

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.phytotick.mobile.data.hardware.CameraXGateway
import com.phytotick.mobile.domain.usecase.camera.CapturePhotoUseCase
import com.phytotick.mobile.ui.theme.LocalPhytoColors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun CameraScreen(
    onBack: () -> Unit,
    onPhotoSelected: (String) -> Unit,
) {
    val colors = LocalPhytoColors.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var permissionGranted by remember {
        mutableStateOf(context.hasCameraPermission())
    }

    var permissionRequested by rememberSaveable {
        mutableStateOf(false)
    }

    var showRationale by rememberSaveable {
        mutableStateOf(false)
    }

    var showTips by rememberSaveable {
        mutableStateOf(false)
    }

    var isProcessing by remember {
        mutableStateOf(false)
    }

    var cameraReady by remember {
        mutableStateOf(false)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    val hasCamera =
        remember(context) {
            context.packageManager.hasSystemFeature(
                PackageManager.FEATURE_CAMERA_ANY,
            )
        }

    val controller =
        remember(context) {
            LifecycleCameraController(context).apply {
                cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                setEnabledUseCases(CameraController.IMAGE_CAPTURE)
            }
        }

    val capturePhotoUseCase =
        remember(context, controller) {
            CapturePhotoUseCase(
                CameraXGateway(
                    context = context,
                    controller = controller,
                ),
            )
        }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
        ) { granted ->
            permissionGranted = granted
            permissionRequested = true
            errorMessage = null

            if (!granted) {
                errorMessage = "Доступ к камере не предоставлен."
            }
        }

    val galleryLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent(),
        ) { uri ->
            if (uri != null) {
                scope.launch {
                    isProcessing = true
                    errorMessage = null

                    try {
                        val path = saveGalleryPhoto(context, uri)
                        onPhotoSelected(path)
                    } catch (exception: CancellationException) {
                        throw exception
                    } catch (_: Exception) {
                        errorMessage = "Не удалось открыть фотографию."
                    } finally {
                        isProcessing = false
                    }
                }
            }
        }

    DisposableEffect(lifecycleOwner, context, hasCamera) {
        val observer =
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> {
                        val granted = context.hasCameraPermission()

                        permissionGranted = granted
                        cameraReady = granted && hasCamera

                        if (!granted) {
                            errorMessage = "Доступ к камере не предоставлен."
                        }
                    }

                    Lifecycle.Event.ON_STOP -> {
                        cameraReady = false
                    }

                    else -> Unit
                }
            }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    DisposableEffect(
        lifecycleOwner,
        controller,
        permissionGranted,
        hasCamera,
    ) {
        cameraReady = false

        if (permissionGranted && hasCamera) {
            try {
                controller.bindToLifecycle(lifecycleOwner)
                cameraReady = true
            } catch (_: Exception) {
                errorMessage = "Не удалось запустить камеру."
            }
        }

        onDispose {
            controller.unbind()
            cameraReady = false
        }
    }

    val permissionPermanentlyDenied =
        shouldOpenCameraSettings(
            permissionRequested = permissionRequested,
            permissionGranted = permissionGranted,
            shouldShowRationale = context.shouldShowCameraRationale(),
        )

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
                    .background(Color.Black),
            contentAlignment = Alignment.Center,
        ) {
            if (permissionGranted && hasCamera && cameraReady) {
                AndroidView(
                    factory = { viewContext ->
                        PreviewView(viewContext).apply {
                            implementationMode =
                                PreviewView.ImplementationMode.COMPATIBLE

                            scaleType = PreviewView.ScaleType.FILL_CENTER

                            this.controller = controller
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                )

                CameraFrame(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(320.dp)
                            .padding(horizontal = 32.dp),
                )
            } else {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = Color.White,
                    )

                    Text(
                        text =
                            when {
                                !hasCamera ->
                                    "На устройстве нет камеры"

                                !permissionGranted ->
                                    "Необходим доступ к камере"

                                else ->
                                    "Камера недоступна"
                            },
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )

                    Text(
                        text =
                            "Камера нужна, чтобы фотографировать растения " +
                                "для последующей идентификации.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center,
                    )

                    if (hasCamera && !permissionGranted) {
                        Button(
                            onClick = {
                                if (permissionPermanentlyDenied) {
                                    openApplicationSettings(context)
                                } else if (
                                    context.shouldShowCameraRationale()
                                ) {
                                    showRationale = true
                                } else {
                                    permissionLauncher.launch(
                                        Manifest.permission.CAMERA,
                                    )
                                }
                            },
                        ) {
                            Text(
                                if (permissionPermanentlyDenied) {
                                    "Открыть настройки"
                                } else {
                                    "Разрешить доступ"
                                },
                            )
                        }
                    }
                }
            }

            Row(
                modifier =
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CameraControlButton(
                    onClick = onBack,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Закрыть камеру",
                        tint = Color.White,
                    )
                }

                Text(
                    text = "Определить растение",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                )

                CameraControlButton(
                    onClick = {
                        showTips = true
                    },
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lightbulb,
                        contentDescription = "Советы по съёмке",
                        tint = Color.White,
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
                    .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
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
                textAlign = TextAlign.Center,
            )

            errorMessage?.let { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.danger,
                    textAlign = TextAlign.Center,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    IconButton(
                        onClick = {
                            galleryLauncher.launch("image/*")
                        },
                        enabled = !isProcessing,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PhotoLibrary,
                            contentDescription = "Открыть галерею",
                            tint = colors.text,
                        )
                    }

                    Text(
                        text = "Галерея",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.text,
                    )
                }

                IconButton(
                    onClick = {
                        scope.launch {
                            isProcessing = true
                            errorMessage = null

                            try {
                                capturePhotoUseCase()
                                    .onSuccess { path ->
                                        onPhotoSelected(path)
                                    }.onFailure {
                                        errorMessage = "Не удалось сделать фотографию."
                                    }
                            } finally {
                                isProcessing = false
                            }
                        }
                    },
                    enabled =
                        permissionGranted &&
                            hasCamera &&
                            cameraReady &&
                            !isProcessing,
                    modifier =
                        Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(
                                if (permissionGranted && cameraReady) {
                                    colors.primary
                                } else {
                                    colors.outline
                                },
                            ),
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
                            modifier = Modifier.size(30.dp),
                            tint = colors.onPrimary,
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    IconButton(
                        onClick = {
                            showTips = true
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = "Советы по съёмке",
                            tint = colors.text,
                        )
                    }

                    Text(
                        text = "Советы",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.text,
                    )
                }
            }
        }
    }

    if (showRationale) {
        AlertDialog(
            onDismissRequest = {
                showRationale = false
            },
            title = {
                Text("Зачем нужен доступ к камере?")
            },
            text = {
                Text(
                    "PhytoTick использует камеру для фотографирования растений. " +
                        "Без разрешения вы сможете выбрать готовую фотографию из галереи.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRationale = false

                        permissionLauncher.launch(
                            Manifest.permission.CAMERA,
                        )
                    },
                ) {
                    Text("Разрешить")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showRationale = false
                    },
                ) {
                    Text("Не сейчас")
                }
            },
        )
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
                    Text("• Используйте естественное освещение.")
                    Text("• Старайтесь захватить листья целиком.")
                    Text("• Избегайте бликов и резких теней.")
                    Text("• Держите камеру неподвижно.")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showTips = false
                    },
                ) {
                    Text("Понятно")
                }
            },
        )
    }
}

@Composable
private fun CameraControlButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier =
            Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.55f)),
    ) {
        content()
    }
}

@Composable
private fun CameraFrame(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val length = 36.dp.toPx()
        val stroke = 3.dp.toPx()
        val color = Color.White.copy(alpha = 0.9f)

        val left = stroke
        val top = stroke
        val right = size.width - stroke
        val bottom = size.height - stroke

        val corners =
            listOf(
                Triple(
                    Offset(left, top),
                    Offset(left + length, top),
                    Offset(left, top + length),
                ),
                Triple(
                    Offset(right, top),
                    Offset(right - length, top),
                    Offset(right, top + length),
                ),
                Triple(
                    Offset(left, bottom),
                    Offset(left + length, bottom),
                    Offset(left, bottom - length),
                ),
                Triple(
                    Offset(right, bottom),
                    Offset(right - length, bottom),
                    Offset(right, bottom - length),
                ),
            )

        corners.forEach { (corner, horizontal, vertical) ->
            drawLine(
                color = color,
                start = corner,
                end = horizontal,
                strokeWidth = stroke,
            )

            drawLine(
                color = color,
                start = corner,
                end = vertical,
                strokeWidth = stroke,
            )
        }
    }
}

private fun openApplicationSettings(context: Context) {
    val intent =
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts(
                "package",
                context.packageName,
                null,
            ),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    context.startActivity(intent)
}

private suspend fun saveGalleryPhoto(
    context: Context,
    uri: Uri,
): String =
    withContext(Dispatchers.IO) {
        val source =
            ImageDecoder.createSource(
                context.contentResolver,
                uri,
            )

        val bitmap =
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE

                val largestSide =
                    maxOf(
                        info.size.width,
                        info.size.height,
                    )

                if (largestSide > 2000) {
                    val scale = 2000f / largestSide

                    decoder.setTargetSize(
                        (info.size.width * scale).toInt().coerceAtLeast(1),
                        (info.size.height * scale).toInt().coerceAtLeast(1),
                    )
                }
            }

        val file =
            File.createTempFile(
                "phytotick_gallery_",
                ".jpg",
                context.cacheDir,
            )

        try {
            file.outputStream().use { output ->
                check(
                    bitmap.compress(
                        Bitmap.CompressFormat.JPEG,
                        90,
                        output,
                    ),
                )
            }

            file.absolutePath
        } catch (exception: Exception) {
            file.delete()
            throw exception
        } finally {
            bitmap.recycle()
        }
    }
