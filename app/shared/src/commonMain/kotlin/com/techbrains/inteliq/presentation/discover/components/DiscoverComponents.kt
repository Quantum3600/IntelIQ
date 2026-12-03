package com.techbrains.inteliq.presentation.discover.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.capsule.ContinuousCapsule
import com.kyant.capsule.ContinuousRoundedRectangle
import com.techbrains.inteliq.presentation.components.AppChip
import com.techbrains.inteliq.presentation.components.AppTextField
import com.techbrains.inteliq.presentation.discover.CatalogSortOption
import com.techbrains.inteliq.presentation.discover.DiscoverCategoryChip
import com.techbrains.inteliq.presentation.discover.DiscoverCourse
import com.techbrains.inteliq.presentation.discover.DiscoverSheet
import com.techbrains.inteliq.presentation.discover.SheetSourceType
import com.techbrains.inteliq.presentation.navigation.LocalIsCompact
import com.techbrains.inteliq.presentation.theme.MasteryAmber
import com.techbrains.inteliq.presentation.theme.MasteryMoss
import com.techbrains.inteliq.presentation.theme.styles.ButtonGroupPosition
import inteliq.app.shared.generated.resources.Res
import inteliq.app.shared.generated.resources.fredoka_variable_font_wdth_wght
import io.github.quantum3600.stardust.stardustMeshAnimation
import org.jetbrains.compose.resources.Font

@Composable
fun rememberDiscoverWideFont(): FontFamily {
    val font = Font(
        resource = Res.font.fredoka_variable_font_wdth_wght,
        weight = FontWeight.Bold,
        style = FontStyle.Normal,
        variationSettings = FontVariation.Settings(
            FontVariation.width(120f),
            FontVariation.weight(700)
        )
    )
    return remember(font) { FontFamily(font) }
}

@Composable
fun DiscoverSearchBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = ContinuousRoundedRectangle(28.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search",
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "Search courses, sheets, or math topics...",
                        fontSize = 14.sp,
                        color = colors.onSurfaceVariant.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    singleLine = true,
                    cursorBrush = SolidColor(colors.primary),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = colors.onSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (searchQuery.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSearchQueryChange("") }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun DiscoverCategoryChipRow(
    categories: List<DiscoverCategoryChip>,
    selectedCategoryId: String,
    onSelectCategory: (String) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        itemsIndexed(categories, key = { _, cat -> cat.id }) { index, category ->
            val isSelected = category.id == selectedCategoryId
            val position = when {
                categories.size == 1 -> ButtonGroupPosition.Single
                index == 0 -> ButtonGroupPosition.Start
                index == categories.lastIndex -> ButtonGroupPosition.End
                else -> ButtonGroupPosition.Middle
            }

            val outerCorner = 24.dp
            val innerCorner = 8.dp
            val targetStart = when {
                isSelected || position == ButtonGroupPosition.Single || position == ButtonGroupPosition.Start -> outerCorner
                else -> innerCorner
            }
            val targetEnd = when {
                isSelected || position == ButtonGroupPosition.Single || position == ButtonGroupPosition.End -> outerCorner
                else -> innerCorner
            }

            val startCorner by animateDpAsState(
                targetValue = targetStart,
                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                label = "DiscoverChipStartCorner"
            )
            val endCorner by animateDpAsState(
                targetValue = targetEnd,
                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                label = "DiscoverChipEndCorner"
            )

            val chipShape = remember(startCorner, endCorner) {
                ContinuousRoundedRectangle(
                    topStart = startCorner,
                    topEnd = endCorner,
                    bottomStart = startCorner,
                    bottomEnd = endCorner
                )
            }

            AppChip(
                label = category.label,
                isSelected = isSelected,
                onClick = { onSelectCategory(category.id) },
                shape = chipShape
            )
        }
    }
}

