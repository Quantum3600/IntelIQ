package com.techbrains.inteliq.presentation.quiz

import androidx.compose.runtime.Immutable
import com.techbrains.inteliq.presentation.practice.PracticeProblem

@Immutable
data class QuestionTestUiState(
    val questionId: String = "",
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val question: PracticeProblem? = null,
    val selectedOptionKey: String? = null,
    val isSubmitted: Boolean = false,
    val isCorrect: Boolean? = null,
    val elapsedSeconds: Int = 0,
    val isTimerPaused: Boolean = false,
    val submittedElapsedSeconds: Int? = null
) {
    val sortedOptions: List<Pair<String, String>>
        get() = question?.options
            ?.entries
            ?.sortedBy { it.key }
            ?.map { it.key to it.value }
            ?: emptyList()
}

sealed interface QuestionTestIntent {
    data class LoadQuestion(val questionId: String) : QuestionTestIntent
    data class SelectOption(val optionKey: String) : QuestionTestIntent
    data object SubmitAnswer : QuestionTestIntent
    data object RetryQuestion : QuestionTestIntent
    data object ToggleTimerPause : QuestionTestIntent
}
