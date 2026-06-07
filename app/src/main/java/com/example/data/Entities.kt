package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- Entity 1: Exam Attempt History ---
@Entity(tableName = "exam_history")
data class ExamHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val licenseType: String, // "B1", "B2", "C"
    val totalQuestions: Int,
    val correctAnswers: Int,
    val isPassed: Boolean,
    val hasCriticalError: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

// --- Entity 2: Question Bookmarks ---
@Entity(tableName = "question_bookmarks")
data class QuestionBookmark(
    @PrimaryKey val questionId: Int,
    val timestamp: Long = System.currentTimeMillis()
)

// --- Entity 3: Answered Questions Progress ---
@Entity(tableName = "question_progress")
data class QuestionProgress(
    @PrimaryKey val questionId: Int,
    val totalAttempts: Int,
    val correctAttempts: Int,
    val lastAnsweredIndex: Int
)

@Dao
interface DrivingDao {
    // History Queries
    @Query("SELECT * FROM exam_history ORDER BY timestamp DESC")
    fun getAllExamHistory(): Flow<List<ExamHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamHistory(history: ExamHistory)

    @Query("DELETE FROM exam_history")
    suspend fun clearExamHistory()

    // Bookmark Queries
    @Query("SELECT * FROM question_bookmarks ORDER BY timestamp DESC")
    fun getAllBookmarks(): Flow<List<QuestionBookmark>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: QuestionBookmark)

    @Query("DELETE FROM question_bookmarks WHERE questionId = :questionId")
    suspend fun deleteBookmark(questionId: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM question_bookmarks WHERE questionId = :questionId LIMIT 1)")
    suspend fun isBookmarked(questionId: Int): Boolean

    // Progress Queries
    @Query("SELECT * FROM question_progress")
    fun getAllProgress(): Flow<List<QuestionProgress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProgress(progress: QuestionProgress)

    @Query("SELECT * FROM question_progress WHERE questionId = :questionId")
    suspend fun getProgressForQuestion(questionId: Int) : QuestionProgress?
}
