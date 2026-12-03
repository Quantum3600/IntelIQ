package com.techbrains.inteliq.presentation.discover

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class DiscoverViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(DiscoverUiState())
    val uiState: StateFlow<DiscoverUiState> = _uiState.asStateFlow()

    private var customSheetCounter = 1

    fun onIntent(intent: DiscoverIntent) {
        when (intent) {
            is DiscoverIntent.SearchQueryChanged -> {
                _uiState.update { it.copy(searchQuery = intent.query) }
            }
            is DiscoverIntent.SelectCategory -> {
                _uiState.update { it.copy(selectedCategoryId = intent.categoryId) }
            }
            is DiscoverIntent.SelectSheetSourceFilter -> {
                _uiState.update { it.copy(sheetSourceFilter = intent.filter) }
            }
            is DiscoverIntent.SelectCatalogSort -> {
                _uiState.update { it.copy(catalogSort = intent.sort) }
            }
            is DiscoverIntent.ToggleEnrollCourse -> {
                _uiState.update { state ->
                    val updatedCourses = state.courses.map { course ->
                        if (course.id == intent.courseId) {
                            course.copy(isEnrolled = !course.isEnrolled)
                        } else {
                            course
                        }
                    }
                    val updatedDetail = state.selectedCourseDetail?.let { detail ->
                        updatedCourses.firstOrNull { it.id == detail.id } ?: detail
                    }
                    state.copy(
                        courses = updatedCourses,
                        selectedCourseDetail = updatedDetail
                    )
                }
            }
            is DiscoverIntent.ToggleSaveSheet -> {
                _uiState.update { state ->
                    val updatedSheets = state.sheets.map { sheet ->
                        if (sheet.id == intent.sheetId) {
                            sheet.copy(isSavedByMe = !sheet.isSavedByMe)
                        } else {
                            sheet
                        }
                    }
                    val updatedDetail = state.selectedSheetDetail?.let { detail ->
                        updatedSheets.firstOrNull { it.id == detail.id } ?: detail
                    }
                    state.copy(
                        sheets = updatedSheets,
                        selectedSheetDetail = updatedDetail
                    )
                }
            }
            is DiscoverIntent.CreateMySheet -> {
                val trimmedTitle = intent.title.trim()
                if (trimmedTitle.isEmpty()) return
                val categoryLabel = _uiState.value.categories
                    .firstOrNull { it.id == intent.categoryId }
                    ?.label
                    ?: "Algebra"
                val newSheet = DiscoverSheet(
                    id = "sheet_custom_${++customSheetCounter}",
                    title = trimmedTitle,
                    description = intent.description.trim().ifEmpty {
                        "Custom study sheet focused on $categoryLabel skills."
                    },
                    categoryId = if (intent.categoryId == "all") "algebra" else intent.categoryId,
                    categoryLabel = if (intent.categoryId == "all") "Algebra" else categoryLabel,
                    sourceType = SheetSourceType.COMMUNITY,
                    authorName = "You",
                    problemCount = 15,
                    solvedCount = 0,
                    savesLabel = "Private",
                    difficultySummary = "Easy · Medium",
                    isPopular = false,
                    isSavedByMe = true,
                    isCreatedByMe = true,
                    featuredQuestionId = "Q0001",
                    sampleSkills = listOf(categoryLabel)
                )
                _uiState.update { state ->
                    state.copy(
                        sheets = listOf(newSheet) + state.sheets,
                        showCreateSheetDialog = false
                    )
                }
            }
            is DiscoverIntent.OpenCourseDetail -> {
                _uiState.update { it.copy(selectedCourseDetail = intent.course) }
            }
            is DiscoverIntent.OpenSheetDetail -> {
                _uiState.update { it.copy(selectedSheetDetail = intent.sheet) }
            }
            is DiscoverIntent.SetCreateSheetDialogVisible -> {
                _uiState.update { it.copy(showCreateSheetDialog = intent.visible) }
            }
            is DiscoverIntent.RecordCourseQuizProgress -> {
                val delta = if (intent.correctCount > 0) 1 else 0
                _uiState.update { state ->
                    val updatedCourses = state.courses.map { course ->
                        if (course.id == intent.courseId) {
                            course.copy(
                                isEnrolled = true,
                                completedModules = (course.completedModules + delta).coerceAtMost(course.modulesCount)
                            )
                        } else {
                            course
                        }
                    }
                    val updatedSheets = state.sheets.map { sheet ->
                        if (sheet.id == intent.courseId) {
                            sheet.copy(
                                solvedCount = (sheet.solvedCount + intent.correctCount).coerceAtMost(sheet.problemCount)
                            )
                        } else {
                            sheet
                        }
                    }
                    state.copy(
                        courses = updatedCourses,
                        sheets = updatedSheets
                    )
                }
            }
            DiscoverIntent.ClearFilters -> {
                _uiState.update {
                    it.copy(
                        searchQuery = "",
                        selectedCategoryId = "all",
                        sheetSourceFilter = SheetSourceFilter.ALL,
                        catalogSort = CatalogSortOption.RECOMMENDED
                    )
                }
            }
        }
    }
}
