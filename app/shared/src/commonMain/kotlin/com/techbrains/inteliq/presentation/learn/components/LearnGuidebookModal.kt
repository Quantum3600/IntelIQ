package com.techbrains.inteliq.presentation.learn.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kyant.capsule.ContinuousCapsule
import com.kyant.capsule.ContinuousRoundedRectangle
import com.techbrains.inteliq.presentation.learn.GuidebookTab
import com.techbrains.inteliq.presentation.learn.LearnCourseTrack
import com.techbrains.inteliq.presentation.navigation.LocalIsCompact
import com.techbrains.inteliq.presentation.theme.MasteryMoss

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnGuidebookModal(
    track: LearnCourseTrack,
    initialTab: GuidebookTab,
    pdfExported: Boolean,
    onExportPdf: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val isCompact = LocalIsCompact.current
    var activeTab by remember(initialTab, track.courseId) { mutableStateOf(initialTab) }

    val modalBody: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (activeTab == GuidebookTab.PDF) {
                            "Structured formula sheet & worked guidebook"
                        } else {
                            "DKT per-skill mastery & session trajectory"
                        },
                        fontSize = 12.sp,
                        color = colors.onSurfaceVariant
                    )
                }

                if (!isCompact) {
                    Surface(
                        onClick = onDismiss,
                        shape = CircleShape,
                        color = colors.surfaceContainerHigh,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Tab Switcher
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = ContinuousCapsule,
                color = colors.surfaceContainerHighest.copy(alpha = 0.65f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GuidebookTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        Surface(
                            onClick = { activeTab = tab },
                            modifier = Modifier.weight(1f),
                            shape = ContinuousCapsule,
                            color = if (selected) colors.primary else Color.Transparent
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (tab == GuidebookTab.PDF) {
                                        Icons.AutoMirrored.Rounded.MenuBook
                                    } else {
                                        Icons.Rounded.AutoGraph
                                    },
                                    contentDescription = null,
                                    tint = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = tab.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) colors.onPrimary else colors.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (activeTab == GuidebookTab.PDF) {
                GuidebookPdfContent(
                    track = track,
                    pdfExported = pdfExported,
                    onExportPdf = onExportPdf
                )
            } else {
                MasteryChartsContent(track = track)
            }
        }
    }

    if (isCompact) {
        val sheetState = rememberBottomSheetState(initialValue = SheetValue.Expanded)
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            containerColor = colors.surface
        ) {
            Box(modifier = Modifier.verticalScroll(rememberScrollState())) {
                modalBody()
            }
        }
    } else {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .padding(24.dp)
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .heightIn(max = 720.dp),
                shape = ContinuousRoundedRectangle(28.dp),
                color = colors.surface,
                tonalElevation = 6.dp,
                shadowElevation = 18.dp
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    modalBody()
                }
            }
        }
    }
}

@Composable
private fun GuidebookPdfContent(
    track: LearnCourseTrack,
    pdfExported: Boolean,
    onExportPdf: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // PDF Document Header Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = ContinuousRoundedRectangle(18.dp),
            color = colors.primaryContainer.copy(alpha = 0.45f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(ContinuousRoundedRectangle(12.dp))
                            .background(colors.primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = track.guidebookFileName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${track.guidebookSections.size} Chapters · Formula & Proof Reference",
                            fontSize = 11.sp,
                            color = colors.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = onExportPdf,
                    shape = ContinuousCapsule,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (pdfExported) MasteryMoss else colors.primary,
                        contentColor = if (pdfExported) Color.White else colors.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = if (pdfExported) Icons.Rounded.CheckCircle else Icons.Rounded.Download,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (pdfExported) "Saved" else "Save PDF",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        AnimatedVisibility(visible = pdfExported) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = ContinuousRoundedRectangle(14.dp),
                color = MasteryMoss.copy(alpha = 0.14f)
            ) {
                Text(
                    text = "Guidebook ready for offline review (${track.guidebookFileName}).",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MasteryMoss,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                )
            }
        }

        // Sections
        track.guidebookSections.forEach { section ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = ContinuousRoundedRectangle(20.dp),
                color = colors.surfaceContainerLow
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "CHAPTER ${section.chapterNumber} · ${section.title}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary
                    )
                    Text(
                        text = section.summary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = colors.onSurface
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = ContinuousRoundedRectangle(12.dp),
                        color = colors.surfaceContainer
                    ) {
                        Text(
                            text = section.keyFormula,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Text(
                        text = "Example: ${section.workedSample}",
                        fontSize = 12.sp,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = "Exam Tip: ${section.examTip}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MasteryMoss
                    )
                }
            }
        }
    }
}

