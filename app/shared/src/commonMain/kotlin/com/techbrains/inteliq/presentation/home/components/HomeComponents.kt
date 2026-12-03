package com.techbrains.inteliq.presentation.home.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.capsule.ContinuousCapsule
import com.kyant.capsule.ContinuousRoundedRectangle
import com.techbrains.inteliq.domain.model.LocalAttemptRecord
import com.techbrains.inteliq.presentation.discover.DiscoverCourse
import com.techbrains.inteliq.presentation.home.HomeDailyQuest
import com.techbrains.inteliq.presentation.home.HomeWeakSkillFocus
import com.techbrains.inteliq.presentation.learn.LearnCourseTrack
import com.techbrains.inteliq.presentation.learn.LearnModuleNode
import com.techbrains.inteliq.presentation.learn.LearnModuleStatus
import com.techbrains.inteliq.presentation.practice.PracticeProblem
import com.techbrains.inteliq.presentation.practice.ProblemStatus
import com.techbrains.inteliq.presentation.practice.StreakAndXpSummary
import com.techbrains.inteliq.presentation.profile.components.LeaderboardEntry
import com.techbrains.inteliq.presentation.profile.components.WeeklyLeaderboardDefaults
import com.techbrains.inteliq.presentation.theme.Flame
import com.techbrains.inteliq.presentation.theme.MasteryAmber
import com.techbrains.inteliq.presentation.theme.MasteryClay
import com.techbrains.inteliq.presentation.theme.MasteryMoss
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import inteliq.app.shared.generated.resources.Res
import inteliq.app.shared.generated.resources.fredoka_variable_font_wdth_wght
import io.github.quantum3600.stardust.stardustMeshAnimation
import org.jetbrains.compose.resources.Font

