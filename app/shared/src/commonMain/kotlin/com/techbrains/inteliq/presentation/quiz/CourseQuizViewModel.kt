package com.techbrains.inteliq.presentation.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techbrains.inteliq.domain.model.QuestionAttemptMetric
import com.techbrains.inteliq.domain.model.QuizSessionMetrics
import com.techbrains.inteliq.domain.usecase.GetCourseQuizQuestionsUseCase
import com.techbrains.inteliq.domain.usecase.RecordLocalAttemptUseCase
import com.techbrains.inteliq.domain.usecase.SaveQuizSessionMetricsUseCase
import com.techbrains.inteliq.presentation.practice.ProblemStatus
import com.techbrains.inteliq.presentation.practice.toUiProblem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.time.TimeSource

class CourseQuizViewModel(
    private val courseId: String,
    private val courseTitle: String,
    private val categoryId: String,
    private val featuredQuestionId: String?,
    private val getCourseQuizQuestionsUseCase: GetCourseQuizQuestionsUseCase,
    private val recordLocalAttemptUseCase: RecordLocalAttemptUseCase,
    private val saveQuizSessionMetricsUseCase: SaveQuizSessionMetricsUseCase,
    private val questionLimit: Int = 8,
    private val onSessionSaved: ((QuizSessionMetrics) -> Unit)? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CourseQuizUiState(
            courseId = courseId,
            courseTitle = courseTitle,
            categoryId = categoryId
        )
    )
    val uiState: StateFlow<CourseQuizUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var questionStartMark: TimeSource.Monotonic.ValueTimeMark? = null
    private var accumulatedActiveMs: Long = 0L
    private var sessionCounter = 0

    init {
        loadQuiz()
    }

    fun onIntent(intent: CourseQuizIntent) {
        when (intent) {
            CourseQuizIntent.LoadQuiz -> loadQuiz()
            is CourseQuizIntent.SelectOption -> {
                _uiState.update { state ->
                    if (state.isCurrentSubmitted || state.isCompleted) state
                    else state.copy(selectedOptionKey = intent.optionKey)
                }
            }
            CourseQuizIntent.CheckAnswer -> checkAnswer()
            CourseQuizIntent.NextQuestion -> nextQuestion()
            CourseQuizIntent.ToggleTimerPause -> toggleTimerPause()
            CourseQuizIntent.RestartQuiz -> restartQuiz()
        }
    }

    private fun loadQuiz() {
        timerJob?.cancel()
        questionStartMark = null
        accumulatedActiveMs = 0L
        _uiState.value = CourseQuizUiState(
            courseId = courseId,
            courseTitle = courseTitle,
            categoryId = categoryId,
            isLoading = true
        )

        viewModelScope.launch {
            getCourseQuizQuestionsUseCase(
                categoryId = categoryId,
                featuredQuestionId = featuredQuestionId,
                limit = questionLimit
            ).fold(
                onSuccess = { domainQuestions ->
                    val uiQuestions = domainQuestions.map { it.toUiProblem() }
                    if (uiQuestions.isEmpty()) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = "No questions available for $courseTitle."
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = null,
                                questions = uiQuestions,
                                currentIndex = 0,
                                selectedOptionKey = null,
                                isCurrentSubmitted = false,
                                isCurrentCorrect = null,
                                currentElapsedSeconds = 0,
                                isTimerPaused = false,
                                currentStreak = 0,
                                bestStreak = 0,
                                correctCount = 0,
                                wrongCount = 0,
                                xpEarned = 0,
                                questionMetrics = emptyList(),
                                isCompleted = false,
                                savedMetrics = null
                            )
                        }
                        resetAndStartQuestionTimer()
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Unable to load quiz for $courseTitle"
                        )
                    }
                }
            )
        }
    }

    private fun checkAnswer() {
        val current = _uiState.value
        val question = current.currentQuestion ?: return
        val selected = current.selectedOptionKey ?: return
        if (current.isCurrentSubmitted || current.isCompleted) return

        timerJob?.cancel()
        val rawActiveMs = accumulatedActiveMs + (questionStartMark?.elapsedNow()?.inWholeMilliseconds ?: 0L)
        questionStartMark = null
        val virtualElapsedMs = current.currentElapsedSeconds * 1000L
        val timeTakenMs = maxOf(rawActiveMs, virtualElapsedMs).coerceAtLeast(1L)
        val responseTimeSeconds = ((timeTakenMs + 500L) / 1000L).toInt().coerceAtLeast(1)

        val isCorrect = selected.equals(question.correctAnswer, ignoreCase = true)
        val metric = QuestionAttemptMetric(
            questionId = question.id,
            skillId = question.skillId,
            skillName = question.topics.firstOrNull() ?: "Mathematics",
            difficultyScore = question.difficultyScore,
            selectedOption = selected,
            correctOption = question.correctAnswer,
            isCorrect = isCorrect,
            timeTakenMs = timeTakenMs,
            orderIndex = current.currentIndex
        )

        _uiState.update { state ->
            val updatedQuestions = state.questions.mapIndexed { idx, item ->
                if (idx == state.currentIndex) {
                    val nextStatus = when {
                        item.status == ProblemStatus.SOLVED -> ProblemStatus.SOLVED
                        isCorrect -> ProblemStatus.SOLVED
                        else -> ProblemStatus.ATTEMPTED
                    }
                    item.copy(status = nextStatus)
                } else {
                    item
                }
            }
            val nextStreak = if (isCorrect) state.currentStreak + 1 else 0
            val nextBestStreak = maxOf(state.bestStreak, nextStreak)
            val nextXp = state.xpEarned + if (isCorrect) question.xpReward else 0

            state.copy(
                questions = updatedQuestions,
                isCurrentSubmitted = true,
                isCurrentCorrect = isCorrect,
                isTimerPaused = false,
                currentStreak = nextStreak,
                bestStreak = nextBestStreak,
                correctCount = state.correctCount + if (isCorrect) 1 else 0,
                wrongCount = state.wrongCount + if (!isCorrect) 1 else 0,
                xpEarned = nextXp,
                questionMetrics = state.questionMetrics + metric
            )
        }

        viewModelScope.launch {
            recordLocalAttemptUseCase(
                questionId = question.id,
                isCorrect = isCorrect,
                responseTimeSeconds = responseTimeSeconds
            )
        }
    }

    private fun nextQuestion() {
        val current = _uiState.value
        if (!current.isCurrentSubmitted || current.isCompleted) return

        if (current.currentIndex < current.questions.lastIndex) {
            _uiState.update { state ->
                state.copy(
                    currentIndex = state.currentIndex + 1,
                    selectedOptionKey = null,
                    isCurrentSubmitted = false,
                    isCurrentCorrect = null,
                    currentElapsedSeconds = 0,
                    isTimerPaused = false
                )
            }
            resetAndStartQuestionTimer()
        } else {
            completeQuiz()
        }
    }

    private fun completeQuiz() {
        timerJob?.cancel()
        questionStartMark = null
        val current = _uiState.value
        val metrics = current.questionMetrics
        val totalQuestions = current.questions.size
        val correctCount = metrics.count { it.isCorrect }
        val wrongCount = metrics.count { !it.isCorrect }
        val totalTimeMs = metrics.sumOf { it.timeTakenMs }
        val avgTimePerQuestionMs = if (metrics.isNotEmpty()) totalTimeMs / metrics.size else 0L
        val avgTimePerQuestionSeconds = if (metrics.isNotEmpty()) {
            (totalTimeMs.toDouble() / metrics.size) / 1000.0
        } else {
            0.0
        }
        val accuracyPercent = if (totalQuestions > 0) {
            ((correctCount * 100.0) / totalQuestions).roundToInt()
        } else {
            0
        }

        val sessionMetrics = QuizSessionMetrics(
            sessionId = "${courseId}_session_${++sessionCounter}",
            courseId = courseId,
            courseTitle = courseTitle,
            categoryId = categoryId,
            totalQuestions = totalQuestions,
            correctCount = correctCount,
            wrongCount = wrongCount,
            accuracyPercent = accuracyPercent,
            totalTimeMs = totalTimeMs,
            avgTimePerQuestionMs = avgTimePerQuestionMs,
            avgTimePerQuestionSeconds = avgTimePerQuestionSeconds,
            xpEarned = current.xpEarned,
            questionMetrics = metrics,
            pendingModelSync = true
        )

        _uiState.update { state ->
            state.copy(
                isCompleted = true,
                savedMetrics = sessionMetrics
            )
        }

        viewModelScope.launch {
            saveQuizSessionMetricsUseCase(sessionMetrics)
            onSessionSaved?.invoke(sessionMetrics)
        }
    }

    private fun restartQuiz() {
        val currentQuestions = _uiState.value.questions
        if (currentQuestions.isEmpty()) {
            loadQuiz()
            return
        }
        _uiState.update { state ->
            state.copy(
                currentIndex = 0,
                selectedOptionKey = null,
                isCurrentSubmitted = false,
                isCurrentCorrect = null,
                currentElapsedSeconds = 0,
                isTimerPaused = false,
                currentStreak = 0,
                bestStreak = 0,
                correctCount = 0,
                wrongCount = 0,
                xpEarned = 0,
                questionMetrics = emptyList(),
                isCompleted = false,
                savedMetrics = null
            )
        }
        resetAndStartQuestionTimer()
    }

    private fun toggleTimerPause() {
        val current = _uiState.value
        if (current.isCurrentSubmitted || current.isCompleted || current.isLoading) return

        if (current.isTimerPaused) {
            questionStartMark = TimeSource.Monotonic.markNow()
            _uiState.update { it.copy(isTimerPaused = false) }
        } else {
            accumulatedActiveMs += questionStartMark?.elapsedNow()?.inWholeMilliseconds ?: 0L
            questionStartMark = null
            _uiState.update { it.copy(isTimerPaused = true) }
        }
    }

    private fun resetAndStartQuestionTimer() {
        accumulatedActiveMs = 0L
        questionStartMark = TimeSource.Monotonic.markNow()
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                _uiState.update { state ->
                    if (!state.isLoading && !state.isCurrentSubmitted && !state.isTimerPaused && !state.isCompleted && state.currentQuestion != null) {
                        state.copy(currentElapsedSeconds = state.currentElapsedSeconds + 1)
                    } else {
                        state
                    }
                }
            }
        }
    }

    internal fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    override fun onCleared() {
        stopTimer()
        super.onCleared()
    }
}
