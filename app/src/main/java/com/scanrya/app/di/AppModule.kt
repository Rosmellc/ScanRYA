package com.scannya.app.di

import android.content.Context
import com.scannya.app.data.local.dao.DocumentDao
import com.scannya.app.data.local.dao.FolderDao
import com.scannya.app.data.local.dao.PageDao
import com.scannya.app.data.local.database.ScanDatabase
import com.scannya.app.data.repository.DocumentRepository
import com.scannya.app.domain.engine.ImageProcessor
import com.scannya.app.domain.engine.OcrEngine
import com.scannya.app.domain.engine.PdfEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ScanDatabase {
        return ScanDatabase.create(context)
    }

    @Provides
    fun provideDocumentDao(database: ScanDatabase): DocumentDao {
        return database.documentDao()
    }

    @Provides
    fun providePageDao(database: ScanDatabase): PageDao {
        return database.pageDao()
    }

    @Provides
    fun provideFolderDao(database: ScanDatabase): FolderDao {
        return database.folderDao()
    }
}

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideDocumentRepository(
        documentDao: DocumentDao,
        pageDao: PageDao,
        folderDao: FolderDao
    ): DocumentRepository {
        return DocumentRepository(documentDao, pageDao, folderDao)
    }
}

@Module
@InstallIn(SingletonComponent::class)
object EngineModule {

    @Provides
    @Singleton
    fun provideImageProcessor(@ApplicationContext context: Context): ImageProcessor {
        return ImageProcessor(context)
    }

    @Provides
    @Singleton
    fun provideOcrEngine(@ApplicationContext context: Context): OcrEngine {
        return OcrEngine(context)
    }

    @Provides
    @Singleton
    fun providePdfEngine(@ApplicationContext context: Context): PdfEngine {
        return PdfEngine(context)
    }
}
