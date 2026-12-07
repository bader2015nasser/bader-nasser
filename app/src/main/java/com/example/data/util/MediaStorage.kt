package com.example.data.util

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
import kotlin.math.max
import kotlin.math.roundToInt

class MediaStorage(private val context: Context) {

    val receiptsDir: File
        get() = File(context.filesDir, "receipts").apply { if (!exists()) mkdirs() }

    fun createCameraTempFile(): File {
        val file = File(context.cacheDir, "cam_${System.currentTimeMillis()}.jpg")
        if (!file.exists()) file.createNewFile()
        return file
    }

    fun deleteTempDraftFile(file: File?) {
        if (file == null) return
        if (SecurityUtils.isPathInsideDir(context.cacheDir, file.absolutePath)) {
            runCatching { file.delete() }
        }
    }

    suspend fun compressUriToTempFile(uri: Uri): Result<Pair<File, String>> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            resolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                if (afd.length > 15L * 1024L * 1024L) {
                    throw IllegalArgumentException("حجم الصورة أكبر من 15 ميجابايت.")
                }
            }

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                throw IllegalArgumentException("تعذر قراءة الصورة.")
            }

            val maxDim = max(bounds.outWidth, bounds.outHeight)
            var sampleSize = 1
            while (maxDim / sampleSize > 2560) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            var bitmap = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: throw IllegalArgumentException("تعذر فتح ملف الصورة.")

            val orientation = try {
                resolver.openInputStream(uri)?.use { input ->
                    ExifInterface(input).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                } ?: ExifInterface.ORIENTATION_NORMAL
            } catch (_: Exception) {
                ExifInterface.ORIENTATION_NORMAL
            }
            bitmap = rotateBitmapIfRequired(bitmap, orientation)

            val curMax = max(bitmap.width, bitmap.height)
            if (curMax > 1280) {
                val scale = 1280f / curMax.toFloat()
                val w = max(1, (bitmap.width * scale).roundToInt())
                val h = max(1, (bitmap.height * scale).roundToInt())
                val scaled = Bitmap.createScaledBitmap(bitmap, w, h, true)
                if (scaled != bitmap) bitmap.recycle()
                bitmap = scaled
            }

            val outFile = File(context.cacheDir, "draft_rcpt_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 76, fos)
            }
            bitmap.recycle()

            val displayName = "سند-${FormatUtils.todayISO()}.jpg"
            outFile to displayName
        }
    }

    suspend fun persistReceiptFile(sourceFile: File, id: String): File = withContext(Dispatchers.IO) {
        val safeId = SecurityUtils.sanitizeSafeId(id, "rcpt")
        val dest = SecurityUtils.resolveConfinedFile(receiptsDir, "$safeId.jpg")
        sourceFile.copyTo(dest, overwrite = true)
        deleteTempDraftFile(sourceFile)
        dest
    }

    suspend fun saveBase64DataUrl(id: String, dataUrl: String): File? = withContext(Dispatchers.IO) {
        if (!SecurityUtils.isSafeBase64ImageDataUrl(dataUrl)) return@withContext null
        val commaIndex = dataUrl.indexOf(',')
        if (commaIndex < 0) return@withContext null
        val base64Part = dataUrl.substring(commaIndex + 1).trim()
        val bytes = try {
            Base64.decode(base64Part, Base64.DEFAULT)
        } catch (_: Exception) {
            return@withContext null
        }
        if (bytes.isEmpty() || bytes.size > 5 * 1024 * 1024) return@withContext null

        // Verify bytes actually decode to a valid image bitmap before persisting
        val checkOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, checkOpts)
        if (checkOpts.outWidth <= 0 || checkOpts.outHeight <= 0) return@withContext null

        val safeId = SecurityUtils.sanitizeSafeId(id, "rcpt")
        val dest = SecurityUtils.resolveConfinedFile(receiptsDir, "$safeId.jpg")
        FileOutputStream(dest).use { it.write(bytes) }
        dest
    }

    suspend fun saveBase64DataUrlToTempFile(id: String, dataUrl: String): File? = withContext(Dispatchers.IO) {
        if (!SecurityUtils.isSafeBase64ImageDataUrl(dataUrl)) return@withContext null
        val commaIndex = dataUrl.indexOf(',')
        if (commaIndex < 0) return@withContext null
        val base64Part = dataUrl.substring(commaIndex + 1).trim()
        val bytes = try {
            Base64.decode(base64Part, Base64.DEFAULT)
        } catch (_: Exception) {
            return@withContext null
        }
        if (bytes.isEmpty() || bytes.size > 5 * 1024 * 1024) return@withContext null

        val checkOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, checkOpts)
        if (checkOpts.outWidth <= 0 || checkOpts.outHeight <= 0) return@withContext null

        val safeId = SecurityUtils.sanitizeSafeId(id, "rcpt")
        val tmpDir = File(context.cacheDir, "restore_rcpt").apply { if (!exists()) mkdirs() }
        val tmp = SecurityUtils.resolveConfinedFile(tmpDir, "$safeId.jpg")
        FileOutputStream(tmp).use { it.write(bytes) }
        tmp
    }

    suspend fun promoteTempReceiptFile(tempFile: File, id: String): File? = withContext(Dispatchers.IO) {
        if (!SecurityUtils.isPathInsideDir(context.cacheDir, tempFile.absolutePath) || !tempFile.exists()) {
            return@withContext null
        }
        val safeId = SecurityUtils.sanitizeSafeId(id, "rcpt")
        val dest = SecurityUtils.resolveConfinedFile(receiptsDir, "$safeId.jpg")
        tempFile.copyTo(dest, overwrite = true)
        runCatching { tempFile.delete() }
        dest
    }

    fun clearRestoreTempFiles() {
        runCatching {
            File(context.cacheDir, "restore_rcpt").listFiles()?.forEach { it.delete() }
        }
    }

    suspend fun readFileAsDataUrl(filePath: String): String? = withContext(Dispatchers.IO) {
        if (!SecurityUtils.isPathInsideDir(receiptsDir, filePath)) return@withContext null
        val file = File(filePath).canonicalFile
        if (!file.exists() || file.length() > 5L * 1024L * 1024L) return@withContext null
        val bytes = file.readBytes()
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null
        val mime = when (bounds.outMimeType?.lowercase()) {
            "image/png" -> "image/png"
            "image/webp" -> "image/webp"
            else -> "image/jpeg"
        }
        val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
        "data:$mime;base64,$b64"
    }

    fun isReceiptPathSafe(filePath: String?): Boolean =
        SecurityUtils.isPathInsideDir(receiptsDir, filePath)

    fun deleteFileQuietly(filePath: String?) {
        if (!SecurityUtils.isPathInsideDir(receiptsDir, filePath)) return
        runCatching { File(filePath!!).canonicalFile.delete() }
    }

    fun clearAllReceiptFiles() {
        runCatching {
            receiptsDir.listFiles()?.forEach { it.delete() }
        }
    }

    private fun rotateBitmapIfRequired(bitmap: Bitmap, orientation: Int): Bitmap {
        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (degrees == 0f) return bitmap
        val matrix = Matrix().apply { postRotate(degrees) }
        val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (rotated != bitmap) bitmap.recycle()
        return rotated
    }
}
