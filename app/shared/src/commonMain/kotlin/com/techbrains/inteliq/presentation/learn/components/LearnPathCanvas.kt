package com.techbrains.inteliq.presentation.learn.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.capsule.ContinuousCapsule
import com.kyant.capsule.ContinuousRoundedRectangle
import com.techbrains.inteliq.presentation.learn.LearnChapter
import com.techbrains.inteliq.presentation.learn.LearnCourseTrack
import com.techbrains.inteliq.presentation.learn.LearnModuleKind
import com.techbrains.inteliq.presentation.learn.LearnModuleNode
import com.techbrains.inteliq.presentation.learn.LearnModuleStatus
import com.techbrains.inteliq.presentation.theme.Flame
import com.techbrains.inteliq.presentation.theme.MasteryAmber
import com.techbrains.inteliq.presentation.theme.MasteryMoss
import kotlin.math.roundToInt

@Composable
fun LearnRoadCanvasSection(
    track: LearnCourseTrack,
    selectedModuleId: String?,
    onNodeClick: (LearnModuleNode) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = ContinuousRoundedRectangle(28.dp),
        color = colors.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Road Legend Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Learning Roadmap",
                        style = MaterialTheme.typography.titleLarge,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )
                    Text(
                        text = "Tap any node to inspect material or launch its quiz",
                        fontSize = 12.sp,
                        color = colors.onSurfaceVariant
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RoadLegendPill(color = MasteryMoss, label = "Done")
                    RoadLegendPill(color = colors.primary, label = "Active")
                    RoadLegendPill(color = colors.outlineVariant, label = "Locked")
                }
            }

            // Chapters & Winding Nodes
            track.chapters.forEach { chapter ->
                ChapterRoadBlock(
                    chapter = chapter,
                    selectedModuleId = selectedModuleId,
                    onNodeClick = onNodeClick
                )
            }
        }
    }
}

@Composable
private fun RoadLegendPill(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ChapterRoadBlock(
    chapter: LearnChapter,
    selectedModuleId: String?,
    onNodeClick: (LearnModuleNode) -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Duolingo-style Chapter Banner
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = ContinuousRoundedRectangle(20.dp),
            color = chapter.accentColor.copy(alpha = 0.13f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "CHAPTER ${chapter.number} · ${chapter.completedCount}/${chapter.modules.size} MODULES",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = chapter.accentColor
                    )
                    Text(
                        text = chapter.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = chapter.subtitle,
                        fontSize = 12.sp,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Surface(
                    shape = ContinuousCapsule,
                    color = colors.surface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, chapter.accentColor.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = MasteryAmber,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${chapter.totalStars}/${chapter.maxStars}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                    }
                }
            }
        }

        // Winding S-Curve Road Canvas + Positioned Nodes
        val modules = chapter.modules
        val stepHeight: Dp = 148.dp
        val topPadding: Dp = 32.dp
        val nodeBoxWidth: Dp = 156.dp
        val totalHeight = topPadding + (stepHeight * modules.size)

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(totalHeight)
        ) {
            val containerWidth = maxWidth
            val maxSwing = ((containerWidth - nodeBoxWidth) / 2f).coerceAtLeast(0.dp).coerceAtMost(128.dp)

            val completedRoadColor = chapter.accentColor
            val activeRoadColor = colors.primary
            val lockedRoadColor = colors.outlineVariant.copy(alpha = 0.65f)
            val roadEdgeColor = colors.surfaceContainerHighest

            // Background Winding Path Canvas
            Canvas(modifier = Modifier.matchParentSize()) {
                val centerX = size.width / 2f
                val maxSwingPx = maxSwing.toPx()
                val stepPx = stepHeight.toPx()
                val topPx = topPadding.toPx()
                val nodeCenterOffsetY = 46.dp.toPx()

                if (modules.size >= 2) {
                    for (i in 0 until modules.lastIndex) {
                        val current = modules[i]
                        val next = modules[i + 1]

                        val p1 = Offset(
                            x = centerX + (current.roadOffsetFraction * maxSwingPx),
                            y = topPx + (i * stepPx) + nodeCenterOffsetY
                        )
                        val p2 = Offset(
                            x = centerX + (next.roadOffsetFraction * maxSwingPx),
                            y = topPx + ((i + 1) * stepPx) + nodeCenterOffsetY
                        )
                        val midY = (p1.y + p2.y) / 2f

                        val segmentPath = Path().apply {
                            moveTo(p1.x, p1.y)
                            cubicTo(
                                p1.x, midY,
                                p2.x, midY,
                                p2.x, p2.y
                            )
                        }

                        val isCompletedStretch =
                            (current.status == LearnModuleStatus.MASTERED || current.status == LearnModuleStatus.SOLVED) &&
                                next.status != LearnModuleStatus.LOCKED
                        val isActiveStretch =
                            current.status == LearnModuleStatus.CURRENT || next.status == LearnModuleStatus.CURRENT

                        // Outer soft road shoulder
                        drawPath(
                            path = segmentPath,
                            color = roadEdgeColor.copy(alpha = 0.65f),
                            style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Inner road stroke
                        if (isCompletedStretch) {
                            drawPath(
                                path = segmentPath,
                                color = completedRoadColor,
                                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                            )
                        } else if (isActiveStretch) {
                            drawPath(
                                path = segmentPath,
                                color = activeRoadColor.copy(alpha = 0.85f),
                                style = Stroke(
                                    width = 7.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f)
                                )
                            )
                        } else {
                            drawPath(
                                path = segmentPath,
                                color = lockedRoadColor,
                                style = Stroke(
                                    width = 6.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 14f), 0f)
                                )
                            )
                        }
                    }
                }
            }

            // Nodes placed along the exact curve centers
            modules.forEachIndexed { index, node ->
                val yOffset = topPadding + (stepHeight * index)
                val xShift = maxSwing * node.roadOffsetFraction

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(x = xShift, y = yOffset),
                    contentAlignment = Alignment.TopCenter
                ) {
                    RoadModuleNodeItem(
                        node = node,
                        chapterAccent = chapter.accentColor,
                        isSelected = node.id == selectedModuleId,
                        onClick = { onNodeClick(node) },
                        modifier = Modifier.width(nodeBoxWidth)
                    )
                }
            }
        }
    }
}