@Composable
fun DiscoverSectionHeader(
    title: String,
    subtitle: String? = null,
    countBadge: String? = null,
    modifier: Modifier = Modifier,
    trailingAction: (@Composable () -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme
    val wideFont = rememberDiscoverWideFont()

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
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
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = wideFont),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBackground
                )

                if (!countBadge.isNullOrBlank()) {
                    Surface(
                        shape = ContinuousCapsule,
                        color = colors.surfaceContainerHigh
                    ) {
                        Text(
                            text = countBadge,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = colors.onBackground.copy(alpha = 0.65f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (trailingAction != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailingAction()
        }
    }
}

@Composable
fun CatalogSortDropdownChip(
    selectedSort: CatalogSortOption,
    onSelectSort: (CatalogSortOption) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Surface(
            onClick = { expanded = true },
            shape = ContinuousCapsule,
            color = colors.surfaceContainerLow,
            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Sort,
                    contentDescription = "Sort catalog",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = selectedSort.label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            CatalogSortOption.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label, fontSize = 13.sp) },
                    trailingIcon = {
                        if (selectedSort == option) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    },
                    onClick = {
                        onSelectSort(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun CardBorderPlayButton(
    progress: Float,
    progressPercent: Int,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    buttonSize: Dp = 56.dp
) {
    val colors = MaterialTheme.colorScheme
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "BorderPlayProgress"
    )
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "BorderPlayScale"
    )

    val innerCircleColor = colors.surface
    val trackColor = colors.surfaceContainerHighest
    val progressColor = colors.primaryContainer

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(buttonSize)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(buttonSize)) {
                val strokeWidth = if (buttonSize < 52.dp) 4.dp.toPx() else 4.5.dp.toPx()
                drawCircle(
                    color = innerCircleColor,
                    radius = size.minDimension / 2f
                )
                val arcSize = Size(
                    width = size.width - strokeWidth,
                    height = size.height - strokeWidth
                )
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth)
                )
                if (animatedProgress > 0f) {
                    drawArc(
                        color = progressColor,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }

            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(if (buttonSize < 52.dp) 22.dp else 28.dp)
            )
        }

        Text(
            text = "${progressPercent}%",
            fontSize = if (buttonSize < 52.dp) 11.sp else 12.sp,
            fontWeight = FontWeight.Medium,
            color = colors.onSurfaceVariant
        )
    }
}

@Composable
private fun CardBottomMetric(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    isCompact: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            fontSize = if (isCompact) 18.sp else 21.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            fontSize = if (isCompact) 10.sp else 11.sp,
            fontWeight = FontWeight.Medium,
            color = colors.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
fun PopularCourseCard(
    course: DiscoverCourse,
    onCardClick: () -> Unit,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val isCompact = LocalIsCompact.current
    val cardWidth = if (isCompact) 258.dp else 316.dp
    val bannerHeight = if (isCompact) 136.dp else 166.dp
    val buttonSize = if (isCompact) 48.dp else 58.dp
    val buttonOffsetX = if (isCompact) (-14).dp else (-18).dp

    Surface(
        onClick = onCardClick,
        modifier = modifier.width(cardWidth),
        shape = ContinuousRoundedRectangle(24.dp),
        color = colors.surfaceContainer
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Tinted Mesh Header Block with Title & Description
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(bannerHeight)
                        .stardustMeshAnimation(
                            2,
                            2,
                            colors = course.meshColors,
                            0.75f,
                            0.22f,
                            32
                        )
                        .background(Color(0xFF0F172A).copy(alpha = 0.22f))
                        .padding(
                            start = if (isCompact) 14.dp else 18.dp,
                            end = if (isCompact) 14.dp else 16.dp,
                            top = if (isCompact) 12.dp else 16.dp,
                            bottom = if (isCompact) 14.dp else 22.dp
                        )
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(if (isCompact) 4.dp else 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${course.categoryLabel} · ${course.level.label}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = ContinuousCapsule,
                                    color = Color.Black.copy(alpha = 0.24f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = Color(0xFFFBBF24),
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

                                if (!course.badgeTag.isNullOrBlank()) {
                                    Surface(
                                        shape = ContinuousCapsule,
                                        color = Color.White.copy(alpha = 0.22f)
                                    ) {
                                        Text(
                                            text = course.badgeTag,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = course.title,
                            fontSize = if (isCompact) 17.sp else 21.sp,
                            lineHeight = if (isCompact) 21.sp else 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = course.description,
                            fontSize = if (isCompact) 11.sp else 12.sp,
                            lineHeight = if (isCompact) 14.sp else 16.sp,
                            color = Color.White.copy(alpha = 0.84f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(end = if (isCompact) 60.dp else 74.dp)
                        )
                    }
                }

                // Bottom Metrics Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = if (isCompact) 18.dp else 24.dp,
                            end = if (isCompact) 78.dp else 96.dp,
                            top = if (isCompact) 12.dp else 16.dp,
                            bottom = if (isCompact) 12.dp else 16.dp
                        ),
                    horizontalArrangement = Arrangement.spacedBy(if (isCompact) 22.dp else 30.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CardBottomMetric(
                        value = "${course.modulesCount}",
                        label = "Modules",
                        isCompact = isCompact
                    )
                    CardBottomMetric(
                        value = "${course.questsCount}",
                        label = "Quests",
                        isCompact = isCompact
                    )
                }
            }

            CardBorderPlayButton(
                progress = course.progress,
                progressPercent = course.progressPercent,
                onClick = onActionClick,
                contentDescription = if (course.isEnrolled) "Continue ${course.title}" else "Start ${course.title}",
                buttonSize = buttonSize,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = buttonOffsetX, y = bannerHeight - buttonSize / 2)
            )
        }
    }
}

