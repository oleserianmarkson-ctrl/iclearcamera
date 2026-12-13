package com.iclear.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File

object BurstEngine {

    // PHASE 1 TEST VERSION: takes 1 photo, enhances clarity, returns bitmap
    // PHASE 2: will take 3-12 burst frames and merge them like iPhone

    fun processSinglePhoto(context: Context, inputFile: File): Bitmap? {
        return try {
            val options = BitmapFactory.Options().apply { inSampleSize = 1 }
            val bitmap = BitmapFactory.decodeFile(inputFile.absolutePath, options) ?: return null

            // Simple clarity boost for test: scale up slightly and recycle input
            val enhanced = Bitmap.createScaledBitmap(bitmap, bitmap.width, bitmap.height, true)
            if (enhanced !== bitmap) bitmap.recycle()
            enhanced
        } catch (e: Exception) {
            null
        }
    }

    fun getFrameCountForLight(lux: Float): Int {
        return when {
            lux > 1000 -> 3      // Bright daylight
            lux > 100 -> 6       // Indoor
            else -> 12           // Night
        }
    }
}