@Composable
private fun MasteryChartsContent(
    track: LearnCourseTrack
) {
    val colors = MaterialTheme.colorScheme

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. Mastery Trajectory Area/Line Chart
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = ContinuousRoundedRectangle(20.dp),
            color = colors.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Course Mastery Trajectory",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                        Text(
                            text = "DKT estimated mastery across recent study sessions",
                            fontSize = 11.sp,
                            color = colors.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = ContinuousCapsule,
                        color = MasteryMoss.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "Avg ${track.averageMasteryPercent}%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MasteryMoss,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }

                val points = track.masteryTrendHistory
                val chartLineColor = colors.primary
                val gridColor = colors.outlineVariant.copy(alpha = 0.35f)
                val dotBorder = colors.surface

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    val leftPad = 8.dp.toPx()
                    val rightPad = 8.dp.toPx()
                    val topPad = 12.dp.toPx()
                    val bottomPad = 12.dp.toPx()
                    val usableW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                    val usableH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

                    // Horizontal 25%, 50%, 75% guide lines
                    listOf(0.25f, 0.50f, 0.75f).forEach { level ->
                        val y = topPad + usableH * (1f - level)
                        drawLine(
                            color = gridColor,
                            start = Offset(leftPad, y),
                            end = Offset(size.width - rightPad, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    if (points.size >= 2) {
                        val stepX = usableW / (points.size - 1).toFloat()
                        val coords = points.mapIndexed { idx, v ->
                            Offset(
                                x = leftPad + idx * stepX,
                                y = topPad + usableH * (1f - v.coerceIn(0f, 1f))
                            )
                        }

                        val linePath = Path().apply {
                            moveTo(coords.first().x, coords.first().y)
                            for (i in 0 until coords.lastIndex) {
                                val p1 = coords[i]
                                val p2 = coords[i + 1]
                                val midX = (p1.x + p2.x) / 2f
                                cubicTo(midX, p1.y, midX, p2.y, p2.x, p2.y)
                            }
                        }

                        val areaPath = Path().apply {
                            addPath(linePath)
                            lineTo(coords.last().x, topPad + usableH)
                            lineTo(coords.first().x, topPad + usableH)
                            close()
                        }

                        drawPath(
                            path = areaPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    chartLineColor.copy(alpha = 0.30f),
                                    chartLineColor.copy(alpha = 0.02f)
                                )
                            )
                        )

                        drawPath(
                            path = linePath,
                            color = chartLineColor,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )

                        coords.forEach { pt ->
                            drawCircle(color = dotBorder, radius = 5.dp.toPx(), center = pt)
                            drawCircle(color = chartLineColor, radius = 3.2.dp.toPx(), center = pt)
                        }
                    }
                }
            }
        }

        // 2. Per-Skill DKT Band Breakdown
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = ContinuousRoundedRectangle(20.dp),
            color = colors.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Skill Mastery Breakdown",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )

                track.skillCharts.forEach { skill ->
                    val pct = (skill.masteryScore * 100).toInt()
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = skill.skillName,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "$pct% · ${skill.band.label} (+${skill.weeklyDeltaPercent}%)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = skill.band.color
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(ContinuousCapsule)
                                .background(colors.surfaceContainerHighest)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(skill.masteryScore.coerceIn(0f, 1f))
                                    .height(8.dp)
                                    .clip(ContinuousCapsule)
                                    .background(skill.band.color)
                            )
                        }
                    }
                }
            }
        }
    }
}
