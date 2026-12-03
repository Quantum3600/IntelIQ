package com.techbrains.inteliq.presentation.practice.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.capsule.ContinuousCapsule
import com.kyant.capsule.ContinuousRoundedRectangle
import io.github.quantum3600.stardust.stardustMeshAnimation
import com.techbrains.inteliq.presentation.components.AppChip
import com.techbrains.inteliq.presentation.navigation.LocalIsCompact
import com.techbrains.inteliq.presentation.practice.PracticeCategory
import com.techbrains.inteliq.presentation.practice.PracticeDifficulty
import com.techbrains.inteliq.presentation.practice.PracticeProblem
import com.techbrains.inteliq.presentation.practice.PracticeSortOption
import com.techbrains.inteliq.presentation.practice.PracticeTopic
import com.techbrains.inteliq.presentation.practice.ProblemStatus
import com.techbrains.inteliq.presentation.theme.MasteryAmber
import com.techbrains.inteliq.presentation.theme.MasteryMoss
import com.techbrains.inteliq.presentation.theme.styles.ButtonGroupPosition
import com.techbrains.inteliq.presentation.theme.styles.ListItemPosition

@Composable
fun PracticeCategoryRow(
    categories: List<PracticeCategory>,
    selectedCategoryId: String,
    onSelectCategory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isCompact = LocalIsCompact.current
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(if (isCompact) 12.dp else 16.dp),
        contentPadding = PaddingValues(horizontal = 2.dp)
    ) {
        items(categories, key = { it.id }) { category ->
            val isSelected = category.id == selectedCategoryId
            PracticeCategoryCard(
                category = category,
                isSelected = isSelected,
                isCompact = isCompact,
                onClick = { onSelectCategory(category.id) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PracticeCategoryCard(
    category: PracticeCategory,
    isSelected: Boolean,
    isCompact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardWidth = if (isCompact) 190.dp else 256.dp
    val cornerRadius = if (isCompact) 32.dp else 36.dp
    val cardPadding = if (isCompact) 18.dp else 22.dp
    val contentSpacing = if (isCompact) 10.dp else 14.dp
    val iconBoxSize = if (isCompact) 34.dp else 42.dp
    val iconSize = if (isCompact) 18.dp else 22.dp
    val iconCorner = if (isCompact) 12.dp else 14.dp
    val cardShape = remember(cornerRadius) { ContinuousRoundedRectangle(cornerRadius) }
    val meshColors = remember(category.id) { categoryMeshColors(category.id) }
    val meshSpeed = remember(category.id) { categoryMeshSpeed(category.id) }
    val cardScale by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0.97f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "CategoryCardScale"
    )
    val animatedProgress by animateFloatAsState(
        targetValue = category.progress,
        animationSpec = WavyProgressIndicatorDefaults.ProgressAnimationSpec,
        label = "CategoryProgressAnimation"
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .width(cardWidth)
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            },
        shape = cardShape,
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .stardustMeshAnimation(
                    2,
                    2,
                    colors = meshColors,
                    meshSpeed,
                    0.22f,
                    32
                )
                .background(Color(0xFF0F172A).copy(alpha = if (isSelected) 0.08f else 0.20f))
        ) {
            Column(
                modifier = Modifier.padding(cardPadding),
                verticalArrangement = Arrangement.spacedBy(contentSpacing)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(iconBoxSize)
                            .clip(ContinuousRoundedRectangle(iconCorner))
                            .background(Color.White.copy(alpha = if (isSelected) 0.28f else 0.20f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = categoryIcon(category.id),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(iconSize)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(ContinuousCapsule)
                            .background(
                                Color.White.copy(alpha = if (isSelected) 0.28f else 0.16f)
                            )
                            .padding(
                                horizontal = if (isCompact) 8.dp else 10.dp,
                                vertical = if (isCompact) 4.dp else 5.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Selected",
                                tint = Color.White,
                                modifier = Modifier.size(if (isCompact) 12.dp else 14.dp)
                            )
                        }
                        Text(
                            text = "${category.solvedCount}/${category.totalCount}",
                            fontSize = if (isCompact) 11.sp else 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(if (isCompact) 2.dp else 4.dp)) {
                    Text(
                        text = category.title,
                        fontSize = if (isCompact) 14.sp else 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = category.subtitle,
                        fontSize = if (isCompact) 11.sp else 13.sp,
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                LinearWavyProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.30f),
                    stopSize = 0.dp,
                    amplitude = { p -> if (p <= 0.01f || p >= 0.99f) 0f else 1f },
                    wavelength = 24.dp,
                    waveSpeed = 16.dp
                )
            }
        }
    }
}

private fun categoryMeshColors(categoryId: String): List<Color> = when (categoryId) {
    "all" -> listOf(
        Color(0xFF10B981),
        Color(0xFF34D399),
        Color(0xFF22D3EE),
        Color(0xFF14B8A6)
    )
    "data_prob" -> listOf(
        Color(0xFF06B6D4),
        Color(0xFF38BDF8),
        Color(0xFF3B82F6),
        Color(0xFF2DD4BF)
    )
    "geometry" -> listOf(
        Color(0xFFF59E0B),
        Color(0xFFFB923C),
        Color(0xFFF43F5E),
        Color(0xFFEC4899)
    )
    "arithmetic" -> listOf(
        Color(0xFF3B82F6),
        Color(0xFF60A5FA),
        Color(0xFF38BDF8),
        Color(0xFF6366F1)
    )
    "algebra" -> listOf(
        Color(0xFF8B5CF6),
        Color(0xFFA855F7),
        Color(0xFFE879F9),
        Color(0xFF6366F1)
    )
    else -> listOf(
        Color(0xFF14B8A6),
        Color(0xFF3B82F6),
        Color(0xFFA855F7),
        Color(0xFF10B981)
    )
}

private fun categoryMeshSpeed(categoryId: String): Float = when (categoryId) {
    "all" -> 0.75f
    "data_prob" -> 0.85f
    "geometry" -> 0.70f
    "arithmetic" -> 0.90f
    "algebra" -> 0.80f
    else -> 0.80f
}

@Composable
fun TopicSelectorChips(
    topics: List<PracticeTopic>,
    selectedTopicId: String,
    onSelectTopic: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        itemsIndexed(topics, key = { _, topic -> topic.id }) { index, topic ->
            val isSelected = topic.id == selectedTopicId
            val position = when {
                topics.size == 1 -> ButtonGroupPosition.Single
                index == 0 -> ButtonGroupPosition.Start
                index == topics.lastIndex -> ButtonGroupPosition.End
                else -> ButtonGroupPosition.Middle
            }

            val outerCorner = 24.dp
            val innerCorner = 6.dp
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
                label = "TopicChipStartCorner"
            )
            val endCorner by animateDpAsState(
                targetValue = targetEnd,
                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                label = "TopicChipEndCorner"
            )

            val chipShape = remember(startCorner, endCorner) {
                ContinuousRoundedRectangle(
                    topStart = startCorner,
                    topEnd = endCorner,
                    bottomStart = startCorner,
                    bottomEnd = endCorner
                )
            }

            val chipLabel = if (topic.id == "all") {
                "${topic.label} (${topic.count})"
            } else {
                "${topic.label} · ${topic.count}"
            }
            AppChip(
                label = chipLabel,
                isSelected = isSelected,
                onClick = { onSelectTopic(topic.id) },
                shape = chipShape
            )
        }
    }
}

