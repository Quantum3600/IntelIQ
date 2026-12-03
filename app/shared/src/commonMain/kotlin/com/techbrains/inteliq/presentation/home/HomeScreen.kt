package com.techbrains.inteliq.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.techbrains.inteliq.domain.model.LocalAttemptRecord
import com.techbrains.inteliq.presentation.discover.DiscoverCourse
import com.techbrains.inteliq.presentation.discover.DiscoverSeedData
import com.techbrains.inteliq.presentation.home.components.HomeCurrentCoursePathCard
import com.techbrains.inteliq.presentation.home.components.HomeDailyQuestsCard
import com.techbrains.inteliq.presentation.home.components.HomeGreetingBanner
import com.techbrains.inteliq.presentation.home.components.HomePopularCoursesSection
import com.techbrains.inteliq.presentation.home.components.HomePotdCard
import com.techbrains.inteliq.presentation.home.components.HomeQuickModesAndActivityRow
import com.techbrains.inteliq.presentation.home.components.HomeSmartMasteryFocusCard
import com.techbrains.inteliq.presentation.home.components.HomeWeekStreakLeaderboardCard
import com.techbrains.inteliq.presentation.learn.LearnCourseTrack
import com.techbrains.inteliq.presentation.learn.LearnSeedData
import com.techbrains.inteliq.presentation.navigation.LocalBottomNavBarPadding
import com.techbrains.inteliq.presentation.navigation.LocalIsCompact
import com.techbrains.inteliq.presentation.navigation.LocalSideNavBarPadding
import com.techbrains.inteliq.presentation.navigation.LocalTopBarBlurState
import com.techbrains.inteliq.presentation.navigation.LocalTopBarPadding
import com.techbrains.inteliq.presentation.practice.PracticePreviewData
import com.techbrains.inteliq.presentation.practice.PracticeProblem
import com.techbrains.inteliq.presentation.practice.ProblemStatus
import com.techbrains.inteliq.presentation.practice.StreakAndXpSummary
import com.techbrains.inteliq.presentation.theme.StardustTopGradientBackdrop
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    userName: String = "Student",
    seedColor: Color = MaterialTheme.colorScheme.primary,
    streakAndXp: StreakAndXpSummary = StreakAndXpSummary(),
    activeTrack: LearnCourseTrack = LearnSeedData.tracks.first(),
    allTracks: List<LearnCourseTrack> = LearnSeedData.tracks,
    potdProblem: PracticeProblem? = PracticePreviewData.problems.firstOrNull { it.isPotd }
        ?: PracticePreviewData.problems.firstOrNull(),
    popularCourses: List<DiscoverCourse> = DiscoverSeedData.courses.filter { it.isPopular },
    solvedPracticeCount: Int = 2,
    attemptHistory: List<LocalAttemptRecord> = emptyList(),
    onStartPractice: () -> Unit = {},
    onOpenQuestion: (String) -> Unit = {},
    onOpenLearningMaterial: (courseId: String, moduleId: String) -> Unit = { _, _ -> },
    onOpenCourseQuiz: (courseId: String, courseTitle: String, categoryId: String, featuredQuestionId: String) -> Unit = { _, _, _, _ -> },
    onNavigateToLearn: () -> Unit = {},
    onNavigateToDiscover: () -> Unit = {},
    onNavigateToPractice: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    val sideNavPadding = LocalSideNavBarPadding.current
    val bottomNavPadding = LocalBottomNavBarPadding.current
    val topBarPadding = LocalTopBarPadding.current
    val topBarBlurState = LocalTopBarBlurState.current
    val isCompact = LocalIsCompact.current
    val scrollState = rememberScrollState()
    val welcomeHazeState = rememberHazeState()
    val density = LocalDensity.current
    val blurThresholdPx = with(density) { 24.dp.toPx() }
    val headerBlurProgressState = remember(blurThresholdPx) {
        derivedStateOf {
            (scrollState.value / blurThresholdPx).coerceIn(0f, 1f)
        }
    }

    DisposableEffect(topBarBlurState, headerBlurProgressState) {
        topBarBlurState?.progressState = headerBlurProgressState
        onDispose {
            if (topBarBlurState?.progressState === headerBlurProgressState) {
                topBarBlurState.progressState = null
            }
        }
    }

    val activeModule = activeTrack.currentActiveModule ?: activeTrack.allModules.firstOrNull()

    val quests = remember(potdProblem?.status, solvedPracticeCount, activeTrack.completedModulesCount) {
        HomeSeedData.buildDailyQuests(
            isPotdSolved = potdProblem?.status == ProblemStatus.SOLVED,
            solvedPracticeCount = solvedPracticeCount,
            completedModulesToday = if (activeTrack.completedModulesCount > 5) 1 else 0
        )
    }

    val weakSkills = remember(allTracks) {
        allTracks
            .flatMap { track ->
                track.skillCharts.map { chart ->
                    val matchingNode = track.allModules.firstOrNull {
                        it.skillName.equals(chart.skillName, ignoreCase = true)
                    }
                    HomeWeakSkillFocus(
                        skillName = chart.skillName,
                        courseShortLabel = track.shortLabel,
                        masteryScore = chart.masteryScore,
                        weeklyDeltaPercent = chart.weeklyDeltaPercent,
                        questionId = matchingNode?.featuredQuestionId ?: "Q0624"
                    )
                }
            }
            .sortedBy { it.masteryScore }
            .take(3)
    }

    val continueJourneyAction: () -> Unit = {
        if (activeModule != null) {
            onOpenLearningMaterial(activeTrack.courseId, activeModule.id)
        } else {
            onStartPractice()
        }
    }

    val handleQuestClick: (HomeDailyQuest) -> Unit = { quest ->
        when (quest.action) {
            DailyQuestAction.OPEN_POTD -> {
                if (potdProblem != null) onOpenQuestion(potdProblem.id) else onNavigateToPractice()
            }
            DailyQuestAction.OPEN_LEARN_MODULE -> continueJourneyAction()
            DailyQuestAction.OPEN_PRACTICE -> onNavigateToPractice()
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        val availableWidth = maxWidth - sideNavPadding
        val showTwoColumn = !isCompact && availableWidth >= 820.dp
        val horizontalInset = if (isCompact) 16.dp else 24.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // Top Section: Profile-style animated StardustMesh + vertical fade mask extending behind top bar & side nav
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .hazeSource(welcomeHazeState)
                ) {
                    StardustTopGradientBackdrop(
                        seedColor = seedColor,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (!isCompact) Modifier.statusBarsPadding() else Modifier)
                        .padding(
                            start = sideNavPadding + horizontalInset,
                            top = if (isCompact) topBarPadding + 14.dp else 36.dp,
                            end = horizontalInset,
                            bottom = 22.dp
                        )
                ) {
                    HomeGreetingBanner(
                        userName = userName,
                        streakAndXp = streakAndXp,
                        activeCourseTitle = activeTrack.title,
                        activeModuleTitle = activeModule?.title,
                        trackProgress = activeTrack.progress,
                        hazeState = welcomeHazeState,
                        onContinueJourney = continueJourneyAction
                    )
                }
            }

            // Remaining Home Feed
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = sideNavPadding + horizontalInset,
                        end = horizontalInset,
                        bottom = 28.dp + bottomNavPadding
                    ),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                if (showTwoColumn) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Main Column (~62%)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            HomeCurrentCoursePathCard(
                                track = activeTrack,
                                onContinueModule = { node ->
                                    onOpenLearningMaterial(activeTrack.courseId, node.id)
                                },
                                onOpenFullRoadmap = onNavigateToLearn
                            )

                            if (potdProblem != null) {
                                HomePotdCard(
                                    problem = potdProblem,
                                    onSolveClick = { onOpenQuestion(potdProblem.id) },
                                    onOpenPracticeTab = onNavigateToPractice
                                )
                            }

                            HomeSmartMasteryFocusCard(
                                weakSkills = weakSkills,
                                onTrainSkill = { focus -> onOpenQuestion(focus.questionId) }
                            )

                            HomePopularCoursesSection(
                                courses = popularCourses,
                                onCourseClick = { course ->
                                    val matchingTrack = allTracks.firstOrNull { it.courseId == course.id }
                                    val targetModule = matchingTrack?.currentActiveModule
                                    if (matchingTrack != null && targetModule != null) {
                                        onOpenLearningMaterial(matchingTrack.courseId, targetModule.id)
                                    } else {
                                        onOpenCourseQuiz(
                                            course.id,
                                            course.title,
                                            course.categoryId,
                                            course.featuredQuestionId
                                        )
                                    }
                                },
                                onExploreAllClick = onNavigateToDiscover
                            )

                            HomeQuickModesAndActivityRow(
                                latestAttempt = attemptHistory.firstOrNull(),
                                onOpenPractice = onNavigateToPractice,
                                onReviewAttempt = onOpenQuestion
                            )
                        }

                        // Side Rail Column (~38%)
                        Column(
                            modifier = Modifier.width(340.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            HomeDailyQuestsCard(
                                quests = quests,
                                onQuestClick = handleQuestClick
                            )

                            HomeWeekStreakLeaderboardCard(
                                userName = userName,
                                streakAndXp = streakAndXp,
                                onOpenProfile = onNavigateToProfile
                            )
                        }
                    }
                } else {
                    HomeCurrentCoursePathCard(
                        track = activeTrack,
                        onContinueModule = { node ->
                            onOpenLearningMaterial(activeTrack.courseId, node.id)
                        },
                        onOpenFullRoadmap = onNavigateToLearn
                    )

                    if (potdProblem != null) {
                        HomePotdCard(
                            problem = potdProblem,
                            onSolveClick = { onOpenQuestion(potdProblem.id) },
                            onOpenPracticeTab = onNavigateToPractice
                        )
                    }

                    HomeDailyQuestsCard(
                        quests = quests,
                        onQuestClick = handleQuestClick
                    )

                    HomeSmartMasteryFocusCard(
                        weakSkills = weakSkills,
                        onTrainSkill = { focus -> onOpenQuestion(focus.questionId) }
                    )

                    HomePopularCoursesSection(
                        courses = popularCourses,
                        onCourseClick = { course ->
                            val matchingTrack = allTracks.firstOrNull { it.courseId == course.id }
                            val targetModule = matchingTrack?.currentActiveModule
                            if (matchingTrack != null && targetModule != null) {
                                onOpenLearningMaterial(matchingTrack.courseId, targetModule.id)
                            } else {
                                onOpenCourseQuiz(
                                    course.id,
                                    course.title,
                                    course.categoryId,
                                    course.featuredQuestionId
                                )
                            }
                        },
                        onExploreAllClick = onNavigateToDiscover
                    )

                    HomeWeekStreakLeaderboardCard(
                        userName = userName,
                        streakAndXp = streakAndXp,
                        onOpenProfile = onNavigateToProfile
                    )

                    HomeQuickModesAndActivityRow(
                        latestAttempt = attemptHistory.firstOrNull(),
                        onOpenPractice = onNavigateToPractice,
                        onReviewAttempt = onOpenQuestion
                    )
                }
            }
        }
    }
}
