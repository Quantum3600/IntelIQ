package com.techbrains.inteliq.presentation.practice

import androidx.compose.runtime.Immutable
import com.techbrains.inteliq.domain.model.MathCategoryId

@Immutable
data class PracticeUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val totalSkills: Int = 0,
    val allProblems: List<PracticeProblem> = emptyList(),
    val categories: List<PracticeCategory> = emptyList(),
    val topics: List<PracticeTopic> = emptyList(),
    val potdProblem: PracticeProblem? = null,
    val streakAndXp: StreakAndXpSummary = StreakAndXpSummary(),
    val completedCalendarDays: Set<Int> = setOf(1, 2),
    val selectedCategoryId: String = MathCategoryId.ALL.id,
    val selectedTopicId: String = "all",
    val searchQuery: String = "",
    val selectedDifficulty: PracticeDifficulty? = null,
    val selectedStatus: ProblemStatus? = null,
    val selectedSort: PracticeSortOption = PracticeSortOption.RECOMMENDED,
    val showMobileDailySheet: Boolean = false
) {
    val hasActiveFilters: Boolean
        get() = selectedCategoryId != MathCategoryId.ALL.id ||
            selectedTopicId != "all" ||
            searchQuery.isNotBlank() ||
            selectedDifficulty != null ||
            selectedStatus != null ||
            selectedSort != PracticeSortOption.RECOMMENDED

    val filteredProblems: List<PracticeProblem>
        get() {
            val q = searchQuery.trim()
            val filtered = allProblems.filter { problem ->
                val matchesCategory = selectedCategoryId == MathCategoryId.ALL.id ||
                    problem.categoryId == selectedCategoryId
                val matchesTopic = selectedTopicId == "all" ||
                    problem.topics.any { it.equals(selectedTopicId, ignoreCase = true) }
                val matchesDifficulty = selectedDifficulty == null ||
                    problem.difficulty == selectedDifficulty
                val matchesStatus = selectedStatus == null ||
                    problem.status == selectedStatus
                val matchesSearch = q.isEmpty() ||
                    problem.title.contains(q, ignoreCase = true) ||
                    problem.id.contains(q, ignoreCase = true) ||
                    problem.number.toString().contains(q) ||
                    problem.topics.any { it.contains(q, ignoreCase = true) }

                matchesCategory && matchesTopic && matchesDifficulty && matchesStatus && matchesSearch
            }

            return when (selectedSort) {
                PracticeSortOption.RECOMMENDED -> filtered
                PracticeSortOption.DIFFICULTY_ASC -> filtered.sortedBy { it.difficultyScore }
                PracticeSortOption.DIFFICULTY_DESC -> filtered.sortedByDescending { it.difficultyScore }
                PracticeSortOption.XP_DESC -> filtered.sortedByDescending { it.xpReward }
            }
        }
}

sealed interface PracticeIntent {
    data object LoadDataset : PracticeIntent
    data class SelectCategory(val categoryId: String) : PracticeIntent
    data class SelectTopic(val topicId: String) : PracticeIntent
    data class SearchQueryChanged(val query: String) : PracticeIntent
    data class SelectDifficulty(val difficulty: PracticeDifficulty?) : PracticeIntent
    data class SelectStatus(val status: ProblemStatus?) : PracticeIntent
    data class SelectSort(val sort: PracticeSortOption) : PracticeIntent
    data object ClearFilters : PracticeIntent
    data class SetMobileDailySheetVisible(val visible: Boolean) : PracticeIntent
}
