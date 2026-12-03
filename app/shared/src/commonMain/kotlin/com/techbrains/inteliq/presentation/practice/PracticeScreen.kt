package com.techbrains.inteliq.presentation.practice

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kyant.capsule.ContinuousCapsule
import com.kyant.capsule.ContinuousRoundedRectangle
import io.github.quantum3600.stardust.stardustMeshAnimation
import com.techbrains.inteliq.presentation.components.LottieLoader
import com.techbrains.inteliq.presentation.navigation.LocalBottomNavBarPadding
import com.techbrains.inteliq.presentation.navigation.LocalIsCompact
import com.techbrains.inteliq.presentation.navigation.LocalSideNavBarPadding
import com.techbrains.inteliq.presentation.navigation.LocalTopBarBlurState
import com.techbrains.inteliq.presentation.navigation.LocalTopBarPadding
import com.techbrains.inteliq.presentation.practice.components.PotdCard
import com.techbrains.inteliq.presentation.practice.components.PracticeCalendarCard
import com.techbrains.inteliq.presentation.practice.components.PracticeCategoryRow
import com.techbrains.inteliq.presentation.practice.components.PracticeProblemRow
import com.techbrains.inteliq.presentation.practice.components.PracticeProblemsHeader
import com.techbrains.inteliq.presentation.practice.components.PracticeSearchFilterSortBar
import com.techbrains.inteliq.presentation.practice.components.PracticeSidePanel
import com.techbrains.inteliq.presentation.practice.components.TopicSelectorChips
import com.techbrains.inteliq.presentation.theme.Flame
import com.techbrains.inteliq.presentation.theme.IntelIQTheme
import com.techbrains.inteliq.presentation.theme.styles.ListItemPosition

