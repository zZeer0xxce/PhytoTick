package com.phytotick.mobile.ui.camera

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

internal fun Context.hasCameraPermission(): Boolean =
    ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.CAMERA,
    ) == PackageManager.PERMISSION_GRANTED

internal fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

internal fun Context.shouldShowCameraRationale(): Boolean =
    findActivity()?.let { activity ->
        ActivityCompat.shouldShowRequestPermissionRationale(
            activity,
            Manifest.permission.CAMERA,
        )
    } ?: false

internal fun shouldOpenCameraSettings(
    permissionRequested: Boolean,
    permissionGranted: Boolean,
    shouldShowRationale: Boolean,
): Boolean =
    permissionRequested &&
        !permissionGranted &&
        !shouldShowRationale
