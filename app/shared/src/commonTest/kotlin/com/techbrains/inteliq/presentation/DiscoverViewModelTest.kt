package com.techbrains.inteliq.presentation

import com.techbrains.inteliq.presentation.discover.CatalogSortOption
import com.techbrains.inteliq.presentation.discover.DiscoverIntent
import com.techbrains.inteliq.presentation.discover.DiscoverViewModel
import com.techbrains.inteliq.presentation.discover.SheetSourceFilter
import com.techbrains.inteliq.presentation.discover.SheetSourceType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DiscoverViewModelTest {

    @Test
    fun filtersCoursesAndSheetsByCategoryAndSearch() {
        val viewModel = DiscoverViewModel()

        viewModel.onIntent(DiscoverIntent.SelectCategory("geometry"))
        val geoState = viewModel.uiState.value
        assertTrue(geoState.popularCourses.all { it.categoryId == "geometry" })
        assertTrue(geoState.allCatalogCourses.all { it.categoryId == "geometry" })
        assertTrue(geoState.popularSheets.all { it.categoryId == "geometry" })

        viewModel.onIntent(DiscoverIntent.SelectCategory("all"))
        viewModel.onIntent(DiscoverIntent.SearchQueryChanged("Olympiad"))
        val searchState = viewModel.uiState.value
        assertEquals(1, searchState.popularSheets.size)
        assertEquals("sheet_olympiad_warmups", searchState.popularSheets.first().id)

        viewModel.onIntent(DiscoverIntent.ClearFilters)
        assertFalse(viewModel.uiState.value.hasActiveFilters)
    }

    @Test
    fun filtersPopularSheetsByCuratedAndCommunity() {
        val viewModel = DiscoverViewModel()

        viewModel.onIntent(DiscoverIntent.SelectSheetSourceFilter(SheetSourceFilter.CURATED))
        val curated = viewModel.uiState.value.popularSheets
        assertTrue(curated.isNotEmpty())
        assertTrue(curated.all { it.sourceType == SheetSourceType.CURATED })

        viewModel.onIntent(DiscoverIntent.SelectSheetSourceFilter(SheetSourceFilter.COMMUNITY))
        val community = viewModel.uiState.value.popularSheets
        assertTrue(community.isNotEmpty())
        assertTrue(community.all { it.sourceType == SheetSourceType.COMMUNITY })
    }

    @Test
    fun togglesCourseEnrollmentAndUpdatesMySheets() {
        val viewModel = DiscoverViewModel()
        val initialEnrolledCount = viewModel.uiState.value.enrolledCourses.size

        viewModel.onIntent(DiscoverIntent.ToggleEnrollCourse("course_calc_intro"))
        assertEquals(initialEnrolledCount + 1, viewModel.uiState.value.enrolledCourses.size)
        assertTrue(viewModel.uiState.value.enrolledCourses.any { it.id == "course_calc_intro" })

        val initialMySheets = viewModel.uiState.value.mySheets.size
        viewModel.onIntent(DiscoverIntent.ToggleSaveSheet("sheet_olympiad_warmups"))
        assertEquals(initialMySheets + 1, viewModel.uiState.value.mySheets.size)

        viewModel.onIntent(DiscoverIntent.CreateMySheet("Midterm Prep", "algebra", "Linear & Quadratic drills"))
        assertEquals(initialMySheets + 2, viewModel.uiState.value.mySheets.size)
        assertEquals("Midterm Prep", viewModel.uiState.value.mySheets.first().title)
    }

    @Test
    fun sortsCatalogCourses() {
        val viewModel = DiscoverViewModel()
        viewModel.onIntent(DiscoverIntent.SelectCatalogSort(CatalogSortOption.SHORTEST))
        val hours = viewModel.uiState.value.allCatalogCourses.map { it.estimatedHours }
        assertEquals(hours.sorted(), hours)
    }
}