@Composable
fun PracticeScreen(
    viewModel: PracticeViewModel,
    modifier: Modifier = Modifier,
    onQuestionClick: (String) -> Unit = {},
) {
    val state by viewModel.uiState.collectAsState()
    PracticeScreenContent(
        state = state,
        onIntent = viewModel::onIntent,
        onQuestionClick = onQuestionClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeScreenContent(
    state: PracticeUiState,
    onIntent: (PracticeIntent) -> Unit,
    onQuestionClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val sideNavPadding = LocalSideNavBarPadding.current
    val bottomNavPadding = LocalBottomNavBarPadding.current
    val topBarPadding = LocalTopBarPadding.current
    val isCompact = LocalIsCompact.current

    val filteredProblems = remember(
        state.allProblems,
        state.selectedCategoryId,
        state.selectedTopicId,
        state.searchQuery,
        state.selectedDifficulty,
        state.selectedStatus,
        state.selectedSort
    ) {
        state.filteredProblems
    }

    val potdProblem = state.potdProblem

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        val availableWidth = maxWidth - sideNavPadding
        val showSidePanel = !isCompact && availableWidth >= 720.dp

        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = sideNavPadding, bottom = bottomNavPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LottieLoader(size = 180.dp)
                        Text(
                            text = "Loading practice library...",
                            fontSize = 14.sp,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }

            state.errorMessage != null && state.allProblems.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = sideNavPadding + 24.dp, end = 24.dp, bottom = bottomNavPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = ContinuousRoundedRectangle(20.dp),
                        color = colors.surfaceContainerLow,
                        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = colors.error,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "Could not load questions",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface
                            )
                            Text(
                                text = state.errorMessage,
                                fontSize = 13.sp,
                                color = colors.onSurfaceVariant
                            )
                            Button(onClick = { onIntent(PracticeIntent.LoadDataset) }) {
                                Text("Retry")
                            }
                        }
                    }
                }
            }

            showSidePanel -> {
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
                    PracticeMainLibraryList(
                        state = state,
                        filteredProblems = filteredProblems,
                        onIntent = onIntent,
                        onQuestionClick = onQuestionClick,
                        contentPadding = PaddingValues(bottom = 24.dp + bottomNavPadding),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )

                    if (potdProblem != null) {
                        PracticeSidePanel(
                            streakAndXp = state.streakAndXp,
                            potdProblem = potdProblem,
                            completedDays = state.completedCalendarDays,
                            onSolvePotd = onQuestionClick,
                            modifier = Modifier
                                .width(316.dp)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                                .padding(bottom = 24.dp + bottomNavPadding)
                        )
                    }
                }
            }

            else -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    PracticeMainLibraryList(
                        state = state,
                        filteredProblems = filteredProblems,
                        onIntent = onIntent,
                        onQuestionClick = onQuestionClick,
                        contentPadding = PaddingValues(
                            start = sideNavPadding + 16.dp,
                            top = if (isCompact) topBarPadding + 14.dp else 36.dp,
                            end = 16.dp,
                            bottom = 88.dp + bottomNavPadding
                        ),
                        modifier = Modifier.fillMaxSize()
                    )

                    DailyPotdCalendarFab(
                        hasPendingPotd = potdProblem?.status != ProblemStatus.SOLVED,
                        onClick = { onIntent(PracticeIntent.SetMobileDailySheetVisible(true)) },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .navigationBarsPadding()
                            .padding(end = 20.dp, bottom = 16.dp + bottomNavPadding)
                    )
                }
            }
        }
    }

    if (state.showMobileDailySheet && potdProblem != null) {
        val onDismiss = { onIntent(PracticeIntent.SetMobileDailySheetVisible(false)) }
        val dailyChallengeContent: @Composable () -> Unit = {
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
                            text = "Daily Challenge & Calendar",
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

                PotdCard(
                    problem = potdProblem,
                    onSolveClick = {
                        onDismiss()
                        onQuestionClick(potdProblem.id)
                    }
                )

                PracticeCalendarCard(
                    completedDays = state.completedCalendarDays
                )
            }
        }

        if (isCompact) {
            val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
            ModalBottomSheet(
                onDismissRequest = onDismiss,
                sheetState = sheetState,
                containerColor = colors.surface
            ) {
                dailyChallengeContent()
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
                        .heightIn(max = 680.dp)
                        .padding(top = 0.dp),
                    shape = ContinuousRoundedRectangle(28.dp),
                    color = colors.surface,
                    tonalElevation = 6.dp,
                    shadowElevation = 18.dp,
                    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f))
                ) {
                    Box(modifier = Modifier.padding(top = 20.dp)) {
                        dailyChallengeContent()
                    }
                }
            }
        }
    }
}

