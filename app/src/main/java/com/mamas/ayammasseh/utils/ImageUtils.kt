package com.mamas.ayammasseh.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream

object ImageUtils {
    fun uriToPart(context: Context, uri: Uri, fieldName: String): MultipartBody.Part? {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        }

        var sampleSize = 1
        while (options.outWidth / sampleSize > 1024 || options.outHeight / sampleSize > 1024) {
            sampleSize *= 2
        }

        val bitmap = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sampleSize })
        } ?: return null

        val output = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, output)
        val body = output.toByteArray().toRequestBody("image/jpeg".toMediaType())

        return MultipartBody.Part.createFormData(fieldName, "$fieldName.jpg", body)
    }
}
