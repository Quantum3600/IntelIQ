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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.capsule.ContinuousCapsule
import com.kyant.capsule.ContinuousRoundedRectangle
import com.techbrains.inteliq.presentation.theme.Flame
import com.techbrains.inteliq.presentation.theme.IntelIQTheme
import com.techbrains.inteliq.presentation.theme.styles.ListItemPosition

@Immutable
data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val initials: String,
    val title: String,
    val weeklyXp: Int,
    val streakDays: Int,
    val avatarColor: Color,
    val isCurrentUser: Boolean = false
)

object WeeklyLeaderboardDefaults {
    fun entries(currentUserName: String = "You"): List<LeaderboardEntry> {
        val displayName = currentUserName.ifBlank { "You" }
        val initials = displayName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "YO" }

        return listOf(
            LeaderboardEntry(
                rank = 1,
                name = "Aarav Mehta",
                initials = "AM",
                title = "Gauss Tier · 2,480 Elo",
                weeklyXp = 1420,
                streakDays = 34,
                avatarColor = Color(0xFF8B5CF6)
            ),
            LeaderboardEntry(
                rank = 2,
                name = "Priya Nair",
                initials = "PN",
                title = "Euler Tier · 2,310 Elo",
                weeklyXp = 1285,
                streakDays = 26,
                avatarColor = Color(0xFF0EA5E9)
            ),
            LeaderboardEntry(
                rank = 3,
                name = displayName,
                initials = initials,
                title = "Diamond League · Master",
                weeklyXp = 1160,
                streakDays = 21,
                avatarColor = Color(0xFF10B981),
                isCurrentUser = true
            ),
            LeaderboardEntry(
                rank = 4,
                name = "Rohan Verma",
                initials = "RV",
                title = "Diamond League · 2,050 Elo",
                weeklyXp = 1040,
                streakDays = 19,
                avatarColor = Color(0xFFF59E0B)
            ),
            LeaderboardEntry(
                rank = 5,
                name = "Elena Rostova",
                initials = "ER",
                title = "Diamond League · 1,990 Elo",
                weeklyXp = 930,
                streakDays = 15,
                avatarColor = Color(0xFFEC4899)
            )
        )
    }
}

@Composable
fun WeeklyLeaderboardCard(
    modifier: Modifier = Modifier,
    currentUserName: String = "You",
    resetCountdown: String = "Resets in 2d 14h",
    entries: List<LeaderboardEntry> = WeeklyLeaderboardDefaults.entries(currentUserName)
) {
    val colors = MaterialTheme.colorScheme
    val wideFontFamily = rememberProfileWideFont()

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
                            .background(Color(0xFF8B5CF6).copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFF8B5CF6),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Weekly Leaderboard",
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
                        text = resetCountdown,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                entries.forEachIndexed { index, entry ->
                    val position = when {
                        entries.size == 1 -> ListItemPosition.Single
                        index == 0 -> ListItemPosition.Leading
                        index == entries.lastIndex -> ListItemPosition.Trailing
                        else -> ListItemPosition.Middle
                    }
                    LeaderboardRow(
                        entry = entry,
                        position = position
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Diamond League · Top 30 advance this week",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = colors.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LeaderboardRow(
    entry: LeaderboardEntry,
    position: ListItemPosition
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

    val rankColor = when (entry.rank) {
        1 -> Color(0xFFF59E0B)
        2 -> Color(0xFF94A3B8)
        3 -> Color(0xFFCD7F32)
        else -> colors.onSurfaceVariant
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = rowShape,
        color = if (entry.isCurrentUser) {
            colors.primaryContainer.copy(alpha = 0.72f)
        } else {
            colors.surface.copy(alpha = 0.55f)
        },
        border = if (entry.isCurrentUser) {
            BorderStroke(1.dp, colors.primary.copy(alpha = 0.45f))
        } else {
            BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.25f))
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Rank Pill
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(
                        if (entry.rank <= 3) rankColor.copy(alpha = 0.18f)
                        else colors.surfaceContainerHigh
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${entry.rank}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = rankColor
                )
            }

            // Initials Avatar
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(entry.avatarColor.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = entry.initials,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = entry.avatarColor
                )
            }

            // Name & Title
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = entry.name,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (entry.isCurrentUser) colors.onPrimaryContainer else colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (entry.isCurrentUser) {
                        Surface(
                            shape = ContinuousCapsule,
                            color = colors.primary
                        ) {
                            Text(
                                text = "YOU",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.onPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = entry.title,
                    fontSize = 11.sp,
                    color = if (entry.isCurrentUser) {
                        colors.onPrimaryContainer.copy(alpha = 0.78f)
                    } else {
                        colors.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Weekly XP + Streak
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = if (entry.isCurrentUser) colors.onPrimaryContainer else colors.primary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "${entry.weeklyXp} XP",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (entry.isCurrentUser) colors.onPrimaryContainer else colors.onSurface
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = Flame,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = "${entry.streakDays}d",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (entry.isCurrentUser) {
                            colors.onPrimaryContainer.copy(alpha = 0.8f)
                        } else {
                            colors.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun WeeklyLeaderboardCardPreview() {
    IntelIQTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            WeeklyLeaderboardCard(currentUserName = "Tanisha Singh")
        }
    }
}
