package com.techbrains.inteliq.presentation.navigation

import com.kyant.capsule.ContinuousCapsule
import com.techbrains.inteliq.IqLogo
import com.techbrains.inteliq.getPlatform
import com.techbrains.inteliq.presentation.theme.DarkThemeMode
import com.techbrains.inteliq.presentation.theme.Flame
import com.techbrains.inteliq.presentation.theme.LocalHazeState
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.hazeGlass
import dev.chrisbanes.haze.glass.material3.material3
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import inteliq.app.shared.generated.resources.Res
import inteliq.app.shared.generated.resources.bxs__bolt
import inteliq.app.shared.generated.resources.coolicons__book_open_fill_round
import inteliq.app.shared.generated.resources.fluent_settings_light
import inteliq.app.shared.generated.resources.fluent_weather_moon_light
import inteliq.app.shared.generated.resources.fluent_weather_sunny_light
import inteliq.app.shared.generated.resources.iconamoon__profile_fill
import inteliq.app.shared.generated.resources.iconaut__book_open_sparkles_solid
import inteliq.app.shared.generated.resources.mingcute__barbell_fill
import inteliq.app.shared.generated.resources.mingcute_home_7_fill
import inteliq.app.shared.generated.resources.streamline_flex__location_compass_2_solid
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Stable
class TopBarBlurState {
    var progressState by mutableStateOf<State<Float>?>(null)
}

@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransitionScope = staticCompositionLocalOf<SharedTransitionScope?> { null }
val LocalNavAnimatedVisibilityScope = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }
val LocalBottomNavBarPadding = staticCompositionLocalOf { 0.dp }
val LocalSideNavBarPadding = staticCompositionLocalOf { 0.dp }
val LocalTopBarPadding = staticCompositionLocalOf { 0.dp }
val LocalTopBarBlurState = staticCompositionLocalOf<TopBarBlurState?> { null }
val LocalIsCompact = staticCompositionLocalOf { true }

/**
 * Adaptive Window Size Classification (per official Material 3 / @adaptive skill)
 */
enum class AdaptiveWindowSizeClass {
    COMPACT,   // < 600.dp (Mobile)
    MEDIUM,    // 600.dp .. 840.dp (Tablet)
    EXPANDED   // >= 840.dp (Desktop)
}

data class NavigationNavItem(
    val title: String,
    val icon: DrawableResource,
    val destination: ScreenDestination.Main
)

