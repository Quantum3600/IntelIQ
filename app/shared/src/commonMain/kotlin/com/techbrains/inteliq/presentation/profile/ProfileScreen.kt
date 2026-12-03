package com.techbrains.inteliq.presentation.profile

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techbrains.inteliq.data.repository.PracticeRepositoryImpl
import com.techbrains.inteliq.domain.model.LocalAttemptRecord
import com.techbrains.inteliq.presentation.discover.DiscoverCourse
import com.techbrains.inteliq.presentation.discover.DiscoverSeedData
import com.techbrains.inteliq.presentation.navigation.BackHandler
import com.techbrains.inteliq.presentation.navigation.LocalBottomNavBarPadding
import com.techbrains.inteliq.presentation.navigation.LocalIsCompact
import com.techbrains.inteliq.presentation.navigation.LocalSideNavBarPadding
import com.techbrains.inteliq.presentation.profile.components.AttemptHistoryCard
import com.techbrains.inteliq.presentation.profile.components.BadgesCard
import com.techbrains.inteliq.presentation.profile.components.DifficultyMasteryCard
import com.techbrains.inteliq.presentation.profile.components.HeatmapCard
import com.techbrains.inteliq.presentation.profile.components.HeatmapData
import com.techbrains.inteliq.presentation.profile.components.MyCoursesCard
import com.techbrains.inteliq.presentation.profile.components.ProfileCard
import com.techbrains.inteliq.presentation.profile.components.TopicMasteryCard
import com.techbrains.inteliq.presentation.profile.components.WeeklyLeaderboardCard
import com.techbrains.inteliq.presentation.theme.IntelIQTheme
import com.techbrains.inteliq.presentation.theme.StardustTopGradientBackdrop
import com.techbrains.inteliq.presentation.theme.ThemeState
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

