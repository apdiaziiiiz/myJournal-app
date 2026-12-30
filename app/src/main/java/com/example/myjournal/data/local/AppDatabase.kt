package com.example.myjournal.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.myjournal.data.local.dao.JournalDao
import com.example.myjournal.data.local.dao.SpecialMemoryDao
import com.example.myjournal.data.local.entity.JournalEntryEntity
import com.example.myjournal.data.local.entity.MediaAttachmentEntity
import com.example.myjournal.data.local.entity.SpecialMemoryCategoryEntity
import com.example.myjournal.data.local.entity.SpecialMemoryEntity
import com.example.myjournal.data.local.entity.SpecialMemoryMediaEntity

@Database(
    entities = [
        JournalEntryEntity::class,
        MediaAttachmentEntity::class,
        SpecialMemoryEntity::class,
        SpecialMemoryMediaEntity::class,
        SpecialMemoryCategoryEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract val journalDao: JournalDao
    abstract val specialMemoryDao: SpecialMemoryDao

    companion object {
        const val DATABASE_NAME = "my_journal.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `special_memories` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `content` TEXT NOT NULL,
                        `coverImageUri` TEXT,
                        `category` TEXT,
                        `isFavorite` INTEGER NOT NULL,
                        `dateMode` TEXT NOT NULL,
                        `startDateText` TEXT,
                        `endDateText` TEXT,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `special_memory_media` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `memoryId` INTEGER NOT NULL,
                        `uri` TEXT NOT NULL,
                        `type` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL,
                        FOREIGN KEY(`memoryId`) REFERENCES `special_memories`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_special_memory_media_memoryId` ON `special_memory_media` (`memoryId`)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `special_memory_categories` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_special_memory_categories_name` ON `special_memory_categories` (`name`)"
                )
            }
        }
    }
}
