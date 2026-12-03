package com.techbrains.inteliq.presentation.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techbrains.inteliq.domain.model.MathCategoryId
import com.techbrains.inteliq.domain.model.QuestionProgressStatus
import com.techbrains.inteliq.domain.usecase.GetPracticeDatasetUseCase
import com.techbrains.inteliq.domain.usecase.ObserveQuestionStatusesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PracticeViewModel(
    private val getPracticeDatasetUseCase: GetPracticeDatasetUseCase,
    private val observeQuestionStatusesUseCase: ObserveQuestionStatusesUseCase? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(PracticeUiState())
    val uiState: StateFlow<PracticeUiState> = _uiState.asStateFlow()

    init {
        loadDataset()
        observeStatuses()
    }

    private fun observeStatuses() {
        val statusFlow = observeQuestionStatusesUseCase?.invoke() ?: return
        viewModelScope.launch {
            statusFlow.collect { statusMap ->
                if (statusMap.isEmpty()) return@collect
                _uiState.update { state ->
                    if (state.allProblems.isEmpty()) return@update state
                    val updatedProblems = state.allProblems.map { problem ->
                        val updatedStatus = statusMap[problem.id]?.toUiStatus() ?: problem.status
                        if (updatedStatus != problem.status) {
                            problem.copy(status = updatedStatus)
                        } else {
                            problem
                        }
                    }
                    val updatedCategories = buildCategoriesFromProblems(updatedProblems)
                    val updatedPotd = state.potdProblem?.let { potd ->
                        updatedProblems.firstOrNull { it.id == potd.id } ?: potd
                    }
                    state.copy(
                        allProblems = updatedProblems,
                        categories = updatedCategories,
                        potdProblem = updatedPotd
                    )
                }
            }
        }
    }

    fun onIntent(intent: PracticeIntent) {
        when (intent) {
            PracticeIntent.LoadDataset -> loadDataset()
            is PracticeIntent.SelectCategory -> {
                _uiState.update { state ->
                    val nextTopics = buildTopicsForCategory(state.allProblems, intent.categoryId)
                    val keepTopic = nextTopics.any { it.id == state.selectedTopicId }
                    state.copy(
                        selectedCategoryId = intent.categoryId,
                        topics = nextTopics,
                        selectedTopicId = if (keepTopic) state.selectedTopicId else "all"
                    )
                }
            }
            is PracticeIntent.SelectTopic -> {
                _uiState.update { it.copy(selectedTopicId = intent.topicId) }
            }
            is PracticeIntent.SearchQueryChanged -> {
                _uiState.update { it.copy(searchQuery = intent.query) }
            }
            is PracticeIntent.SelectDifficulty -> {
                _uiState.update { it.copy(selectedDifficulty = intent.difficulty) }
            }
            is PracticeIntent.SelectStatus -> {
                _uiState.update { it.copy(selectedStatus = intent.status) }
            }
            is PracticeIntent.SelectSort -> {
                _uiState.update { it.copy(selectedSort = intent.sort) }
            }
            PracticeIntent.ClearFilters -> {
                _uiState.update { state ->
                    state.copy(
                        selectedCategoryId = MathCategoryId.ALL.id,
                        topics = buildTopicsForCategory(state.allProblems, MathCategoryId.ALL.id),
                        selectedTopicId = "all",
                        searchQuery = "",
                        selectedDifficulty = null,
                        selectedStatus = null,
                        selectedSort = PracticeSortOption.RECOMMENDED
                    )
                }
            }
            is PracticeIntent.SetMobileDailySheetVisible -> {
                _uiState.update { it.copy(showMobileDailySheet = intent.visible) }
            }
        }
    }

    private fun loadDataset() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            getPracticeDatasetUseCase().fold(
                onSuccess = { dataset ->
                    val statusMap = observeQuestionStatusesUseCase?.invoke()?.value.orEmpty()
                    val uiProblems = dataset.questions.map { q ->
                        val base = q.toUiProblem()
                        val overrideStatus = statusMap[q.id]?.toUiStatus()
                        if (overrideStatus != null) base.copy(status = overrideStatus) else base
                    }
                    val categories = buildCategoriesFromProblems(uiProblems)
                    val topics = buildTopicsForCategory(uiProblems, _uiState.value.selectedCategoryId)
                    val potd = uiProblems.firstOrNull { it.isPotd } ?: uiProblems.firstOrNull()

                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            errorMessage = null,
                            totalSkills = dataset.totalSkills,
                            allProblems = uiProblems,
                            categories = categories,
                            topics = topics,
                            potdProblem = potd
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Failed to load practice problems"
                        )
                    }
                }
            )
        }
    }

    private fun QuestionProgressStatus.toUiStatus(): ProblemStatus = when (this) {
        QuestionProgressStatus.SOLVED -> ProblemStatus.SOLVED
        QuestionProgressStatus.ATTEMPTED -> ProblemStatus.ATTEMPTED
        QuestionProgressStatus.TODO -> ProblemStatus.TODO
    }
}
