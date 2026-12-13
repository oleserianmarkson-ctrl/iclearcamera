package com.iclear.camera

import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build

enum class Tier { FULL, LIMITED, LEGACY }

object TierDetector {

    fun detect(context: Context): Tier {
        val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val cameraId = manager.cameraIdList.firstOrNull() ?: return Tier.LEGACY

        val chars = manager.getCameraCharacteristics(cameraId)
        val level = chars.get(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL)

        val isFull = level == CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_FULL ||
                     level == CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_3

        val hasRaw = chars.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)
            ?.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_RAW) == true

        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memoryClass = activityManager.memoryClass // in MB

        return when {
            isFull && hasRaw && memoryClass >= 192 -> Tier.FULL
            isFull || memoryClass >= 128 -> Tier.LIMITED
            else -> Tier.LEGACY
        }
    }

    fun getFrameCount(tier: Tier, lux: Float): Int {
        val base = when {
            lux > 1000 -> 3
            lux > 100 -> 6
            else -> 12
        }
        return when (tier) {
            Tier.FULL -> base
            Tier.LIMITED -> minOf(base, 6)
            Tier.LEGACY -> 3
        }
    }
}
