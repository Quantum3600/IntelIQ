package com.techbrains.inteliq.domain.repository

import com.techbrains.inteliq.domain.model.LocalAttemptRecord
import com.techbrains.inteliq.domain.model.PracticeDataset
import com.techbrains.inteliq.domain.model.PracticeQuestion
import com.techbrains.inteliq.domain.model.QuestionProgressStatus
import com.techbrains.inteliq.domain.model.QuizSessionMetrics
import kotlinx.coroutines.flow.StateFlow

interface PracticeRepository {
    val questionStatuses: StateFlow<Map<String, QuestionProgressStatus>>
    val attemptHistory: StateFlow<List<LocalAttemptRecord>>
    val quizSessionMetrics: StateFlow<List<QuizSessionMetrics>>
    suspend fun getPracticeDataset(): Result<PracticeDataset>
    suspend fun getQuestionById(questionId: String): Result<PracticeQuestion>
    suspend fun getQuestionsForCourse(
        categoryId: String,
        featuredQuestionId: String? = null,
        limit: Int = 8
    ): Result<List<PracticeQuestion>>
    suspend fun recordLocalAttempt(
        questionId: String,
        isCorrect: Boolean,
        responseTimeSeconds: Int = 0
    )
    suspend fun saveQuizSessionMetrics(metrics: QuizSessionMetrics)
    fun exportPendingModelMetricsJson(): String
}