val mainNavItems = listOf(
    NavigationNavItem("Home", Res.drawable.mingcute_home_7_fill, ScreenDestination.Main.Home),
    NavigationNavItem(
        "Learn",
        Res.drawable.coolicons__book_open_fill_round,
        ScreenDestination.Main.Learn
    ),
    NavigationNavItem(
        "Discover",
        Res.drawable.streamline_flex__location_compass_2_solid,
        ScreenDestination.Main.Discover
    ),
    NavigationNavItem(
        "Practice",
        Res.drawable.mingcute__barbell_fill,
        ScreenDestination.Main.Practice
    ),
    NavigationNavItem(
        "Profile",
        Res.drawable.iconamoon__profile_fill,
        ScreenDestination.Main.Profile
    )
)

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun AdaptiveNavigationLayout(
    currentTab: ScreenDestination.Main,
    onTabSelected: (ScreenDestination.Main) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    userName: String = "Student",
    userEmail: String = "student@inteliq.edu",
    isDarkTheme: Boolean = false,
    onToggleDarkTheme: () -> Unit = {},
    isSettingsOpen: Boolean = false,
    onOpenSettings: () -> Unit = {},
    content: @Composable () -> Unit
) {
    val hazeState = LocalHazeState.current ?: rememberHazeState()
    val themeMode = if (isDarkTheme) DarkThemeMode.DARK else DarkThemeMode.LIGHT

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val sizeClass = when {
            maxWidth < 600.dp -> AdaptiveWindowSizeClass.COMPACT
            maxWidth < 840.dp -> AdaptiveWindowSizeClass.MEDIUM
            else -> AdaptiveWindowSizeClass.EXPANDED
        }
        val isCompact = sizeClass == AdaptiveWindowSizeClass.COMPACT
        val showMobileHeader = isCompact && !isSettingsOpen &&
                currentTab != ScreenDestination.Main.Profile
        val allowBackdropUnderTopBar = showMobileHeader
        val topBarBlurState = remember(currentTab, showMobileHeader) {
            if (showMobileHeader) TopBarBlurState() else null
        }
        val needsTopStatusBarPadding = !showMobileHeader && !isSettingsOpen &&
                currentTab != ScreenDestination.Main.Home &&
                currentTab != ScreenDestination.Main.Profile &&
                currentTab != ScreenDestination.Main.Discover

        var isDrawerExpanded by rememberSaveable(sizeClass) {
            mutableStateOf(sizeClass == AdaptiveWindowSizeClass.EXPANDED)
        }
        val targetSideNavPadding = when {
            isCompact -> 0.dp
            isDrawerExpanded -> 296.dp
            else -> 100.dp
        }
        val sideNavPadding by animateDpAsState(
            targetValue = targetSideNavPadding,
            animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
            label = "SideNavPadding"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    if (showMobileHeader) {
                        TopHeaderAppLogoAndStats(
                            isDarkTheme = isDarkTheme,
                            onOpenSettings = onOpenSettings,
                            hazeState = hazeState,
                            scrollBlurState = topBarBlurState
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                        .padding(
                            top = if (allowBackdropUnderTopBar) 0.dp else innerPadding.calculateTopPadding()
                        )
                ) {
                    CompositionLocalProvider(
                        LocalBottomNavBarPadding provides if (isCompact) 68.dp else 0.dp,
                        LocalSideNavBarPadding provides sideNavPadding,
                        LocalTopBarPadding provides if (allowBackdropUnderTopBar) innerPadding.calculateTopPadding() else 0.dp,
                        LocalTopBarBlurState provides topBarBlurState,
                        LocalIsCompact provides isCompact
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(if (needsTopStatusBarPadding) Modifier.statusBarsPadding() else Modifier)
                                .hazeSource(hazeState)
                        ) {
                            content()
                        }
                    }

                    if (isCompact) {
                        val backgroundColor = MaterialTheme.colorScheme.background
                        val tintAlpha = if (backgroundColor.luminance() >= 0.5f) 0.35f else 0.45f
                        val bottomBlurStyle = remember(backgroundColor, tintAlpha) {
                            HazeBlurStyle {
                                blurEnabled(true)
                                blurRadius(22.dp)
                                backgroundColor(Color.Transparent)
                                colorEffects(
                                    listOf(
                                        HazeColorEffect.tint(backgroundColor.copy(alpha = tintAlpha))
                                    )
                                )
                                fallbackColorEffect(
                                    HazeColorEffect.tint(backgroundColor.copy(alpha = 0.85f))
                                )
                                progressive(
                                    HazeProgressive.verticalGradient(
                                        easing = EaseInOut,
                                        startIntensity = 0f,
                                        endIntensity = 1f
                                    )
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .hazeBlur(
                                    input = HazeInput.Backdrop(hazeState),
                                    style = bottomBlurStyle
                                )
                                .background(
                                    Brush.verticalGradient(
                                        0f to Color.Transparent,
                                        0.38f to backgroundColor.copy(alpha = 0.14f),
                                        1f to backgroundColor.copy(alpha = 0.62f)
                                    )
                                )
                                .navigationBarsPadding()
                                .height(92.dp)
                        )

                        // Floating Navigation Bar anchored at bottom with shadow clearance space
                        FloatingNavigationBar(
                            currentTab = currentTab,
                            onTabSelected = onTabSelected,
                            hazeState = hazeState,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(start = 12.dp, end = 16.dp)
                        )
                    }
                }
            }

            if (!isCompact) {
                // Medium (default rail) & Expanded (default drawer) overlay content so backgrounds extend underneath
                SharedTransitionLayout(
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    AnimatedContent(
                        targetState = isDrawerExpanded,
                        transitionSpec = {
                            (fadeIn(animationSpec = tween(220, delayMillis = 60)) togetherWith
                                    fadeOut(animationSpec = tween(160)))
                                .using(SizeTransform(clip = false))
                        },
                        label = "DrawerRailTransition"
                    ) { expanded ->
                        CompositionLocalProvider(
                            LocalSharedTransitionScope provides this@SharedTransitionLayout,
                            LocalNavAnimatedVisibilityScope provides this@AnimatedContent
                        ) {
                            if (expanded) {
                                AdaptiveNavigationDrawer(
                                    currentTab = currentTab,
                                    onTabSelected = onTabSelected,
                                    onLogout = onLogout,
                                    userName = userName,
                                    userEmail = userEmail,
                                    isDarkThemeMode = themeMode,
                                    hazeState = hazeState,
                                    onCollapse = { isDrawerExpanded = false }
                                )
                            } else {
                                AdaptiveNavigationRail(
                                    currentTab = currentTab,
                                    onTabSelected = onTabSelected,
                                    onLogout = onLogout,
                                    isDarkThemeMode = themeMode,
                                    hazeState = hazeState,
                                    onExpand = { isDrawerExpanded = true }
                                )
                            }
                        }
                    }
                }

                // Desktop & Tablet: Icon-only Dark Mode toggle and Settings button with right padding for Windows caption buttons
                if (!isSettingsOpen) {
                    val hasCaptionButtons = getPlatform().hasWindowCaptionButtons
                    val controlsModifier = if (hasCaptionButtons) {
                        Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 138.dp)
                            .height(32.dp)
                    } else {
                        Modifier
                            .align(Alignment.TopEnd)
                            .statusBarsPadding()
                            .padding(top = 8.dp, end = 16.dp)
                    }
                    DesktopTopActionControls(
                        isDarkTheme = isDarkTheme,
                        onToggleDarkTheme = onToggleDarkTheme,
                        onOpenSettings = onOpenSettings,
                        modifier = controlsModifier
                    )
                }
            }
        }
    }
}

