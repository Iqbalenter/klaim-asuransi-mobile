package com.example.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.ByteArrayOutputStream

object ImageCompressionHelper {
    private const val MAX_DIMENSION = 800
    private const val TARGET_MAX_BYTES = 300 * 1024 // 300 KB → setelah Base64 ≈ 400 KB, aman untuk Firestore

    fun compressImageBeforeBase64(context: Context, uri: Uri): ByteArray? {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val originalBitmap = BitmapFactory.decodeStream(inputStream) ?: return null
            inputStream?.close()

            val resizedBitmap = resizeImage(originalBitmap)
            return compressToJpeg(resizedBitmap)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    private fun resizeImage(bitmap: Bitmap): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val maxDim = maxOf(width, height)

        if (maxDim <= MAX_DIMENSION) return bitmap

        val scale = MAX_DIMENSION.toFloat() / maxDim
        val newWidth = (width * scale).toInt()
        val newHeight = (height * scale).toInt()

        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }

    private fun compressToJpeg(bitmap: Bitmap): ByteArray {
        var quality = 100
        var outputBytes: ByteArray
        val outputStream = ByteArrayOutputStream()

        do {
            outputStream.reset()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
            outputBytes = outputStream.toByteArray()
            quality -= 10
        } while (outputBytes.size > TARGET_MAX_BYTES && quality > 10)

        // Return compressed bytes, ensure it's around 60-70 or lower if needed to hit target
        // If it's still > 500KB even at quality 10, we just return the minimum quality
        return outputBytes
    }
}
