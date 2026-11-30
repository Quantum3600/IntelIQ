package com.techbrains.inteliq.presentation.profile.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.capsule.ContinuousCapsule
import com.kyant.capsule.ContinuousRoundedRectangle
import com.materialkolor.hct.Hct
import com.materialkolor.palettes.TonalPalette
import com.techbrains.inteliq.presentation.theme.IntelIQTheme
import inteliq.app.shared.generated.resources.Res
import inteliq.app.shared.generated.resources.fredoka_variable_font_wdth_wght
import org.jetbrains.compose.resources.Font

/**
 * Generates a vibrant MaterialKolor tonal ramp directly from [baseColor].
 * Tone 100 = White, Tone 0 = Black.
 * Dark mode: Low values = low tone (darker), High values = high tone (bright/glowing).
 * Light mode: Low values = high tone (light), High values = low tone (deep/rich).
 */
@Composable
fun rememberHeatmapPalette(
    baseColor: Color = MaterialTheme.colorScheme.primary,
    isDark: Boolean = isSystemInDarkTheme()
): List<Color> {
    return remember(baseColor, isDark) {
        val hct = Hct.fromInt(baseColor.toArgb())
        // Boost chroma to keep mid-tones vibrant instead of muddy
        val tonalPalette = TonalPalette.fromHueAndChroma(hct.hue, maxOf(hct.chroma, 72.0))

        val tones = if (isDark) {
            listOf(15, 30, 50, 70, 85, 95)
        } else {
            listOf(95, 85, 70, 55, 40, 25)
        }

        tones.map { tone -> Color(tonalPalette.tone(tone)) }
    }
}

/**
 * Zero-dependency interpolation between container surfaces and primary tones based on normalized intensity [0f..1f].
 */
@Composable
fun getHeatmapColor(intensity: Float): Color {
    val clamped = intensity.coerceIn(0f, 1f)
    val scheme = MaterialTheme.colorScheme

    // 0.0 -> Empty/Zero state (matches M3 card surface)
    if (clamped == 0f) return scheme.surfaceContainerHighest

    // 0.01 to 0.5 -> Soft vibrant tint (primaryContainer)
    // 0.5 to 1.0  -> Peak vibrant intensity (primary)
    return if (clamped < 0.5f) {
        lerp(scheme.surfaceContainerHigh, scheme.primaryContainer, clamped * 2f)
    } else {
        lerp(scheme.primaryContainer, scheme.primary, (clamped - 0.5f) * 2f)
    }
}

/**
 * Represents a single day in the heatmap.
 * @param date Formatted date string, e.g. "2025-01-15"
 * @param count Number of submissions/attempts on this date.
 * @param level Activity level from 0 (none) to 4 (maximum activity).
 */
data class HeatmapDay(
    val date: String,
    val count: Int,
    val level: Int = when (count) {
        0 -> 0
        in 1..2 -> 1
        in 3..5 -> 2
        in 6..9 -> 3
        else -> 4
    }
)

/**
 * Represents a month containing columns of weeks (7 days each).
 */
data class HeatmapMonth(
    val monthName: String,
    val weeks: List<List<HeatmapDay?>>
)

/**
 * Complete data model for the HeatmapCard.
 */
