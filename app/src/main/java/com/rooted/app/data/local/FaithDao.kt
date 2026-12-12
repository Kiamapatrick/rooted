package com.rooted.app.data.local

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FaithDao {
    @Query("SELECT * FROM books ORDER BY orderIndex ASC")
    fun observeBooks(): Flow<List<BibleBookEntity>>

    @Query("SELECT * FROM books WHERE id = :bookId")
    fun observeBook(bookId: Long): Flow<BibleBookEntity?>

    @Query("SELECT * FROM books WHERE usfmCode = :usfmCode")
    suspend fun getBookByCode(usfmCode: String): BibleBookEntity?

    @Query("SELECT * FROM verses WHERE bookId = :bookId AND chapter = :chapter ORDER BY verse ASC")
    fun observeChapterVerses(bookId: Long, chapter: Int): Flow<List<BibleVerseEntity>>

    @Query("SELECT * FROM verse_of_day WHERE dayOfYear = :dayOfYear")
    suspend fun getVerseOfTheDay(dayOfYear: Int): VerseOfTheDayEntity?

    @Query("SELECT value FROM metadata WHERE key = 'attribution'")
    fun observeAttribution(): Flow<String?>

    @Query("SELECT * FROM readings WHERE date = :dateIso ORDER BY position ASC")
    suspend fun getReadingsForDate(dateIso: String): List<ReadingEntity>

    @Query("SELECT * FROM reading_segments WHERE date = :dateIso AND position = :position ORDER BY segmentIndex ASC")
    suspend fun getReadingSegments(dateIso: String, position: Int): List<ReadingSegmentEntity>

    @Query("INSERT INTO reading_segments (date, position, segmentIndex, bookCode, chapter, verseStart, chapterEnd, verseEnd, wholePsalm) VALUES (:date, :position, :segmentIndex, :bookCode, :chapter, :verseStart, :chapterEnd, :verseEnd, :wholePsalm)")
    suspend fun insertReadingSegment(date: String, position: Int, segmentIndex: Int, bookCode: String, chapter: Int, verseStart: Int, chapterEnd: Int, verseEnd: Int, wholePsalm: Boolean)

    @Query("SELECT * FROM verses WHERE bookId = :bookId AND ((chapter > :ch1 AND chapter < :ch2) OR (chapter = :ch1 AND chapter = :ch2 AND verse >= :v1 AND verse <= :v2) OR (chapter = :ch1 AND chapter < :ch2 AND verse >= :v1) OR (chapter = :ch2 AND chapter > :ch1 AND verse <= :v2)) ORDER BY chapter ASC, verse ASC")
    suspend fun getVersesForSegment(bookId: Long, ch1: Int, v1: Int, ch2: Int, v2: Int): List<BibleVerseEntity>

    @Query("SELECT MIN(date) FROM readings")
    suspend fun getMinReadingsDate(): String?

    @Query("SELECT MAX(date) FROM readings")
    suspend fun getMaxReadingsDate(): String?
}