@Composable
fun CatalogCourseCard(
    course: DiscoverCourse,
    onCardClick: () -> Unit,
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val isCompact = LocalIsCompact.current
    val cardWidth = if (isCompact) 254.dp else 316.dp
    val cornerRadius = if (isCompact) 22.dp else 24.dp
    val cardShape = remember(cornerRadius) { ContinuousRoundedRectangle(cornerRadius) }
    val bannerHeight = if (isCompact) 132.dp else 166.dp
    val buttonSize = if (isCompact) 48.dp else 56.dp
    val buttonOffsetX = if (isCompact) (-14).dp else (-18).dp

    Surface(
        onClick = onCardClick,
        modifier = modifier.width(cardWidth),
        shape = cardShape,
        color = colors.surfaceContainer
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Tinted Mesh Header Block with Title & Description
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(bannerHeight)
                        .stardustMeshAnimation(
                            2,
                            2,
                            colors = course.meshColors,
                            0.72f,
                            0.20f,
                            30
                        )
                        .background(Color(0xFF0F172A).copy(alpha = 0.22f))
                        .padding(
                            start = if (isCompact) 14.dp else 18.dp,
                            end = if (isCompact) 14.dp else 16.dp,
                            top = if (isCompact) 12.dp else 15.dp,
                            bottom = if (isCompact) 14.dp else 20.dp
                        )
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(if (isCompact) 4.dp else 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${course.categoryLabel} · ${if (course.isEnrolled) "Enrolled" else "Level ${course.level.levelNumber}"}",
                                fontSize = if (isCompact) 11.sp else 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Surface(
                                shape = ContinuousCapsule,
                                color = Color.Black.copy(alpha = 0.24f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = Color(0xFFFBBF24),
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

                        Text(
                            text = course.title,
                            fontSize = if (isCompact) 16.sp else 19.sp,
                            lineHeight = if (isCompact) 20.sp else 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = course.description,
                            fontSize = if (isCompact) 11.sp else 12.sp,
                            lineHeight = if (isCompact) 14.sp else 16.sp,
                            color = Color.White.copy(alpha = 0.84f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(end = if (isCompact) 58.dp else 70.dp)
                        )
                    }
                }

                // Bottom Metrics Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = if (isCompact) 18.dp else 24.dp,
                            end = if (isCompact) 76.dp else 94.dp,
                            top = if (isCompact) 12.dp else 16.dp,
                            bottom = if (isCompact) 12.dp else 16.dp
                        ),
                    horizontalArrangement = Arrangement.spacedBy(if (isCompact) 22.dp else 30.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CardBottomMetric(
                        value = if (course.isEnrolled) {
                            "${course.completedModules}/${course.modulesCount}"
                        } else {
                            "${course.modulesCount}"
                        },
                        label = "Modules",
                        isCompact = isCompact
                    )
                    CardBottomMetric(
                        value = "${course.questsCount}",
                        label = "Quests",
                        isCompact = isCompact
                    )
                }
            }

            CardBorderPlayButton(
                progress = course.progress,
                progressPercent = course.progressPercent,
                onClick = onPlayClick,
                contentDescription = if (course.isEnrolled) "Resume ${course.title}" else "Start ${course.title}",
                buttonSize = buttonSize,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = buttonOffsetX, y = bannerHeight - buttonSize / 2)
            )
        }
    }
}

