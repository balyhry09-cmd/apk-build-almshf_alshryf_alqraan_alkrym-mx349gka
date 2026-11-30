package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        CachedAyahEntity::class,
        BookmarkEntity::class,
        StarredAyahEntity::class,
        AyahNoteEntity::class,
        KhatmahPlanEntity::class,
        CachedTafsirEntity::class,
        CachedPageLinesEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class MushafDatabase : RoomDatabase() {
    abstract fun mushafDao(): MushafDao

    companion object {
        @Volatile
        private var INSTANCE: MushafDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE bookmarks ADD COLUMN colorName TEXT NOT NULL DEFAULT 'GREEN'")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS starred_ayahs (
                        globalAyahNumber INTEGER NOT NULL PRIMARY KEY,
                        surahNumber INTEGER NOT NULL,
                        surahName TEXT NOT NULL,
                        ayahNumber INTEGER NOT NULL,
                        pageNumber INTEGER NOT NULL,
                        ayahPreview TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS ayah_notes (
                        globalAyahNumber INTEGER NOT NULL PRIMARY KEY,
                        surahNumber INTEGER NOT NULL,
                        surahName TEXT NOT NULL,
                        ayahNumber INTEGER NOT NULL,
                        pageNumber INTEGER NOT NULL,
                        ayahPreview TEXT NOT NULL,
                        noteText TEXT NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS khatmah_plan (
                        id INTEGER NOT NULL PRIMARY KEY,
                        totalDays INTEGER NOT NULL,
                        startPage INTEGER NOT NULL,
                        currentPage INTEGER NOT NULL,
                        completedPages INTEGER NOT NULL,
                        startDateMillis INTEGER NOT NULL,
                        reminderEnabled INTEGER NOT NULL,
                        reminderHour INTEGER NOT NULL,
                        reminderMinute INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS cached_page_lines (
                        pageNumber INTEGER NOT NULL PRIMARY KEY,
                        linesJson TEXT NOT NULL,
                        surahStartsJson TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): MushafDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MushafDatabase::class.java,
                    "mushaf_alsharif.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
