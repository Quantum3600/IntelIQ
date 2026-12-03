package com.techbrains.inteliq.presentation.learn

import androidx.compose.runtime.Immutable
import com.techbrains.inteliq.presentation.practice.StreakAndXpSummary

@Immutable
data class LearnUiState(
    val tracks: List<LearnCourseTrack> = LearnSeedData.tracks,
    val selectedCourseId: String = LearnSeedData.tracks.first().courseId,
    val selectedModuleId: String? = LearnSeedData.tracks.first().currentActiveModule?.id,
    val streakAndXp: StreakAndXpSummary = StreakAndXpSummary(),
    val showMobileModuleModal: Boolean = false,
    val showGuidebookModal: Boolean = false,
    val guidebookInitialTab: GuidebookTab = GuidebookTab.PDF,
    val pdfExportedBannerVisible: Boolean = false
) {
    val activeTrack: LearnCourseTrack
        get() = tracks.firstOrNull { it.courseId == selectedCourseId } ?: tracks.first()

    val selectedModule: LearnModuleNode?
        get() {
            val track = activeTrack
            return track.allModules.firstOrNull { it.id == selectedModuleId }
                ?: track.currentActiveModule
        }

    fun findTrackAndModule(courseId: String, moduleId: String): Pair<LearnCourseTrack, LearnModuleNode?> {
        val track = tracks.firstOrNull { it.courseId == courseId } ?: activeTrack
        val module = track.allModules.firstOrNull { it.id == moduleId } ?: track.currentActiveModule
        return track to module
    }
}

sealed interface LearnIntent {
    data class SelectCourse(val courseId: String) : LearnIntent
    data class SelectModule(val moduleId: String, val openMobileModalIfCompact: Boolean = false) : LearnIntent
    data class SetMobileModuleModalVisible(val visible: Boolean) : LearnIntent
    data class OpenGuidebookModal(val tab: GuidebookTab) : LearnIntent
    data object CloseGuidebookModal : LearnIntent
    data object ExportGuidebookPdf : LearnIntent
    data class RecordQuizOutcome(
        val courseId: String,
        val moduleId: String? = null,
        val correctCount: Int,
        val xpEarned: Int
    ) : LearnIntent
}
