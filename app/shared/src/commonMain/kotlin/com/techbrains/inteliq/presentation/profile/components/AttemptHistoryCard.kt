package com.techbrains.inteliq.presentation.profile.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.capsule.ContinuousCapsule
import com.kyant.capsule.ContinuousRoundedRectangle
import com.techbrains.inteliq.data.repository.PracticeRepositoryImpl
import com.techbrains.inteliq.domain.model.LocalAttemptRecord
import com.techbrains.inteliq.domain.model.QuestionDifficultyTier
import com.techbrains.inteliq.presentation.components.AppChip
import com.techbrains.inteliq.presentation.theme.IntelIQTheme
import com.techbrains.inteliq.presentation.theme.MasteryAmber
import com.techbrains.inteliq.presentation.theme.MasteryClay
import com.techbrains.inteliq.presentation.theme.MasteryMoss
import com.techbrains.inteliq.presentation.theme.styles.ListItemPosition

private enum class AttemptFilter(val label: String) {
    ALL("All"),
    CORRECT("Correct"),
    INCORRECT("Needs Review")
}

@Composable
fun AttemptHistoryCard(
    modifier: Modifier = Modifier,
    attempts: List<LocalAttemptRecord> = PracticeRepositoryImpl.defaultAttemptHistory(),
    onAttemptClick: (String) -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    val wideFontFamily = rememberProfileWideFont()
    var selectedFilter by remember { mutableStateOf(AttemptFilter.ALL) }
    var showAll by remember { mutableStateOf(false) }

    val filteredAttempts = remember(attempts, selectedFilter) {
        when (selectedFilter) {
            AttemptFilter.ALL -> attempts
            AttemptFilter.CORRECT -> attempts.filter { it.isCorrect }
            AttemptFilter.INCORRECT -> attempts.filter { !it.isCorrect }
        }
    }
    val visibleAttempts = if (showAll || filteredAttempts.size <= 5) {
        filteredAttempts
    } else {
        filteredAttempts.take(5)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = ContinuousRoundedRectangle(32.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Header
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
                            .background(colors.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Attempt History",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = wideFontFamily),
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = ContinuousCapsule,
                    color = colors.surface.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "${attempts.size} Attempts",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Filter chips
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AttemptFilter.entries.forEach { filter ->
                    AppChip(
                        label = filter.label,
                        isSelected = selectedFilter == filter,
                        onClick = { selectedFilter = filter }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (visibleAttempts.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = ContinuousRoundedRectangle(18.dp),
                    color = colors.surface.copy(alpha = 0.45f)
                ) {
                    Text(
                        text = "No attempts match this filter yet.",
                        fontSize = 13.sp,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    visibleAttempts.forEachIndexed { index, attempt ->
                        val position = when {
                            visibleAttempts.size == 1 -> ListItemPosition.Single
                            index == 0 -> ListItemPosition.Leading
                            index == visibleAttempts.lastIndex -> ListItemPosition.Trailing
                            else -> ListItemPosition.Middle
                        }
                        AttemptHistoryRow(
                            attempt = attempt,
                            position = position,
                            onClick = { onAttemptClick(attempt.questionId) }
                        )
                    }
                }
            }

            if (filteredAttempts.size > 5) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { showAll = !showAll }) {
                        Text(
                            text = if (showAll) "Show recent 5" else "Show all ${filteredAttempts.size} attempts",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AttemptHistoryRow(
    attempt: LocalAttemptRecord,
    position: ListItemPosition,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val outerCorner = 20.dp
    val innerCorner = 8.dp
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

    val difficultyColor = when (attempt.difficultyTier) {
        QuestionDifficultyTier.EASY -> MasteryMoss
        QuestionDifficultyTier.MEDIUM -> MasteryAmber
        QuestionDifficultyTier.HARD -> MasteryClay
    }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = rowShape,
        color = colors.surface.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = if (attempt.isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                contentDescription = if (attempt.isCorrect) "Correct" else "Incorrect",
                tint = if (attempt.isCorrect) MasteryMoss else MasteryClay,
                modifier = Modifier.size(20.dp)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = attempt.questionId,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary
                    )
                    Text(
                        text = "· ${attempt.skillName}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }

                Text(
                    text = attempt.questionTitle,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "${attempt.responseTimeSeconds}s",
                            fontSize = 11.sp,
                            color = colors.onSurfaceVariant
                        )
                    }

                    Text(
                        text = "· ${attempt.timestampLabel}",
                        fontSize = 11.sp,
                        color = colors.onSurfaceVariant
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Surface(
                    shape = ContinuousCapsule,
                    color = difficultyColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = attempt.difficultyTier.label,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = difficultyColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Text(
                    text = if (attempt.isCorrect) "+${attempt.xpEarned} XP" else "Retry",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (attempt.isCorrect) MasteryMoss else colors.primary
                )
            }
        }
    }
}

@Preview
@Composable
private fun AttemptHistoryCardPreview() {
    IntelIQTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            AttemptHistoryCard()
        }
    }
}
