package com.techbrains.inteliq.presentation.quiz

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.techbrains.inteliq.getPlatform
import com.techbrains.inteliq.presentation.components.AppButton
import com.techbrains.inteliq.presentation.components.LottieLoader
import com.techbrains.inteliq.presentation.practice.PracticePreviewData
import com.techbrains.inteliq.presentation.practice.PracticeProblem
import com.techbrains.inteliq.presentation.theme.IntelIQTheme
import com.techbrains.inteliq.presentation.theme.MasteryClay
import com.techbrains.inteliq.presentation.theme.MasteryMoss
import com.techbrains.inteliq.presentation.theme.styles.ListItemPosition

/**
 * Universal individual Question / Test screen.
 * Any screen (Home, Practice, Discover, Learn, POTD) can redirect here with a unique [questionId].
 */
@Composable
fun QuestionTestScreen(
    viewModel: QuestionTestViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    QuestionTestScreenContent(
        state = state,
        onIntent = viewModel::onIntent,
        onBack = onBack,
        modifier = modifier
    )
}

@Composable
fun QuestionTestScreenContent(
    state: QuestionTestUiState,
    onIntent: (QuestionTestIntent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val hasWindowCaptionButtons = remember { getPlatform().hasWindowCaptionButtons }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        val isWide = maxWidth >= 840.dp
        val topPadding = if (hasWindowCaptionButtons) 36.dp else 12.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = if (isWide) 32.dp else 16.dp,
                    top = topPadding,
                    end = if (isWide) 32.dp else 16.dp,
                    bottom = 16.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar with Back, Question ID, Timer
            QuestionTestTopBar(
                questionId = state.question?.id ?: state.questionId,
                question = state.question,
                elapsedSeconds = state.elapsedSeconds,
                isTimerPaused = state.isTimerPaused,
                isSubmitted = state.isSubmitted,
                onBack = onBack,
                onToggleTimer = { onIntent(QuestionTestIntent.ToggleTimerPause) },
                modifier = Modifier.widthIn(max = 1080.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LottieLoader(size = 180.dp)
                            Text(
                                text = "Loading question ${state.questionId}...",
                                fontSize = 14.sp,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                }

                state.errorMessage != null || state.question == null -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = ContinuousRoundedRectangle(24.dp),
                            color = colors.surfaceContainerLow,
                            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f))
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = colors.error,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = "Question unavailable",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onSurface
                                )
                                Text(
                                    text = state.errorMessage ?: "Question '${state.questionId}' could not be found.",
                                    fontSize = 13.sp,
                                    color = colors.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(onClick = onBack) {
                                        Text("Go Back")
                                    }
                                    Button(
                                        onClick = {
                                            onIntent(QuestionTestIntent.LoadQuestion(state.questionId))
                                        }
                                    ) {
                                        Text("Retry")
                                    }
                                }
                            }
                        }
                    }
                }

                isWide -> {
                    val question = state.question
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(max = 1080.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        // Left Column: Question Prompt & Explanation
                        Column(
                            modifier = Modifier
                                .weight(1.05f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            QuestionPromptCard(
                                question = question,
                                isTimerPaused = state.isTimerPaused && !state.isSubmitted
                            )

                            AnimatedVisibility(
                                visible = state.isSubmitted,
                                enter = fadeIn(tween(220)) + expandVertically()
                            ) {
                                QuestionFeedbackCard(
                                    question = question,
                                    isCorrect = state.isCorrect == true,
                                    elapsedSeconds = state.submittedElapsedSeconds ?: state.elapsedSeconds
                                )
                            }
                        }

                        // Right Column: Options & Action Footer
                        Column(
                            modifier = Modifier
                                .weight(0.95f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Choose an answer",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )

                                QuestionOptionsGroup(
                                    options = state.sortedOptions,
                                    selectedKey = state.selectedOptionKey,
                                    correctKey = question.correctAnswer,
                                    isSubmitted = state.isSubmitted,
                                    isEnabled = !state.isTimerPaused || state.isSubmitted,
                                    onSelectOption = { onIntent(QuestionTestIntent.SelectOption(it)) }
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            QuestionActionFooter(
                                isSubmitted = state.isSubmitted,
                                canSubmit = state.selectedOptionKey != null && !state.isTimerPaused,
                                onSubmit = { onIntent(QuestionTestIntent.SubmitAnswer) },
                                onRetry = { onIntent(QuestionTestIntent.RetryQuestion) },
                                onDone = onBack
                            )
                        }
                    }
                }

                else -> {
                    val question = state.question
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .widthIn(max = 680.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            QuestionPromptCard(
                                question = question,
                                isTimerPaused = state.isTimerPaused && !state.isSubmitted
                            )

                            Text(
                                text = "Choose an answer",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )

                            QuestionOptionsGroup(
                                options = state.sortedOptions,
                                selectedKey = state.selectedOptionKey,
                                correctKey = question.correctAnswer,
                                isSubmitted = state.isSubmitted,
                                isEnabled = !state.isTimerPaused || state.isSubmitted,
                                onSelectOption = { onIntent(QuestionTestIntent.SelectOption(it)) }
                            )

                            AnimatedVisibility(
                                visible = state.isSubmitted,
                                enter = fadeIn(tween(220)) + expandVertically()
                            ) {
                                QuestionFeedbackCard(
                                    question = question,
                                    isCorrect = state.isCorrect == true,
                                    elapsedSeconds = state.submittedElapsedSeconds ?: state.elapsedSeconds
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        QuestionActionFooter(
                            isSubmitted = state.isSubmitted,
                            canSubmit = state.selectedOptionKey != null && !state.isTimerPaused,
                            onSubmit = { onIntent(QuestionTestIntent.SubmitAnswer) },
                            onRetry = { onIntent(QuestionTestIntent.RetryQuestion) },
                            onDone = onBack
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuestionTestTopBar(
    questionId: String,
    question: PracticeProblem?,
    elapsedSeconds: Int,
    isTimerPaused: Boolean,
    isSubmitted: Boolean,
    onBack: () -> Unit,
    onToggleTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = colors.surfaceContainerLow,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = questionId,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.onBackground
                    )
                    if (question?.isPotd == true) {
                        Surface(
                            shape = ContinuousCapsule,
                            color = colors.primary.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "POTD",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.primary,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                question?.topics?.firstOrNull()?.let { skill ->
                    Text(
                        text = skill,
                        fontSize = 12.sp,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        QuestionTimerPill(
            elapsedSeconds = elapsedSeconds,
            isPaused = isTimerPaused,
            isSubmitted = isSubmitted,
            onTogglePause = onToggleTimer
        )
    }
}

@Composable
fun QuestionTimerPill(
    elapsedSeconds: Int,
    isPaused: Boolean,
    isSubmitted: Boolean,
    onTogglePause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val bgColor = when {
        isSubmitted -> colors.surfaceContainerHigh
        isPaused -> colors.secondaryContainer
        else -> colors.primaryContainer.copy(alpha = 0.65f)
    }
    val contentColor = when {
        isSubmitted -> colors.onSurfaceVariant
        isPaused -> colors.onSecondaryContainer
        else -> colors.onPrimaryContainer
    }

    Surface(
        shape = ContinuousCapsule,
        color = bgColor,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.35f)),
        modifier = modifier.then(
            if (!isSubmitted) Modifier.clip(ContinuousCapsule).clickable(onClick = onTogglePause)
            else Modifier
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Timer,
                contentDescription = "Elapsed Time",
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = formatElapsedTime(elapsedSeconds),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
            if (!isSubmitted) {
                Icon(
                    imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                    contentDescription = if (isPaused) "Resume timer" else "Pause timer",
                    tint = contentColor,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
fun QuestionPromptCard(
    question: PracticeProblem,
    isTimerPaused: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = ContinuousRoundedRectangle(24.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = ContinuousCapsule,
                        color = question.difficulty.color.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "${question.difficulty.label} · ${question.difficultyScore}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = question.difficulty.color,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        shape = ContinuousCapsule,
                        color = colors.primary.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = "+${question.xpReward} XP",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = "MCQ",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurfaceVariant
                )
            }

            if (isTimerPaused) {
                Surface(
                    shape = ContinuousRoundedRectangle(14.dp),
                    color = colors.secondaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Timer paused — tap the timer pill above to resume.",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.onSecondaryContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                Text(
                    text = question.title,
                    fontSize = 17.sp,
                    lineHeight = 25.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface
                )
            }
        }
    }
}

@Composable
fun QuestionOptionsGroup(
    options: List<Pair<String, String>>,
    selectedKey: String?,
    correctKey: String,
    isSubmitted: Boolean,
    isEnabled: Boolean,
    onSelectOption: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { index, (key, value) ->
            val position = when {
                options.size == 1 -> ListItemPosition.Single
                index == 0 -> ListItemPosition.Leading
                index == options.lastIndex -> ListItemPosition.Trailing
                else -> ListItemPosition.Middle
            }

            QuestionOptionItem(
                optionKey = key,
                optionText = value,
                position = position,
                isSelected = selectedKey == key,
                isCorrectOption = key.equals(correctKey, ignoreCase = true),
                isSubmitted = isSubmitted,
                isEnabled = isEnabled,
                onClick = { onSelectOption(key) }
            )
        }
    }
}

@Composable
private fun QuestionOptionItem(
    optionKey: String,
    optionText: String,
    position: ListItemPosition,
    isSelected: Boolean,
    isCorrectOption: Boolean,
    isSubmitted: Boolean,
    isEnabled: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val outerCorner = 20.dp
    val innerCorner = 6.dp
    val itemShape = remember(position) {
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

    val targetContainerColor = when {
        isSubmitted && isCorrectOption -> MasteryMoss.copy(alpha = 0.16f)
        isSubmitted && isSelected && !isCorrectOption -> MasteryClay.copy(alpha = 0.16f)
        !isSubmitted && isSelected -> colors.primaryContainer.copy(alpha = 0.72f)
        else -> colors.surfaceContainerLow
    }

    val targetBorderColor = when {
        isSubmitted && isCorrectOption -> MasteryMoss
        isSubmitted && isSelected && !isCorrectOption -> MasteryClay
        !isSubmitted && isSelected -> colors.primary
        else -> colors.outlineVariant.copy(alpha = 0.42f)
    }

    val badgeContainerColor = when {
        isSubmitted && isCorrectOption -> MasteryMoss
        isSubmitted && isSelected && !isCorrectOption -> MasteryClay
        !isSubmitted && isSelected -> colors.primary
        else -> colors.surfaceContainerHighest
    }

    val badgeContentColor = when {
        (isSubmitted && (isCorrectOption || isSelected)) || (!isSubmitted && isSelected) -> colors.onPrimary
        else -> colors.onSurfaceVariant
    }

    val animatedContainerColor by animateColorAsState(
        targetValue = targetContainerColor,
        animationSpec = tween(180),
        label = "OptionBg"
    )
    val animatedBorderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = tween(180),
        label = "OptionBorder"
    )

    Surface(
        onClick = onClick,
        enabled = isEnabled && !isSubmitted,
        shape = itemShape,
        color = animatedContainerColor,
        border = BorderStroke(if (isSelected || (isSubmitted && isCorrectOption)) 1.5.dp else 1.dp, animatedBorderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(ContinuousRoundedRectangle(10.dp))
                    .background(badgeContainerColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = optionKey,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeContentColor
                )
            }

            Text(
                text = optionText,
                fontSize = 14.sp,
                fontWeight = if (isSelected || (isSubmitted && isCorrectOption)) FontWeight.Bold else FontWeight.Medium,
                color = colors.onSurface,
                modifier = Modifier.weight(1f)
            )

            if (isSubmitted) {
                when {
                    isCorrectOption -> Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Correct",
                        tint = MasteryMoss,
                        modifier = Modifier.size(20.dp)
                    )
                    isSelected -> Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Incorrect",
                        tint = MasteryClay,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Selected",
                    tint = colors.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun QuestionFeedbackCard(
    question: PracticeProblem,
    isCorrect: Boolean,
    elapsedSeconds: Int,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val accent = if (isCorrect) MasteryMoss else MasteryClay

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = ContinuousRoundedRectangle(22.dp),
        color = accent.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isCorrect) Icons.Rounded.AutoAwesome else Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isCorrect) "Correct Answer!" else "Answer: ${question.correctAnswer}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }

                Surface(
                    shape = ContinuousCapsule,
                    color = accent.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = if (isCorrect) "+${question.xpReward} XP · ${formatElapsedTime(elapsedSeconds)}"
                        else formatElapsedTime(elapsedSeconds),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }

            if (question.explanation.isNotBlank()) {
                Text(
                    text = question.explanation,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = colors.onSurface
                )
            }
        }
    }
}

@Composable
private fun QuestionActionFooter(
    isSubmitted: Boolean,
    canSubmit: Boolean,
    onSubmit: () -> Unit,
    onRetry: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isSubmitted) {
        AppButton(
            onClick = onSubmit,
            enabled = canSubmit,
            modifier = modifier.fillMaxWidth()
        ) {
            Text(
                text = "Submit Answer",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    } else {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onRetry,
                shape = ContinuousRoundedRectangle(24.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Retry", fontWeight = FontWeight.Bold)
            }

            AppButton(
                onClick = onDone,
                modifier = Modifier.weight(1.4f)
            ) {
                Text(
                    text = "Done",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun formatElapsedTime(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    val mStr = if (mins < 10) "0$mins" else mins.toString()
    val sStr = if (secs < 10) "0$secs" else secs.toString()
    return "$mStr:$sStr"
}

@Preview(name = "Question Test - Mobile", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun QuestionTestMobilePreview() {
    IntelIQTheme {
        val sample = PracticePreviewData.problems[1].copy(
            options = mapOf(
                "A" to "50",
                "B" to "74",
                "C" to "100",
                "D" to "150"
            ),
            correctAnswer = "C",
            explanation = "The median splits the data into two halves, so about half the 200 students, i.e. 100 students, scored above 74."
        )
        QuestionTestScreenContent(
            state = QuestionTestUiState(
                questionId = sample.id,
                isLoading = false,
                question = sample,
                selectedOptionKey = "C",
                elapsedSeconds = 27
            ),
            onIntent = {},
            onBack = {}
        )
    }
}

@Preview(name = "Question Test - Desktop", widthDp = 1280, heightDp = 820, showBackground = true)
@Composable
private fun QuestionTestDesktopPreview() {
    IntelIQTheme {
        val sample = PracticePreviewData.problems[1].copy(
            options = mapOf(
                "A" to "50",
                "B" to "74",
                "C" to "100",
                "D" to "150"
            ),
            correctAnswer = "C",
            explanation = "The median splits the data into two halves, so about half the 200 students, i.e. 100 students, scored above 74."
        )
        QuestionTestScreenContent(
            state = QuestionTestUiState(
                questionId = sample.id,
                isLoading = false,
                question = sample,
                selectedOptionKey = "C",
                isSubmitted = true,
                isCorrect = true,
                elapsedSeconds = 42,
                submittedElapsedSeconds = 42
            ),
            onIntent = {},
            onBack = {}
        )
    }
}
