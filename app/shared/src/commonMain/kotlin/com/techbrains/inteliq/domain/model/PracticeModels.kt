package com.techbrains.inteliq.domain.model

import kotlinx.serialization.Serializable

enum class QuestionDifficultyTier(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard")
}

enum class QuestionProgressStatus(val label: String) {
    SOLVED("Solved"),
    ATTEMPTED("Attempted"),
    TODO("Todo")
}

enum class MathCategoryId(
    val id: String,
    val title: String,
    val subtitle: String
) {
    ALL("all", "All Tracks", "Complete math library"),
    DATA_PROBABILITY("data_prob", "Data & Probability", "Graphs, Stats & Counting"),
    GEOMETRY("geometry", "Geometry", "Angles, Areas & Volumes"),
    NUMBER_ARITHMETIC("arithmetic", "Number & Arithmetic", "Fractions, Percents & Ops"),
    ALGEBRA("algebra", "Algebra", "Equations, Slopes & Quadratics")
}

data class PracticeQuestion(
    val id: String,
    val number: Int,
    val skillId: Int,
    val skillName: String,
    val categoryId: String,
    val difficultyScore: Double,
    val difficultyTier: QuestionDifficultyTier,
    val type: String,
    val questionText: String,
    val options: Map<String, String>,
    val correctAnswer: String,
    val explanation: String,
    val status: QuestionProgressStatus = QuestionProgressStatus.TODO,
    val xpReward: Int,
    val isPotd: Boolean = false
)

data class PracticeDataset(
    val totalSkills: Int,
    val totalQuestions: Int,
    val questions: List<PracticeQuestion>
)

data class LocalAttemptRecord(
    val id: String,
    val questionId: String,
    val questionTitle: String,
    val skillName: String,
    val difficultyTier: QuestionDifficultyTier,
    val isCorrect: Boolean,
    val responseTimeSeconds: Int,
    val xpEarned: Int,
    val timestampLabel: String
)

@Serializable
data class QuestionAttemptMetric(
    val questionId: String,
    val skillId: Int,
    val skillName: String,
    val difficultyScore: Double,
    val selectedOption: String,
    val correctOption: String,
    val isCorrect: Boolean,
    val timeTakenMs: Long,
    val orderIndex: Int
)

@Serializable
data class QuizSessionMetrics(
    val sessionId: String,
    val courseId: String,
    val courseTitle: String,
    val categoryId: String,
    val totalQuestions: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val accuracyPercent: Int,
    val totalTimeMs: Long,
    val avgTimePerQuestionMs: Long,
    val avgTimePerQuestionSeconds: Double,
    val xpEarned: Int,
    val questionMetrics: List<QuestionAttemptMetric>,
    val pendingModelSync: Boolean = true
)