@Composable
private fun PracticeMainLibraryList(
    state: PracticeUiState,
    filteredProblems: List<PracticeProblem>,
    onIntent: (PracticeIntent) -> Unit,
    onQuestionClick: (String) -> Unit,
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
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 1. Header
        item(key = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Practice Library",
                    style = MaterialTheme.typography.headlineLarge,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBackground
                )
                Text(
                    text = "${state.allProblems.size} curated problems across ${state.totalSkills} math skills",
                    fontSize = 14.sp,
                    color = colors.onBackground.copy(alpha = 0.7f)
                )
            }
        }

        // 2. Category Cards on Top
        item(key = "categories") {
            PracticeCategoryRow(
                categories = state.categories,
                selectedCategoryId = state.selectedCategoryId,
                onSelectCategory = { onIntent(PracticeIntent.SelectCategory(it)) },
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }

        // 3. Topic Selector Chips
        item(key = "topics") {
            TopicSelectorChips(
                topics = state.topics,
                selectedTopicId = state.selectedTopicId,
                onSelectTopic = { onIntent(PracticeIntent.SelectTopic(it)) },
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }

        // 4. Searchbar, Filter, Sort
        item(key = "search_filter_sort") {
            PracticeSearchFilterSortBar(
                searchQuery = state.searchQuery,
                onSearchQueryChange = { onIntent(PracticeIntent.SearchQueryChanged(it)) },
                selectedDifficulty = state.selectedDifficulty,
                onSelectDifficulty = { onIntent(PracticeIntent.SelectDifficulty(it)) },
                selectedStatus = state.selectedStatus,
                onSelectStatus = { onIntent(PracticeIntent.SelectStatus(it)) },
                selectedSort = state.selectedSort,
                onSelectSort = { onIntent(PracticeIntent.SelectSort(it)) },
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }

        // 5. Problem Count Header
        item(key = "problems_header") {
            PracticeProblemsHeader(
                shownCount = filteredProblems.size,
                totalCount = state.allProblems.size,
                hasActiveFilters = state.hasActiveFilters,
                onClearFilters = { onIntent(PracticeIntent.ClearFilters) },
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }

        // 6. Problem List or Empty State
        if (filteredProblems.isEmpty()) {
            item(key = "empty_state") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = ContinuousRoundedRectangle(20.dp),
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "No matching problems",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                        Text(
                            text = "Try adjusting your category, skill, or search filters.",
                            fontSize = 13.sp,
                            color = colors.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        TextButton(onClick = { onIntent(PracticeIntent.ClearFilters) }) {
                            Text("Clear all filters", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            itemsIndexed(filteredProblems, key = { _, problem -> problem.id }) { index, problem ->
                val position = when {
                    filteredProblems.size == 1 -> ListItemPosition.Single
                    index == 0 -> ListItemPosition.Leading
                    index == filteredProblems.lastIndex -> ListItemPosition.Trailing
                    else -> ListItemPosition.Middle
                }
                PracticeProblemRow(
                    problem = problem,
                    position = position,
                    onClick = { onQuestionClick(problem.id) }
                )
            }
        }
    }
}

@Composable
private fun DailyPotdCalendarFab(
    hasPendingPotd: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val cornerRadius by animateDpAsState(
        targetValue = if (isPressed) 0.dp else 18.dp,
        animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing),
        label = "FabSquircleMorph"
    )
    val fabShape = remember(cornerRadius) {
        if (cornerRadius <= 0.5.dp) RectangleShape else ContinuousRoundedRectangle(cornerRadius)
    }

    Box(
        modifier = modifier
            .size(80.dp)
            .shadow(elevation = 8.dp, shape = fabShape, clip = false)
            .clip(fabShape)
            .stardustMeshAnimation(
                2,
                2,
                colors = listOf(
                    colors.primaryContainer,
                    colors.primary,
                    colors.secondary,
                    colors.tertiary
                ),
                0.8f,
                0.2f,
                32
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box {
            Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = "POTD & Calendar",
                tint = colors.onPrimary,
                modifier = Modifier.size(32.dp)
            )
            if (hasPendingPotd) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Flame)
                )
            }
        }
    }
}

private fun previewUiState(): PracticeUiState {
    val problems = PracticePreviewData.problems
    return PracticeUiState(
        isLoading = false,
        totalSkills = 111,
        allProblems = problems,
        categories = PracticePreviewData.categories,
        topics = PracticePreviewData.topics,
        potdProblem = problems.firstOrNull { it.isPotd }
    )
}

@Preview(name = "Practice - Mobile", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun PracticeScreenMobilePreview() {
    IntelIQTheme {
        CompositionLocalProvider(
            LocalIsCompact provides true,
            LocalSideNavBarPadding provides 0.dp,
            LocalBottomNavBarPadding provides 68.dp
        ) {
            PracticeScreenContent(
                state = previewUiState(),
                onIntent = {}
            )
        }
    }
}

@Preview(name = "Practice - Desktop", widthDp = 1280, heightDp = 820, showBackground = true)
@Composable
private fun PracticeScreenDesktopPreview() {
    IntelIQTheme {
        CompositionLocalProvider(
            LocalIsCompact provides false,
            LocalSideNavBarPadding provides 100.dp,
            LocalBottomNavBarPadding provides 0.dp
        ) {
            PracticeScreenContent(
                state = previewUiState(),
                onIntent = {}
            )
        }
    }
}
