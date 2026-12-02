package com.ashadujjaman.akhor.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        BookEntity::class,
        ChapterEntity::class,
        WritingEntryEntity::class,
        ImageAssetEntity::class,
        BookmarkEntity::class,
    ],
    version = 4,
    exportSchema = true,
)
abstract class FolioDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun chapterDao(): ChapterDao
    abstract fun writingEntryDao(): WritingEntryDao
    abstract fun imageAssetDao(): ImageAssetDao
    abstract fun bookmarkDao(): BookmarkDao

    companion object {
        const val DB_NAME = "folio_personal_library.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE books ADD COLUMN isLocked INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_image_assets_bookId` ON `image_assets` (`bookId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_image_assets_chapterId` ON `image_assets` (`chapterId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_image_assets_localUri` ON `image_assets` (`localUri`)")
                db.execSQL("DELETE FROM bookmarks WHERE chapterId NOT IN (SELECT id FROM chapters)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `bookmarks_new` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `bookId` TEXT NOT NULL,
                        `chapterId` TEXT NOT NULL,
                        `bookTitle` TEXT NOT NULL,
                        `chapterTitle` TEXT NOT NULL,
                        `positionPercent` REAL NOT NULL,
                        `excerpt` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`bookId`) REFERENCES `books`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`chapterId`) REFERENCES `chapters`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `bookmarks_new` (`id`, `userId`, `bookId`, `chapterId`, `bookTitle`, `chapterTitle`, `positionPercent`, `excerpt`, `note`, `createdAt`)
                    SELECT `id`, `userId`, `bookId`, `chapterId`, `bookTitle`, `chapterTitle`, `positionPercent`, `excerpt`, `note`, `createdAt` FROM `bookmarks`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `bookmarks`")
                db.execSQL("ALTER TABLE `bookmarks_new` RENAME TO `bookmarks`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_bookmarks_bookId` ON `bookmarks` (`bookId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_bookmarks_chapterId` ON `bookmarks` (`chapterId`)")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val tables = listOf("books", "chapters", "writing_entries", "image_assets", "bookmarks")
                for (table in tables) {
                    db.execSQL("ALTER TABLE `$table` ADD COLUMN `syncStatus` TEXT NOT NULL DEFAULT 'PENDING_UPSERT'")
                    db.execSQL("ALTER TABLE `$table` ADD COLUMN `isDeleted` INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE `$table` ADD COLUMN `deletedAt` INTEGER")
                    db.execSQL("ALTER TABLE `$table` ADD COLUMN `lastSyncedAt` INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE `$table` ADD COLUMN `version` INTEGER NOT NULL DEFAULT 1")
                }
                db.execSQL("ALTER TABLE `image_assets` ADD COLUMN `remoteUrl` TEXT")
                db.execSQL("ALTER TABLE `image_assets` ADD COLUMN `storageKey` TEXT")
                db.execSQL("ALTER TABLE `image_assets` ADD COLUMN `updatedAt` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE `image_assets` SET `updatedAt` = `createdAt`")

                db.execSQL("ALTER TABLE `bookmarks` ADD COLUMN `updatedAt` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE `bookmarks` SET `updatedAt` = `createdAt`")
            }
        }

        @Volatile
        private var INSTANCE: FolioDatabase? = null

        fun getInstance(context: Context): FolioDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FolioDatabase::class.java,
                    DB_NAME
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
