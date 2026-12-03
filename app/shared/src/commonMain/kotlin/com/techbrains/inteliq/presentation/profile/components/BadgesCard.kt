package com.techbrains.inteliq.presentation.profile.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.capsule.ContinuousCapsule
import com.kyant.capsule.ContinuousRoundedRectangle
import com.techbrains.inteliq.presentation.theme.Flame
import com.techbrains.inteliq.presentation.theme.IntelIQTheme
import com.techbrains.inteliq.presentation.theme.MasteryAmber
import com.techbrains.inteliq.presentation.theme.MasteryMoss
import inteliq.app.shared.generated.resources.Res
import inteliq.app.shared.generated.resources.fredoka_variable_font_wdth_wght
import org.jetbrains.compose.resources.Font

@Immutable
data class ProfileBadgeItem(
    val id: String,
    val title: String,
    val requirement: String,
    val icon: ImageVector,
    val accentColor: Color,
    val isUnlocked: Boolean,
    val progressLabel: String
)

object ProfileBadgesDefaults {
    fun items(): List<ProfileBadgeItem> = listOf(
        ProfileBadgeItem(
            id = "badge_streak_14",
            title = "Streak Pioneer",
            requirement = "14-Day Study Streak",
            icon = Icons.Rounded.LocalFireDepartment,
            accentColor = Flame,
            isUnlocked = true,
            progressLabel = "Unlocked"
        ),
        ProfileBadgeItem(
            id = "badge_algebra_master",
            title = "Algebra Architect",
            requirement = "80%+ Algebra Mastery",
            icon = Icons.Rounded.Functions,
            accentColor = Color(0xFF8B5CF6),
            isUnlocked = true,
            progressLabel = "Unlocked"
        ),
        ProfileBadgeItem(
            id = "badge_speed_solver",
            title = "Lightning Solver",
            requirement = "5 Solved Under 15s",
            icon = Icons.Rounded.Bolt,
            accentColor = Color(0xFF0EA5E9),
            isUnlocked = true,
            progressLabel = "Unlocked"
        ),
        ProfileBadgeItem(
            id = "badge_century",
            title = "Century Club",
            requirement = "100 Problems Solved",
            icon = Icons.Rounded.MilitaryTech,
            accentColor = MasteryMoss,
            isUnlocked = true,
            progressLabel = "Unlocked"
        ),
        ProfileBadgeItem(
            id = "badge_prob_ace",
            title = "Probability Ace",
            requirement = "Master 10 Stats Skills",
            icon = Icons.Rounded.Percent,
            accentColor = Color(0xFF14B8A6),
            isUnlocked = true,
            progressLabel = "Unlocked"
        ),
        ProfileBadgeItem(
            id = "badge_diamond_top",
            title = "Diamond Contender",
            requirement = "Top 5 Weekly League",
            icon = Icons.Rounded.WorkspacePremium,
            accentColor = MasteryAmber,
            isUnlocked = false,
            progressLabel = "Rank #3"
        ),
        ProfileBadgeItem(
            id = "badge_arith_blitz",
            title = "Mental Calculator",
            requirement = "25 Arithmetic Streak",
            icon = Icons.Rounded.Calculate,
            accentColor = Color(0xFF3B82F6),
            isUnlocked = false,
            progressLabel = "18 / 25"
        ),
        ProfileBadgeItem(
            id = "badge_potd_month",
            title = "Daily Devotee",
            requirement = "30 POTDs Completed",
            icon = Icons.Rounded.AutoAwesome,
            accentColor = Color(0xFFEC4899),
            isUnlocked = false,
            progressLabel = "21 / 30"
        )
    )
}

@Composable
fun BadgesCard(
    modifier: Modifier = Modifier,
    badges: List<ProfileBadgeItem> = ProfileBadgesDefaults.items()
) {
    val colors = MaterialTheme.colorScheme
    val wideFontFamily = rememberProfileWideFont()
    var showAll by remember { mutableStateOf(false) }

    val unlockedCount = remember(badges) { badges.count { it.isUnlocked } }
    val visibleBadges = if (showAll || badges.size <= 6) badges else badges.take(6)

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
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Badges & Milestones",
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
                    color = colors.primaryContainer.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = "$unlockedCount / ${badges.size} Unlocked",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val columns = when {
                    maxWidth >= 820.dp -> 4
                    maxWidth >= 520.dp -> 3
                    else -> 2
                }
                val rows = remember(visibleBadges, columns) {
                    visibleBadges.chunked(columns)
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { badge ->
                                BadgeTile(
                                    badge = badge,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            if (badges.size > 6) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { showAll = !showAll }) {
                        Text(
                            text = if (showAll) "Show less" else "View all ${badges.size} badges",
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
private fun BadgeTile(
    badge: ProfileBadgeItem,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val contentAlpha = if (badge.isUnlocked) 1f else 0.58f

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = ContinuousRoundedRectangle(20.dp),
        color = if (badge.isUnlocked) {
            colors.surface.copy(alpha = 0.65f)
        } else {
            colors.surface.copy(alpha = 0.32f)
        },
        border = BorderStroke(
            1.dp,
            if (badge.isUnlocked) badge.accentColor.copy(alpha = 0.28f)
            else colors.outlineVariant.copy(alpha = 0.35f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(contentAlpha)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (badge.isUnlocked) badge.accentColor.copy(alpha = 0.16f)
                            else colors.surfaceContainerHighest
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (badge.isUnlocked) badge.icon else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (badge.isUnlocked) badge.accentColor else colors.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }

                if (badge.isUnlocked) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Unlocked",
                        tint = MasteryMoss,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Surface(
                        shape = ContinuousCapsule,
                        color = colors.surfaceContainerHigh
                    ) {
                        Text(
                            text = badge.progressLabel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = badge.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = badge.requirement,
                    fontSize = 11.sp,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun rememberProfileWideFont(): FontFamily {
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

@Preview
@Composable
private fun BadgesCardPreview() {
    IntelIQTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            BadgesCard()
        }
    }
}