enum class ProfilePageMode {
    PROFILE_OVERVIEW,
    SETTINGS
}

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    themeState: ThemeState = ThemeState(),
    onUpdateThemeState: (ThemeState) -> Unit = {},
    onLogout: () -> Unit = {},
    userName: String = "Student User",
    userEmail: String = "student@inteliq.edu",
    heatmapData: HeatmapData? = null,
    myCourses: List<DiscoverCourse> = DiscoverSeedData.courses.filter { it.isEnrolled },
    attemptHistory: List<LocalAttemptRecord> = PracticeRepositoryImpl.defaultAttemptHistory(),
    onOpenQuestion: (String) -> Unit = {},
    onContinueCourseQuiz: (DiscoverCourse) -> Unit = { course -> onOpenQuestion(course.featuredQuestionId) },
    onExploreCourses: () -> Unit = {},
    onOpenSettings: (() -> Unit)? = null
) {
    var pageMode by remember { mutableStateOf(ProfilePageMode.PROFILE_OVERVIEW) }
    val isCompact = LocalIsCompact.current
    val openSettingsAction: () -> Unit = onOpenSettings ?: { pageMode = ProfilePageMode.SETTINGS }

    BackHandler(enabled = onOpenSettings == null && pageMode == ProfilePageMode.SETTINGS) {
        pageMode = ProfilePageMode.PROFILE_OVERVIEW
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AnimatedContent(
            targetState = if (onOpenSettings != null) ProfilePageMode.PROFILE_OVERVIEW else pageMode,
            transitionSpec = {
                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
            },
            label = "ProfilePageTransition"
        ) { mode ->
            when (mode) {
                ProfilePageMode.PROFILE_OVERVIEW -> {
                    ProfileMainOverview(
                        userName = userName,
                        userEmail = userEmail,
                        seedColor = themeState.seedColor,
                        heatmapData = heatmapData,
                        myCourses = myCourses,
                        attemptHistory = attemptHistory,
                        onOpenQuestion = onOpenQuestion,
                        onContinueCourseQuiz = onContinueCourseQuiz,
                        onExploreCourses = onExploreCourses,
                        showTopSettingsButton = isCompact,
                        onOpenSettings = openSettingsAction
                    )
                }

                ProfilePageMode.SETTINGS -> {
                    SettingsScreen(
                        userName = userName,
                        userEmail = userEmail,
                        themeState = themeState,
                        onUpdateThemeState = onUpdateThemeState,
                        onLogout = onLogout,
                        onBackToProfile = { pageMode = ProfilePageMode.PROFILE_OVERVIEW }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileMainOverview(
    userName: String,
    userEmail: String,
    seedColor: Color = MaterialTheme.colorScheme.primary,
    heatmapData: HeatmapData? = null,
    myCourses: List<DiscoverCourse> = DiscoverSeedData.courses.filter { it.isEnrolled },
    attemptHistory: List<LocalAttemptRecord> = PracticeRepositoryImpl.defaultAttemptHistory(),
    onOpenQuestion: (String) -> Unit = {},
    onContinueCourseQuiz: (DiscoverCourse) -> Unit = { course -> onOpenQuestion(course.featuredQuestionId) },
    onExploreCourses: () -> Unit = {},
    showTopSettingsButton: Boolean = true,
    onOpenSettings: () -> Unit
) {
    val scrollState = rememberScrollState()
    val headerHazeState = rememberHazeState()
    val profileCardHazeState = rememberHazeState()
    var headerHeightPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val blurThresholdPx = with(density) { 24.dp.toPx() }
    val headerBlurProgressState = remember(blurThresholdPx) {
        derivedStateOf {
            (scrollState.value / blurThresholdPx).coerceIn(0f, 1f)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(headerHazeState)
                .verticalScroll(scrollState)
        ) {
            // Top Section with Animated StardustMesh + Linear Gradient Mask covering bottom 80%
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Animated Stardust Mesh Background + vertical fade mask (Haze source for ProfileCard)
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .hazeSource(profileCardHazeState)
                ) {
                    StardustTopGradientBackdrop(
                        seedColor = seedColor,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // 3. Space reserved for sticky header + Profile Card content
                Column(
                    modifier = Modifier
                        .padding(start = LocalSideNavBarPadding.current),
                    horizontalAlignment = Alignment.Start
                ) {
                    Spacer(
                        modifier = if (headerHeightPx > 0) {
                            Modifier.height(with(density) { headerHeightPx.toDp() } + 20.dp)
                        } else {
                            Modifier
                                .statusBarsPadding()
                                .height(88.dp)
                        }
                    )

                    ProfileCard(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        name = userName,
                        username = userEmail,
                        hazeState = profileCardHazeState,
                        onSettingsClick = onOpenSettings
                    )
                }
            }

            // Remaining cards below the top header/profile section
            Column(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
                    .padding(
                        start = LocalSideNavBarPadding.current,
                        top = 20.dp,
                        bottom = 24.dp + LocalBottomNavBarPadding.current
                    ),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.Start
            ) {
                val isCompact = LocalIsCompact.current

                DifficultyMasteryCard(modifier = Modifier.padding(horizontal = 16.dp))

                if (isCompact) {
                    TopicMasteryCard(modifier = Modifier.padding(horizontal = 16.dp))

                    HeatmapCard(modifier = Modifier.padding(horizontal = 16.dp), data = heatmapData)

                    MyCoursesCard(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        courses = myCourses,
                        onContinueCourse = onContinueCourseQuiz,
                        onExploreCourses = onExploreCourses
                    )

                    WeeklyLeaderboardCard(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        currentUserName = userName
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        TopicMasteryCard(modifier = Modifier.weight(1f))

                        HeatmapCard(modifier = Modifier.weight(1f), data = heatmapData)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        MyCoursesCard(
                            modifier = Modifier.weight(1f),
                            courses = myCourses,
                            onContinueCourse = onContinueCourseQuiz,
                            onExploreCourses = onExploreCourses
                        )

                        WeeklyLeaderboardCard(
                            modifier = Modifier.weight(1f),
                            currentUserName = userName
                        )
                    }
                }

                BadgesCard(modifier = Modifier.padding(horizontal = 16.dp))

                AttemptHistoryCard(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    attempts = attemptHistory,
                    onAttemptClick = onOpenQuestion
                )
            }
        }

        // Sticky Header with Haze blur activated when swiped up
        ProfileStickyHeader(
            showTopSettingsButton = showTopSettingsButton,
            onOpenSettings = onOpenSettings,
            hazeState = headerHazeState,
            blurProgressState = headerBlurProgressState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .onSizeChanged { headerHeightPx = it.height }
        )
    }
}

@Composable
private fun ProfileStickyHeader(
    showTopSettingsButton: Boolean,
    onOpenSettings: () -> Unit,
    hazeState: HazeState,
    blurProgressState: State<Float>,
    modifier: Modifier = Modifier
) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val dividerColor = MaterialTheme.colorScheme.outlineVariant
    val tintAlpha = if (surfaceColor.luminance() >= 0.5f) 0.62f else 0.72f

    val blurStyle = remember(surfaceColor, tintAlpha) {
        HazeBlurStyle {
            val progress = blurProgressState.value
            blurEnabled(progress > 0.01f)
            blurRadius(18.dp)
            backgroundColor(
                if (progress > 0.01f) surfaceColor.copy(alpha = progress) else Color.Transparent
            )
            colorEffects(
                listOf(
                    HazeColorEffect.tint(surfaceColor.copy(alpha = tintAlpha * progress))
                )
            )
            fallbackColorEffect(
                HazeColorEffect.tint(surfaceColor.copy(alpha = 0.88f * progress))
            )
            alpha(progress)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .hazeBlur(
                input = HazeInput.Backdrop(hazeState),
                style = blurStyle
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = LocalSideNavBarPadding.current)
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Profile",
                style = MaterialTheme.typography.headlineLarge,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (showTopSettingsButton) {
                IconButton(
                    onClick = onOpenSettings,
                    shape = CircleShape,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.5.dp)
                .graphicsLayer { alpha = 0.35f * blurProgressState.value }
                .background(dividerColor)
        )
    }
}

@Preview
@Composable
fun ProfileScreenPreview() {
    IntelIQTheme {
        ProfileScreen()
    }
}
