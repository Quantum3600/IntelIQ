package com.techbrains.inteliq.presentation

import com.techbrains.inteliq.presentation.home.DailyQuestAction
import com.techbrains.inteliq.presentation.home.HomeSeedData
import com.techbrains.inteliq.presentation.learn.GuidebookTab
import com.techbrains.inteliq.presentation.learn.LearnIntent
import com.techbrains.inteliq.presentation.learn.LearnModuleStatus
import com.techbrains.inteliq.presentation.learn.LearnViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class LearnViewModelTest {

    @Test
    fun initialStateHasActiveTrackAndCurrentModule() {
        val viewModel = LearnViewModel()
        val state = viewModel.uiState.value

        assertTrue(state.tracks.isNotEmpty())
        assertEquals("course_alg_foundations", state.activeTrack.courseId)
        assertNotNull(state.selectedModule)
        assertEquals(LearnModuleStatus.CURRENT, state.selectedModule?.status)
    }

    @Test
    fun switchingCoursesUpdatesSelectedCourseAndActiveModule() {
        val viewModel = LearnViewModel()

        viewModel.onIntent(LearnIntent.SelectCourse("course_prob_stats"))
        val state = viewModel.uiState.value

        assertEquals("course_prob_stats", state.selectedCourseId)
        assertEquals("course_prob_stats", state.activeTrack.courseId)
        assertEquals(state.activeTrack.currentActiveModule?.id, state.selectedModuleId)
        assertFalse(state.pdfExportedBannerVisible)
    }

    @Test
    fun selectingModuleUpdatesSelectionAndCompactModalFlag() {
        val viewModel = LearnViewModel()
        val firstNode = viewModel.uiState.value.activeTrack.allModules.first()

        viewModel.onIntent(
            LearnIntent.SelectModule(
                moduleId = firstNode.id,
                openMobileModalIfCompact = true
            )
        )
        assertEquals(firstNode.id, viewModel.uiState.value.selectedModuleId)
        assertTrue(viewModel.uiState.value.showMobileModuleModal)

        viewModel.onIntent(LearnIntent.SetMobileModuleModalVisible(false))
        assertFalse(viewModel.uiState.value.showMobileModuleModal)
    }

    @Test
    fun guidebookModalOpensSwitchesTabsAndExportsPdf() {
        val viewModel = LearnViewModel()

        viewModel.onIntent(LearnIntent.OpenGuidebookModal(GuidebookTab.CHARTS))
        assertTrue(viewModel.uiState.value.showGuidebookModal)
        assertEquals(GuidebookTab.CHARTS, viewModel.uiState.value.guidebookInitialTab)
        assertFalse(viewModel.uiState.value.pdfExportedBannerVisible)

        viewModel.onIntent(LearnIntent.ExportGuidebookPdf)
        assertTrue(viewModel.uiState.value.pdfExportedBannerVisible)

        viewModel.onIntent(LearnIntent.CloseGuidebookModal)
        assertFalse(viewModel.uiState.value.showGuidebookModal)
    }

    @Test
    fun recordingQuizOutcomeAdvancesModuleUnlockAndAwardsXp() {
        val viewModel = LearnViewModel()
        val initialState = viewModel.uiState.value
        val activeCourseId = initialState.activeTrack.courseId
        val activeModule = requireNotNull(initialState.activeTrack.currentActiveModule)
        val initialIdx = initialState.activeTrack.allModules.indexOfFirst { it.id == activeModule.id }
        val expectedNextModule = initialState.activeTrack.allModules[initialIdx + 1]
        val initialXp = initialState.streakAndXp.totalXp
        val initialTrendSize = initialState.activeTrack.masteryTrendHistory.size

        viewModel.onIntent(
            LearnIntent.RecordQuizOutcome(
                courseId = activeCourseId,
                moduleId = activeModule.id,
                correctCount = 4,
                xpEarned = 80
            )
        )

        val updatedState = viewModel.uiState.value
        val updatedActive = updatedState.activeTrack.allModules.first { it.id == activeModule.id }
        val updatedNext = updatedState.activeTrack.allModules.first { it.id == expectedNextModule.id }

        assertTrue(
            updatedActive.status == LearnModuleStatus.SOLVED ||
                updatedActive.status == LearnModuleStatus.MASTERED
        )
        assertTrue(updatedActive.masteryScore > activeModule.masteryScore)
        assertEquals(3, updatedActive.stars)
        assertEquals(LearnModuleStatus.CURRENT, updatedNext.status)
        assertEquals(updatedNext.id, updatedState.selectedModuleId)
        assertEquals(initialXp + 80, updatedState.streakAndXp.totalXp)
        assertTrue(updatedState.activeTrack.masteryTrendHistory.size >= initialTrendSize)
    }

    @Test
    fun homeDailyQuestsReflectLiveProgress() {
        val incompleteQuests = HomeSeedData.buildDailyQuests(
            isPotdSolved = false,
            solvedPracticeCount = 2,
            completedModulesToday = 0
        )
        assertEquals(3, incompleteQuests.size)
        assertFalse(incompleteQuests.first { it.action == DailyQuestAction.OPEN_POTD }.isCompleted)
        assertEquals(2, incompleteQuests.first { it.action == DailyQuestAction.OPEN_PRACTICE }.currentProgress)
        assertFalse(incompleteQuests.first { it.action == DailyQuestAction.OPEN_PRACTICE }.isCompleted)

        val completedQuests = HomeSeedData.buildDailyQuests(
            isPotdSolved = true,
            solvedPracticeCount = 5,
            completedModulesToday = 2
        )
        assertTrue(completedQuests.all { it.isCompleted })
        assertEquals(3, completedQuests.first { it.action == DailyQuestAction.OPEN_PRACTICE }.currentProgress)
    }
}
