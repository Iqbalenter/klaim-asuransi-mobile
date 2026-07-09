package com.example.utils

import android.content.Context
import android.net.Uri

object MimeTypeValidator {
    fun isImage(context: Context, uri: Uri): Boolean {
        val mimeType = context.contentResolver.getType(uri)
        return mimeType?.startsWith("image/") == true
    }

    fun isPdf(context: Context, uri: Uri): Boolean {
        val mimeType = context.contentResolver.getType(uri)
        return mimeType == "application/pdf"
    }

    fun isAllowedFileType(context: Context, uri: Uri): Boolean {
        return isImage(context, uri) || isPdf(context, uri)
    }
}