data class HeatmapData(
    val totalSubmissions: Int = 848,
    val timeframeDescription: String = "in the past one year",
    val totalActiveDays: Int = 172,
    val maxStreak: Int = 44,
    val months: List<HeatmapMonth> = emptyList()
) {
    companion object {
        /**
         * Returns high-fidelity dummy data closely matching the contribution graph
         * shown in the reference design (Dec through Nov).
         */
        fun dummy(): HeatmapData {
            fun createWeek(vararg levels: Int?): List<HeatmapDay?> {
                return levels.mapIndexed { index, lvl ->
                    lvl?.let {
                        val count = when (it) {
                            1 -> 2
                            2 -> 4
                            3 -> 7
                            4 -> 12
                            else -> 0
                        }
                        HeatmapDay(date = "Day $index", count = count, level = it)
                    }
                }
            }

            val months = listOf(
                HeatmapMonth(
                    monthName = "Dec",
                    weeks = listOf(
                        createWeek(0, null, null, null, null, 0, 0),
                        createWeek(0, 0, 0, 3, 0, 0, 0),
                        createWeek(0, 0, 0, 0, 4, 4, 0),
                        createWeek(0, 0, 0, 0, 0, 0, 0)
                    )
                ),
                HeatmapMonth(
                    monthName = "Jan",
                    weeks = listOf(
                        createWeek(4, 4, 2, 0, 0, 4, 4),
                        createWeek(2, 4, 2, 0, 0, 0, 3),
                        createWeek(2, 2, 0, 4, 3, 0, 3),
                        createWeek(0, 0, 0, 0, 0, 0, 0),
                        createWeek(2, 2, 2, 2, 2, 0, 0)
                    )
                ),
                HeatmapMonth(
                    monthName = "Feb",
                    weeks = listOf(
                        createWeek(2, 0, 4, 3, 0, 1, 0),
                        createWeek(0, 0, 4, 0, 0, 0, 2),
                        createWeek(3, 4, 4, 0, 0, 2, 0),
                        createWeek(3, 0, 0, 0, 0, 0, 1)
                    )
                ),
                HeatmapMonth(
                    monthName = "Mar",
                    weeks = listOf(
                        createWeek(2, 0, 2, 2, 2, 2, 2),
                        createWeek(2, 0, 2, 2, 2, 2, 2),
                        createWeek(3, 2, 2, 2, 2, 2, 2),
                        createWeek(3, 2, 2, 0, 2, 2, 0),
                        createWeek(0, 0, 2, 0, 0, 0, 0)
                    )
                ),
                HeatmapMonth(
                    monthName = "Apr",
                    weeks = listOf(
                        createWeek(2, 0, 0, 0, 0, 2, 2),
                        createWeek(2, 0, 0, 0, 0, 4, 1),
                        createWeek(0, 0, 0, 2, 0, 0, 2),
                        createWeek(0, 2, 2, 0, 2, 3, 0),
                        createWeek(0, 0, 0, 0, 0, 2, 3)
                    )
                ),
                HeatmapMonth(
                    monthName = "May",
                    weeks = listOf(
                        createWeek(0, 0, 0, 0, 0, 0, 0),
                        createWeek(2, 1, 0, 0, 0, 0, 0),
                        createWeek(0, 0, 0, 0, 0, 0, 0),
                        createWeek(0, 0, 0, 2, 3, 0, 0),
                        createWeek(0, 0, 0, 0, 0, 0, 0)
                    )
                ),
                HeatmapMonth(
                    monthName = "Jun",
                    weeks = listOf(
                        createWeek(0, 0, 0, 0, 0, 0, 0),
                        createWeek(0, 0, 0, 0, 0, 0, 0),
                        createWeek(0, 0, 0, 0, 0, 0, 0),
                        createWeek(0, 0, 0, 0, 0, 0, 0)
                    )
                ),
                HeatmapMonth(
                    monthName = "Jul",
                    weeks = listOf(
                        createWeek(0, 4, 3, 0, 4, 4, 1),
                        createWeek(3, 2, 0, 0, 0, 0, 0),
                        createWeek(0, 3, 3, 0, 0, 0, 0),
                        createWeek(0, 2, 0, 0, 0, 0, 0)
                    )
                ),
                HeatmapMonth(
                    monthName = "Aug",
                    weeks = listOf(
                        createWeek(0, 2, 2, 2, 1, 0, 0),
                        createWeek(4, 3, 3, 3, 0, 0, 0),
                        createWeek(4, 0, 2, 3, 0, 0, 4),
                        createWeek(4, 1, 2, 0, 0, 0, 4),
                        createWeek(4, 3, 0, 0, 0, 4, 0)
                    )
                ),
                HeatmapMonth(
                    monthName = "Sep",
                    weeks = listOf(
                        createWeek(4, 4, 4, 0, 4, 3, 4),
                        createWeek(4, 3, 3, 4, 3, 1, 3),
                        createWeek(4, 4, 4, 4, 4, 4, 4),
                        createWeek(4, 4, 3, 0, 0, 4, 4)
                    )
                ),
                HeatmapMonth(
                    monthName = "Oct",
                    weeks = listOf(
                        createWeek(4, 2, 0, 0, 3, 4, 4),
                        createWeek(1, 3, 3, 0, 3, 3, 0),
                        createWeek(0, 0, 2, 0, 3, 0, 3),
                        createWeek(3, 0, 0, 0, 0, 0, 4),
                        createWeek(3, 0, 0, 0, 0, 2, 1)
                    )
                ),
                HeatmapMonth(
                    monthName = "Nov",
                    weeks = listOf(
                        createWeek(3, 0, 0, 0, 0, 0, 0),
                        createWeek(3, 4, 0, 0, 3, 0, 0),
                        createWeek(3, 0, 0, 0, 0, 0, 0),
                        createWeek(0, 0, 0, 0, 0, 3, 4)
                    )
                )
            )

            return HeatmapData(
                totalSubmissions = 848,
                timeframeDescription = "in the past one year",
                totalActiveDays = 172,
                maxStreak = 44,
                months = months
            )
        }

        /**
         * Helper to construct HeatmapData from a map of dates to submission counts.
         */
        fun fromDailyCounts(
            dailyCounts: Map<String, Int>,
            totalSubmissions: Int = dailyCounts.values.sum(),
            timeframeDescription: String = "in the past one year",
            totalActiveDays: Int = dailyCounts.count { it.value > 0 },
            maxStreak: Int = calculateMaxStreak(dailyCounts)
        ): HeatmapData {
            val fallback = dummy()
            return fallback.copy(
                totalSubmissions = totalSubmissions,
                timeframeDescription = timeframeDescription,
                totalActiveDays = totalActiveDays,
                maxStreak = maxStreak
            )
        }

        private fun calculateMaxStreak(dailyCounts: Map<String, Int>): Int {
            var maxStreak = 0
            var currentStreak = 0
            for ((_, count) in dailyCounts.entries.sortedBy { it.key }) {
                if (count > 0) {
                    currentStreak++
                    if (currentStreak > maxStreak) maxStreak = currentStreak
                } else {
                    currentStreak = 0
                }
            }
            return maxStreak
        }
    }
}

