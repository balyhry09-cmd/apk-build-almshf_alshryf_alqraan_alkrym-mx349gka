package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "cached_ayahs",
    indices = [
        Index(value = ["pageNumber"]),
        Index(value = ["surahNumber"]),
        Index(value = ["cleanText"])
    ]
)
data class CachedAyahEntity(
    @PrimaryKey val globalNumber: Int,
    val surahNumber: Int,
    val surahName: String,
    val numberInSurah: Int,
    val pageNumber: Int,
    val juzNumber: Int,
    val hizbQuarter: Int,
    val uthmaniText: String,
    val tajweedText: String,
    val cleanText: String,
    val isSajda: Boolean
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val globalAyahNumber: Int,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val pageNumber: Int,
    val ayahPreview: String,
    val colorName: String = "GREEN",
    val createdAt: Long
)

@Entity(tableName = "starred_ayahs")
data class StarredAyahEntity(
    @PrimaryKey val globalAyahNumber: Int,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val pageNumber: Int,
    val ayahPreview: String,
    val createdAt: Long
)

@Entity(tableName = "ayah_notes")
data class AyahNoteEntity(
    @PrimaryKey val globalAyahNumber: Int,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val pageNumber: Int,
    val ayahPreview: String,
    val noteText: String,
    val updatedAt: Long
)

@Entity(tableName = "khatmah_plan")
data class KhatmahPlanEntity(
    @PrimaryKey val id: Int = 1,
    val totalDays: Int,
    val startPage: Int,
    val currentPage: Int,
    val completedPages: Int,
    val startDateMillis: Long,
    val reminderEnabled: Boolean,
    val reminderHour: Int,
    val reminderMinute: Int
)

@Entity(tableName = "cached_tafsir")
data class CachedTafsirEntity(
    @PrimaryKey val ayahKey: String, // "surah:ayah"
    val text: String,
    val sourceName: String
)

@Entity(tableName = "cached_page_lines")
data class CachedPageLinesEntity(
    @PrimaryKey val pageNumber: Int,
    val linesJson: String,
    val surahStartsJson: String
)
