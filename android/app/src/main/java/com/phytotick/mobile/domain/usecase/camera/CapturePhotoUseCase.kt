package com.phytotick.mobile.domain.usecase.camera

import com.phytotick.mobile.domain.hardware.CameraGateway
import kotlinx.coroutines.CancellationException

class CapturePhotoUseCase(
    private val cameraGateway: CameraGateway,
) {
    suspend operator fun invoke(): Result<String> =
        try {
            val photoPath = cameraGateway.capturePhoto()

            require(photoPath.isNotBlank()) {
                "Не удалось сохранить фотографию."
            }

            Result.success(photoPath)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
}
