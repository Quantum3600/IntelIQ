package com.techbrains.inteliq.presentation.profile.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.capsule.ContinuousCapsule
import com.kyant.capsule.ContinuousRoundedRectangle
import com.techbrains.inteliq.presentation.theme.IntelIQTheme
import inteliq.app.shared.generated.resources.Res
import inteliq.app.shared.generated.resources.fredoka_variable_font_wdth_wght
import kotlin.math.PI
import org.jetbrains.compose.resources.Font

/**
 * Difficulty tier breakdown information (Easy, Medium, Hard, etc.).
 */
data class DifficultyTier(
    val name: String,
    val solved: Int,
    val total: Int,
    val subtitle: String = "Tier",
    val color: Color? = null
) {
    val progress: Float
        get() = if (total > 0) (solved.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f

    val percentage: Int
        get() = (progress * 100).toInt()
}

/**
 * Data model for [DifficultyMasteryCard].
 */
data class DifficultyMasteryData(
    val title: String = "Difficulty Mastery & Gauge",
    val percentileBadgeText: String = "Beats 89.4% Mathletes",
    val solvedCount: Int = 142,
    val totalCount: Int = 420,
    val overallCompletionPercentage: Float = 33.8f,
    val tiers: List<DifficultyTier> = defaultTiers()
) {
    companion object {
        fun defaultTiers(): List<DifficultyTier> = listOf(
            DifficultyTier(
                name = "Easy Problem",
                solved = 85,
                total = 160,
                subtitle = "Tier",
                color = Color(0xFF10B981) // Emerald / Signal
            ),
            DifficultyTier(
                name = "Medium Problem",
                solved = 45,
                total = 195,
                subtitle = "Tier",
                color = Color(0xFFF59E0B) // Amber
            ),
            DifficultyTier(
                name = "Hard / Olympiad",
                solved = 12,
                total = 65,
                subtitle = "Tier",
                color = Color(0xFFEF4444) // Rose / Crimson
            )
        )
    }
}

/**
 * Single domain or topic item for [TopicMasteryCard].
 */
data class TopicMasteryItem(
    val topicName: String,
    val masteryPercentage: Int, // 0 to 100
    val color: Color? = null
) {
    val progress: Float
        get() = (masteryPercentage.toFloat() / 100f).coerceIn(0f, 1f)
}

/**
 * Data model for [TopicMasteryCard].
 */
data class TopicMasteryData(
    val title: String = "Topic Mastery",
    val badgeText: String = "4 Core Domains",
    val topics: List<TopicMasteryItem> = defaultTopics()
) {
    companion object {
        fun defaultTopics(): List<TopicMasteryItem> = listOf(
            TopicMasteryItem(
                topicName = "Calculus & Real Analysis",
                masteryPercentage = 82,
                color = Color(0xFF10B981) // Emerald
            ),
            TopicMasteryItem(
                topicName = "Linear Algebra & Matrix Theory",
                masteryPercentage = 74,
                color = Color(0xFF0EA5E9) // Sky Blue
            ),
            TopicMasteryItem(
                topicName = "Discrete Math & Combinatorics",
                masteryPercentage = 65,
                color = Color(0xFFF59E0B) // Amber
            ),
            TopicMasteryItem(
                topicName = "Probability & Stochastic Calculus",
                masteryPercentage = 45,
                color = Color(0xFFF43F5E) // Crimson
            )
        )
    }
}

@Composable
private fun wideFontFamily(): FontFamily {
    val font = Font(
        resource = Res.font.fredoka_variable_font_wdth_wght,
        weight = FontWeight.Bold,
        style = FontStyle.Normal,
        variationSettings = FontVariation.Settings(
            FontVariation.width(118f),
            FontVariation.weight(700)
        )
    )
    return remember(font) { FontFamily(font) }
}

/**
 * Difficulty Mastery & Gauge card displaying the circular donut gauge of solved problems
 * alongside breakdown tiers (Easy, Medium, Hard/Olympiad).
 * Adapts across screen sizes (compact phone screens and wide tablet/desktop viewports).
 */
@Composable
fun DifficultyMasteryCard(
    modifier: Modifier = Modifier,
    data: DifficultyMasteryData = DifficultyMasteryData(),
    onCardClick: (() -> Unit)? = null
) {
    val wideFontFamily = wideFontFamily()
    val defaultTierColors = remember {
        listOf(
            Color(0xFF10B981),
            Color(0xFFF59E0B),
            Color(0xFFEF4444)
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onCardClick != null) Modifier.clickable { onCardClick() } else Modifier),
        shape = ContinuousRoundedRectangle(32.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Header Row
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DonutLarge,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = data.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = wideFontFamily
                        ),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }


                if (data.percentileBadgeText.isNotBlank()) {
                    Surface(
                        modifier = Modifier.align(Alignment.End),
                        shape = ContinuousCapsule,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = data.percentileBadgeText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Body: Gauge + Tiers (Adaptive)
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isCompact = maxWidth < 560.dp

                if (isCompact) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        DifficultyGaugeCard(
                            solvedCount = data.solvedCount,
                            totalCount = data.totalCount,
                            overallCompletionPercentage = data.overallCompletionPercentage,
                            tiers = data.tiers,
                            wideFontFamily = wideFontFamily,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            data.tiers.forEachIndexed { index, tier ->
                                val color = tier.color ?: defaultTierColors[index % defaultTierColors.size]
                                TierItemCard(tier = tier, color = color)
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DifficultyGaugeCard(
                            solvedCount = data.solvedCount,
                            totalCount = data.totalCount,
                            overallCompletionPercentage = data.overallCompletionPercentage,
                            tiers = data.tiers,
                            wideFontFamily = wideFontFamily,
                            modifier = Modifier.weight(1f)
                        )

                        Column(
                            modifier = Modifier.weight(1.35f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            data.tiers.forEachIndexed { index, tier ->
                                val color = tier.color ?: defaultTierColors[index % defaultTierColors.size]
                                TierItemCard(tier = tier, color = color)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DifficultyGaugeCard(
    solvedCount: Int,
    totalCount: Int,
    overallCompletionPercentage: Float,
    tiers: List<DifficultyTier>,
    wideFontFamily: FontFamily,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = ContinuousRoundedRectangle(20.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            DifficultyGauge(
                solvedCount = solvedCount,
                totalCount = totalCount,
                tiers = tiers,
                wideFontFamily = wideFontFamily,
                modifier = Modifier.size(170.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "$overallCompletionPercentage% Overall",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Completion",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DifficultyGauge(
    solvedCount: Int,
    totalCount: Int,
    tiers: List<DifficultyTier>,
    wideFontFamily: FontFamily,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 14.dp
) {
    val isInspection = LocalInspectionMode.current
    var animationTriggered by remember { mutableStateOf(isInspection) }
    LaunchedEffect(Unit) {
        animationTriggered = true
    }

    val animatedProgress by animateFloatAsState(
        targetValue = if (animationTriggered) 1f else 0f,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "DifficultyGaugeAnimation"
    )

    val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val defaultTierColors = remember {
        listOf(
            Color(0xFF10B981),
            Color(0xFFF59E0B),
            Color(0xFFEF4444)
        )
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val radius = (size.minDimension - strokePx) / 2f
            val centerOffset = Offset(size.width / 2f, size.height / 2f)
            val arcTopLeft = Offset(centerOffset.x - radius, centerOffset.y - radius)
            val arcSize = Size(radius * 2f, radius * 2f)

            val segmentCount = tiers.size.coerceAtLeast(1)
            val slotSweep = 360f / segmentCount

            // Compensate for rounded caps extending half-stroke beyond start/end angles
            val capOverhangDeg = if (radius > 0f) {
                ((strokePx / 2f) / radius) * (180f / PI.toFloat())
            } else 0f
            val visualGapDeg = if (segmentCount > 1) 12f else 0f
            val nominalGapDeg = if (segmentCount > 1) visualGapDeg + (2f * capOverhangDeg) else 0f
            val trackSweep = (slotSweep - nominalGapDeg).coerceAtLeast(1f)

            if (tiers.isEmpty()) {
                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            } else {
                tiers.forEachIndexed { index, tier ->
                    val tierColor = tier.color ?: defaultTierColors[index % defaultTierColors.size]
                    val startAngle = -90f + (index * slotSweep) + (nominalGapDeg / 2f)

                    // Equal track arc with gap
                    drawArc(
                        color = trackColor,
                        startAngle = startAngle,
                        sweepAngle = trackSweep,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )

                    // Tier progress fill arc
                    val fillSweep = trackSweep * tier.progress * animatedProgress
                    if (tier.progress > 0f && fillSweep > 0f) {
                        drawArc(
                            color = tierColor,
                            startAngle = startAngle,
                            sweepAngle = fillSweep,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }
                }
            }
        }

        // Center labels
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 14.dp)
        ) {
            Text(
                text = "$solvedCount",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = wideFontFamily
                ),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "SOLVED",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "of $totalCount Quests",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun TierItemCard(
    tier: DifficultyTier,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = ContinuousRoundedRectangle(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = tier.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (tier.subtitle.isNotBlank()) {
                            Text(
                                text = tier.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${tier.solved}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = " / ${tier.total}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "${tier.percentage}%",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            TierProgressBar(
                progress = tier.progress,
                color = color
            )
        }
    }
}

/**
 * Topic Mastery card presenting progress percentages across core academic domains.
 */
@Composable
fun TopicMasteryCard(
    modifier: Modifier = Modifier,
    data: TopicMasteryData = TopicMasteryData(),
    onTopicClick: ((TopicMasteryItem) -> Unit)? = null
) {
    val wideFontFamily = wideFontFamily()
    val defaultTopicColors = remember {
        listOf(
            Color(0xFF10B981), // Emerald
            Color(0xFF0EA5E9), // Sky Blue
            Color(0xFFF59E0B), // Amber
            Color(0xFFF43F5E), // Crimson
            Color(0xFF8B5CF6)  // Violet
        )
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = ContinuousRoundedRectangle(32.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = data.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = wideFontFamily
                        ),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                if (data.badgeText.isNotBlank()) {
                    Surface(
                        shape = ContinuousCapsule,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = data.badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Topics List
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                data.topics.forEachIndexed { index, topic ->
                    val color = topic.color ?: defaultTopicColors[index % defaultTopicColors.size]
                    TopicMasteryRow(
                        topic = topic,
                        color = color,
                        onClick = onTopicClick?.let { { it(topic) } }
                    )
                }
            }
        }
    }
}

@Composable
private fun TopicMasteryRow(
    topic: TopicMasteryItem,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(ContinuousRoundedRectangle(12.dp))
                        .clickable { onClick() }
                        .padding(vertical = 4.dp)
                } else Modifier
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = topic.topicName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f, fill = false),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "${topic.masteryPercentage}%",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        TierProgressBar(
            progress = topic.progress,
            color = color
        )
    }
}

@Composable
private fun TierProgressBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    trackColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "ProgressBarAnimation"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(ContinuousCapsule)
            .background(trackColor)
    ) {
        if (animatedProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress)
                    .clip(ContinuousCapsule)
                    .background(color)
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Previews
// ---------------------------------------------------------------------------

@Preview
@Composable
private fun DifficultyMasteryCardPreview() {
    IntelIQTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            DifficultyMasteryCard()
        }
    }
}

@Preview
@Composable
private fun TopicMasteryCardPreview() {
    IntelIQTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            TopicMasteryCard()
        }
    }
}
