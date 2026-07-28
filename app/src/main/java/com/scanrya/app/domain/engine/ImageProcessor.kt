package com.scannya.app.domain.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImageProcessor @Inject constructor(
    private val context: Context
) {
    fun loadAndRotateImage(imagePath: String): Bitmap {
        val bitmap = BitmapFactory.decodeFile(imagePath)
        val exif = ExifInterface(imagePath)
        val orientation = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )

        return when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> rotateBitmap(bitmap, 90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> rotateBitmap(bitmap, 180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> rotateBitmap(bitmap, 270f)
            else -> bitmap
        }
    }

    private fun rotateBitmap(bitmap: Bitmap, degrees: Float): Bitmap {
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    fun applyBlackAndWhiteFilter(bitmap: Bitmap): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val result = Bitmap.createBitmap(width, height, bitmap.config ?: Bitmap.Config.ARGB_8888)

        for (x in 0 until width) {
            for (y in 0 until height) {
                val pixel = bitmap.getPixel(x, y)
                val red = (pixel shr 16) and 0xFF
                val green = (pixel shr 8) and 0xFF
                val blue = pixel and 0xFF

                // Adaptive threshold
                val gray = (0.299 * red + 0.587 * green + 0.114 * blue).toInt()
                val newPixel = if (gray > 128) 0xFFFFFFFF.toInt() else 0xFF000000.toInt()
                result.setPixel(x, y, newPixel)
            }
        }
        return result
    }

    fun applyScanFilter(bitmap: Bitmap): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val result = Bitmap.createBitmap(width, height, bitmap.config ?: Bitmap.Config.ARGB_8888)

        for (x in 0 until width) {
            for (y in 0 until height) {
                val pixel = bitmap.getPixel(x, y)
                val red = (pixel shr 16) and 0xFF
                val green = (pixel shr 8) and 0xFF
                val blue = pixel and 0xFF

                // Enhanced scan effect
                val gray = (0.299 * red + 0.587 * green + 0.114 * blue).toInt()
                val enhanced = when {
                    gray < 64 -> 0
                    gray < 128 -> ((gray - 64) * 4).coerceIn(0, 255)
                    gray < 192 -> ((gray - 128) * 2 + 128).coerceIn(0, 255)
                    else -> 255
                }
                val newPixel = (0xFF shl 24) or (enhanced shl 16) or (enhanced shl 8) or enhanced
                result.setPixel(x, y, newPixel)
            }
        }
        return result
    }

    fun applyColorEnhancedFilter(bitmap: Bitmap): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val result = Bitmap.createBitmap(width, height, bitmap.config ?: Bitmap.Config.ARGB_8888)

        for (x in 0 until width) {
            for (y in 0 until height) {
                val pixel = bitmap.getPixel(x, y)
                val red = ((pixel shr 16) and 0xFF).coerceIn(0, 255)
                val green = ((pixel shr 8) and 0xFF).coerceIn(0, 255)
                val blue = (pixel and 0xFF).coerceIn(0, 255)

                // Enhance color saturation
                val avg = (red + green + blue) / 3
                val factor = 1.3
                val newRed = ((red - avg) * factor + avg).toInt().coerceIn(0, 255)
                val newGreen = ((green - avg) * factor + avg).toInt().coerceIn(0, 255)
                val newBlue = ((blue - avg) * factor + avg).toInt().coerceIn(0, 255)

                val newPixel = (0xFF shl 24) or (newRed shl 16) or (newGreen shl 8) or newBlue
                result.setPixel(x, y, newPixel)
            }
        }
        return result
    }

    fun adjustBrightness(bitmap: Bitmap, factor: Float): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val result = Bitmap.createBitmap(width, height, bitmap.config ?: Bitmap.Config.ARGB_8888)

        for (x in 0 until width) {
            for (y in 0 until height) {
                val pixel = bitmap.getPixel(x, y)
                val red = (((pixel shr 16) and 0xFF) * factor).toInt().coerceIn(0, 255)
                val green = (((pixel shr 8) and 0xFF) * factor).toInt().coerceIn(0, 255)
                val blue = ((pixel and 0xFF) * factor).toInt().coerceIn(0, 255)

                val newPixel = (0xFF shl 24) or (red shl 16) or (green shl 8) or blue
                result.setPixel(x, y, newPixel)
            }
        }
        return result
    }

    fun adjustContrast(bitmap: Bitmap, factor: Float): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val result = Bitmap.createBitmap(width, height, bitmap.config ?: Bitmap.Config.ARGB_8888)

        val intercept = 128 * (1 - factor)

        for (x in 0 until width) {
            for (y in 0 until height) {
                val pixel = bitmap.getPixel(x, y)
                val red = (((pixel shr 16) and 0xFF) * factor + intercept).toInt().coerceIn(0, 255)
                val green = (((pixel shr 8) and 0xFF) * factor + intercept).toInt().coerceIn(0, 255)
                val blue = ((pixel and 0xFF) * factor + intercept).toInt().coerceIn(0, 255)

                val newPixel = (0xFF shl 24) or (red shl 16) or (green shl 8) or blue
                result.setPixel(x, y, newPixel)
            }
        }
        return result
    }

    fun saveBitmap(bitmap: Bitmap, file: File, quality: Int = 90): String {
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        }
        return file.absolutePath
    }

    fun createTempImageFile(prefix: String = "scan"): File {
        return File.createTempFile(prefix, ".jpg", context.cacheDir)
    }
}