@Composable
fun PopularSheetCard(
    sheet: DiscoverSheet,
    onCardClick: () -> Unit,
    onToggleSave: () -> Unit,
    onPracticeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val isCompact = LocalIsCompact.current
    val cardWidth = if (isCompact) 254.dp else 316.dp
    val cornerRadius = if (isCompact) 22.dp else 24.dp
    val cardShape = remember(cornerRadius) { ContinuousRoundedRectangle(cornerRadius) }
    val bannerHeight = if (isCompact) 132.dp else 166.dp
    val buttonSize = if (isCompact) 48.dp else 56.dp
    val buttonOffsetX = if (isCompact) (-14).dp else (-18).dp

    Surface(
        onClick = onCardClick,
        modifier = modifier.width(cardWidth),
        shape = cardShape,
        color = colors.surfaceContainer
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Tinted Mesh Header Block with Title & Description
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(bannerHeight)
                        .stardustMeshAnimation(
                            2,
                            2,
                            colors = sheet.meshColors,
                            0.72f,
                            0.20f,
                            30
                        )
                        .background(Color(0xFF0F172A).copy(alpha = 0.22f))
                        .padding(
                            start = if (isCompact) 14.dp else 18.dp,
                            end = if (isCompact) 14.dp else 16.dp,
                            top = if (isCompact) 12.dp else 15.dp,
                            bottom = if (isCompact) 14.dp else 20.dp
                        )
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(if (isCompact) 4.dp else 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${sheet.sourceType.label} · ${sheet.categoryLabel}",
                                fontSize = if (isCompact) 11.sp else 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Surface(
                                onClick = onToggleSave,
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.24f),
                                modifier = Modifier.size(if (isCompact) 26.dp else 30.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (sheet.isSavedByMe) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = if (sheet.isSavedByMe) "Remove from My Sheets" else "Save to My Sheets",
                                        tint = if (sheet.isSavedByMe) Color(0xFFFBBF24) else Color.White,
                                        modifier = Modifier.size(if (isCompact) 14.dp else 16.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = sheet.title,
                            fontSize = if (isCompact) 16.sp else 19.sp,
                            lineHeight = if (isCompact) 20.sp else 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = sheet.description,
                            fontSize = if (isCompact) 11.sp else 12.sp,
                            lineHeight = if (isCompact) 14.sp else 16.sp,
                            color = Color.White.copy(alpha = 0.84f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(end = if (isCompact) 58.dp else 70.dp)
                        )
                    }
                }

                // Bottom Metrics Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = if (isCompact) 18.dp else 24.dp,
                            end = if (isCompact) 76.dp else 94.dp,
                            top = if (isCompact) 12.dp else 16.dp,
                            bottom = if (isCompact) 12.dp else 16.dp
                        ),
                    horizontalArrangement = Arrangement.spacedBy(if (isCompact) 22.dp else 30.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CardBottomMetric(
                        value = "${sheet.problemCount}",
                        label = "Problems",
                        isCompact = isCompact
                    )
                    CardBottomMetric(
                        value = sheet.savesLabel,
                        label = "Saves",
                        isCompact = isCompact
                    )
                }
            }

            CardBorderPlayButton(
                progress = sheet.progress,
                progressPercent = sheet.progressPercent,
                onClick = onPracticeClick,
                contentDescription = "Practice ${sheet.title}",
                buttonSize = buttonSize,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = buttonOffsetX, y = bannerHeight - buttonSize / 2)
            )
        }
    }
}