/**
 * Floating icon-only Dark Mode toggle & Settings controls matching Windows caption button style.
 */
@Composable
fun DesktopTopActionControls(
    isDarkTheme: Boolean,
    onToggleDarkTheme: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CaptionActionButton(
            isDarkTheme = isDarkTheme,
            onClick = onToggleDarkTheme
        ) {
            Icon(
                painter = if (isDarkTheme) painterResource(Res.drawable.fluent_weather_sunny_light) else painterResource(
                    Res.drawable.fluent_weather_moon_light
                ),
                contentDescription = if (isDarkTheme) "Switch to Light Mode" else "Switch to Dark Mode",
                tint = if (isDarkTheme) Color.White else Color.Black,
                modifier = Modifier.size(16.dp)
            )
        }

        CaptionActionButton(
            isDarkTheme = isDarkTheme,
            onClick = onOpenSettings
        ) {
            Icon(
                painter = painterResource(Res.drawable.fluent_settings_light),
                contentDescription = "Settings",
                tint = if (isDarkTheme) Color.White else Color.Black,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun CaptionActionButton(
    isDarkTheme: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()

    val backgroundColor = when {
        isPressed -> if (isDarkTheme) Color(0x0AFFFFFF) else Color(0x06000000)
        isHovered -> if (isDarkTheme) Color(0x0FFFFFFF) else Color(0x09000000)
        else -> Color.Transparent
    }

    Box(
        modifier = modifier
            .background(backgroundColor)
            .size(46.dp, 34.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

/**
 * Mobile-only Top Header containing IQ Logo (without text), Streak, XP, and Settings icon arranged with SpaceAround.
 */
@Composable
fun TopHeaderAppLogoAndStats(
    isDarkTheme: Boolean = false,
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier,
    hazeState: HazeState? = LocalHazeState.current,
    scrollBlurState: TopBarBlurState? = null
) {
    val activeHaze = hazeState ?: LocalHazeState.current
    val surfaceColor = MaterialTheme.colorScheme.surface
    val dividerColor = MaterialTheme.colorScheme.outlineVariant
    val tintAlpha = if (surfaceColor.luminance() >= 0.5f) 0.62f else 0.72f

    val blurStyle = if (scrollBlurState != null) {
        remember(surfaceColor, tintAlpha, scrollBlurState) {
            HazeBlurStyle {
                val progress = scrollBlurState.progressState?.value ?: 0f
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
    } else {
        remember { HazeBlurStyle { blurRadius(18.dp) } }
    }

    val topBarModifier = if (activeHaze != null) {
        modifier
            .fillMaxWidth()
            .hazeBlur(
                input = HazeInput.Backdrop(activeHaze),
                style = blurStyle
            )
    } else {
        modifier.fillMaxWidth()
    }

    Surface(
        modifier = topBarModifier,
        color = Color.Transparent,
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. IQ Logo (no text)
                IqLogo(
                    modifier = Modifier.height(32.dp),
                    isDarkTheme = isDarkTheme
                )

                // 2. Streak Pill
                Row(
                    modifier = Modifier.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = "Streak",
                        tint = Flame,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "21",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Flame,
                        maxLines = 1
                    )
                }

                // 3. XP Pill
                Row(
                    modifier = Modifier.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.bxs__bolt),
                        contentDescription = "XP",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "1,250",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                }

                // 4. Settings Icon Button
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable(
                            role = Role.Button,
                            onClick = onOpenSettings
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            if (scrollBlurState != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .graphicsLayer { alpha = 0.35f * (scrollBlurState.progressState?.value ?: 0f) }
                        .background(dividerColor)
                )
            }
        }
    }
}
