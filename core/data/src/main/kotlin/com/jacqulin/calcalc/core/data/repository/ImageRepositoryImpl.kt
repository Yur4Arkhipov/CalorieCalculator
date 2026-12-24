package com.jacqulin.calcalc.core.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import android.net.Uri
import android.util.Base64
import androidx.core.content.FileProvider
import androidx.core.graphics.scale
import com.jacqulin.calcalc.core.domain.model.TempImage
import com.jacqulin.calcalc.core.domain.repository.ImageRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImageRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context
) : ImageRepository {

    override suspend fun saveImage(imageBytes: ByteArray): String? =
        withContext(Dispatchers.IO) {
            try {
                val imagesDir = File(context.filesDir, "meal_images").also { it.mkdirs() }
                val file = File(imagesDir, "meal_${System.currentTimeMillis()}.jpg")
                val bitmap = decodePhoto(imageBytes, maxDim = 800)
                try {
                    file.outputStream().use { out ->
                        check(bitmap.compress(Bitmap.CompressFormat.JPEG, 75, out))
                    }
                    file.absolutePath
                } finally {
                    bitmap.recycle()
                }
            } catch (_: Exception) { null }
        }

    override suspend fun encodeForAi(imageBytes: ByteArray): String =
        withContext(Dispatchers.IO) {

            val bitmap = decodePhoto(imageBytes, maxDim = 1024)
            try {
                val resultBytes = ByteArrayOutputStream().use { stream ->
                    check(bitmap.compress(Bitmap.CompressFormat.JPEG, 80, stream))
                    stream.toByteArray()
                }
                Base64.encodeToString(resultBytes, Base64.NO_WRAP)
            } finally {
                bitmap.recycle()
            }
        }

    private fun decodePhoto(bytes: ByteArray, maxDim: Int): Bitmap {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
        val longestSide = maxOf(options.outWidth, options.outHeight)
        options.inJustDecodeBounds = false
        options.inSampleSize = 1
        while (longestSide / options.inSampleSize >= maxDim * 2) {
            options.inSampleSize *= 2
        }
        val bitmap = checkNotNull(BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options))
        val scaled = scaleBitmap(bitmap, maxDim)
        if (scaled !== bitmap) bitmap.recycle()

        // Bitmap.compress drops EXIF, so apply the orientation to the pixels first.
        val exif = try {
            bytes.inputStream().use { ExifInterface(it) }
        } catch (_: IOException) {
            return scaled
        }
        if (!exif.isFlipped && exif.rotationDegrees == 0) return scaled
        val transform = Matrix().apply {
            if (exif.isFlipped) setScale(-1f, 1f)
            postRotate(exif.rotationDegrees.toFloat())
        }
        val oriented = Bitmap.createBitmap(scaled, 0, 0, scaled.width, scaled.height, transform, true)
        if (oriented !== scaled) scaled.recycle()
        return oriented
    }

    override suspend fun deleteImage(path: String): Unit =
        withContext(Dispatchers.IO) {
            try { File(path).delete() } catch (_: Exception) {}
        }


    override suspend fun readImageBytesFromFile(path: String): ByteArray? =
        withContext(Dispatchers.IO) {
            try {
                File(path).readBytes()
            } catch (_: Exception) { null }
        }

    override suspend fun createTempImage(): TempImage =
        withContext(Dispatchers.IO) {
            val file = File(
                context.cacheDir,
                "meal_photo_${System.currentTimeMillis()}.jpg"
            )
            file.createNewFile()
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )
            TempImage(uri, file)
        }

    override suspend fun copyUriToTemp(uri: Uri): TempImage =
        withContext(Dispatchers.IO) {

            val file = File(
                context.cacheDir,
                "meal_gallery_${System.currentTimeMillis()}.jpg"
            )

            context.contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: throw IllegalStateException("Failed to read gallery image")

            val tempUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )

            TempImage(tempUri, file)
        }

    override suspend fun deleteTempImage(filePath: String) {
       withContext(Dispatchers.IO) {
           try {
               File(filePath).delete()
           } catch (_: Exception) {}
       }
    }

    private fun scaleBitmap(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height

        if (w <= maxDim && h <= maxDim) return bitmap

        val scale = maxDim.toFloat() / maxOf(w, h)

        val newW = maxOf(1, (w * scale).toInt())
        val newH = maxOf(1, (h * scale).toInt())

        return bitmap.scale(newW, newH)
    }
}