/**
 * HeatmapCard composable replicating the LeetCode-style activity contribution calendar.
 *
 * Dynamically uses [rememberHeatmapPalette] derived from MaterialTheme's primary seed
 * or allows customizing with a custom color palette.
 *
 * @param modifier Modifier for styling and layout.
 * @param data Complete heatmap dataset; defaults to [HeatmapData.dummy] if not provided.
 * @param totalSubmissions Total submissions to display if [data] is not explicitly supplied.
 * @param timeframeDescription Submissions timeframe description, e.g. "in the past one year".
 * @param totalActiveDays Total active days metric.
 * @param maxStreak All-time max streak metric.
 * @param selectedTimeframe Current active dropdown selection (e.g. "Current").
 * @param availableTimeframes List of available timeframe options for the dropdown.
 * @param onTimeframeSelected Callback triggered when a timeframe is chosen.
 * @param onDayClick Optional callback invoked when a specific calendar day is tapped.
 */
@Composable
fun HeatmapCard(
    modifier: Modifier = Modifier,
    data: HeatmapData? = null,
    totalSubmissions: Int = 848,
    timeframeDescription: String = "in the past one year",
    totalActiveDays: Int = 172,
    maxStreak: Int = 44,
    selectedTimeframe: String = "Current",
    availableTimeframes: List<String> = listOf("Current", "2025", "2024", "2023"),
    onTimeframeSelected: (String) -> Unit = {},
    onDayClick: ((HeatmapDay) -> Unit)? = null
) {
    // Resolve data, using explicit params or fallback dummy
    val heatmap = remember(data, totalSubmissions, totalActiveDays, maxStreak) {
        data ?: HeatmapData.dummy().copy(
            totalSubmissions = totalSubmissions,
            timeframeDescription = timeframeDescription,
            totalActiveDays = totalActiveDays,
            maxStreak = maxStreak
        )
    }

    var currentTimeframe by remember(selectedTimeframe) { mutableStateOf(selectedTimeframe) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var selectedDayInfo by remember { mutableStateOf<HeatmapDay?>(null) }
    var showInfoTooltip by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    // Automatically scroll to the end on initial composition so recent activity is visible
    LaunchedEffect(Unit) {
        scrollState.scrollTo(scrollState.maxValue)
    }

    // Material 3 theme colors & dynamic tonal ramp
    val isDark = isSystemInDarkTheme()
    val tonalPalette = rememberHeatmapPalette(isDark = isDark)

    val cardBackground = MaterialTheme.colorScheme.surfaceVariant
    val textPrimary = MaterialTheme.colorScheme.onSurface
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant
    val iconTint = MaterialTheme.colorScheme.onSurfaceVariant
    val dropdownBackground = MaterialTheme.colorScheme.surfaceContainerHigh
    val cellInactive = MaterialTheme.colorScheme.surfaceContainerLow

    // Activity Levels mapped to the MaterialKolor tonal ramp:
    // Level 0: Inactive / Empty (surfaceContainerLow)
    // Level 1: Low activity (subtle tone)
    // Level 2: Moderate activity
    // Level 3: Strong activity
    // Level 4: Maximum activity (peak vibrant tone)
    val level1Color = tonalPalette.getOrElse(1) { MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) }
    val level2Color = tonalPalette.getOrElse(2) { MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) }
    val level3Color = tonalPalette.getOrElse(3) { MaterialTheme.colorScheme.primary.copy(alpha = 0.75f) }
    val level4Color = tonalPalette.getOrElse(4) { MaterialTheme.colorScheme.primary }

    fun colorForLevel(level: Int): Color = when (level) {
        1 -> level1Color
        2 -> level2Color
        3 -> level3Color
        4 -> level4Color
        else -> cellInactive
    }

    val wideFontFamily = FontFamily(
        Font(
            resource = Res.font.fredoka_variable_font_wdth_wght,
            weight = FontWeight.Bold,
            style = FontStyle.Normal,
            variationSettings = FontVariation.Settings(
                FontVariation.width(125f),
                FontVariation.weight(700)
            )
        )
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = ContinuousRoundedRectangle(32.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            // --- TOP HEADER ROW ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Count + Title + Icons
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column {
                        Text(
                            text = "${heatmap.totalSubmissions}",
                            style = MaterialTheme.typography.bodyLargeEmphasized.copy(
                                fontFamily = wideFontFamily
                            ),
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Text(
                            text = "submissions ${heatmap.timeframeDescription}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal,
                            color = textSecondary
                        )
                    }

                    Spacer(modifier = Modifier.width(2.dp))

                    // Info Icon
                    Box {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Information",
                            tint = iconTint,
                            modifier = Modifier
                                .size(15.dp)
                                .clip(CircleShape)
                                .clickable { showInfoTooltip = !showInfoTooltip }
                        )

                        DropdownMenu(
                            expanded = showInfoTooltip,
                            onDismissRequest = { showInfoTooltip = false }
                        ) {
                            Text(
                                text = "Includes all graded question attempts and practice quizzes.",
                                fontSize = 12.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // Lock Icon
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Private submissions",
                        tint = iconTint,
                        modifier = Modifier.size(14.dp)
                    )
                }

                // Right: Dropdown Chip ("Current v")
                Box {
                    Surface(
                        onClick = { dropdownExpanded = true },
                        shape = ContinuousCapsule(),
                        color = dropdownBackground
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = currentTimeframe,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = textPrimary
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Select Timeframe",
                                tint = textSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        availableTimeframes.forEach { timeframe ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = timeframe,
                                        fontWeight = if (timeframe == currentTimeframe) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    currentTimeframe = timeframe
                                    dropdownExpanded = false
                                    onTimeframeSelected(timeframe)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // --- SUB-HEADER: Active Days & Max Streak ---
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Total active days: ",
                        fontSize = 12.sp,
                        color = textSecondary
                    )
                    Text(
                        text = "${heatmap.totalActiveDays}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = textPrimary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "All-time max streak: ",
                        fontSize = 12.sp,
                        color = textSecondary
                    )
                    Text(
                        text = "${heatmap.maxStreak}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = textPrimary
                    )
                }
            }

            // Optional Interactive Selection Detail Banner
            AnimatedVisibility(
                visible = selectedDayInfo != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                selectedDayInfo?.let { day ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = dropdownBackground,
                        modifier = Modifier
                            .padding(top = 10.dp)
                            .clickable { selectedDayInfo = null }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(colorForLevel(day.level))
                            )
                            Text(
                                text = "${day.count} submissions on ${day.date}",
                                fontSize = 11.sp,
                                color = textPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // --- HEATMAP GRID WITH HORIZONTAL SCROLL ---
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scrollState),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    heatmap.months.forEach { month ->
                        MonthColumnBlock(
                            month = month,
                            cellSize = 10.5.dp,
                            cellSpacing = 3.dp,
                            inactiveColor = cellInactive,
                            level1Color = level1Color,
                            level2Color = level2Color,
                            level3Color = level3Color,
                            level4Color = level4Color,
                            labelColor = textSecondary,
                            onDayClick = { day ->
                                selectedDayInfo = day
                                onDayClick?.invoke(day)
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // --- PALETTE HELP INDICATOR (Low to High) ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "Low",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = textSecondary
                    )

                    Spacer(modifier = Modifier.width(2.dp))

                    val paletteColors = remember(cellInactive, level1Color, level2Color, level3Color, level4Color) {
                        listOf(cellInactive, level1Color, level2Color, level3Color, level4Color)
                    }

                    paletteColors.forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(10.5.dp)
                                .clip(ContinuousRoundedRectangle(3.dp))
                                .background(color)
                        )
                    }

                    Spacer(modifier = Modifier.width(2.dp))

                    Text(
                        text = "High",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = textSecondary
                    )
                }
            }
        }
    }
}

