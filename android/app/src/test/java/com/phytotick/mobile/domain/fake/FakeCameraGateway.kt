package com.phytotick.mobile.domain.fake

import com.phytotick.mobile.domain.hardware.CameraGateway

class FakeCameraGateway(
    var photoPath: String = "/fake/plant.jpg",
    var error: Exception? = null,
) : CameraGateway {
    var captureCalls: Int = 0
        private set

    override suspend fun capturePhoto(): String {
        captureCalls++

        error?.let {
            throw it
        }

        return photoPath
    }
}
