package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DrivingRepository(private val drivingDao: DrivingDao) {

    // Retrieve all questions from the static bank
    fun getQuestions(): List<Question> = QuestionBank.questions

    // History Flow
    val allExamHistory: Flow<List<ExamHistory>> = drivingDao.getAllExamHistory()

    suspend fun insertExamHistory(history: ExamHistory) {
        drivingDao.insertExamHistory(history)
    }

    suspend fun clearExamHistory() {
        drivingDao.clearExamHistory()
    }

    // Bookmarks Flow
    val allBookmarks: Flow<List<QuestionBookmark>> = drivingDao.getAllBookmarks()

    suspend fun toggleBookmark(questionId: Int) {
        val exists = drivingDao.isBookmarked(questionId)
        if (exists) {
            drivingDao.deleteBookmark(questionId)
        } else {
            drivingDao.insertBookmark(QuestionBookmark(questionId = questionId))
        }
    }

    suspend fun isBookmarked(questionId: Int): Boolean {
        return drivingDao.isBookmarked(questionId)
    }

    // Progress updates
    val allProgress: Flow<List<QuestionProgress>> = drivingDao.getAllProgress()

    suspend fun updateQuestionProgress(questionId: Int, isCorrect: Boolean, lastAnsweredIndex: Int) {
        val existing = drivingDao.getProgressForQuestion(questionId)
        val newProgress = if (existing != null) {
            QuestionProgress(
                questionId = questionId,
                totalAttempts = existing.totalAttempts + 1,
                correctAttempts = existing.correctAttempts + (if (isCorrect) 1 else 0),
                lastAnsweredIndex = lastAnsweredIndex
            )
        } else {
            QuestionProgress(
                questionId = questionId,
                totalAttempts = 1,
                correctAttempts = if (isCorrect) 1 else 0,
                lastAnsweredIndex = lastAnsweredIndex
            )
        }
        drivingDao.saveProgress(newProgress)
    }
}
