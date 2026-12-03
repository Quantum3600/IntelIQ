package com.techbrains.inteliq.presentation.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techbrains.inteliq.domain.usecase.GetQuestionByIdUseCase
import com.techbrains.inteliq.domain.usecase.RecordLocalAttemptUseCase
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

class QuestionTestViewModel(
    initialQuestionId: String,
    private val getQuestionByIdUseCase: GetQuestionByIdUseCase,
    private val recordLocalAttemptUseCase: RecordLocalAttemptUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuestionTestUiState(questionId = initialQuestionId))
    val uiState: StateFlow<QuestionTestUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        if (initialQuestionId.isNotBlank()) {
            loadQuestion(initialQuestionId)
        }
    }

    fun onIntent(intent: QuestionTestIntent) {
        when (intent) {
            is QuestionTestIntent.LoadQuestion -> loadQuestion(intent.questionId)
            is QuestionTestIntent.SelectOption -> {
                _uiState.update { state ->
                    if (state.isSubmitted) state
                    else state.copy(selectedOptionKey = intent.optionKey)
                }
            }
            QuestionTestIntent.SubmitAnswer -> submitAnswer()
            QuestionTestIntent.RetryQuestion -> retryQuestion()
            QuestionTestIntent.ToggleTimerPause -> {
                _uiState.update { state ->
                    if (state.isSubmitted) state
                    else state.copy(isTimerPaused = !state.isTimerPaused)
                }
            }
        }
    }

    private fun loadQuestion(questionId: String) {
        timerJob?.cancel()
        _uiState.value = QuestionTestUiState(
            questionId = questionId,
            isLoading = true
        )

        viewModelScope.launch {
            getQuestionByIdUseCase(questionId).fold(
                onSuccess = { question ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            question = question.toUiProblem(),
                            elapsedSeconds = 0,
                            isTimerPaused = false,
                            selectedOptionKey = null,
                            isSubmitted = false,
                            isCorrect = null,
                            submittedElapsedSeconds = null
                        )
                    }
                    startTimer()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Unable to load question $questionId"
                        )
                    }
                }
            )
        }
    }

    private fun submitAnswer() {
        val current = _uiState.value
        val question = current.question ?: return
        val selected = current.selectedOptionKey ?: return
        if (current.isSubmitted) return

        timerJob?.cancel()
        val isCorrect = selected.equals(question.correctAnswer, ignoreCase = true)
        val finalElapsed = current.elapsedSeconds

        _uiState.update { state ->
            val updatedStatus = when {
                state.question?.status == ProblemStatus.SOLVED -> ProblemStatus.SOLVED
                isCorrect -> ProblemStatus.SOLVED
                else -> ProblemStatus.ATTEMPTED
            }
            state.copy(
                isSubmitted = true,
                isCorrect = isCorrect,
                isTimerPaused = false,
                submittedElapsedSeconds = finalElapsed,
                question = state.question?.copy(status = updatedStatus)
            )
        }

        viewModelScope.launch {
            recordLocalAttemptUseCase(
                questionId = question.id,
                isCorrect = isCorrect,
                responseTimeSeconds = finalElapsed
            )
        }
    }

    private fun retryQuestion() {
        timerJob?.cancel()
        _uiState.update { state ->
            state.copy(
                selectedOptionKey = null,
                isSubmitted = false,
                isCorrect = null,
                elapsedSeconds = 0,
                isTimerPaused = false,
                submittedElapsedSeconds = null
            )
        }
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                _uiState.update { state ->
                    if (!state.isLoading && !state.isSubmitted && !state.isTimerPaused && state.question != null) {
                        state.copy(elapsedSeconds = state.elapsedSeconds + 1)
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
