package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class PhotoStorageManager(private val context: Context) {

    suspend fun encodeUriToDataUrl(
        uri: Uri,
        maxDim: Int = 920,
        quality: Int = 72,
    ): String? = withContext(Dispatchers.IO) {
        runCatching {
            val tempFile = File(context.cacheDir, "enc_${UUID.randomUUID()}.img")
            try {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(tempFile).use { output -> input.copyTo(output) }
                } ?: return@withContext null

                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(tempFile.absolutePath, bounds)
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

                var sampleSize = 1
                while (bounds.outWidth / sampleSize > maxDim * 2 || bounds.outHeight / sampleSize > maxDim * 2) {
                    sampleSize *= 2
                }
                val decoded = BitmapFactory.decodeFile(
                    tempFile.absolutePath,
                    BitmapFactory.Options().apply { inSampleSize = sampleSize },
                ) ?: return@withContext null

                val rotated = applyExifRotation(tempFile.absolutePath, decoded)
                val scaled = scaleDownIfNeeded(rotated, maxDim)
                var currentQuality = quality
                var bytes: ByteArray
                do {
                    val out = ByteArrayOutputStream()
                    scaled.compress(Bitmap.CompressFormat.JPEG, currentQuality, out)
                    bytes = out.toByteArray()
                    currentQuality -= 10
                } while (bytes.size > 380_000 && currentQuality >= 35)

                if (scaled !== rotated) scaled.recycle()
                if (rotated !== decoded) rotated.recycle()
                decoded.recycle()

                "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
            } finally {
                if (tempFile.exists()) tempFile.delete()
            }
        }.getOrNull()
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val largest = maxOf(bitmap.width, bitmap.height)
        if (largest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        val w = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val h = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, w, h, true)
    }

    private val memoriesDir: File
        get() = File(context.filesDir, "memories").apply { if (!exists()) mkdirs() }

    suspend fun importPhotoFromUri(uri: Uri, prefix: String = "mem"): String? = withContext(Dispatchers.IO) {
        runCatching {
            val tempFile = File(context.cacheDir, "tmp_${UUID.randomUUID()}.img")
            try {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext null

                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(tempFile.absolutePath, bounds)
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

                val maxDim = 1600
                var sampleSize = 1
                while (bounds.outWidth / sampleSize > maxDim || bounds.outHeight / sampleSize > maxDim) {
                    sampleSize *= 2
                }

                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val decoded = BitmapFactory.decodeFile(tempFile.absolutePath, decodeOpts)
                    ?: return@withContext null

                val rotated = applyExifRotation(tempFile.absolutePath, decoded)
                val destFile = File(memoriesDir, "${prefix}_${UUID.randomUUID()}.jpg")
                FileOutputStream(destFile).use { out ->
                    rotated.compress(Bitmap.CompressFormat.JPEG, 88, out)
                }
                if (rotated !== decoded) {
                    decoded.recycle()
                }
                rotated.recycle()
                destFile.absolutePath
            } finally {
                if (tempFile.exists()) tempFile.delete()
            }
        }.getOrNull()
    }

    fun deleteFileIfExists(path: String?) {
        if (path.isNullOrBlank()) return
        runCatching {
            val file = File(path)
            if (file.exists() && file.absolutePath.startsWith(context.filesDir.absolutePath)) {
                file.delete()
            }
        }
    }

    private fun applyExifRotation(path: String, bitmap: Bitmap): Bitmap {
        val orientation = runCatching {
            ExifInterface(path).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> return bitmap
        }

        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}
