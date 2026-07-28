package com.scannya.app.domain.usecase

import android.graphics.Bitmap
import com.scannya.app.data.model.Document
import com.scannya.app.data.model.Page
import com.scannya.app.data.repository.DocumentRepository
import com.scannya.app.domain.engine.ImageProcessor
import com.scannya.app.domain.engine.OcrEngine
import com.scannya.app.domain.engine.PdfEngine
import com.scannya.app.domain.engine.OcrResult
import com.scannya.app.domain.engine.PdfResult
import java.io.File
import javax.inject.Inject

class CreateDocumentUseCase @Inject constructor(
    private val repository: DocumentRepository
) {
    suspend operator fun invoke(title: String): Long {
        return repository.createDocument(title)
    }
}

class AddPageToDocumentUseCase @Inject constructor(
    private val repository: DocumentRepository
) {
    suspend operator fun invoke(
        documentId: Long,
        pageNumber: Int,
        originalPath: String,
        processedPath: String,
        filterApplied: String = "original"
    ): Long {
        val page = Page(
            documentId = documentId,
            pageNumber = pageNumber,
            originalPath = originalPath,
            processedPath = processedPath,
            filterApplied = filterApplied
        )
        return repository.addPage(page)
    }
}

class GetDocumentUseCase @Inject constructor(
    private val repository: DocumentRepository
) {
    suspend operator fun invoke(id: Long): Document? {
        return repository.getDocumentById(id)
    }
}

class GetAllDocumentsUseCase @Inject constructor(
    private val repository: DocumentRepository
) {
    operator fun invoke() = repository.getAllDocuments()
}

class GetFavoriteDocumentsUseCase @Inject constructor(
    private val repository: DocumentRepository
) {
    operator fun invoke() = repository.getFavoriteDocuments()
}

class SearchDocumentsUseCase @Inject constructor(
    private val repository: DocumentRepository
) {
    operator fun invoke(query: String) = repository.searchDocuments(query)
}

class DeleteDocumentUseCase @Inject constructor(
    private val repository: DocumentRepository
) {
    suspend operator fun invoke(id: Long) {
        repository.deleteDocument(id)
    }
}

class ToggleFavoriteUseCase @Inject constructor(
    private val repository: DocumentRepository
) {
    suspend operator fun invoke(id: Long, isFavorite: Boolean) {
        repository.updateFavoriteStatus(id, isFavorite)
    }
}

class RenameDocumentUseCase @Inject constructor(
    private val repository: DocumentRepository
) {
    suspend operator fun invoke(id: Long, newTitle: String) {
        repository.updateDocumentTitle(id, newTitle)
    }
}

class ProcessOcrUseCase @Inject constructor(
    private val ocrEngine: OcrEngine
) {
    suspend operator fun invoke(bitmap: Bitmap): OcrResult {
        return ocrEngine.recognizeText(bitmap)
    }
}

class GeneratePdfUseCase @Inject constructor(
    private val pdfEngine: PdfEngine
) {
    operator fun invoke(
        pages: List<Bitmap>,
        outputFile: File,
        title: String = "ScanRYA Document"
    ): PdfResult {
        return pdfEngine.createPdf(pages, outputFile, title)
    }
}

class ApplyFilterUseCase @Inject constructor(
    private val imageProcessor: ImageProcessor
) {
    operator fun invoke(bitmap: Bitmap, filterName: String): Bitmap {
        return when (filterName) {
            "black_and_white" -> imageProcessor.applyBlackAndWhiteFilter(bitmap)
            "scan" -> imageProcessor.applyScanFilter(bitmap)
            "color_enhanced" -> imageProcessor.applyColorEnhancedFilter(bitmap)
            else -> bitmap
        }
    }
}

class AdjustBrightnessUseCase @Inject constructor(
    private val imageProcessor: ImageProcessor
) {
    operator fun invoke(bitmap: Bitmap, factor: Float): Bitmap {
        return imageProcessor.adjustBrightness(bitmap, factor)
    }
}

class AdjustContrastUseCase @Inject constructor(
    private val imageProcessor: ImageProcessor
) {
    operator fun invoke(bitmap: Bitmap, factor: Float): Bitmap {
        return imageProcessor.adjustContrast(bitmap, factor)
    }
}
