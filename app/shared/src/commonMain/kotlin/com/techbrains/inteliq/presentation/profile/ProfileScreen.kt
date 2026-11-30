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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techbrains.inteliq.presentation.navigation.LocalBottomNavBarPadding
import com.techbrains.inteliq.presentation.profile.components.DifficultyMasteryCard
import com.techbrains.inteliq.presentation.profile.components.HeatmapCard
import com.techbrains.inteliq.presentation.profile.components.HeatmapData
import com.techbrains.inteliq.presentation.navigation.BackHandler
import com.techbrains.inteliq.presentation.profile.components.ProfileCard
import com.techbrains.inteliq.presentation.profile.components.TopicMasteryCard
import com.techbrains.inteliq.presentation.theme.IntelIQTheme
import com.techbrains.inteliq.presentation.theme.ThemeState
import io.github.quantum3600.stardust.StardustMesh
import io.github.quantum3600.stardust.stardust
import io.github.quantum3600.stardust.utils.rememberSimplexAnimatedMesh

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
    heatmapData: HeatmapData? = null
) {
    var pageMode by remember { mutableStateOf(ProfilePageMode.PROFILE_OVERVIEW) }

    BackHandler(enabled = pageMode == ProfilePageMode.SETTINGS) {
        pageMode = ProfilePageMode.PROFILE_OVERVIEW
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AnimatedContent(
            targetState = pageMode,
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
                        onOpenSettings = { pageMode = ProfilePageMode.SETTINGS }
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
    onOpenSettings: () -> Unit
) {
    val scrollState = rememberScrollState()

    val w = 4
    val h = 4
    val dynamicMeshPalette = remember(seedColor) {
        generateMeshMatrixFromSeed(seedColor, w, h)
    }
    val anim = rememberSimplexAnimatedMesh(
        w,
        h,
        dynamicMeshPalette,
        animationSpeed = 1.5f,
        noiseIntensity = 0.6f
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // Top Section with Animated StardustMesh + Linear Gradient Mask covering bottom 80%
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                // 1. Animated Stardust Mesh Background dynamically generated from seedColor
                StardustMesh(
                    modifier = Modifier
                        .matchParentSize()
                        .stardust(intensity = 0.8f),
                    width = w,
                    height = h,
                    state = anim.state
                )

                // 2. Linear Gradient Mask fading out smoothly towards bottom
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            brush = Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.Transparent,
                                    0.8f to MaterialTheme.colorScheme.background,
                                    1.0f to MaterialTheme.colorScheme.background
                                )
                            )
                        )
                )

                // 3. Top Header Row & Profile Card content
                Column(
                    modifier = Modifier.statusBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    // Top Header Row with Settings Button on Top Right
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Profile",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        // Settings Button on Top Right
                        Surface(
                            onClick = onOpenSettings,
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Settings",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    ProfileCard(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        name = userName,
                        username = userEmail,
                        onSettingsClick = onOpenSettings
                    )
                }
            }

            // Remaining cards below the top header/profile section
            Column(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
                    .padding(top = 20.dp, bottom = 24.dp + LocalBottomNavBarPadding.current),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.Start
            ) {
                DifficultyMasteryCard(modifier = Modifier.padding(horizontal = 16.dp))

                TopicMasteryCard(modifier = Modifier.padding(horizontal = 16.dp))

                HeatmapCard(modifier = Modifier.padding(horizontal = 16.dp), data = heatmapData)
            }
        }
    }
}

private fun generateMeshMatrixFromSeed(seedColor: Color, width: Int = 4, height: Int = 4): List<Color> {
    val hsv = FloatArray(3)
    rgbToHsv(seedColor.red, seedColor.green, seedColor.blue, hsv)
    val baseHue = hsv[0]
    val baseSat = hsv[1].coerceAtLeast(0.6f)
    val baseVal = hsv[2].coerceAtLeast(0.75f)

    val list = ArrayList<Color>(width * height)
    for (row in 0 until height) {
        for (col in 0 until width) {
            val colFraction = if (width > 1) col.toFloat() / (width - 1) else 0.5f
            val rowFraction = if (height > 1) row.toFloat() / (height - 1) else 0.5f

            // Wide horizontal (±70°) and vertical (±45°) hue spread for a prominent multi-tone animated gradient
            val hueOffset = (colFraction - 0.5f) * 120f + (rowFraction - 0.5f) * 120f
            val hue = (baseHue + hueOffset + 3600f) % 360f

            // High saturation and brightness for rich, vibrant palette colors
            val sat = (baseSat * (0.80f + 0.20f * colFraction - 0.08f * rowFraction)).coerceIn(0.65f, 1.0f)
            val value = (baseVal * (0.88f + 0.12f * (1f - colFraction * 0.25f))).coerceIn(0.75f, 1.0f)

            list.add(hsvToColor(hue, sat, value))
        }
    }
    return list
}

private fun rgbToHsv(r: Float, g: Float, b: Float, hsv: FloatArray) {
    val max = maxOf(r, maxOf(g, b))
    val min = minOf(r, minOf(g, b))
    val delta = max - min

    hsv[2] = max

    if (max != 0f) {
        hsv[1] = delta / max
    } else {
        hsv[1] = 0f
        hsv[0] = 0f
        return
    }

    if (delta == 0f) {
        hsv[0] = 0f
    } else {
        hsv[0] = when (max) {
            r -> (g - b) / delta + (if (g < b) 6f else 0f)
            g -> (b - r) / delta + 2f
            else -> (r - g) / delta + 4f
        } * 60f
    }
}

private fun hsvToColor(h: Float, s: Float, v: Float): Color {
    val c = v * s
    val x = c * (1f - kotlin.math.abs((h / 60f) % 2f - 1f))
    val m = v - c

    val (r1, g1, b1) = when ((h / 60f).toInt() % 6) {
        0 -> Triple(c, x, 0f)
        1 -> Triple(x, c, 0f)
        2 -> Triple(0f, c, x)
        3 -> Triple(0f, x, c)
        4 -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }

    return Color(
        red = (r1 + m).coerceIn(0f, 1f),
        green = (g1 + m).coerceIn(0f, 1f),
        blue = (b1 + m).coerceIn(0f, 1f),
        alpha = 1f
    )
}

@Preview
@Composable
fun ProfileScreenPreview() {
    IntelIQTheme {
        ProfileScreen()
    }
}
