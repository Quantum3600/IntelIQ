package com.techbrains.inteliq.presentation.profile.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.capsule.ContinuousCapsule
import com.kyant.capsule.ContinuousRoundedRectangle
import com.techbrains.inteliq.presentation.theme.IntelIQTheme
import inteliq.app.shared.generated.resources.Res
import inteliq.app.shared.generated.resources.fredoka_variable_font_wdth_wght
import inteliq.app.shared.generated.resources.profile
import io.github.quantum3600.stardust.stardustMeshAnimation
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource

/**
 * Profile card displaying user information, status badges, actions,
 * and key learning statistics.
 */
@Composable
fun ProfileCard(
    modifier: Modifier = Modifier,
    image: Painter = painterResource(Res.drawable.profile),
    name: String = "Tanisha Singh",
    username: String = "its_tanisha",
    leagueRank: String = "TOP 1.5% · DIAMOND LEAGUE",
    joinedDate: String = "Joined Sept 2023",
    region: String = "Region: India (North)",
    solvedProblems: Int = 142,
    totalProblems: Int = 420,
    currentStreak: Int = 18,
    maxStreak: Int = 45,
    eloRating: String = "2,140",
    eloTier: String = "Master",
    isVerified: Boolean = true,
    onShareProfile: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val isCompact = maxWidth < 680.dp
        val isWide = maxWidth >= 720.dp
        val avatarSize = 130.dp
        val avatarOffset = 65.dp

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = avatarOffset),
                shape = ContinuousRoundedRectangle(32.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = if (isCompact) (avatarOffset + 16.dp) else 16.dp,
                            bottom = 12.dp,
                            start = 12.dp,
                            end = 12.dp
                        ),
                    horizontalAlignment = if (isCompact) Alignment.CenterHorizontally else Alignment.Start
                ) {
                    if (!isCompact) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Spacer(modifier = Modifier.width(24.dp + avatarSize + 16.dp - 12.dp))

                                ProfileDetails(
                                    name = name,
                                    username = username,
                                    leagueRank = leagueRank,
                                    joinedDate = joinedDate,
                                    region = region,
                                    isCompact = false
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            ProfileActions(
                                onShareProfile = onShareProfile,
                                onSettingsClick = onSettingsClick,
                                isCompact = false
                            )
                        }
                    } else {
                        ProfileDetails(
                            name = name,
                            username = username,
                            leagueRank = leagueRank,
                            joinedDate = joinedDate,
                            region = region,
                            isCompact = true
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        ProfileActions(
                            onShareProfile = onShareProfile,
                            onSettingsClick = onSettingsClick,
                            isCompact = true
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Bottom Section: 4 Stat Cards
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatCard(
                                modifier = Modifier.weight(1f),
                                icon = "✓",
                                title = "SOLVED PROBLEMS",
                                primaryValue = solvedProblems.toString(),
                                secondaryValue = "/ $totalProblems total"
                            )
                            StatCard(
                                modifier = Modifier.weight(1f),
                                icon = "🔥",
                                title = "CURRENT STREAK",
                                primaryValue = currentStreak.toString(),
                                secondaryValue = "Days on Fire"
                            )
                            StatCard(
                                modifier = Modifier.weight(1f),
                                icon = "⚡",
                                title = "MAX STREAK",
                                primaryValue = maxStreak.toString(),
                                secondaryValue = "Personal Best"
                            )
                            StatCard(
                                modifier = Modifier.weight(1f),
                                icon = "🏆",
                                title = "GLOBAL RATING",
                                primaryValue = eloRating,
                                badgeText = eloTier
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StatCard(
                                    modifier = Modifier.weight(1f),
                                    icon = "✓",
                                    title = "SOLVED PROBLEMS",
                                    primaryValue = solvedProblems.toString(),
                                    secondaryValue = "/ $totalProblems total"
                                )
                                StatCard(
                                    modifier = Modifier.weight(1f),
                                    icon = "🔥",
                                    title = "CURRENT STREAK",
                                    primaryValue = currentStreak.toString(),
                                    secondaryValue = "Days on Fire"
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StatCard(
                                    modifier = Modifier.weight(1f),
                                    icon = "⚡",
                                    title = "MAX STREAK",
                                    primaryValue = maxStreak.toString(),
                                    secondaryValue = "Personal Best"
                                )
                                StatCard(
                                    modifier = Modifier.weight(1f),
                                    icon = "🏆",
                                    title = "GLOBAL RATING",
                                    primaryValue = eloRating,
                                    badgeText = eloTier
                                )
                            }
                        }
                    }
                }
            }

            // Floating Avatar at top edge of Card
            if (isCompact) {
                ProfileAvatarWithBadge(
                    image = image,
                    isVerified = isVerified,
                    avatarSize = avatarSize,
                    showSurfaceBorder = true,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            } else {
                ProfileAvatarWithBadge(
                    image = image,
                    isVerified = isVerified,
                    avatarSize = avatarSize,
                    showSurfaceBorder = true,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 24.dp)
                )
            }
        }
    }
}