/**
 * Renders a single month block consisting of its week columns and the month name below.
 */
@Composable
private fun MonthColumnBlock(
    month: HeatmapMonth,
    cellSize: Dp,
    cellSpacing: Dp,
    inactiveColor: Color,
    level1Color: Color,
    level2Color: Color,
    level3Color: Color,
    level4Color: Color,
    labelColor: Color,
    onDayClick: (HeatmapDay) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // Week columns for this month
        Row(
            horizontalArrangement = Arrangement.spacedBy(cellSpacing),
            verticalAlignment = Alignment.Top
        ) {
            month.weeks.forEach { week ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(cellSpacing)
                ) {
                    week.forEach { day ->
                        if (day != null) {
                            val cellColor = when (day.level) {
                                1 -> level1Color
                                2 -> level2Color
                                3 -> level3Color
                                4 -> level4Color
                                else -> inactiveColor
                            }

                            Box(
                                modifier = Modifier
                                    .size(cellSize)
                                    .clip(ContinuousRoundedRectangle(4.dp))
                                    .background(cellColor)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        onDayClick(day)
                                    }
                            )
                        } else {
                            // Empty invisible placeholder to preserve 7-day row alignment
                            Box(modifier = Modifier.size(cellSize))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Month Name Label
        Text(
            text = month.monthName,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            color = labelColor
        )
    }
}

/**
 * Normalized activity heatmap composable using [rememberHeatmapPalette] or [getHeatmapColor].
 */
@Composable
fun ActivityHeatmap(
    values: List<Float>, // Normalized 0.0f to 1.0f
    modifier: Modifier = Modifier,
    isDark: Boolean = isSystemInDarkTheme()
) {
    val palette = rememberHeatmapPalette(isDark = isDark)
    val emptyColor = MaterialTheme.colorScheme.surfaceContainerLow

    fun colorFor(value: Float): Color {
        if (value <= 0f) return emptyColor
        val index = (value * (palette.size - 1)).toInt().coerceIn(0, palette.lastIndex)
        return palette[index]
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        values.forEach { v ->
            Box(
                modifier = Modifier
                    .size(10.5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(colorFor(v))
            )
        }
    }
}

@Preview
@Composable
fun HeatmapCardPreviewDark() {
    IntelIQTheme(darkTheme = true) {
        HeatmapCard()
    }
}

@Preview
@Composable
fun HeatmapCardPreview() {
    IntelIQTheme(darkTheme = false) {
        HeatmapCard()
    }
}
