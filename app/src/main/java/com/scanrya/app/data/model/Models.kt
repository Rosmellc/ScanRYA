package com.scannya.app.data.model

data class Document(
    val id: Long = 0,
    val title: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val pageCount: Int = 0,
    val thumbnailPath: String? = null,
    val folderId: Long? = null,
    val isFavorite: Boolean = false,
    val tags: List<String> = emptyList(),
    val pages: List<Page> = emptyList()
)

data class Page(
    val id: Long = 0,
    val documentId: Long,
    val pageNumber: Int,
    val originalPath: String,
    val processedPath: String,
    val ocrText: String? = null,
    val filterApplied: String = "original",
    val createdAt: Long = System.currentTimeMillis()
)

data class Folder(
    val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val parentId: Long? = null,
    val documentCount: Int = 0
)

enum class ScanMode {
    DOCUMENT,
    ID_CARD,
    PASSPORT,
    RECEIPT,
    WHITEBOARD,
    BOOK
}

enum class FilterType {
    ORIGINAL,
    BLACK_AND_WHITE,
    SCAN,
    COLOR_ENHANCED,
    RECEIPT,
    BOOK,
    ID_CARD
}

enum class SortOrder {
    DATE_DESC,
    DATE_ASC,
    NAME_ASC,
    NAME_DESC
}