@Composable
fun MySheetCard(
    sheet: DiscoverSheet,
    onCardClick: () -> Unit,
    onRemoveClick: () -> Unit,
    onOpenClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val isCompact = LocalIsCompact.current
    val cardWidth = if (isCompact) 254.dp else 316.dp
    val cornerRadius = if (isCompact) 22.dp else 24.dp
    val cardShape = remember(cornerRadius) { ContinuousRoundedRectangle(cornerRadius) }
    val bannerHeight = if (isCompact) 132.dp else 166.dp
    val buttonSize = if (isCompact) 48.dp else 56.dp
    val buttonOffsetX = if (isCompact) (-14).dp else (-18).dp
    val originLabel = when {
        sheet.isCreatedByMe -> "Custom Sheet"
        sheet.sourceType == SheetSourceType.CURATED -> "Saved · Curated"
        else -> "Saved · Community"
    }

    Surface(
        onClick = onCardClick,
        modifier = modifier.width(cardWidth),
        shape = cardShape,
        color = colors.surfaceContainerLow
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Tinted Mesh Header Block with Title & Description
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(bannerHeight)
                        .stardustMeshAnimation(
                            2,
                            2,
                            colors = sheet.meshColors,
                            0.72f,
                            0.20f,
                            30
                        )
                        .background(Color(0xFF0F172A).copy(alpha = 0.22f))
                        .padding(
                            start = if (isCompact) 14.dp else 18.dp,
                            end = if (isCompact) 14.dp else 16.dp,
                            top = if (isCompact) 12.dp else 15.dp,
                            bottom = if (isCompact) 14.dp else 20.dp
                        )
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(if (isCompact) 4.dp else 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$originLabel · ${sheet.categoryLabel}",
                                fontSize = if (isCompact) 11.sp else 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )

                            if (!sheet.isCreatedByMe) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    onClick = onRemoveClick,
                                    shape = CircleShape,
                                    color = Color.Black.copy(alpha = 0.24f),
                                    modifier = Modifier.size(if (isCompact) 26.dp else 30.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bookmark,
                                            contentDescription = "Unsave sheet",
                                            tint = Color(0xFFFBBF24),
                                            modifier = Modifier.size(if (isCompact) 14.dp else 16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = sheet.title,
                            fontSize = if (isCompact) 16.sp else 19.sp,
                            lineHeight = if (isCompact) 20.sp else 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = sheet.description,
                            fontSize = if (isCompact) 11.sp else 12.sp,
                            lineHeight = if (isCompact) 14.sp else 16.sp,
                            color = Color.White.copy(alpha = 0.84f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(end = if (isCompact) 58.dp else 70.dp)
                        )
                    }
                }

                // Bottom Metrics Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = if (isCompact) 18.dp else 24.dp,
                            end = if (isCompact) 76.dp else 94.dp,
                            top = if (isCompact) 12.dp else 16.dp,
                            bottom = if (isCompact) 12.dp else 16.dp
                        ),
                    horizontalArrangement = Arrangement.spacedBy(if (isCompact) 22.dp else 30.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CardBottomMetric(
                        value = "${sheet.solvedCount}",
                        label = "Solved",
                        isCompact = isCompact
                    )
                    CardBottomMetric(
                        value = "${sheet.problemCount}",
                        label = "Problems",
                        isCompact = isCompact
                    )
                }
            }

            CardBorderPlayButton(
                progress = sheet.progress,
                progressPercent = sheet.progressPercent,
                onClick = onOpenClick,
                contentDescription = if (sheet.solvedCount > 0) "Continue ${sheet.title}" else "Start ${sheet.title}",
                buttonSize = buttonSize,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = buttonOffsetX, y = bannerHeight - buttonSize / 2)
            )
        }
    }
}

