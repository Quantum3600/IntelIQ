package com.techbrains.inteliq.presentation.discover

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kyant.capsule.ContinuousCapsule
import com.kyant.capsule.ContinuousRoundedRectangle
import com.techbrains.inteliq.presentation.components.AppChip
import com.techbrains.inteliq.presentation.discover.components.CatalogCourseCard
import com.techbrains.inteliq.presentation.discover.components.CatalogSortDropdownChip
import com.techbrains.inteliq.presentation.discover.components.CourseDetailSheetContent
import com.techbrains.inteliq.presentation.discover.components.CreateMySheetDialog
import com.techbrains.inteliq.presentation.discover.components.DiscoverCategoryChipRow
import com.techbrains.inteliq.presentation.discover.components.DiscoverSearchBar
import com.techbrains.inteliq.presentation.discover.components.DiscoverSectionHeader
import com.techbrains.inteliq.presentation.discover.components.MySheetCard
import com.techbrains.inteliq.presentation.discover.components.PopularCourseCard
import com.techbrains.inteliq.presentation.discover.components.PopularSheetCard
import com.techbrains.inteliq.presentation.discover.components.SheetDetailSheetContent
import com.techbrains.inteliq.presentation.navigation.LocalBottomNavBarPadding
import com.techbrains.inteliq.presentation.navigation.LocalIsCompact
import com.techbrains.inteliq.presentation.navigation.LocalSideNavBarPadding
import com.techbrains.inteliq.presentation.navigation.LocalTopBarBlurState
import com.techbrains.inteliq.presentation.navigation.LocalTopBarPadding
import com.techbrains.inteliq.presentation.theme.IntelIQTheme

