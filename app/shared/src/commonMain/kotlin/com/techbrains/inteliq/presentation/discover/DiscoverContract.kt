package com.techbrains.inteliq.presentation.discover

import androidx.compose.runtime.Immutable

@Immutable
data class DiscoverUiState(
    val searchQuery: String = "",
    val selectedCategoryId: String = "all",
    val sheetSourceFilter: SheetSourceFilter = SheetSourceFilter.ALL,
    val catalogSort: CatalogSortOption = CatalogSortOption.RECOMMENDED,
    val categories: List<DiscoverCategoryChip> = DiscoverSeedData.categories,
    val courses: List<DiscoverCourse> = DiscoverSeedData.courses,
    val sheets: List<DiscoverSheet> = DiscoverSeedData.sheets,
    val selectedCourseDetail: DiscoverCourse? = null,
    val selectedSheetDetail: DiscoverSheet? = null,
    val showCreateSheetDialog: Boolean = false
) {
    val hasActiveFilters: Boolean
        get() = searchQuery.isNotBlank() ||
            selectedCategoryId != "all" ||
            sheetSourceFilter != SheetSourceFilter.ALL ||
            catalogSort != CatalogSortOption.RECOMMENDED

    val popularCourses: List<DiscoverCourse>
        get() = courses
            .filter { it.isPopular }
            .filter { matchesCategoryAndSearch(it.categoryId, it.title, it.description, it.categoryLabel) }

    val allCatalogCourses: List<DiscoverCourse>
        get() {
            val filtered = courses.filter {
                matchesCategoryAndSearch(it.categoryId, it.title, it.description, it.categoryLabel)
            }
            return when (catalogSort) {
                CatalogSortOption.RECOMMENDED -> filtered
                CatalogSortOption.POPULAR -> filtered.sortedByDescending { it.enrolledCountNumeric }
                CatalogSortOption.BEGINNER_FIRST -> filtered.sortedBy { it.level.levelNumber }
                CatalogSortOption.SHORTEST -> filtered.sortedBy { it.estimatedHours }
            }
        }

    val popularSheets: List<DiscoverSheet>
        get() = sheets
            .filter { it.isPopular }
            .filter { sheet ->
                when (sheetSourceFilter) {
                    SheetSourceFilter.ALL -> true
                    SheetSourceFilter.CURATED -> sheet.sourceType == SheetSourceType.CURATED
                    SheetSourceFilter.COMMUNITY -> sheet.sourceType == SheetSourceType.COMMUNITY
                }
            }
            .filter { sheet ->
                matchesCategoryAndSearch(
                    categoryId = sheet.categoryId,
                    title = sheet.title,
                    description = sheet.description,
                    extra = "${sheet.categoryLabel} ${sheet.authorName} ${sheet.sampleSkills.joinToString(" ")}"
                )
            }

    val mySheets: List<DiscoverSheet>
        get() = sheets
            .filter { it.isSavedByMe || it.isCreatedByMe }
            .filter { sheet ->
                matchesCategoryAndSearch(
                    categoryId = sheet.categoryId,
                    title = sheet.title,
                    description = sheet.description,
                    extra = "${sheet.categoryLabel} ${sheet.authorName}"
                )
            }

    val enrolledCourses: List<DiscoverCourse>
        get() = courses.filter { it.isEnrolled }

    private fun matchesCategoryAndSearch(
        categoryId: String,
        title: String,
        description: String,
        extra: String = ""
    ): Boolean {
        val matchesCategory = selectedCategoryId == "all" || categoryId == selectedCategoryId
        val q = searchQuery.trim()
        val matchesQuery = q.isEmpty() ||
            title.contains(q, ignoreCase = true) ||
            description.contains(q, ignoreCase = true) ||
            extra.contains(q, ignoreCase = true)
        return matchesCategory && matchesQuery
    }
}

sealed interface DiscoverIntent {
    data class SearchQueryChanged(val query: String) : DiscoverIntent
    data class SelectCategory(val categoryId: String) : DiscoverIntent
    data class SelectSheetSourceFilter(val filter: SheetSourceFilter) : DiscoverIntent
    data class SelectCatalogSort(val sort: CatalogSortOption) : DiscoverIntent
    data class ToggleEnrollCourse(val courseId: String) : DiscoverIntent
    data class ToggleSaveSheet(val sheetId: String) : DiscoverIntent
    data class CreateMySheet(
        val title: String,
        val categoryId: String,
        val description: String
    ) : DiscoverIntent
    data class OpenCourseDetail(val course: DiscoverCourse?) : DiscoverIntent
    data class OpenSheetDetail(val sheet: DiscoverSheet?) : DiscoverIntent
    data class SetCreateSheetDialogVisible(val visible: Boolean) : DiscoverIntent
    data class RecordCourseQuizProgress(
        val courseId: String,
        val correctCount: Int
    ) : DiscoverIntent
    data object ClearFilters : DiscoverIntent
}