@Composable
fun ProfileAvatarWithBadge(
    image: Painter,
    modifier: Modifier = Modifier,
    isVerified: Boolean = true,
    avatarSize: Dp = 130.dp,
    showSurfaceBorder: Boolean = true,
) {
    val badgeSize = if (avatarSize > 100.dp) 28.dp else 24.dp
    val checkIconSize = if (avatarSize > 100.dp) 16.dp else 14.dp

    Box(
        modifier = modifier.size(avatarSize),
        contentAlignment = Alignment.Center
    ) {
        // Main Avatar Image
        Box(
            modifier = Modifier
                .size(avatarSize)
                .then(
                    if (showSurfaceBorder) {
                        Modifier
                            .border(
                                width = 4.dp,
                                color = MaterialTheme.colorScheme.surface,
                                shape = CircleShape
                            )
                            .padding(4.dp)
                    } else Modifier
                )
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Image(
                painter = image,
                contentDescription = "Profile Photo",
                modifier = Modifier.fillMaxSize()
            )
        }

        // Verified Badge at Bottom-Right
        if (isVerified) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(badgeSize)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.surface,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Verified",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(checkIconSize)
                )
            }
        }
    }
}

@Composable
fun ProfileImage(
    image: Painter,
    modifier: Modifier = Modifier,
) {
    ProfileAvatarWithBadge(
        image = image,
        modifier = modifier
    )
}

@Composable
private fun ProfileDetails(
    name: String,
    username: String,
    leagueRank: String,
    joinedDate: String,
    region: String,
    isCompact: Boolean,
    modifier: Modifier = Modifier,
) {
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
    Column(
        modifier = modifier,
        horizontalAlignment = if (isCompact) Alignment.CenterHorizontally else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Name
        Text(
            text = name,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = wideFontFamily
            ),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = if (isCompact) TextAlign.Center else TextAlign.Start
        )

        // Username & League Pills
        if (username.isNotBlank() || leagueRank.isNotBlank()) {
            FlowRow(
                modifier = if (isCompact) Modifier.fillMaxWidth() else Modifier,
                horizontalArrangement = if (isCompact) Arrangement.Center else Arrangement.spacedBy(
                    8.dp
                ),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (username.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (username.startsWith("@")) username else "@$username",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                if (isCompact) Spacer(Modifier.fillMaxWidth())
                if (leagueRank.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Text(
                            text = "💎 $leagueRank",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        // Meta items: Joined Date & Region
        if (joinedDate.isNotBlank() || region.isNotBlank()) {
            FlowRow(
                modifier = if (isCompact) Modifier.fillMaxWidth() else Modifier,
                horizontalArrangement = if (isCompact) Arrangement.Center else Arrangement.spacedBy(
                    16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (joinedDate.isNotBlank()) {
                    ProfileMetaItem(icon = "📅", text = joinedDate)
                }
                Spacer(Modifier.width(8.dp))
                if (region.isNotBlank()) {
                    ProfileMetaItem(icon = "🏳", text = region)
                }
            }
        }
    }
}

@Composable
private fun ProfileMetaItem(
    icon: String,
    text: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(text = icon, fontSize = 13.sp)
        Text(
            text = text,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
        )
    }
}

@Composable
private fun ProfileActions(
    onShareProfile: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    isCompact: Boolean = false,
) {
    Row(
        modifier = if (isCompact) modifier.fillMaxWidth() else modifier,
        horizontalArrangement = if (isCompact) Arrangement.Center else Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            modifier = Modifier
                .clip(ContinuousCapsule())
                .stardustMeshAnimation(
                    2, 2, colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.secondary,
                        MaterialTheme.colorScheme.tertiary
                    ), 0.8f, 0.2f, 32
                ).height(44.dp),
            onClick = onShareProfile,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
        ) {
            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = "Share Profile",
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "SHARE PROFILE",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.width(2.dp))
        IconButton(
            onClick = onSettingsClick,
            modifier = Modifier.height(44.dp),
            shape = ContinuousCapsule(),
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Settings",
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun StatCard(
    icon: String,
    title: String,
    primaryValue: String,
    modifier: Modifier = Modifier,
    secondaryValue: String? = null,
    badgeText: String? = null,
) {
    val wideFontFamily = FontFamily(
        Font(
            resource = Res.font.fredoka_variable_font_wdth_wght,
            weight = FontWeight.Bold,
            style = FontStyle.Normal,
            variationSettings = FontVariation.Settings(
                FontVariation.width(125f),
                FontVariation.weight(600)
            )
        )
    )
    Surface(
        modifier = modifier,
        shape = ContinuousRoundedRectangle(26.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header: icon + label
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = icon,
                    fontSize = 12.sp
                )
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }

            // Stat Value Row
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = primaryValue,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = wideFontFamily
                    ),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (!secondaryValue.isNullOrBlank()) {
                    Text(
                        text = secondaryValue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }

                if (!badgeText.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun ProfileCardPreview() {
    IntelIQTheme(darkTheme = true) {
        ProfileCard()
    }
}