@Composable
fun DiscoverScreen(
    viewModel: DiscoverViewModel,
    modifier: Modifier = Modifier,
    onOpenCourseQuiz: (courseId: String, courseTitle: String, categoryId: String, featuredQuestionId: String) -> Unit = { _, _, _, _ -> }
) {
    val state by viewModel.uiState.collectAsState()
    DiscoverScreenContent(
        state = state,
        onIntent = viewModel::onIntent,
        onOpenCourseQuiz = onOpenCourseQuiz,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreenContent(
    state: DiscoverUiState,
    onIntent: (DiscoverIntent) -> Unit,
    modifier: Modifier = Modifier,
    onOpenCourseQuiz: (courseId: String, courseTitle: String, categoryId: String, featuredQuestionId: String) -> Unit = { _, _, _, _ -> }
) {
    val colors = MaterialTheme.colorScheme
    val sideNavPadding = LocalSideNavBarPadding.current
    val bottomNavPadding = LocalBottomNavBarPadding.current
    val topBarPadding = LocalTopBarPadding.current
    val topBarBlurState = LocalTopBarBlurState.current
    val isCompact = LocalIsCompact.current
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

    val horizontalInset = if (isCompact) 16.dp else 24.dp
    val startPadding = sideNavPadding + horizontalInset
    val topPadding = if (isCompact) topBarPadding + 14.dp else 36.dp

    val popularCourses = state.popularCourses
    val catalogCourses = state.allCatalogCourses
    val popularSheets = state.popularSheets
    val mySheets = state.mySheets

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .then(if (!isCompact) Modifier.statusBarsPadding() else Modifier)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = topPadding,
                bottom = 24.dp + bottomNavPadding
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Header + Search Bar + Category Chips
            item(key = "discover_top_controls") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(start = startPadding, end = horizontalInset),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Discover",
                            style = MaterialTheme.typography.headlineLarge,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onBackground
                        )
                        Text(
                            text = "Courses, curated sheets & community practice tracks",
                            fontSize = 14.sp,
                            color = colors.onBackground.copy(alpha = 0.7f)
                        )
                    }

                    DiscoverSearchBar(
                        searchQuery = state.searchQuery,
                        onSearchQueryChange = { onIntent(DiscoverIntent.SearchQueryChanged(it)) },
                        modifier = Modifier.padding(start = startPadding, end = horizontalInset)
                    )

                    DiscoverCategoryChipRow(
                        categories = state.categories,
                        selectedCategoryId = state.selectedCategoryId,
                        onSelectCategory = { onIntent(DiscoverIntent.SelectCategory(it)) },
                        contentPadding = PaddingValues(start = startPadding, end = horizontalInset)
                    )
                }
            }

            // 2. Popular Courses Row
            item(key = "popular_courses") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DiscoverSectionHeader(
                        title = "Popular Courses",
                        subtitle = "Learner favorites with guided mastery paths",
                        countBadge = "${popularCourses.size}",
                        modifier = Modifier.padding(start = startPadding, end = horizontalInset)
                    )

                    if (popularCourses.isEmpty()) {
                        DiscoverSectionEmptyCard(
                            message = "No popular courses match your current search or category.",
                            showClearAction = state.hasActiveFilters,
                            onClearFilters = { onIntent(DiscoverIntent.ClearFilters) },
                            modifier = Modifier.padding(start = startPadding, end = horizontalInset)
                        )
                    } else {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(start = startPadding, end = horizontalInset),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(popularCourses, key = { it.id }) { course ->
                                PopularCourseCard(
                                    course = course,
                                    onCardClick = { onIntent(DiscoverIntent.OpenCourseDetail(course)) },
                                    onActionClick = {
                                        if (!course.isEnrolled) {
                                            onIntent(DiscoverIntent.ToggleEnrollCourse(course.id))
                                        }
                                        onOpenCourseQuiz(
                                            course.id,
                                            course.title,
                                            course.categoryId,
                                            course.featuredQuestionId
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // 3. All Course Catalog Row
            item(key = "all_course_catalog") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DiscoverSectionHeader(
                        title = "All Course Catalog",
                        subtitle = "Complete self-paced math curriculum",
                        countBadge = "${catalogCourses.size}",
                        trailingAction = {
                            CatalogSortDropdownChip(
                                selectedSort = state.catalogSort,
                                onSelectSort = { onIntent(DiscoverIntent.SelectCatalogSort(it)) }
                            )
                        },
                        modifier = Modifier.padding(start = startPadding, end = horizontalInset)
                    )

                    if (catalogCourses.isEmpty()) {
                        DiscoverSectionEmptyCard(
                            message = "No courses found in the catalog for this filter.",
                            showClearAction = state.hasActiveFilters,
                            onClearFilters = { onIntent(DiscoverIntent.ClearFilters) },
                            modifier = Modifier.padding(start = startPadding, end = horizontalInset)
                        )
                    } else {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(start = startPadding, end = horizontalInset),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(catalogCourses, key = { it.id }) { course ->
                                CatalogCourseCard(
                                    course = course,
                                    onCardClick = { onIntent(DiscoverIntent.OpenCourseDetail(course)) },
                                    onPlayClick = {
                                        if (!course.isEnrolled) {
                                            onIntent(DiscoverIntent.ToggleEnrollCourse(course.id))
                                        }
                                        onOpenCourseQuiz(
                                            course.id,
                                            course.title,
                                            course.categoryId,
                                            course.featuredQuestionId
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // 4. Popular Sheets (Curated & Community Made)
            item(key = "popular_sheets") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DiscoverSectionHeader(
                        title = "Popular Sheets",
                        subtitle = "Curated packs & community-made problem sets",
                        countBadge = "${popularSheets.size}",
                        modifier = Modifier.padding(start = startPadding, end = horizontalInset)
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(start = startPadding, end = horizontalInset),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(SheetSourceFilter.entries, key = { it.name }) { filter ->
                            AppChip(
                                label = filter.label,
                                isSelected = state.sheetSourceFilter == filter,
                                onClick = { onIntent(DiscoverIntent.SelectSheetSourceFilter(filter)) }
                            )
                        }
                    }

                    if (popularSheets.isEmpty()) {
                        DiscoverSectionEmptyCard(
                            message = "No sheets match this source or category filter.",
                            showClearAction = state.hasActiveFilters,
                            onClearFilters = { onIntent(DiscoverIntent.ClearFilters) },
                            modifier = Modifier.padding(start = startPadding, end = horizontalInset)
                        )
                    } else {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(start = startPadding, end = horizontalInset),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(popularSheets, key = { it.id }) { sheet ->
                                PopularSheetCard(
                                    sheet = sheet,
                                    onCardClick = { onIntent(DiscoverIntent.OpenSheetDetail(sheet)) },
                                    onToggleSave = { onIntent(DiscoverIntent.ToggleSaveSheet(sheet.id)) },
                                    onPracticeClick = {
                                        onOpenCourseQuiz(
                                            sheet.id,
                                            sheet.title,
                                            sheet.categoryId,
                                            sheet.featuredQuestionId
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // 5. My Sheets Section
            item(key = "my_sheets") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DiscoverSectionHeader(
                        title = "My Sheets",
                        subtitle = "Your saved sheets & custom revision lists",
                        countBadge = "${mySheets.size}",
                        trailingAction = {
                            Surface(
                                onClick = { onIntent(DiscoverIntent.SetCreateSheetDialogVisible(true)) },
                                shape = ContinuousCapsule,
                                color = colors.primaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "New Sheet",
                                        tint = colors.onPrimaryContainer,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "New Sheet",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.onPrimaryContainer
                                    )
                                }
                            }
                        },
                        modifier = Modifier.padding(start = startPadding, end = horizontalInset)
                    )

                    if (mySheets.isEmpty()) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = startPadding, end = horizontalInset),
                            shape = ContinuousRoundedRectangle(22.dp),
                            color = colors.surfaceContainerLow
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BookmarkBorder,
                                    contentDescription = null,
                                    tint = colors.onSurfaceVariant,
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = "No saved sheets match",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onSurface
                                )
                                Text(
                                    text = "Bookmark any curated or community sheet above, or create your own.",
                                    fontSize = 12.sp,
                                    color = colors.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                OutlinedButton(
                                    onClick = { onIntent(DiscoverIntent.SetCreateSheetDialogVisible(true)) },
                                    shape = ContinuousCapsule
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Create Custom Sheet", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(start = startPadding, end = horizontalInset),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(mySheets, key = { it.id }) { sheet ->
                                MySheetCard(
                                    sheet = sheet,
                                    onCardClick = { onIntent(DiscoverIntent.OpenSheetDetail(sheet)) },
                                    onRemoveClick = { onIntent(DiscoverIntent.ToggleSaveSheet(sheet.id)) },
                                    onOpenClick = {
                                        onOpenCourseQuiz(
                                            sheet.id,
                                            sheet.title,
                                            sheet.categoryId,
                                            sheet.featuredQuestionId
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Course Detail Modal (BottomSheet on mobile, Dialog on desktop)
    val courseDetail = state.selectedCourseDetail
    if (courseDetail != null) {
        val onDismiss = { onIntent(DiscoverIntent.OpenCourseDetail(null)) }
        val detailContent: @Composable () -> Unit = {
            CourseDetailSheetContent(
                course = courseDetail,
                onToggleEnroll = { onIntent(DiscoverIntent.ToggleEnrollCourse(courseDetail.id)) },
                onStartPractice = {
                    if (!courseDetail.isEnrolled) {
                        onIntent(DiscoverIntent.ToggleEnrollCourse(courseDetail.id))
                    }
                    onIntent(DiscoverIntent.OpenCourseDetail(null))
                    onOpenCourseQuiz(
                        courseDetail.id,
                        courseDetail.title,
                        courseDetail.categoryId,
                        courseDetail.featuredQuestionId
                    )
                }
            )
        }

        if (isCompact) {
            val sheetState = rememberBottomSheetState(initialValue = SheetValue.Expanded)
            ModalBottomSheet(
                onDismissRequest = onDismiss,
                sheetState = sheetState,
                containerColor = colors.surface
            ) {
                detailContent()
            }
        } else {
            DesktopDetailDialog(
                onDismissRequest = onDismiss,
                content = detailContent
            )
        }
    }

    // Sheet Detail Modal (BottomSheet on mobile, Dialog on desktop)
    val sheetDetail = state.selectedSheetDetail
    if (sheetDetail != null) {
        val onDismiss = { onIntent(DiscoverIntent.OpenSheetDetail(null)) }
        val detailContent: @Composable () -> Unit = {
            SheetDetailSheetContent(
                sheet = sheetDetail,
                onToggleSave = { onIntent(DiscoverIntent.ToggleSaveSheet(sheetDetail.id)) },
                onStartPractice = {
                    onIntent(DiscoverIntent.OpenSheetDetail(null))
                    onOpenCourseQuiz(
                        sheetDetail.id,
                        sheetDetail.title,
                        sheetDetail.categoryId,
                        sheetDetail.featuredQuestionId
                    )
                }
            )
        }

        if (isCompact) {
            val modalState = rememberBottomSheetState(initialValue = SheetValue.Expanded)
            ModalBottomSheet(
                onDismissRequest = onDismiss,
                sheetState = modalState,
                containerColor = colors.surface
            ) {
                detailContent()
            }
        } else {
            DesktopDetailDialog(
                onDismissRequest = onDismiss,
                content = detailContent
            )
        }
    }

    // Create Custom Sheet Dialog
    if (state.showCreateSheetDialog) {
        CreateMySheetDialog(
            categories = state.categories,
            onDismiss = { onIntent(DiscoverIntent.SetCreateSheetDialogVisible(false)) },
            onCreate = { title, categoryId, description ->
                onIntent(DiscoverIntent.CreateMySheet(title, categoryId, description))
            }
        )
    }
}

@Composable
private fun DesktopDetailDialog(
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 540.dp)
                .fillMaxWidth()
                .heightIn(max = 700.dp),
            shape = ContinuousRoundedRectangle(28.dp),
            color = colors.surface,
            tonalElevation = 6.dp,
            shadowElevation = 18.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp, end = 14.dp, bottom = 2.dp)
                ) {
                    Surface(
                        onClick = onDismissRequest,
                        shape = CircleShape,
                        color = colors.surfaceContainerHigh,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(32.dp)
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

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun DiscoverSectionEmptyCard(
    message: String,
    showClearAction: Boolean,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = ContinuousRoundedRectangle(20.dp),
        color = colors.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SearchOff,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = message,
                    fontSize = 13.sp,
                    color = colors.onSurfaceVariant
                )
            }
            if (showClearAction) {
                TextButton(onClick = onClearFilters) {
                    Text("Reset", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Preview(name = "Discover - Mobile", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun DiscoverScreenMobilePreview() {
    IntelIQTheme {
        CompositionLocalProvider(
            LocalIsCompact provides true,
            LocalSideNavBarPadding provides 0.dp,
            LocalBottomNavBarPadding provides 68.dp
        ) {
            DiscoverScreenContent(
                state = DiscoverUiState(),
                onIntent = {}
            )
        }
    }
}

@Preview(name = "Discover - Desktop", widthDp = 1280, heightDp = 820, showBackground = true)
@Composable
private fun DiscoverScreenDesktopPreview() {
    IntelIQTheme {
        CompositionLocalProvider(
            LocalIsCompact provides false,
            LocalSideNavBarPadding provides 100.dp,
            LocalBottomNavBarPadding provides 0.dp
        ) {
            DiscoverScreenContent(
                state = DiscoverUiState(),
                onIntent = {}
            )
        }
    }
}
