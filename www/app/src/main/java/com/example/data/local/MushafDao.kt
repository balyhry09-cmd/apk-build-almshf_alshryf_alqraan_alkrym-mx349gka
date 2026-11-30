package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MushafDao {

    @Query("SELECT * FROM cached_ayahs WHERE pageNumber = :pageNumber ORDER BY globalNumber ASC")
    suspend fun getAyahsByPage(pageNumber: Int): List<CachedAyahEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<CachedAyahEntity>)

    @Query("SELECT * FROM cached_ayahs WHERE cleanText LIKE '%' || :normalizedQuery || '%' ORDER BY globalNumber ASC LIMIT 60")
    suspend fun searchCachedAyahs(normalizedQuery: String): List<CachedAyahEntity>

    @Query("SELECT * FROM cached_ayahs WHERE globalNumber = :globalNumber LIMIT 1")
    suspend fun getAyahByGlobalNumber(globalNumber: Int): CachedAyahEntity?

    @Query("SELECT * FROM cached_ayahs WHERE surahNumber = :surahNumber AND numberInSurah = :numberInSurah LIMIT 1")
    suspend fun getAyahBySurahAndNumber(surahNumber: Int, numberInSurah: Int): CachedAyahEntity?

    // Colored Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE globalAyahNumber = :globalAyahNumber")
    suspend fun deleteBookmark(globalAyahNumber: Int)

    // Starred / Favorite Ayahs
    @Query("SELECT * FROM starred_ayahs ORDER BY createdAt DESC")
    fun observeStarredAyahs(): Flow<List<StarredAyahEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStarredAyah(starred: StarredAyahEntity)

    @Query("DELETE FROM starred_ayahs WHERE globalAyahNumber = :globalAyahNumber")
    suspend fun deleteStarredAyah(globalAyahNumber: Int)

    // Personal Notes
    @Query("SELECT * FROM ayah_notes ORDER BY updatedAt DESC")
    fun observeAyahNotes(): Flow<List<AyahNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahNote(note: AyahNoteEntity)

    @Query("DELETE FROM ayah_notes WHERE globalAyahNumber = :globalAyahNumber")
    suspend fun deleteAyahNote(globalAyahNumber: Int)

    // Khatmah Plan
    @Query("SELECT * FROM khatmah_plan WHERE id = 1 LIMIT 1")
    fun observeKhatmahPlan(): Flow<KhatmahPlanEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertKhatmahPlan(plan: KhatmahPlanEntity)

    // Cached Al-Tafsir Al-Muyassar
    @Query("SELECT * FROM cached_tafsir WHERE ayahKey = :ayahKey LIMIT 1")
    suspend fun getTafsir(ayahKey: String): CachedTafsirEntity?

    @Query("SELECT * FROM cached_tafsir WHERE ayahKey IN (:keys)")
    suspend fun getTafsirsForKeys(keys: List<String>): List<CachedTafsirEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTafsir(tafsir: CachedTafsirEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTafsirs(tafsirs: List<CachedTafsirEntity>)

    // Cached 15-Line Madinah Layout
    @Query("SELECT * FROM cached_page_lines WHERE pageNumber = :pageNumber LIMIT 1")
    suspend fun getPageLines(pageNumber: Int): CachedPageLinesEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPageLines(entity: CachedPageLinesEntity)
}