@Composable
fun HomeGreetingBanner(
    userName: String,
    streakAndXp: StreakAndXpSummary,
    activeCourseTitle: String,
    onContinueJourney: () -> Unit,
    modifier: Modifier = Modifier,
    activeModuleTitle: String? = null,
    trackProgress: Float = 0f,
    hazeState: HazeState? = null
) {
    val colors = MaterialTheme.colorScheme
    val firstName = userName.trim().substringBefore(" ").ifBlank { "Student" }
    val isLight = colors.surface.luminance() >= 0.5f
    val cardShape = ContinuousRoundedRectangle(30.dp)

    val blurStyle = remember(colors.surface, isLight) {
        HazeBlurStyle {
            blurEnabled(true)
            blurRadius(40.dp)
            backgroundColor(Color.Transparent)
            colorEffects(
                listOf(
                    HazeColorEffect.tint(
                        colors.surface.copy(alpha = if (isLight) 0.22f else 0.14f)
                    )
                )
            )
            fallbackColorEffect(
                HazeColorEffect.tint(
                    colors.surface.copy(alpha = if (isLight) 0.65f else 0.54f)
                )
            )
        }
    }

    val wideFontFamily = FontFamily(
        Font(
            resource = Res.font.fredoka_variable_font_wdth_wght,
            weight = FontWeight.Bold,
            style = FontStyle.Normal,
            variationSettings = FontVariation.Settings(
                FontVariation.width(118f),
                FontVariation.weight(700)
            )
        )
    )

    val cardModifier = if (hazeState != null) {
        modifier
            .fillMaxWidth()
            .clip(cardShape)
            .hazeBlur(
                input = HazeInput.Backdrop(hazeState),
                style = blurStyle
            )
    } else {
        modifier
            .fillMaxWidth()
            .clip(cardShape)
    }

    val glassSheen = Brush.verticalGradient(
        colors = listOf(
            colors.surface.copy(alpha = if (isLight) 0.20f else 0.14f),
            colors.surface.copy(alpha = if (isLight) 0.08f else 0.06f)
        )
    )

    Surface(
        modifier = cardModifier,
        shape = cardShape,
        color = if (hazeState != null) Color.Transparent else colors.surfaceContainerLow.copy(alpha = 0.72f),
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(glassSheen)
        ) {
            // Subtle architectural orbital arcs in top-right corner
            Canvas(modifier = Modifier.matchParentSize()) {
                val anchor = Offset(size.width * 0.92f, size.height * 0.14f)
                drawCircle(
                    color = colors.primary.copy(alpha = if (isLight) 0.12f else 0.16f),
                    radius = size.minDimension * 0.62f,
                    center = anchor,
                    style = Stroke(width = 1.dp.toPx())
                )
                drawCircle(
                    color = colors.onSurface.copy(alpha = if (isLight) 0.06f else 0.08f),
                    radius = size.minDimension * 0.92f,
                    center = anchor,
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(MasteryMoss)
                            )
                            Text(
                                text = "TODAY'S BRIEF",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.1.sp,
                                color = colors.onSurface.copy(alpha = 0.72f)
                            )
                        }

                        Text(
                            text = "Welcome back, $firstName",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = wideFontFamily
                            ),
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        val subtitleText = if (!activeModuleTitle.isNullOrBlank()) {
                            "Up next in $activeCourseTitle · $activeModuleTitle"
                        } else {
                            "Continue $activeCourseTitle and hit today's XP goal."
                        }
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    DailyXpGoalRing(
                        earned = streakAndXp.dailyXpEarned,
                        goal = streakAndXp.dailyXpGoal,
                        isLight = isLight
                    )
                }

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val isWideControlRow = maxWidth >= 520.dp
                    val trackPercent = "${(trackProgress.coerceIn(0f, 1f) * 100).toInt()}%"

                    if (isWideControlRow) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            WelcomeTelemetryDock(
                                streakDays = streakAndXp.streakDays,
                                totalXp = streakAndXp.totalXp,
                                trackPercent = trackPercent,
                                isLight = isLight,
                                modifier = Modifier.weight(1f)
                            )

                            Button(
                                onClick = onContinueJourney,
                                shape = ContinuousCapsule,
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primary,
                                    contentColor = colors.onPrimary
                                )
                            ) {
                                Text(
                                    text = "Resume Journey",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            WelcomeTelemetryDock(
                                streakDays = streakAndXp.streakDays,
                                totalXp = streakAndXp.totalXp,
                                trackPercent = trackPercent,
                                isLight = isLight,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = onContinueJourney,
                                modifier = Modifier.fillMaxWidth(),
                                shape = ContinuousCapsule,
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 13.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primary,
                                    contentColor = colors.onPrimary
                                )
                            ) {
                                Text(
                                    text = "Resume Journey",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyXpGoalRing(
    earned: Int,
    goal: Int,
    isLight: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val targetFraction = if (goal > 0) (earned.toFloat() / goal.toFloat()).coerceIn(0f, 1f) else 0f
    val animatedSweep by animateFloatAsState(
        targetValue = targetFraction * 360f,
        animationSpec = tween(durationMillis = 700),
        label = "DailyXpRingSweep"
    )

    Box(
        modifier = modifier.size(78.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokeWidth = 7.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = colors.onSurface.copy(alpha = if (isLight) 0.10f else 0.14f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        colors.primary,
                        colors.tertiary,
                        colors.primary
                    )
                ),
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$earned",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.onSurface,
                lineHeight = 16.sp
            )
            Text(
                text = "/$goal XP",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurfaceVariant,
                lineHeight = 11.sp
            )
        }
    }
}

@Composable
private fun WelcomeTelemetryDock(
    streakDays: Int,
    totalXp: Int,
    trackPercent: String,
    isLight: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val dividerColor = colors.onSurface.copy(alpha = if (isLight) 0.12f else 0.14f)

    Surface(
        modifier = modifier,
        shape = ContinuousRoundedRectangle(20.dp),
        color = colors.surface.copy(alpha = if (isLight) 0.22f else 0.14f),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(vertical = 10.dp, horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TelemetryDockCell(
                icon = Icons.Rounded.LocalFireDepartment,
                iconTint = Flame,
                value = "${streakDays}d",
                label = "STREAK",
                modifier = Modifier.weight(1f)
            )

            VerticalDivider(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(vertical = 4.dp),
                thickness = 0.75.dp,
                color = dividerColor
            )

            TelemetryDockCell(
                icon = Icons.Rounded.Bolt,
                iconTint = MasteryAmber,
                value = "$totalXp",
                label = "TOTAL XP",
                modifier = Modifier.weight(1f)
            )

            VerticalDivider(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(vertical = 4.dp),
                thickness = 0.75.dp,
                color = dividerColor
            )

            TelemetryDockCell(
                icon = Icons.Rounded.Route,
                iconTint = MasteryMoss,
                value = trackPercent,
                label = "TRACK",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TelemetryDockCell(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
                maxLines = 1
            )
        }
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.7.sp,
            color = colors.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeCurrentCoursePathCard(
    track: LearnCourseTrack,
    onContinueModule: (LearnModuleNode) -> Unit,
    onOpenFullRoadmap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val animatedProgress by animateFloatAsState(
        targetValue = track.progress,
        animationSpec = WavyProgressIndicatorDefaults.ProgressAnimationSpec,
        label = "HomeCourseProgress"
    )

    val allModules = track.allModules
    val activeModule = track.currentActiveModule ?: allModules.firstOrNull()
    val activeIdx = activeModule?.let { active -> allModules.indexOfFirst { it.id == active.id } } ?: 0
    val startIdx = (activeIdx - 1).coerceAtLeast(0)
    val shortPathNodes = allModules.drop(startIdx).take(3)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = ContinuousRoundedRectangle(26.dp),
        color = colors.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(track.accentColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Route,
                            contentDescription = null,
                            tint = track.accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "CURRENT COURSE & SHORT PATH",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                            color = track.accentColor
                        )
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                TextButton(onClick = onOpenFullRoadmap) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Full Path",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Progress Bar
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${track.completedModulesCount} / ${track.totalModulesCount} modules completed",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = "${track.progressPercent}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary
                    )
                }
                LinearWavyProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.fillMaxWidth(),
                    color = colors.primary,
                    trackColor = colors.surfaceContainerHighest,
                    amplitude = { p -> if (p <= 0.01f || p >= 0.99f) 0f else 1f },
                    wavelength = 28.dp,
                    waveSpeed = 18.dp
                )
            }

            // Short Connected 3-Node Journey Strip
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                shortPathNodes.forEachIndexed { index, node ->
                    val isCurrent = node.id == activeModule?.id
                    val isDone = node.status == LearnModuleStatus.MASTERED || node.status == LearnModuleStatus.SOLVED
                    val isLocked = node.status == LearnModuleStatus.LOCKED

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Timeline connector + node circle
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isCurrent -> colors.primary
                                            isDone -> MasteryMoss
                                            else -> colors.surfaceContainerHighest
                                        }
                                    )
                                    .then(
                                        if (isCurrent) {
                                            Modifier.border(2.dp, colors.primaryContainer, CircleShape)
                                        } else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when {
                                        isCurrent -> Icons.Rounded.PlayArrow
                                        isDone -> Icons.Rounded.Check
                                        isLocked -> Icons.Rounded.Lock
                                        else -> Icons.Rounded.Star
                                    },
                                    contentDescription = null,
                                    tint = when {
                                        isCurrent -> colors.onPrimary
                                        isDone -> Color.White
                                        else -> colors.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            if (index < shortPathNodes.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .width(2.5.dp)
                                        .height(14.dp)
                                        .background(
                                            if (isDone) MasteryMoss.copy(alpha = 0.65f)
                                            else colors.outlineVariant.copy(alpha = 0.6f)
                                        )
                                )
                            }
                        }

                        // Node Row Card
                        Surface(
                            onClick = { if (!isLocked) onContinueModule(node) else onOpenFullRoadmap() },
                            modifier = Modifier.weight(1f),
                            shape = ContinuousRoundedRectangle(16.dp),
                            color = when {
                                isCurrent -> colors.primaryContainer.copy(alpha = 0.55f)
                                isDone -> colors.surfaceContainer
                                else -> colors.surface
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isCurrent) "NEXT MILESTONE" else node.status.label.uppercase(),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when {
                                                isCurrent -> colors.primary
                                                isDone -> MasteryMoss
                                                else -> colors.onSurfaceVariant
                                            }
                                        )
                                        Text(
                                            text = "• ${node.masteryPercent}% mastery",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = node.masteryBand.color
                                        )
                                    }
                                    Text(
                                        text = node.title,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                if (isCurrent) {
                                    Surface(
                                        shape = ContinuousCapsule,
                                        color = colors.primary
                                    ) {
                                        Text(
                                            text = "Continue",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.onPrimary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "+${node.xpReward} XP",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDone) MasteryMoss else colors.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomePotdCard(
    problem: PracticeProblem,
    onSolveClick: () -> Unit,
    onOpenPracticeTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val isSolved = problem.status == ProblemStatus.SOLVED

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = ContinuousRoundedRectangle(26.dp),
        color = colors.primaryContainer.copy(alpha = 0.34f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "PROBLEM OF THE DAY",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = colors.primary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = ContinuousCapsule,
                        color = problem.difficulty.color.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = problem.difficulty.label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = problem.difficulty.color,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Surface(
                        shape = ContinuousCapsule,
                        color = colors.primary.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "+${problem.xpReward} XP",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Text(
                text = "Q${problem.number}. ${problem.title}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 22.sp,
                color = colors.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                problem.topics.firstOrNull()?.let { topic ->
                    Surface(
                        shape = ContinuousCapsule,
                        color = colors.surface.copy(alpha = 0.85f)
                    ) {
                        Text(
                            text = topic,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                } ?: Spacer(modifier = Modifier.width(1.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onOpenPracticeTab,
                        shape = ContinuousCapsule,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        border = BorderStroke(1.dp, colors.outlineVariant)
                    ) {
                        Text("All Sheets", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = onSolveClick,
                        shape = ContinuousCapsule,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSolved) MasteryMoss else colors.primary,
                            contentColor = if (isSolved) Color.White else colors.onPrimary
                        )
                    ) {
                        Text(
                            text = if (isSolved) "Solved · Review" else "Solve POTD",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomeDailyQuestsCard(
    quests: List<HomeDailyQuest>,
    onQuestClick: (HomeDailyQuest) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val completedCount = quests.count { it.isCompleted }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = ContinuousRoundedRectangle(24.dp),
        color = colors.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daily Quests",
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                Surface(
                    shape = ContinuousCapsule,
                    color = if (completedCount == quests.size) MasteryMoss.copy(alpha = 0.18f) else colors.primaryContainer
                ) {
                    Text(
                        text = "$completedCount/${quests.size} Done",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (completedCount == quests.size) MasteryMoss else colors.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                quests.forEach { quest ->
                    Surface(
                        onClick = { onQuestClick(quest) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = ContinuousRoundedRectangle(16.dp),
                        color = if (quest.isCompleted) MasteryMoss.copy(alpha = 0.10f) else colors.surfaceContainer
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (quest.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.TaskAlt,
                                        contentDescription = null,
                                        tint = if (quest.isCompleted) MasteryMoss else colors.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = quest.title,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            textDecoration = if (quest.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                            color = colors.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = quest.subtitle,
                                            fontSize = 11.sp,
                                            color = colors.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Surface(
                                    shape = ContinuousCapsule,
                                    color = Flame.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "+${quest.xpReward} XP",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Flame,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(6.dp)
                                        .clip(ContinuousCapsule)
                                        .background(colors.surfaceContainerHighest)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(quest.progressFraction)
                                            .height(6.dp)
                                            .clip(ContinuousCapsule)
                                            .background(if (quest.isCompleted) MasteryMoss else colors.primary)
                                    )
                                }
                                Text(
                                    text = "${quest.currentProgress}/${quest.targetProgress}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeWeekStreakLeaderboardCard(
    userName: String,
    streakAndXp: StreakAndXpSummary,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val entries = WeeklyLeaderboardDefaults.entries(userName)
    val dayLetters = listOf("M", "T", "W", "T", "F", "S", "S")

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = ContinuousRoundedRectangle(24.dp),
        color = colors.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Week Streak Header + Rhythm Tiles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Flame.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = Flame,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "${streakAndXp.streakDays}-Day Week Streak",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                        Text(
                            text = "Best record: 45 days · Diamond League",
                            fontSize = 11.sp,
                            color = colors.onSurfaceVariant
                        )
                    }
                }

                TextButton(onClick = onOpenProfile) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Profile", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                dayLetters.forEachIndexed { index, letter ->
                    val done = streakAndXp.weekProgress.getOrElse(index) { false }
                    val isToday = index == 4
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(ContinuousRoundedRectangle(10.dp))
                                .background(
                                    when {
                                        isToday -> colors.primary
                                        done -> Flame.copy(alpha = 0.18f)
                                        else -> colors.surfaceContainerHighest.copy(alpha = 0.7f)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isToday) Icons.Rounded.Bolt else if (done) Icons.Rounded.LocalFireDepartment else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = when {
                                    isToday -> colors.onPrimary
                                    done -> Flame
                                    else -> colors.onSurfaceVariant.copy(alpha = 0.45f)
                                },
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = letter,
                            fontSize = 11.sp,
                            fontWeight = if (isToday || done) FontWeight.Bold else FontWeight.Medium,
                            color = if (isToday) colors.primary else colors.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = colors.outlineVariant.copy(alpha = 0.4f))

            // Compact Weekly Leaderboard Top 5
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = Color(0xFF8B5CF6),
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "Weekly League Leaderboard",
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )
                }

                Surface(
                    shape = ContinuousCapsule,
                    color = Color(0xFF8B5CF6).copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "Top 5",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF8B5CF6),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                entries.forEach { entry ->
                    CompactLeaderboardRow(entry = entry, onClick = onOpenProfile)
                }
            }
        }
    }
}

@Composable
private fun CompactLeaderboardRow(
    entry: LeaderboardEntry,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = ContinuousRoundedRectangle(14.dp),
        color = if (entry.isCurrentUser) colors.primaryContainer.copy(alpha = 0.65f) else colors.surfaceContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "#${entry.rank}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (entry.rank <= 3) MasteryAmber else colors.onSurfaceVariant,
                modifier = Modifier.width(24.dp)
            )

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(entry.avatarColor.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = entry.initials,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = entry.avatarColor
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (entry.isCurrentUser) "${entry.name} (You)" else entry.name,
                    fontSize = 12.sp,
                    fontWeight = if (entry.isCurrentUser) FontWeight.Bold else FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${entry.streakDays}d streak",
                    fontSize = 10.sp,
                    color = colors.onSurfaceVariant
                )
            }

            Text(
                text = "${entry.weeklyXp} XP",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (entry.isCurrentUser) colors.primary else colors.onSurface
            )
        }
    }
}

@Composable
fun HomePopularCoursesSection(
    courses: List<DiscoverCourse>,
    onCourseClick: (DiscoverCourse) -> Unit,
    onExploreAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Popular Courses",
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBackground
                )
                Text(
                    text = "Top-rated tracks from Discover",
                    fontSize = 12.sp,
                    color = colors.onBackground.copy(alpha = 0.7f)
                )
            }

            TextButton(onClick = onExploreAllClick) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Explore All",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(courses, key = { it.id }) { course ->
                Surface(
                    onClick = { onCourseClick(course) },
                    modifier = Modifier.width(256.dp),
                    shape = ContinuousRoundedRectangle(22.dp),
                    color = colors.surfaceContainerLow
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(92.dp)
                                .stardustMeshAnimation(
                                    2,
                                    2,
                                    colors = course.meshColors,
                                    0.75f,
                                    0.22f,
                                    32
                                )
                                .background(Color(0xFF0F172A).copy(alpha = 0.28f))
                                .padding(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = ContinuousCapsule,
                                        color = Color.Black.copy(alpha = 0.28f)
                                    ) {
                                        Text(
                                            text = course.categoryLabel,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }

                                    Surface(
                                        shape = ContinuousCapsule,
                                        color = Color.Black.copy(alpha = 0.28f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Star,
                                                contentDescription = null,
                                                tint = MasteryAmber,
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Text(
                                                text = "${course.rating}",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = course.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = course.description,
                                fontSize = 12.sp,
                                color = colors.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (course.isEnrolled) {
                                        "${course.progressPercent}% done"
                                    } else {
                                        "${course.modulesCount} modules · ${course.enrolledCountLabel}"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (course.isEnrolled) MasteryMoss else colors.onSurfaceVariant
                                )

                                Surface(
                                    shape = ContinuousCapsule,
                                    color = colors.primaryContainer
                                ) {
                                    Text(
                                        text = if (course.isEnrolled) "Resume" else "Start",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Suggestion 1: DKT Weakest-Skill Smart Focus Card
 */
@Composable
fun HomeSmartMasteryFocusCard(
    weakSkills: List<HomeWeakSkillFocus>,
    onTrainSkill: (HomeWeakSkillFocus) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = ContinuousRoundedRectangle(24.dp),
        color = colors.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(colors.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Psychology,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "DKT SMART FOCUS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                            color = colors.primary
                        )
                        Text(
                            text = "Recommended Skills to Strengthen",
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                weakSkills.forEach { skill ->
                    Surface(
                        onClick = { onTrainSkill(skill) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = ContinuousRoundedRectangle(16.dp),
                        color = colors.surfaceContainer
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = skill.skillName,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${skill.courseShortLabel} · ${skill.band.label}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = skill.band.color
                                    )
                                }

                                Surface(
                                    shape = ContinuousCapsule,
                                    color = skill.band.color.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "${skill.masteryPercent}% (+${skill.weeklyDeltaPercent}%)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = skill.band.color,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(ContinuousCapsule)
                                    .background(colors.surfaceContainerHighest)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(skill.masteryScore.coerceIn(0f, 1f))
                                        .height(7.dp)
                                        .clip(ContinuousCapsule)
                                        .background(skill.band.color)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Suggestion 2: Quick Practice Blitz + Recent Attempt Review Strip
 */
@Composable
fun HomeQuickModesAndActivityRow(
    latestAttempt: LocalAttemptRecord?,
    onOpenPractice: () -> Unit,
    onReviewAttempt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            onClick = onOpenPractice,
            modifier = Modifier.weight(1f),
            shape = ContinuousRoundedRectangle(22.dp),
            color = colors.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FitnessCenter,
                        contentDescription = null,
                        tint = MasteryMoss,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "PRACTICE ARENA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MasteryMoss
                    )
                }
                Text(
                    text = "Timed Drill & Problem Sheets",
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Filter by skill & difficulty",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primary
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        Surface(
            onClick = {
                if (latestAttempt != null) onReviewAttempt(latestAttempt.questionId)
                else onOpenPractice()
            },
            modifier = Modifier.weight(1f),
            shape = ContinuousRoundedRectangle(22.dp),
            color = colors.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = if (latestAttempt?.isCorrect == false) MasteryClay else colors.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "RECENT ATTEMPT",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (latestAttempt?.isCorrect == false) MasteryClay else colors.primary
                    )
                }
                Text(
                    text = latestAttempt?.skillName ?: "Start your first question",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (latestAttempt != null) {
                            val resultTag = if (latestAttempt.isCorrect) "Solved" else "Retry"
                            "$resultTag · +${latestAttempt.xpEarned} XP"
                        } else {
                            "Pick a warmup problem"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurfaceVariant
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}