@Composable
private fun RoadModuleNodeItem(
    node: LearnModuleNode,
    chapterAccent: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val isCurrent = node.status == LearnModuleStatus.CURRENT
    val isCompleted = node.status == LearnModuleStatus.MASTERED || node.status == LearnModuleStatus.SOLVED
    val isLocked = node.status == LearnModuleStatus.LOCKED

    val infiniteTransition = rememberInfiniteTransition(label = "CurrentNodePulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.13f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "NodePulseScale"
    )
    val tooltipBobY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -4f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "TooltipBob"
    )

    val nodeSize = when {
        isCurrent -> 74.dp
        node.kind == LearnModuleKind.BOSS -> 70.dp
        else -> 64.dp
    }

    val nodeFillColor = when {
        isLocked -> colors.surfaceContainerHighest
        isCurrent -> colors.primary
        node.status == LearnModuleStatus.MASTERED -> node.masteryBand.color
        node.status == LearnModuleStatus.SOLVED -> MasteryMoss
        node.kind == LearnModuleKind.BONUS -> Color(0xFF8B5CF6)
        node.kind == LearnModuleKind.BOSS -> Flame
        else -> chapterAccent
    }

    val nodeIconColor = when {
        isLocked -> colors.onSurfaceVariant.copy(alpha = 0.55f)
        isCurrent -> colors.onPrimary
        else -> Color.White
    }

    val nodeIcon = when {
        isLocked -> Icons.Rounded.Lock
        isCurrent -> Icons.Rounded.PlayArrow
        node.kind == LearnModuleKind.BONUS -> Icons.Rounded.CardGiftcard
        node.kind == LearnModuleKind.BOSS -> Icons.Rounded.EmojiEvents
        isCompleted -> Icons.Rounded.Check
        node.kind == LearnModuleKind.THEOREM -> Icons.Rounded.AutoStories
        else -> Icons.Rounded.Psychology
    }

    Column(
        modifier = modifier
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Floating START tooltip above active node
        Box(
            modifier = Modifier.height(26.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isCurrent) {
                Surface(
                    modifier = Modifier.offset { IntOffset(0, tooltipBobY.roundToInt()) },
                    shape = ContinuousCapsule,
                    color = colors.onSurface
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "START · +${node.xpReward} XP",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.surface
                        )
                    }
                }
            } else if (node.kind == LearnModuleKind.BOSS) {
                Surface(
                    shape = ContinuousCapsule,
                    color = Flame.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "UNIT BOSS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Flame,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            } else if (node.kind == LearnModuleKind.BONUS) {
                Surface(
                    shape = ContinuousCapsule,
                    color = Color(0xFF8B5CF6).copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "BONUS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF8B5CF6),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // Circular Node with Selection Ring / Pulse Halo
        Box(
            modifier = Modifier.size(84.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isCurrent) {
                Box(
                    modifier = Modifier
                        .size(nodeSize)
                        .graphicsLayer {
                            scaleX = pulseScale
                            scaleY = pulseScale
                        }
                        .clip(CircleShape)
                        .background(colors.primary.copy(alpha = 0.22f))
                )
            }

            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(nodeSize + 10.dp)
                        .clip(CircleShape)
                        .border(2.5.dp, colors.primary, CircleShape)
                )
            }

            // Duolingo-style subtle 3D base lip underneath the circle
            Box(
                modifier = Modifier
                    .offset(y = if (isPressed) 1.dp else 4.dp)
                    .size(nodeSize)
                    .clip(CircleShape)
                    .background(
                        if (isLocked) colors.outlineVariant.copy(alpha = 0.6f)
                        else nodeFillColor.copy(alpha = 0.45f)
                    )
            )

            Surface(
                modifier = Modifier
                    .offset(y = if (isPressed) 3.dp else 0.dp)
                    .size(nodeSize),
                shape = CircleShape,
                color = nodeFillColor,
                border = BorderStroke(
                    width = 3.dp,
                    color = if (isSelected) colors.surface else colors.surfaceContainerLow
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = nodeIcon,
                        contentDescription = node.title,
                        tint = nodeIconColor,
                        modifier = Modifier.size(if (isCurrent) 34.dp else 28.dp)
                    )
                }
            }

            // Mastery / Star badge corner
            if (node.stars > 0) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 4.dp, bottom = 2.dp),
                    shape = ContinuousCapsule,
                    color = colors.surface,
                    border = BorderStroke(1.dp, MasteryAmber.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        repeat(node.stars) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = MasteryAmber,
                                modifier = Modifier.size(10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Node Title & Mastery Pill Below
        Surface(
            shape = ContinuousRoundedRectangle(12.dp),
            color = if (isSelected) colors.primaryContainer else colors.surface,
            border = BorderStroke(
                width = 1.dp,
                color = if (isSelected) colors.primary else colors.outlineVariant.copy(alpha = 0.45f)
            ),
            modifier = Modifier.widthIn(min = 104.dp, max = 152.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = node.shortTitle,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) colors.onPrimaryContainer else colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (isLocked) "Locked" else "${node.masteryPercent}% · ${node.masteryBand.label}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isLocked) colors.onSurfaceVariant.copy(alpha = 0.7f) else node.masteryBand.color,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
