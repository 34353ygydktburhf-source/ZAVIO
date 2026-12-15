package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

object ImageUtils {
    private const val MAX_DIM_PX = 768
    private const val MAX_BASE64_CHARS = 320_000

    suspend fun encodeUriToJpegBase64(
        context: Context,
        uri: Uri,
        maxDimPx: Int = MAX_DIM_PX,
        maxBase64Chars: Int = MAX_BASE64_CHARS
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val resolver = context.applicationContext.contentResolver
            val decodedBitmap: Bitmap = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                runCatching {
                    val source = android.graphics.ImageDecoder.createSource(resolver, uri)
                    android.graphics.ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                        decoder.isMutableRequired = false
                        val size = info.size
                        val maxSide = maxOf(size.width, size.height)
                        if (maxSide > maxDimPx) {
                            val ratio = maxDimPx.toFloat() / maxSide.toFloat()
                            decoder.setTargetSize(
                                (size.width * ratio).toInt().coerceAtLeast(1),
                                (size.height * ratio).toInt().coerceAtLeast(1)
                            )
                        }
                    }.copy(Bitmap.Config.ARGB_8888, false)
                }.getOrNull()
            } else {
                null
            } ?: run {
                val rawBytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: return@withContext Result.failure(IllegalArgumentException("Cannot open image"))
                if (rawBytes.isEmpty()) {
                    return@withContext Result.failure(IllegalArgumentException("Empty image file"))
                }
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                    return@withContext Result.failure(IllegalArgumentException("Unsupported image format"))
                }
                var inSampleSize = 1
                while ((bounds.outWidth / inSampleSize) > maxDimPx * 2 ||
                    (bounds.outHeight / inSampleSize) > maxDimPx * 2
                ) {
                    inSampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply {
                    this.inSampleSize = inSampleSize
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
                    ?: return@withContext Result.failure(IllegalArgumentException("Failed to decode image"))
            }

            var current = scaleDownIfNeeded(decodedBitmap, maxDimPx)
            if (current !== decodedBitmap) {
                decodedBitmap.recycle()
            }

            var base64 = ""
            var attemptDim = maxDimPx
            while (base64.isBlank() && attemptDim >= 256) {
                var quality = 72
                while (quality >= 20) {
                    val out = ByteArrayOutputStream()
                    current.compress(Bitmap.CompressFormat.JPEG, quality, out)
                    val candidate = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                    if (candidate.length <= maxBase64Chars) {
                        base64 = candidate
                        break
                    }
                    quality -= 14
                }
                if (base64.isBlank()) {
                    attemptDim = (attemptDim * 3) / 4
                    val smaller = scaleDownIfNeeded(current, attemptDim)
                    if (smaller !== current) {
                        current.recycle()
                        current = smaller
                    } else {
                        break
                    }
                }
            }
            current.recycle()

            if (base64.isBlank()) {
                Result.failure(IllegalStateException("Image is too large even after compression"))
            } else {
                Result.success(base64)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDim && h <= maxDim) return bitmap
        val ratio = minOf(maxDim.toFloat() / w.toFloat(), maxDim.toFloat() / h.toFloat())
        val targetW = (w * ratio).toInt().coerceAtLeast(1)
        val targetH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    suspend fun encodeBitmapToJpegDataUri(
        bitmap: Bitmap,
        maxDimPx: Int = 440,
        maxBase64Chars: Int = 160_000
    ): String = withContext(Dispatchers.Default) {
        var current = scaleDownIfNeeded(bitmap, maxDimPx)
        val shouldRecycleCurrent = current !== bitmap
        var base64 = ""
        var attemptDim = maxDimPx
        while (base64.isBlank() && attemptDim >= 192) {
            var quality = 78
            while (quality >= 24) {
                val out = ByteArrayOutputStream()
                current.compress(Bitmap.CompressFormat.JPEG, quality, out)
                val candidate = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                if (candidate.length <= maxBase64Chars) {
                    base64 = candidate
                    break
                }
                quality -= 14
            }
            if (base64.isBlank()) {
                attemptDim = (attemptDim * 3) / 4
                val smaller = scaleDownIfNeeded(current, attemptDim)
                if (smaller !== current) {
                    if (current !== bitmap) current.recycle()
                    current = smaller
                } else {
                    break
                }
            }
        }
        if (current !== bitmap || shouldRecycleCurrent) {
            runCatching { if (!current.isRecycled) current.recycle() }
        }
        if (base64.isBlank()) "" else "data:image/jpeg;base64,$base64"
    }

    fun decodeBase64ToImageBitmap(base64: String): ImageBitmap? {
        if (base64.isBlank()) return null
        return try {
            val clean = if (base64.startsWith("data:image", ignoreCase = true)) {
                base64.substringAfter("base64,", base64)
            } else {
                base64
            }
            val bytes = Base64.decode(clean, Base64.DEFAULT)
            val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
            bmp.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    fun shareTextExternally(context: Context, title: String, text: String) {
        try {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, text)
            }
            val chooser = Intent.createChooser(sendIntent, title).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (_: Exception) {
        }
    }
}
