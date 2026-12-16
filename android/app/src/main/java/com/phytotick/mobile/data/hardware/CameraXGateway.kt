package com.phytotick.mobile.data.hardware

import android.content.Context
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.LifecycleCameraController
import androidx.core.content.ContextCompat
import com.phytotick.mobile.domain.hardware.CameraGateway
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class CameraXGateway(
    private val context: Context,
    private val controller: LifecycleCameraController,
) : CameraGateway {
    override suspend fun capturePhoto(): String =
        suspendCancellableCoroutine { continuation ->
            val file =
                File.createTempFile(
                    "phytotick_",
                    ".jpg",
                    context.cacheDir,
                )

            val outputOptions =
                ImageCapture.OutputFileOptions
                    .Builder(file)
                    .build()

            controller.takePicture(
                outputOptions,
                ContextCompat.getMainExecutor(context),
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                        if (continuation.isActive) {
                            continuation.resume(file.absolutePath)
                        } else {
                            file.delete()
                        }
                    }

                    override fun onError(exception: ImageCaptureException) {
                        file.delete()

                        if (continuation.isActive) {
                            continuation.resumeWithException(exception)
                        }
                    }
                },
            )
        }
}
