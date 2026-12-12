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
}
