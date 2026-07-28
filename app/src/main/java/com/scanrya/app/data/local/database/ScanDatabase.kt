package com.scannya.app.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.scannya.app.data.local.dao.DocumentDao
import com.scannya.app.data.local.dao.FolderDao
import com.scannya.app.data.local.dao.PageDao
import com.scannya.app.data.local.entity.DocumentEntity
import com.scannya.app.data.local.entity.FolderEntity
import com.scannya.app.data.local.entity.PageEntity
import com.scannya.app.data.local.entity.PageFts

@Database(
    entities = [
        DocumentEntity::class,
        PageEntity::class,
        PageFts::class,
        FolderEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ScanDatabase : RoomDatabase() {
    abstract fun documentDao(): DocumentDao
    abstract fun pageDao(): PageDao
    abstract fun folderDao(): FolderDao

    companion object {
        const val DATABASE_NAME = "scanrya_database"

        fun create(context: Context): ScanDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                ScanDatabase::class.java,
                DATABASE_NAME
            ).build()
        }
    }
}
