package com.techbrains.inteliq.presentation.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kyant.capsule.ContinuousRoundedRectangle
import com.techbrains.inteliq.presentation.learn.components.LearnCourseHeroCard
import com.techbrains.inteliq.presentation.learn.components.LearnCourseSwitcherRow
import com.techbrains.inteliq.presentation.learn.components.LearnGuidebookModal
import com.techbrains.inteliq.presentation.learn.components.LearnMobileStickyModuleBar
import com.techbrains.inteliq.presentation.learn.components.LearnRoadCanvasSection
import com.techbrains.inteliq.presentation.learn.components.LearnSidebarPanel
import com.techbrains.inteliq.presentation.navigation.LocalBottomNavBarPadding
import com.techbrains.inteliq.presentation.navigation.LocalIsCompact
import com.techbrains.inteliq.presentation.navigation.LocalSideNavBarPadding
import com.techbrains.inteliq.presentation.navigation.LocalTopBarBlurState
import com.techbrains.inteliq.presentation.navigation.LocalTopBarPadding

@Composable
fun LearnScreen(
    viewModel: LearnViewModel = remember { LearnViewModel() },
    onOpenLearningMaterial: (courseId: String, moduleId: String) -> Unit = { _, _ -> },
    onOpenCourseQuiz: (courseId: String, courseTitle: String, categoryId: String, featuredQuestionId: String) -> Unit = { _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    LearnScreenContent(
        state = state,
        onIntent = viewModel::onIntent,
        onOpenLearningMaterial = onOpenLearningMaterial,
        onOpenCourseQuiz = onOpenCourseQuiz,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnScreenContent(
    state: LearnUiState,
    onIntent: (LearnIntent) -> Unit,
    onOpenLearningMaterial: (courseId: String, moduleId: String) -> Unit = { _, _ -> },
    onOpenCourseQuiz: (courseId: String, courseTitle: String, categoryId: String, featuredQuestionId: String) -> Unit = { _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val sideNavPadding = LocalSideNavBarPadding.current
    val bottomNavPadding = LocalBottomNavBarPadding.current
    val topBarPadding = LocalTopBarPadding.current
    val isCompact = LocalIsCompact.current

    val activeTrack = state.activeTrack
    val selectedModule = state.selectedModule

    val openModuleMaterial: (LearnModuleNode) -> Unit = { module ->
        onOpenLearningMaterial(activeTrack.courseId, module.id)
    }
    val openModuleQuiz: (LearnModuleNode) -> Unit = { module ->
        onOpenCourseQuiz(
            activeTrack.courseId,
            "${activeTrack.shortLabel}: ${module.shortTitle}",
            activeTrack.categoryId,
            module.featuredQuestionId
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        val availableWidth = maxWidth - sideNavPadding
        val showSidePanel = !isCompact && availableWidth >= 740.dp

        if (showSidePanel) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = sideNavPadding + 24.dp,
                        top = 36.dp,
                        end = 24.dp
                    ),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                LearnMainRoadColumn(
                    state = state,
                    activeTrack = activeTrack,
                    selectedModule = selectedModule,
                    onIntent = onIntent,
                    onResumeClick = {
                        val target = activeTrack.currentActiveModule ?: selectedModule
                        if (target != null) openModuleMaterial(target)
                    },
                    onNodeClick = { node ->
                        onIntent(LearnIntent.SelectModule(node.id, openMobileModalIfCompact = false))
                    },
                    contentPadding = PaddingValues(bottom = 24.dp + bottomNavPadding),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )

                LearnSidebarPanel(
                    streakAndXp = state.streakAndXp,
                    track = activeTrack,
                    module = selectedModule,
                    onStartModule = openModuleMaterial,
                    onJumpToQuiz = openModuleQuiz,
                    modifier = Modifier
                        .width(332.dp)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 24.dp + bottomNavPadding)
                )
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                LearnMainRoadColumn(
                    state = state,
                    activeTrack = activeTrack,
                    selectedModule = selectedModule,
                    onIntent = onIntent,
                    onResumeClick = {
                        val target = activeTrack.currentActiveModule ?: selectedModule
                        if (target != null) openModuleMaterial(target)
                    },
                    onNodeClick = { node ->
                        onIntent(LearnIntent.SelectModule(node.id, openMobileModalIfCompact = true))
                    },
                    contentPadding = PaddingValues(
                        start = sideNavPadding + 16.dp,
                        top = if (isCompact) topBarPadding + 14.dp else 36.dp,
                        end = 16.dp,
                        bottom = 104.dp + bottomNavPadding
                    ),
                    modifier = Modifier.fillMaxSize()
                )

                if (selectedModule != null) {
                    LearnMobileStickyModuleBar(
                        streakDays = state.streakAndXp.streakDays,
                        totalXp = state.streakAndXp.totalXp,
                        module = selectedModule,
                        onOpenModal = { onIntent(LearnIntent.SetMobileModuleModalVisible(true)) },
                        onQuickStart = { openModuleMaterial(selectedModule) },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(
                                start = sideNavPadding + 16.dp,
                                end = 16.dp,
                                bottom = 14.dp + bottomNavPadding
                            )
                    )
                }
            }
        }
    }

    // Mobile / Narrow Sidebar Modal (Streak & XP + Current Module Description + Start Button)
    if (state.showMobileModuleModal && selectedModule != null) {
        val onDismiss = { onIntent(LearnIntent.SetMobileModuleModalVisible(false)) }
        val modalContent: @Composable () -> Unit = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Module Overview & Stats",
                            style = MaterialTheme.typography.titleLarge,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                    }

                    if (!isCompact) {
                        Surface(
                            onClick = onDismiss,
                            shape = CircleShape,
                            color = colors.surfaceContainerHigh,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close",
                                    tint = colors.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                LearnSidebarPanel(
                    streakAndXp = state.streakAndXp,
                    track = activeTrack,
                    module = selectedModule,
                    onStartModule = { node ->
                        onDismiss()
                        openModuleMaterial(node)
                    },
                    onJumpToQuiz = { node ->
                        onDismiss()
                        openModuleQuiz(node)
                    }
                )
            }
        }

        if (isCompact) {
            val sheetState = rememberBottomSheetState(initialValue = SheetValue.Expanded)
            ModalBottomSheet(
                onDismissRequest = onDismiss,
                sheetState = sheetState,
                containerColor = colors.surface
            ) {
                modalContent()
            }
        } else {
            Dialog(
                onDismissRequest = onDismiss,
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Surface(
                    modifier = Modifier
                        .padding(24.dp)
                        .widthIn(max = 460.dp)
                        .fillMaxWidth()
                        .heightIn(max = 700.dp),
                    shape = ContinuousRoundedRectangle(28.dp),
                    color = colors.surface,
                    tonalElevation = 6.dp,
                    shadowElevation = 18.dp
                ) {
                    Box(modifier = Modifier.padding(top = 20.dp)) {
                        modalContent()
                    }
                }
            }
        }
    }

    // Guidebook PDF & Mastery Charts Modal
    if (state.showGuidebookModal) {
        LearnGuidebookModal(
            track = activeTrack,
            initialTab = state.guidebookInitialTab,
            pdfExported = state.pdfExportedBannerVisible,
            onExportPdf = { onIntent(LearnIntent.ExportGuidebookPdf) },
            onDismiss = { onIntent(LearnIntent.CloseGuidebookModal) }
        )
    }
}

