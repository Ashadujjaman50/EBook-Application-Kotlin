package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        BookEntity::class,
        ChapterEntity::class,
        WritingEntryEntity::class,
        ImageAssetEntity::class,
        BookmarkEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class FolioDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun chapterDao(): ChapterDao
    abstract fun writingEntryDao(): WritingEntryDao
    abstract fun imageAssetDao(): ImageAssetDao
    abstract fun bookmarkDao(): BookmarkDao

    companion object {
        const val DB_NAME = "folio_personal_library.db"

        @Volatile
        private var INSTANCE: FolioDatabase? = null

        fun getInstance(context: Context): FolioDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FolioDatabase::class.java,
                    DB_NAME
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