@Composable
fun PracticeSearchFilterSortBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedDifficulty: PracticeDifficulty?,
    onSelectDifficulty: (PracticeDifficulty?) -> Unit,
    selectedStatus: ProblemStatus?,
    onSelectStatus: (ProblemStatus?) -> Unit,
    selectedSort: PracticeSortOption,
    onSelectSort: (PracticeSortOption) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    var showFilterMenu by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }

    val activeFilterCount = (if (selectedDifficulty != null) 1 else 0) + (if (selectedStatus != null) 1 else 0)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Search Input Pill
        Surface(
            modifier = Modifier.weight(1f),
            shape = ContinuousRoundedRectangle(topStart = 32.dp, topEnd = 14.dp, bottomStart = 32.dp, bottomEnd = 14.dp),
            color = colors.surfaceContainerLow,
            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 44.dp)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search problems, topics, or #...",
                            fontSize = 13.sp,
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
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (searchQuery.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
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
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }

        // Filter Dropdown Button
        Box {
            Surface(
                onClick = { showFilterMenu = true },
                shape = ContinuousRoundedRectangle(14.dp),
                color = if (activeFilterCount > 0) colors.primaryContainer else colors.surfaceContainerLow,
                border = BorderStroke(
                    1.dp,
                    if (activeFilterCount > 0) colors.primary.copy(alpha = 0.55f)
                    else colors.outlineVariant.copy(alpha = 0.5f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Filter",
                        tint = if (activeFilterCount > 0) colors.onPrimaryContainer else colors.onSurfaceVariant,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = if (activeFilterCount > 0) "Filter ($activeFilterCount)" else "Filter",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (activeFilterCount > 0) colors.onPrimaryContainer else colors.onSurface
                    )
                }
            }

            DropdownMenu(
                expanded = showFilterMenu,
                onDismissRequest = { showFilterMenu = false }
            ) {
                Text(
                    text = "Difficulty",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
                DropdownMenuItem(
                    text = { Text("All Difficulties", fontSize = 13.sp) },
                    trailingIcon = {
                        if (selectedDifficulty == null) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    },
                    onClick = { onSelectDifficulty(null) }
                )
                PracticeDifficulty.entries.forEach { diff ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = diff.label,
                                fontSize = 13.sp,
                                color = diff.color,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        trailingIcon = {
                            if (selectedDifficulty == diff) {
                                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        },
                        onClick = {
                            onSelectDifficulty(if (selectedDifficulty == diff) null else diff)
                        }
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                Text(
                    text = "Status",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
                DropdownMenuItem(
                    text = { Text("All Statuses", fontSize = 13.sp) },
                    trailingIcon = {
                        if (selectedStatus == null) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    },
                    onClick = { onSelectStatus(null) }
                )
                ProblemStatus.entries.forEach { status ->
                    DropdownMenuItem(
                        text = { Text(status.label, fontSize = 13.sp) },
                        trailingIcon = {
                            if (selectedStatus == status) {
                                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        },
                        onClick = {
                            onSelectStatus(if (selectedStatus == status) null else status)
                        }
                    )
                }
            }
        }

        // Sort Dropdown Button
        Box {
            Surface(
                onClick = { showSortMenu = true },
                shape = ContinuousRoundedRectangle(topStart = 14.dp, topEnd = 32.dp, bottomStart = 14.dp, bottomEnd = 32.dp),
                color = if (selectedSort != PracticeSortOption.RECOMMENDED) colors.primaryContainer else colors.surfaceContainerLow,
                border = BorderStroke(
                    1.dp,
                    if (selectedSort != PracticeSortOption.RECOMMENDED) colors.primary.copy(alpha = 0.55f)
                    else colors.outlineVariant.copy(alpha = 0.5f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Sort,
                        contentDescription = "Sort",
                        tint = if (selectedSort != PracticeSortOption.RECOMMENDED) colors.onPrimaryContainer else colors.onSurfaceVariant,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "Sort",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selectedSort != PracticeSortOption.RECOMMENDED) colors.onPrimaryContainer else colors.onSurface
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = if (selectedSort != PracticeSortOption.RECOMMENDED) colors.onPrimaryContainer else colors.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            DropdownMenu(
                expanded = showSortMenu,
                onDismissRequest = { showSortMenu = false }
            ) {
                PracticeSortOption.entries.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.label, fontSize = 13.sp) },
                        trailingIcon = {
                            if (selectedSort == option) {
                                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        },
                        onClick = {
                            onSelectSort(option)
                            showSortMenu = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PracticeProblemsHeader(
    shownCount: Int,
    totalCount: Int,
    hasActiveFilters: Boolean,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Problems ($shownCount of $totalCount)",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurfaceVariant
        )

        if (hasActiveFilters) {
            Text(
                text = "Reset filters",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = colors.primary,
                modifier = Modifier
                    .clip(ContinuousCapsule)
                    .clickable(onClick = onClearFilters)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun PracticeProblemRow(
    problem: PracticeProblem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    position: ListItemPosition = ListItemPosition.Single
) {
    val colors = MaterialTheme.colorScheme
    val outerCorner = 20.dp
    val innerCorner = 6.dp
    val rowShape = remember(position) {
        when (position) {
            ListItemPosition.Leading -> ContinuousRoundedRectangle(
                topStart = outerCorner,
                topEnd = outerCorner,
                bottomStart = innerCorner,
                bottomEnd = innerCorner
            )
            ListItemPosition.Middle -> ContinuousRoundedRectangle(innerCorner)
            ListItemPosition.Trailing -> ContinuousRoundedRectangle(
                topStart = innerCorner,
                topEnd = innerCorner,
                bottomStart = outerCorner,
                bottomEnd = outerCorner
            )
            ListItemPosition.Single -> ContinuousRoundedRectangle(outerCorner)
        }
    }

    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = rowShape,
        color = colors.surfaceContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Status icon
            ProblemStatusIcon(status = problem.status)

            // Title + metadata tags
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = problem.id,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary
                    )
                    if (problem.isPotd) {
                        Surface(
                            shape = ContinuousCapsule,
                            color = colors.primary.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "POTD",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.primary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    problem.topics.firstOrNull()?.let { topic ->
                        Text(
                            text = "· $topic",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                }

                Text(
                    text = problem.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Level ${problem.difficultyScore}",
                        fontSize = 11.sp,
                        color = colors.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                    Text(
                        text = "· +${problem.xpReward} XP",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primary
                    )
                }
            }

            // Difficulty pill
            Surface(
                shape = ContinuousCapsule,
                color = problem.difficulty.color.copy(alpha = 0.14f)
            ) {
                Text(
                    text = problem.difficulty.label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = problem.difficulty.color,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun ProblemStatusIcon(status: ProblemStatus) {
    val colors = MaterialTheme.colorScheme
    when (status) {
        ProblemStatus.SOLVED -> Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = "Solved",
            tint = MasteryMoss,
            modifier = Modifier.size(20.dp)
        )
        ProblemStatus.ATTEMPTED -> Icon(
            imageVector = Icons.Rounded.RadioButtonChecked,
            contentDescription = "Attempted",
            tint = MasteryAmber,
            modifier = Modifier.size(20.dp)
        )
        ProblemStatus.TODO -> Icon(
            imageVector = Icons.Rounded.RadioButtonUnchecked,
            contentDescription = "Todo",
            tint = colors.onSurfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.size(20.dp)
        )
    }
}

private fun categoryIcon(categoryId: String): ImageVector = when (categoryId) {
    "all" -> Icons.Rounded.AllInclusive
    "data_prob" -> Icons.Rounded.Percent
    "geometry" -> Icons.Rounded.Category
    "arithmetic" -> Icons.Rounded.Calculate
    "algebra" -> Icons.Rounded.Functions
    else -> Icons.Rounded.AutoAwesome
}
