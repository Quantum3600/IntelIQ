package com.techbrains.inteliq.presentation.learn.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.capsule.ContinuousCapsule
import com.kyant.capsule.ContinuousRoundedRectangle
import com.techbrains.inteliq.presentation.learn.LearnCourseTrack
import com.techbrains.inteliq.presentation.learn.LearnModuleNode
import com.techbrains.inteliq.presentation.learn.LearnModuleStatus
import com.techbrains.inteliq.presentation.practice.StreakAndXpSummary
import com.techbrains.inteliq.presentation.practice.components.StreakAndXpCard
import com.techbrains.inteliq.presentation.theme.Flame
import com.techbrains.inteliq.presentation.theme.MasteryMoss

@Composable
fun LearnSidebarPanel(
    streakAndXp: StreakAndXpSummary,
    track: LearnCourseTrack,
    module: LearnModuleNode?,
    onStartModule: (LearnModuleNode) -> Unit,
    onJumpToQuiz: (LearnModuleNode) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StreakAndXpCard(summary = streakAndXp)

        if (module != null) {
            CurrentModuleDetailCard(
                track = track,
                module = module,
                onStartModule = { onStartModule(module) },
                onJumpToQuiz = { onJumpToQuiz(module) }
            )
        }
    }
}

@Composable
fun CurrentModuleDetailCard(
    track: LearnCourseTrack,
    module: LearnModuleNode,
    onStartModule: () -> Unit,
    onJumpToQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val isLocked = module.status == LearnModuleStatus.LOCKED
    val isCompleted = module.status == LearnModuleStatus.MASTERED || module.status == LearnModuleStatus.SOLVED
    val chapter = track.chapters.firstOrNull { it.id == module.chapterId }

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
            // Top Eyebrow + Mastery Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = ContinuousCapsule,
                    color = colors.primaryContainer
                ) {
                    Text(
                        text = "CH ${chapter?.number ?: 1} · NODE ${module.number}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = ContinuousCapsule,
                    color = module.masteryBand.color.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, module.masteryBand.color.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "${module.masteryPercent}% · ${module.masteryBand.label}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = module.masteryBand.color,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            // Module Title & Description
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = module.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                Text(
                    text = module.description,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = colors.onSurfaceVariant
                )
            }

            // Meta Chips (Duration, XP, Kind)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ModuleMetaChip(
                    icon = Icons.Rounded.Schedule,
                    text = "${module.estimatedMinutes} min",
                    tint = colors.onSurfaceVariant
                )
                ModuleMetaChip(
                    icon = Icons.Rounded.Bolt,
                    text = "+${module.xpReward} XP",
                    tint = Flame
                )
                ModuleMetaChip(
                    icon = Icons.Rounded.AutoAwesome,
                    text = module.kind.label,
                    tint = colors.primary
                )
            }

            // Core Formula Preview Box
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = ContinuousRoundedRectangle(16.dp),
                color = colors.surfaceContainer
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = module.formulaTitle.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        color = colors.primary
                    )
                    Text(
                        text = module.formulaText,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurface,
                        lineHeight = 18.sp
                    )
                }
            }

            // Lesson -> Quiz Pathway Preview
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "MODULE PATHWAY",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    color = colors.onSurfaceVariant
                )
                ModulePathStepRow(
                    stepNumber = "1",
                    title = "Concept & Formula Material",
                    subtitle = module.conceptTitle,
                    icon = Icons.Rounded.AutoStories,
                    isDone = isCompleted,
                    isNext = !isCompleted && !isLocked
                )
                ModulePathStepRow(
                    stepNumber = "2",
                    title = "Worked Example (${module.workedExampleSteps.size} steps)",
                    subtitle = module.workedExamplePrompt,
                    icon = Icons.Rounded.CheckCircle,
                    isDone = isCompleted,
                    isNext = false
                )
                ModulePathStepRow(
                    stepNumber = "3",
                    title = "Adaptive Mastery Quiz",
                    subtitle = "Skill: ${module.skillName}",
                    icon = Icons.Rounded.Quiz,
                    isDone = isCompleted,
                    isNext = false
                )
            }

            if (module.dktRecommendationReason != null) {
                Surface(
                    shape = ContinuousRoundedRectangle(12.dp),
                    color = colors.primaryContainer.copy(alpha = 0.45f)
                ) {
                    Text(
                        text = module.dktRecommendationReason,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = colors.outlineVariant.copy(alpha = 0.4f))

            // Start & Quiz Redirect Buttons
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onStartModule,
                    enabled = !isLocked,
                    modifier = Modifier.fillMaxWidth(),
                    shape = ContinuousCapsule,
                    contentPadding = PaddingValues(vertical = 13.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCompleted) MasteryMoss else colors.primary,
                        contentColor = if (isCompleted) Color.White else colors.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = if (isLocked) Icons.Rounded.Lock else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            isLocked -> "Complete Previous Node to Unlock"
                            isCompleted -> "Review Material & Quiz"
                            else -> "Start Learning Material"
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (!isLocked) {
                    OutlinedButton(
                        onClick = onJumpToQuiz,
                        modifier = Modifier.fillMaxWidth(),
                        shape = ContinuousCapsule,
                        contentPadding = PaddingValues(vertical = 10.dp),
                        border = BorderStroke(1.dp, colors.outlineVariant)
                    ) {
                        Text(
                            text = "Jump Directly to Module Quiz",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = colors.onSurface,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModuleMetaChip(
    icon: ImageVector,
    text: String,
    tint: Color
) {
    Surface(
        shape = ContinuousCapsule,
        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ModulePathStepRow(
    stepNumber: String,
    title: String,
    subtitle: String,
    icon: ImageVector,
    isDone: Boolean,
    isNext: Boolean
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = ContinuousRoundedRectangle(14.dp),
        color = when {
            isNext -> colors.primaryContainer.copy(alpha = 0.55f)
            isDone -> MasteryMoss.copy(alpha = 0.10f)
            else -> colors.surface
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isDone -> MasteryMoss
                            isNext -> colors.primary
                            else -> colors.surfaceContainerHighest
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stepNumber,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDone || isNext) Color.White else colors.onSurfaceVariant
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isDone) MasteryMoss else if (isNext) colors.primary else colors.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun LearnMobileStickyModuleBar(
    streakDays: Int,
    totalXp: Int,
    module: LearnModuleNode,
    onOpenModal: () -> Unit,
    onQuickStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onOpenModal,
        modifier = modifier.fillMaxWidth(),
        shape = ContinuousRoundedRectangle(24.dp),
        color = colors.surfaceContainerHigh,
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${streakDays}d streak · $totalXp XP",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Flame
                    )
                    Text(
                        text = "• Tap for details",
                        fontSize = 11.sp,
                        color = colors.onSurfaceVariant
                    )
                }
                Text(
                    text = module.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = if (module.isInteractable) onQuickStart else onOpenModal,
                shape = ContinuousCapsule,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                )
            ) {
                Text(
                    text = if (module.isInteractable) "Start" else "Details",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
