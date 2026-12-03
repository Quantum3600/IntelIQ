package com.techbrains.inteliq.presentation.learn

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class LearnViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LearnUiState())
    val uiState: StateFlow<LearnUiState> = _uiState.asStateFlow()

    fun onIntent(intent: LearnIntent) {
        when (intent) {
            is LearnIntent.SelectCourse -> {
                _uiState.update { state ->
                    val nextTrack = state.tracks.firstOrNull { it.courseId == intent.courseId }
                        ?: return@update state
                    state.copy(
                        selectedCourseId = nextTrack.courseId,
                        selectedModuleId = nextTrack.currentActiveModule?.id,
                        pdfExportedBannerVisible = false
                    )
                }
            }

            is LearnIntent.SelectModule -> {
                _uiState.update { state ->
                    state.copy(
                        selectedModuleId = intent.moduleId,
                        showMobileModuleModal = if (intent.openMobileModalIfCompact) true else state.showMobileModuleModal
                    )
                }
            }

            is LearnIntent.SetMobileModuleModalVisible -> {
                _uiState.update { it.copy(showMobileModuleModal = intent.visible) }
            }

            is LearnIntent.OpenGuidebookModal -> {
                _uiState.update {
                    it.copy(
                        showGuidebookModal = true,
                        guidebookInitialTab = intent.tab,
                        pdfExportedBannerVisible = false
                    )
                }
            }

            LearnIntent.CloseGuidebookModal -> {
                _uiState.update { it.copy(showGuidebookModal = false) }
            }

            LearnIntent.ExportGuidebookPdf -> {
                _uiState.update { it.copy(pdfExportedBannerVisible = true) }
            }

            is LearnIntent.RecordQuizOutcome -> {
                if (intent.correctCount <= 0 && intent.xpEarned <= 0) return
                _uiState.update { state ->
                    val updatedTracks = state.tracks.map { track ->
                        if (track.courseId != intent.courseId) {
                            track
                        } else {
                            advanceTrackProgress(
                                track = track,
                                targetModuleId = intent.moduleId,
                                correctCount = intent.correctCount
                            )
                        }
                    }

                    val updatedStreak = state.streakAndXp.copy(
                        totalXp = state.streakAndXp.totalXp + intent.xpEarned.coerceAtLeast(10),
                        dailyXpEarned = (state.streakAndXp.dailyXpEarned + intent.xpEarned.coerceAtLeast(10))
                            .coerceAtMost(state.streakAndXp.dailyXpGoal + 200)
                    )

                    val refreshedTrack = updatedTracks.firstOrNull { it.courseId == state.selectedCourseId }
                    state.copy(
                        tracks = updatedTracks,
                        streakAndXp = updatedStreak,
                        selectedModuleId = refreshedTrack?.currentActiveModule?.id ?: state.selectedModuleId
                    )
                }
            }
        }
    }

    private fun advanceTrackProgress(
        track: LearnCourseTrack,
        targetModuleId: String?,
        correctCount: Int
    ): LearnCourseTrack {
        val allModules = track.allModules
        val targetId = targetModuleId
            ?: track.currentActiveModule?.id
            ?: return track
        val targetIdx = allModules.indexOfFirst { it.id == targetId }
        if (targetIdx == -1) return track

        val nextIdx = targetIdx + 1
        val nextModuleId = allModules.getOrNull(nextIdx)?.id

        val updatedChapters = track.chapters.map { chapter ->
            val updatedModules = chapter.modules.map { node ->
                when (node.id) {
                    targetId -> {
                        val boostedMastery = (node.masteryScore + 0.16f).coerceAtMost(0.96f)
                        val earnedStars = if (correctCount >= 4) 3 else 2
                        node.copy(
                            status = if (boostedMastery >= 0.85f) LearnModuleStatus.MASTERED else LearnModuleStatus.SOLVED,
                            masteryScore = boostedMastery,
                            stars = maxOf(node.stars, earnedStars)
                        )
                    }
                    nextModuleId -> {
                        if (node.status == LearnModuleStatus.LOCKED || node.status == LearnModuleStatus.AVAILABLE) {
                            node.copy(status = LearnModuleStatus.CURRENT)
                        } else {
                            node
                        }
                    }
                    else -> node
                }
            }
            chapter.copy(modules = updatedModules)
        }

        val updatedCharts = track.skillCharts.mapIndexed { idx, chart ->
            if (idx == 0 || chart.masteryScore < 0.75f) {
                val boost = (correctCount * 0.015f).coerceAtMost(0.08f)
                chart.copy(
                    masteryScore = (chart.masteryScore + boost).coerceAtMost(0.97f),
                    weeklyDeltaPercent = chart.weeklyDeltaPercent + 2,
                    attemptsCount = chart.attemptsCount + correctCount
                )
            } else chart
        }

        val nextAvg = updatedCharts.map { it.masteryScore }.average().toFloat().coerceIn(0f, 1f)
        return track.copy(
            chapters = updatedChapters,
            skillCharts = updatedCharts,
            masteryTrendHistory = (track.masteryTrendHistory.takeLast(6) + nextAvg)
        )
    }
}
