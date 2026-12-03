package com.techbrains.inteliq.presentation.quiz

import androidx.compose.runtime.Immutable
import com.techbrains.inteliq.domain.model.QuestionAttemptMetric
import com.techbrains.inteliq.domain.model.QuizSessionMetrics
import com.techbrains.inteliq.presentation.practice.PracticeProblem

@Immutable
data class CourseQuizUiState(
    val courseId: String = "",
    val courseTitle: String = "",
    val categoryId: String = "",
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val questions: List<PracticeProblem> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionKey: String? = null,
    val isCurrentSubmitted: Boolean = false,
    val isCurrentCorrect: Boolean? = null,
    val currentElapsedSeconds: Int = 0,
    val isTimerPaused: Boolean = false,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val xpEarned: Int = 0,
    val questionMetrics: List<QuestionAttemptMetric> = emptyList(),
    val isCompleted: Boolean = false,
    val savedMetrics: QuizSessionMetrics? = null
) {
    val currentQuestion: PracticeProblem?
        get() = questions.getOrNull(currentIndex)

    val totalQuestions: Int
        get() = questions.size

    val answeredCount: Int
        get() = questionMetrics.size

    val progressFraction: Float
        get() = if (totalQuestions > 0) {
            (answeredCount.toFloat() / totalQuestions.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }

    val isLastQuestion: Boolean
        get() = questions.isNotEmpty() && currentIndex >= questions.lastIndex

    val runningAvgTimeSeconds: Double
        get() = if (questionMetrics.isEmpty()) {
            0.0
        } else {
            (questionMetrics.sumOf { it.timeTakenMs }.toDouble() / questionMetrics.size) / 1000.0
        }

    val sortedOptions: List<Pair<String, String>>
        get() = currentQuestion?.options
            ?.entries
            ?.sortedBy { it.key }
            ?.map { it.key to it.value }
            ?: emptyList()
}

sealed interface CourseQuizIntent {
    data object LoadQuiz : CourseQuizIntent
    data class SelectOption(val optionKey: String) : CourseQuizIntent
    data object CheckAnswer : CourseQuizIntent
    data object NextQuestion : CourseQuizIntent
    data object ToggleTimerPause : CourseQuizIntent
    data object RestartQuiz : CourseQuizIntent
}
