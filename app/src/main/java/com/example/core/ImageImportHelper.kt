package com.example.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

enum class ImageImportPreset(
    val maxDimensionPx: Int,
    val initialQuality: Int,
    val maxBase64Chars: Int
) {
    COVER(maxDimensionPx = 560, initialQuality = 80, maxBase64Chars = 110_000),
    BANNER(maxDimensionPx = 820, initialQuality = 78, maxBase64Chars = 140_000),
    SCREENSHOT(maxDimensionPx = 640, initialQuality = 72, maxBase64Chars = 90_000),
    AVATAR(maxDimensionPx = 320, initialQuality = 80, maxBase64Chars = 80_000)
}

object ImageImportHelper {

    suspend fun importUriAsDataUrl(
        context: Context,
        uri: Uri,
        preset: ImageImportPreset
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val rawBitmap = decodeBitmapFromUri(context, uri)
                ?: throw IllegalStateException("Impossible de lire l'image sélectionnée.")

            val scaled = scaleDownIfNeeded(rawBitmap, preset.maxDimensionPx)
            if (scaled !== rawBitmap) {
                rawBitmap.recycle()
            }

            var quality = preset.initialQuality
            var encodedBytes: ByteArray
            do {
                val out = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                encodedBytes = out.toByteArray()
                quality -= 10
            } while (encodedBytes.size * 4 / 3 > preset.maxBase64Chars && quality >= 35)

            scaled.recycle()

            val base64 = Base64.encodeToString(encodedBytes, Base64.NO_WRAP)
            val dataUrl = "data:image/jpeg;base64,$base64"
            if (dataUrl.length > preset.maxBase64Chars + 64) {
                throw IllegalStateException("Image trop volumineuse même après compression.")
            }
            dataUrl
        }
    }

    private fun decodeBitmapFromUri(context: Context, uri: Uri): Bitmap? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val w = info.size.width
                val h = info.size.height
                val maxSide = max(w, h)
                if (maxSide > 1600) {
                    val ratio = 1600f / maxSide.toFloat()
                    decoder.setTargetSize(
                        (w * ratio).roundToInt().coerceAtLeast(1),
                        (h * ratio).roundToInt().coerceAtLeast(1)
                    )
                }
            }
        } else {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        }
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val largest = max(w, h)
        if (largest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        val newW = (w * ratio).roundToInt().coerceAtLeast(1)
        val newH = (h * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }

    fun decodeDataUriToImageBitmap(dataUri: String): ImageBitmap? {
        if (!dataUri.startsWith("data:image/")) return null
        val commaIdx = dataUri.indexOf(',')
        if (commaIdx <= 0 || commaIdx >= dataUri.length - 1) return null
        return runCatching {
            val base64Part = dataUri.substring(commaIdx + 1)
            val bytes = Base64.decode(base64Part, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }
}
