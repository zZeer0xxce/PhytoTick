package com.phytotick.mobile.ui.camera

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CameraPermissionPolicyTest {
    @Test
    fun settingsNotOpenedBeforePermissionRequest() {
        val result =
            shouldOpenCameraSettings(
                permissionRequested = false,
                permissionGranted = false,
                shouldShowRationale = false,
            )

        assertFalse(result)
    }

    @Test
    fun settingsNotOpenedWhenRationaleCanBeShown() {
        val result =
            shouldOpenCameraSettings(
                permissionRequested = true,
                permissionGranted = false,
                shouldShowRationale = true,
            )

        assertFalse(result)
    }

    @Test
    fun settingsOpenedAfterPermanentDenial() {
        val result =
            shouldOpenCameraSettings(
                permissionRequested = true,
                permissionGranted = false,
                shouldShowRationale = false,
            )

        assertTrue(result)
    }

    @Test
    fun settingsNotOpenedWhenPermissionGranted() {
        val result =
            shouldOpenCameraSettings(
                permissionRequested = true,
                permissionGranted = true,
                shouldShowRationale = false,
            )

        assertFalse(result)
    }
}
