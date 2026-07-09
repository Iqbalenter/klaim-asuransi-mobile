package com.example.utils

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns

object FileSizeValidator {
    private const val MAX_IMAGE_SIZE_BYTES = 2 * 1024 * 1024 // 2 MB
    private const val MAX_PDF_SIZE_BYTES = 1024 * 1024 // 1 MB (PDF max for base64)

    fun validateImageSize(context: Context, uri: Uri): Boolean {
        return getFileSizeBytes(context, uri) <= MAX_IMAGE_SIZE_BYTES
    }

    fun validatePdfSize(context: Context, uri: Uri): Boolean {
        return getFileSizeBytes(context, uri) <= MAX_PDF_SIZE_BYTES
    }

    fun getFileSizeBytes(context: Context, uri: Uri): Long {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (sizeIndex != -1 && cursor.moveToFirst()) {
                return cursor.getLong(sizeIndex)
            }
        }
        return 0L
    }

    fun getFileSizeKb(context: Context, uri: Uri): Int {
        return (getFileSizeBytes(context, uri) / 1024).toInt()
    }
}
