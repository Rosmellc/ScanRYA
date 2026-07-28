package com.scannya.app.domain.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class OcrResult(
    val text: String,
    val confidence: Float,
    val blockCount: Int
)

data class PdfResult(
    val file: File,
    val pageCount: Int,
    val fileSize: Long
)

@Singleton
class OcrEngine @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val recognizer: TextRecognizer = TextRecognition.getClient(
        TextRecognizerOptions.Builder().build()
    )

    suspend fun recognizeText(bitmap: Bitmap): OcrResult {
        val image = InputImage.fromBitmap(bitmap, 0)

        return try {
            val result = recognizer.process(image).await()
            val fullText = result.text
            val confidence = if (result.textBlocks.isNotEmpty()) {
                result.textBlocks.flatMap { it.lines }
                    .flatMap { it.elements }
                    .map { it.confidence }
                    .average()
                    .toFloat()
            } else {
                0f
            }

            OcrResult(
                text = fullText,
                confidence = confidence,
                blockCount = result.textBlocks.size
            )
        } catch (e: Exception) {
            OcrResult(
                text = "",
                confidence = 0f,
                blockCount = 0
            )
        }
    }
}

@Singleton
class PdfEngine @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun createPdf(
        pages: List<Bitmap>,
        outputFile: File,
        title: String = "ScanRYA Document"
    ): PdfResult {
        val document = PdfDocument()

        pages.forEachIndexed { index, bitmap ->
            val pageInfo = PdfDocument.PageInfo.Builder(
                bitmap.width,
                bitmap.height,
                index + 1
            ).create()

            val page = document.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            // Draw white background
            canvas.drawColor(Color.WHITE)

            // Draw bitmap
            canvas.drawBitmap(bitmap, 0f, 0f, null)

            document.finishPage(page)
        }

        FileOutputStream(outputFile).use { out ->
            document.writeTo(out)
        }
        document.close()

        return PdfResult(
            file = outputFile,
            pageCount = pages.size,
            fileSize = outputFile.length()
        )
    }

    fun loadBitmapFromPath(path: String): Bitmap {
        return BitmapFactory.decodeFile(path)
    }
}

// Extension function to await Task results
suspend fun <T> com.google.android.gms.tasks.Task<T>.await(): T {
    return suspendCancellableCoroutine { continuation ->
        addOnSuccessListener { result ->
            continuation.resume(result)
        }
        addOnFailureListener { exception ->
            continuation.resumeWithException(exception)
        }
    }
}
