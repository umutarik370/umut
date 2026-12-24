package com.example.data

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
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
        quality: Int = 74,
        maxBytes: Int = 440_000,
    ): String? = withContext(Dispatchers.IO) {
        val tempFile = File(context.cacheDir, "enc_${UUID.randomUUID()}.img")
        try {
            // Try copying the stream to a cache file first so both ImageDecoder and BitmapFactory can seek freely
            val copied = runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(tempFile).use { output -> input.copyTo(output) }
                } != null && tempFile.length() > 0L
            }.onFailure { e ->
                Log.w(TAG, "Stream copy failed for $uri", e)
            }.getOrDefault(false)

            var bitmap: Bitmap? = null

            // 1. On Android 9+ (API 28+), ImageDecoder natively handles HEIC/HEIF/AVIF/WebP/EXIF/ICC
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                bitmap = runCatching {
                    val source = if (copied) {
                        ImageDecoder.createSource(tempFile)
                    } else {
                        ImageDecoder.createSource(context.contentResolver, uri)
                    }
                    decodeWithImageDecoder(source, maxDim)
                }.onFailure { e ->
                    Log.w(TAG, "ImageDecoder failed for $uri, falling back to BitmapFactory", e)
                }.getOrNull()
            }

            // 2. Fallback to BitmapFactory (for API 24-27 or edge-case files where ImageDecoder threw)
            if (bitmap == null && copied) {
                bitmap = decodeWithBitmapFactory(tempFile.absolutePath, maxDim)
            }

            // 3. Last-resort direct stream decode via BitmapFactory
            if (bitmap == null) {
                bitmap = runCatching {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(
                            stream,
                            null,
                            BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 },
                        )
                    }
                }.onFailure { e ->
                    Log.w(TAG, "Direct stream decode failed for $uri", e)
                }.getOrNull()
            }

            val sourceBitmap = bitmap ?: run {
                Log.w(TAG, "Unable to decode photo URI: $uri")
                return@withContext null
            }

            // Ensure non-hardware software bitmap and flatten transparency onto a clean white background for JPEG
            val workingBase = ensureJpegSafeBitmap(sourceBitmap)
            if (workingBase !== sourceBitmap && !sourceBitmap.isRecycled) sourceBitmap.recycle()

            var currentBitmap = scaleDownIfNeeded(workingBase, maxDim)
            if (currentBitmap !== workingBase && !workingBase.isRecycled) workingBase.recycle()

            var currentQuality = quality.coerceIn(35, 92)
            var currentDim = maxOf(currentBitmap.width, currentBitmap.height)
            var bytes = compressJpeg(currentBitmap, currentQuality)

            var attempt = 0
            while (bytes.size > maxBytes && attempt < 10) {
                attempt++
                if (currentQuality > 42) {
                    currentQuality = (currentQuality - 10).coerceAtLeast(35)
                } else {
                    currentDim = (currentDim * 0.78f).toInt().coerceAtLeast(360)
                    val smaller = scaleDownIfNeeded(currentBitmap, currentDim)
                    if (smaller !== currentBitmap) {
                        currentBitmap.recycle()
                        currentBitmap = smaller
                    }
                }
                bytes = compressJpeg(currentBitmap, currentQuality)
            }

            currentBitmap.recycle()

            if (bytes.isEmpty() || bytes.size > 500_000) {
                Log.w(TAG, "Compressed photo still invalid or too large: ${bytes.size} bytes")
                return@withContext null
            }

            "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
        } catch (e: OutOfMemoryError) {
            Log.e(TAG, "OOM while processing photo $uri", e)
            null
        } catch (e: Exception) {
            Log.w(TAG, "Unexpected error while processing photo $uri", e)
            null
        } finally {
            if (tempFile.exists()) tempFile.delete()
        }
    }

    private fun decodeWithImageDecoder(source: ImageDecoder.Source, maxDim: Int): Bitmap {
        return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.isMutableRequired = true
            val width = info.size.width
            val height = info.size.height
            val largest = maxOf(width, height)
            if (largest > maxDim * 2) {
                val ratio = (maxDim * 2).toFloat() / largest.toFloat()
                decoder.setTargetSize(
                    (width * ratio).toInt().coerceAtLeast(1),
                    (height * ratio).toInt().coerceAtLeast(1),
                )
            }
        }
    }

    private fun decodeWithBitmapFactory(filePath: String, maxDim: Int): Bitmap? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(filePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null

            var sampleSize = 1
            while (bounds.outWidth / sampleSize > maxDim * 2 || bounds.outHeight / sampleSize > maxDim * 2) {
                sampleSize *= 2
            }
            val decoded = BitmapFactory.decodeFile(
                filePath,
                BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                },
            ) ?: return@runCatching null

            val rotated = applyExifRotation(filePath, decoded)
            if (rotated !== decoded && !decoded.isRecycled) decoded.recycle()
            rotated
        }.onFailure { e ->
            Log.w(TAG, "BitmapFactory failed for $filePath", e)
        }.getOrNull()
    }

    private fun ensureJpegSafeBitmap(bitmap: Bitmap): Bitmap {
        val isSoftware = Build.VERSION.SDK_INT < Build.VERSION_CODES.O || bitmap.config != Bitmap.Config.HARDWARE
        if (isSoftware && !bitmap.hasAlpha()) return bitmap
        val out = Bitmap.createBitmap(bitmap.width.coerceAtLeast(1), bitmap.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        canvas.drawColor(Color.WHITE)
        val soft = if (isSoftware) bitmap else bitmap.copy(Bitmap.Config.ARGB_8888, false)
        canvas.drawBitmap(soft, 0f, 0f, null)
        if (soft !== bitmap && !soft.isRecycled) soft.recycle()
        return out
    }

    private fun compressJpeg(bitmap: Bitmap, quality: Int): ByteArray {
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        return out.toByteArray()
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

                val decoded: Bitmap = (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    runCatching {
                        decodeWithImageDecoder(ImageDecoder.createSource(tempFile), 1600)
                    }.getOrNull()
                } else {
                    null
                }) ?: decodeWithBitmapFactory(tempFile.absolutePath, 1600)
                    ?: return@withContext null

                val safe = ensureJpegSafeBitmap(decoded)
                val destFile = File(memoriesDir, "${prefix}_${UUID.randomUUID()}.jpg")
                FileOutputStream(destFile).use { out ->
                    safe.compress(Bitmap.CompressFormat.JPEG, 88, out)
                }
                if (safe !== decoded && !decoded.isRecycled) decoded.recycle()
                safe.recycle()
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

    suspend fun savePhotoToGallery(filePath: String, fileBaseName: String): Boolean = withContext(Dispatchers.IO) {
        val bytes = readPhotoBytes(filePath) ?: return@withContext false
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return@withContext false
        runCatching {
            val resolver = context.contentResolver
            val safeName = buildExportFileName(fileBaseName)
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, safeName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Bizim Hikayemiz")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return@withContext false
            try {
                resolver.openOutputStream(uri)?.use { out ->
                    out.write(bytes)
                } ?: run {
                    resolver.delete(uri, null, null)
                    return@withContext false
                }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                true
            } catch (e: Exception) {
                resolver.delete(uri, null, null)
                throw e
            }
        }.onFailure { e ->
            Log.w(TAG, "Failed to save photo to MediaStore", e)
        }.getOrDefault(false)
    }

    suspend fun savePhotoToUri(filePath: String, destUri: Uri): Boolean = withContext(Dispatchers.IO) {
        val bytes = readPhotoBytes(filePath) ?: return@withContext false
        runCatching {
            context.contentResolver.openOutputStream(destUri)?.use { out ->
                out.write(bytes)
                true
            } ?: false
        }.onFailure { e ->
            Log.w(TAG, "Failed to save photo to URI $destUri", e)
        }.getOrDefault(false)
    }

    private fun readPhotoBytes(filePath: String): ByteArray? {
        return runCatching {
            if (filePath.startsWith("data:", ignoreCase = true)) {
                val base64Part = filePath.substringAfter("base64,", "")
                if (base64Part.isBlank()) return@runCatching null
                Base64.decode(base64Part, Base64.DEFAULT)
            } else {
                val file = File(filePath)
                if (file.exists()) file.readBytes() else null
            }
        }.onFailure { e ->
            Log.w(TAG, "Unable to read photo bytes for export", e)
        }.getOrNull()
    }

    fun buildExportFileName(rawCaption: String): String {
        val slug = rawCaption
            .lowercase()
            .replace(Regex("[^a-z0-9çğıöşü]+"), "-")
            .trim('-')
            .take(28)
        val suffix = if (slug.isNotBlank()) "_$slug" else ""
        return "bizim_hikayemiz_${System.currentTimeMillis()}$suffix.jpg"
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

    companion object {
        private const val TAG = "PhotoStorage"
    }
}