@Composable
fun CourseDetailSheetContent(
    course: DiscoverCourse,
    onToggleEnroll: () -> Unit,
    onStartPractice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = ContinuousCapsule,
                color = course.accentColor.copy(alpha = 0.14f)
            ) {
                Text(
                    text = "${course.categoryLabel} · ${course.level.label}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = course.accentColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = MasteryAmber,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "${course.rating} (${course.reviewCount})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = course.title,
                style = MaterialTheme.typography.titleLarge,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface
            )
            Text(
                text = course.description,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = colors.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DetailStatPill(
                icon = Icons.Rounded.Schedule,
                text = "${course.estimatedHours} hrs",
                modifier = Modifier.weight(1f)
            )
            DetailStatPill(
                icon = Icons.Rounded.CheckCircle,
                text = "${course.modulesCount} modules",
                modifier = Modifier.weight(1f)
            )
            DetailStatPill(
                icon = Icons.Rounded.Groups,
                text = course.enrolledCountLabel,
                modifier = Modifier.weight(1f)
            )
        }

        if (course.syllabusModules.isNotEmpty()) {
            Surface(
                shape = ContinuousRoundedRectangle(20.dp),
                color = colors.surfaceContainerLow
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "SYLLABUS PREVIEW",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = colors.onSurfaceVariant
                    )
                    course.syllabusModules.forEachIndexed { idx, module ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = colors.primaryContainer,
                                modifier = Modifier.size(22.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${idx + 1}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.onPrimaryContainer
                                    )
                                }
                            }
                            Text(
                                text = module,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.onSurface
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onToggleEnroll,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = ContinuousCapsule
            ) {
                Text(
                    text = if (course.isEnrolled) "Enrolled ✓" else "Enroll Course",
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onStartPractice,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = ContinuousCapsule
            ) {
                Text(
                    text = "Start Practice",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun SheetDetailSheetContent(
    sheet: DiscoverSheet,
    onToggleSave: () -> Unit,
    onStartPractice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val isCurated = sheet.sourceType == SheetSourceType.CURATED

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = ContinuousCapsule,
                color = if (isCurated) colors.primary.copy(alpha = 0.14f) else colors.tertiary.copy(alpha = 0.14f)
            ) {
                Text(
                    text = "${sheet.sourceType.label} · ${sheet.categoryLabel}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isCurated) colors.primary else colors.tertiary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Text(
                text = "${sheet.problemCount} Problems",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = colors.onSurfaceVariant
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = sheet.title,
                style = MaterialTheme.typography.titleLarge,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface
            )
            Text(
                text = sheet.description,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = colors.onSurfaceVariant
            )
            Text(
                text = "Author: ${sheet.authorName}",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.primary
            )
        }

        if (sheet.sampleSkills.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "INCLUDED SKILLS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    color = colors.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sheet.sampleSkills.forEach { skill ->
                        AppChip(label = skill)
                    }
                }
            }
        }

        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.35f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!sheet.isCreatedByMe) {
                OutlinedButton(
                    onClick = onToggleSave,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = ContinuousCapsule
                ) {
                    Icon(
                        imageVector = if (sheet.isSavedByMe) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (sheet.isSavedByMe) "Saved" else "Save Sheet",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Button(
                onClick = onStartPractice,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = ContinuousCapsule
            ) {
                Text(
                    text = "Solve Problems",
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

@Composable
fun CreateMySheetDialog(
    categories: List<DiscoverCategoryChip>,
    onDismiss: () -> Unit,
    onCreate: (title: String, categoryId: String, description: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val selectableCategories = remember(categories) {
        categories.filter { it.id != "all" }
    }
    var selectedCategoryId by remember {
        mutableStateOf(selectableCategories.firstOrNull()?.id ?: "algebra")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = ContinuousRoundedRectangle(28.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Create Study Sheet",
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AppTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = "Sheet Title",
                    placeholder = "e.g., Midterm Algebra Drill"
                )
                AppTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Notes (optional)",
                    placeholder = "Topics to revise before Friday"
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        selectableCategories.forEach { cat ->
                            AppChip(
                                label = cat.label,
                                isSelected = selectedCategoryId == cat.id,
                                onClick = { selectedCategoryId = cat.id }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(title, selectedCategoryId, description) },
                enabled = title.trim().isNotEmpty(),
                shape = ContinuousCapsule
            ) {
                Text("Create Sheet", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun DetailStatPill(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = ContinuousRoundedRectangle(14.dp),
        color = colors.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = text,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
