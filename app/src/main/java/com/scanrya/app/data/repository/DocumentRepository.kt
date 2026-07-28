package com.scannya.app.data.repository

import com.scannya.app.data.local.dao.DocumentDao
import com.scannya.app.data.local.dao.FolderDao
import com.scannya.app.data.local.dao.PageDao
import com.scannya.app.data.local.entity.DocumentEntity
import com.scannya.app.data.local.entity.FolderEntity
import com.scannya.app.data.local.entity.PageEntity
import com.scannya.app.data.model.Document
import com.scannya.app.data.model.Folder
import com.scannya.app.data.model.Page
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DocumentRepository @Inject constructor(
    private val documentDao: DocumentDao,
    private val pageDao: PageDao,
    private val folderDao: FolderDao
) {
    // Documents
    fun getAllDocuments(): Flow<List<Document>> {
        return documentDao.getAllDocuments().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun getFavoriteDocuments(): Flow<List<Document>> {
        return documentDao.getFavoriteDocuments().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun searchDocuments(query: String): Flow<List<Document>> {
        return documentDao.searchDocuments(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun getDocumentById(id: Long): Document? {
        return documentDao.getDocumentById(id)?.toDomain()
    }

    fun getDocumentByIdFlow(id: Long): Flow<Document?> {
        return documentDao.getDocumentByIdFlow(id).map { it?.toDomain() }
    }

    suspend fun createDocument(title: String): Long {
        return documentDao.insertDocument(
            DocumentEntity(title = title)
        )
    }

    suspend fun updateDocument(document: Document) {
        documentDao.updateDocument(document.toEntity())
    }

    suspend fun deleteDocument(id: Long) {
        documentDao.deleteDocumentById(id)
    }

    suspend fun updateFavoriteStatus(id: Long, isFavorite: Boolean) {
        documentDao.updateFavoriteStatus(id, isFavorite)
    }

    suspend fun updateDocumentTitle(id: Long, title: String) {
        documentDao.updateTitle(id, title)
    }

    fun getDocumentCount(): Flow<Int> {
        return documentDao.getDocumentCount()
    }

    // Pages
    fun getPagesByDocument(documentId: Long): Flow<List<Page>> {
        return pageDao.getPagesByDocument(documentId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun getPageById(id: Long): Page? {
        return pageDao.getPageById(id)?.toDomain()
    }

    suspend fun addPage(page: Page): Long {
        return pageDao.insertPage(page.toEntity())
    }

    suspend fun addPages(pages: List<Page>): List<Long> {
        return pageDao.insertPages(pages.map { it.toEntity() })
    }

    suspend fun updatePage(page: Page) {
        pageDao.updatePage(page.toEntity())
    }

    suspend fun deletePage(id: Long) {
        pageDao.getPageById(id)?.let { page ->
            pageDao.deletePage(page)
        }
    }

    suspend fun getPageCount(documentId: Long): Int {
        return pageDao.getPageCount(documentId)
    }

    suspend fun updateOcrText(pageId: Long, ocrText: String?) {
        pageDao.updateOcrText(pageId, ocrText)
    }

    fun searchInOcrText(query: String): Flow<List<Page>> {
        return pageDao.searchInOcrText(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    // Folders
    fun getAllFolders(): Flow<List<Folder>> {
        return folderDao.getAllFolders().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun createFolder(name: String, parentId: Long? = null): Long {
        return folderDao.insertFolder(
            FolderEntity(name = name, parentId = parentId)
        )
    }

    suspend fun deleteFolder(id: Long) {
        folderDao.deleteFolderById(id)
    }

    fun getDocumentsByFolder(folderId: Long): Flow<List<Document>> {
        return documentDao.getDocumentsByFolder(folderId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    // Mappers
    private fun DocumentEntity.toDomain() = Document(
        id = id,
        title = title,
        createdAt = createdAt,
        updatedAt = updatedAt,
        pageCount = pageCount,
        thumbnailPath = thumbnailPath,
        folderId = folderId,
        isFavorite = isFavorite,
        tags = tags.split(",").filter { it.isNotBlank() }
    )

    private fun Document.toEntity() = DocumentEntity(
        id = id,
        title = title,
        createdAt = createdAt,
        updatedAt = updatedAt,
        pageCount = pageCount,
        thumbnailPath = thumbnailPath,
        folderId = folderId,
        isFavorite = isFavorite,
        tags = tags.joinToString(",")
    )

    private fun PageEntity.toDomain() = Page(
        id = id,
        documentId = documentId,
        pageNumber = pageNumber,
        originalPath = originalPath,
        processedPath = processedPath,
        ocrText = ocrText,
        filterApplied = filterApplied,
        createdAt = createdAt
    )

    private fun Page.toEntity() = PageEntity(
        id = id,
        documentId = documentId,
        pageNumber = pageNumber,
        originalPath = originalPath,
        processedPath = processedPath,
        ocrText = ocrText,
        filterApplied = filterApplied,
        createdAt = createdAt
    )

    private fun FolderEntity.toDomain() = Folder(
        id = id,
        name = name,
        createdAt = createdAt,
        parentId = parentId
    )
}
