package com.example.auth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

private const val MAX_AVATAR_DIM = 512

/**
 * Copies a user-selected photo from the zero-permission Photo Picker into app-private storage,
 * applies EXIF rotation, downscales to <= 512px, and cleans up any previous local avatar file.
 */
suspend fun saveLocalAvatar(
    context: Context,
    sourceUri: Uri,
    previousPath: String?
): Result<String> = withContext(Dispatchers.IO) {
    runCatching {
        val resolver = context.applicationContext.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(sourceUri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        } ?: error("تعذّر قراءة الصورة المختارة.")

        val largest = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
        var sampleSize = 1
        while (largest / (sampleSize * 2) >= MAX_AVATAR_DIM) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = resolver.openInputStream(sourceUri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        } ?: error("تعذّر معالجة الصورة المختارة.")

        val orientation = resolver.openInputStream(sourceUri)?.use { stream ->
            runCatching {
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
        } ?: ExifInterface.ORIENTATION_NORMAL

        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }

        val rotated = if (degrees != 0f) {
            val matrix = Matrix().apply { postRotate(degrees) }
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
                .also { if (it !== decoded) decoded.recycle() }
        } else decoded

        val scale = (MAX_AVATAR_DIM.toFloat() / maxOf(rotated.width, rotated.height)).coerceAtMost(1f)
        val finalBitmap = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                rotated,
                (rotated.width * scale).toInt().coerceAtLeast(1),
                (rotated.height * scale).toInt().coerceAtLeast(1),
                true
            ).also { if (it !== rotated) rotated.recycle() }
        } else rotated

        val dir = File(context.applicationContext.filesDir, "avatars").apply { mkdirs() }
        val target = File(dir, "avatar_${System.currentTimeMillis()}.jpg")
        FileOutputStream(target).use { out ->
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
        }
        finalBitmap.recycle()

        if (!previousPath.isNullOrBlank()) {
            runCatching {
                val basePrefix = dir.canonicalPath + File.separator
                val old = File(previousPath)
                if (old.exists() && old.canonicalPath.startsWith(basePrefix)) {
                    old.delete()
                }
            }
        }
        target.absolutePath
    }
}

fun deleteLocalAvatarIfAny(context: Context, path: String?) {
    if (path.isNullOrBlank()) return
    runCatching {
        val dir = File(context.applicationContext.filesDir, "avatars")
        val basePrefix = dir.canonicalPath + File.separator
        val file = File(path)
        if (file.exists() && file.canonicalPath.startsWith(basePrefix)) {
            file.delete()
        }
    }
}