@Composable
private fun LearnMainRoadColumn(
    state: LearnUiState,
    activeTrack: LearnCourseTrack,
    selectedModule: LearnModuleNode?,
    onIntent: (LearnIntent) -> Unit,
    onResumeClick: () -> Unit,
    onNodeClick: (LearnModuleNode) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val topBarBlurState = LocalTopBarBlurState.current
    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val blurThresholdPx = with(density) { 24.dp.toPx() }
    val headerBlurProgressState = remember(blurThresholdPx, listState) {
        derivedStateOf {
            val offsetPx = if (listState.firstVisibleItemIndex > 0) {
                blurThresholdPx
            } else {
                listState.firstVisibleItemScrollOffset.toFloat()
            }
            (offsetPx / blurThresholdPx).coerceIn(0f, 1f)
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

    LazyColumn(
        state = listState,
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Page Title & Course Switcher
        item(key = "learn_header") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Learn & Skill Roadmap",
                        style = MaterialTheme.typography.headlineLarge,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.onBackground
                    )
                }

                LearnCourseSwitcherRow(
                    tracks = state.tracks,
                    selectedCourseId = state.selectedCourseId,
                    onSelectCourse = { onIntent(LearnIntent.SelectCourse(it)) }
                )
            }
        }

        // 2. Top Course Hero Card (Title, Progress, Description, Resume, Guidebook PDF, Charts)
        item(key = "learn_course_hero") {
            LearnCourseHeroCard(
                track = activeTrack,
                onResumeClick = onResumeClick,
                onGuidebookPdfClick = { onIntent(LearnIntent.OpenGuidebookModal(GuidebookTab.PDF)) },
                onChartsClick = { onIntent(LearnIntent.OpenGuidebookModal(GuidebookTab.CHARTS)) }
            )
        }

        // 3. Winding Duolingo-Style Road Canvas with Chapters & Nodes
        item(key = "learn_road_canvas") {
            LearnRoadCanvasSection(
                track = activeTrack,
                selectedModuleId = selectedModule?.id,
                onNodeClick = onNodeClick
            )
        }
    }
}
