package com.techbrains.inteliq.presentation.quiz

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.capsule.ContinuousCapsule
import com.kyant.capsule.ContinuousRoundedRectangle
import com.techbrains.inteliq.domain.model.QuestionAttemptMetric
import com.techbrains.inteliq.domain.model.QuizSessionMetrics
import com.techbrains.inteliq.getPlatform
import com.techbrains.inteliq.presentation.components.AppButton
import com.techbrains.inteliq.presentation.components.LottieLoader
import com.techbrains.inteliq.presentation.navigation.BackHandler
import com.techbrains.inteliq.presentation.practice.PracticePreviewData
import com.techbrains.inteliq.presentation.practice.PracticeProblem
import com.techbrains.inteliq.presentation.theme.Flame
import com.techbrains.inteliq.presentation.theme.IntelIQTheme
import com.techbrains.inteliq.presentation.theme.MasteryAmber
import com.techbrains.inteliq.presentation.theme.MasteryClay
import com.techbrains.inteliq.presentation.theme.MasteryMoss
import kotlin.math.roundToInt

@Composable
fun CourseQuizScreen(
    viewModel: CourseQuizViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    CourseQuizScreenContent(
        state = state,
        onIntent = viewModel::onIntent,
        onBack = onBack,
        modifier = modifier
    )
}

@Composable
fun CourseQuizScreenContent(
    state: CourseQuizUiState,
    onIntent: (CourseQuizIntent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val hasWindowCaptionButtons = remember { getPlatform().hasWindowCaptionButtons }
    var showExitConfirm by remember { mutableStateOf(false) }

    val handleExitRequest = {
        if (state.answeredCount > 0 && !state.isCompleted) {
            showExitConfirm = true
        } else {
            onBack()
        }
    }

    BackHandler(enabled = !showExitConfirm && state.answeredCount > 0 && !state.isCompleted) {
        showExitConfirm = true
    }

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
            when {
                state.isLoading -> {
                    DuolingoQuizTopBar(
                        progress = 0f,
                        correctCount = 0,
                        wrongCount = 0,
                        elapsedSeconds = 0,
                        isTimerPaused = false,
                        isSubmitted = true,
                        onClose = onBack,
                        onToggleTimer = {},
                        modifier = Modifier.widthIn(max = 960.dp)
                    )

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
                                text = "Preparing ${state.courseTitle} quiz...",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                }

                state.errorMessage != null || (!state.isCompleted && state.currentQuestion == null) -> {
                    DuolingoQuizTopBar(
                        progress = 0f,
                        correctCount = 0,
                        wrongCount = 0,
                        elapsedSeconds = 0,
                        isTimerPaused = false,
                        isSubmitted = true,
                        onClose = onBack,
                        onToggleTimer = {},
                        modifier = Modifier.widthIn(max = 960.dp)
                    )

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
                                    text = "Quiz unavailable",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onSurface
                                )
                                Text(
                                    text = state.errorMessage ?: "Unable to load questions for this course.",
                                    fontSize = 13.sp,
                                    color = colors.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(onClick = onBack) {
                                        Text("Back")
                                    }
                                    Button(onClick = { onIntent(CourseQuizIntent.LoadQuiz) }) {
                                        Text("Retry")
                                    }
                                }
                            }
                        }
                    }
                }

                state.isCompleted && state.savedMetrics != null -> {
                    QuizCompletionSummaryView(
                        metrics = state.savedMetrics,
                        bestStreak = state.bestStreak,
                        onRestart = { onIntent(CourseQuizIntent.RestartQuiz) },
                        onDone = onBack,
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(max = 820.dp)
                    )
                }

                else -> {
                    val question = state.currentQuestion ?: return@Column

                    DuolingoQuizTopBar(
                        progress = state.progressFraction,
                        correctCount = state.correctCount,
                        wrongCount = state.wrongCount,
                        elapsedSeconds = state.currentElapsedSeconds,
                        isTimerPaused = state.isTimerPaused,
                        isSubmitted = state.isCurrentSubmitted,
                        onClose = handleExitRequest,
                        onToggleTimer = { onIntent(CourseQuizIntent.ToggleTimerPause) },
                        modifier = Modifier.widthIn(max = 960.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    QuizMetaRibbon(
                        courseTitle = state.courseTitle,
                        questionIndex = state.currentIndex,
                        totalQuestions = state.totalQuestions,
                        currentStreak = state.currentStreak,
                        runningAvgTimeSeconds = state.runningAvgTimeSeconds,
                        answeredCount = state.answeredCount,
                        modifier = Modifier.widthIn(max = 960.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Question Stage
                    AnimatedContent(
                        targetState = state.currentIndex,
                        transitionSpec = {
                            (fadeIn(tween(220)) + slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { it / 4 })
                                .togetherWith(
                                    fadeOut(tween(180)) + slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { -it / 4 }
                                )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(max = 960.dp)
                            .fillMaxWidth(),
                        label = "QuizQuestionTransition"
                    ) { _ ->
                        val activeQuestion = state.currentQuestion ?: question
                        if (isWide) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.spacedBy(24.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    DuolingoQuestionCard(
                                        question = activeQuestion,
                                        isTimerPaused = state.isTimerPaused && !state.isCurrentSubmitted
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Select the best answer",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )

                                    QuestionOptionsGroup(
                                        options = state.sortedOptions,
                                        selectedKey = state.selectedOptionKey,
                                        correctKey = activeQuestion.correctAnswer,
                                        isSubmitted = state.isCurrentSubmitted,
                                        isEnabled = !state.isTimerPaused || state.isCurrentSubmitted,
                                        onSelectOption = { onIntent(CourseQuizIntent.SelectOption(it)) }
                                    )
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                DuolingoQuestionCard(
                                    question = activeQuestion,
                                    isTimerPaused = state.isTimerPaused && !state.isCurrentSubmitted
                                )

                                Text(
                                    text = "Select the best answer",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )

                                QuestionOptionsGroup(
                                    options = state.sortedOptions,
                                    selectedKey = state.selectedOptionKey,
                                    correctKey = activeQuestion.correctAnswer,
                                    isSubmitted = state.isCurrentSubmitted,
                                    isEnabled = !state.isTimerPaused || state.isCurrentSubmitted,
                                    onSelectOption = { onIntent(CourseQuizIntent.SelectOption(it)) }
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    DuolingoQuizBottomBar(
                        question = question,
                        isSubmitted = state.isCurrentSubmitted,
                        isCorrect = state.isCurrentCorrect == true,
                        canCheck = state.selectedOptionKey != null && !state.isTimerPaused,
                        isLastQuestion = state.isLastQuestion,
                        lastRecordedTimeMs = state.questionMetrics.lastOrNull()?.timeTakenMs,
                        onCheck = { onIntent(CourseQuizIntent.CheckAnswer) },
                        onNext = { onIntent(CourseQuizIntent.NextQuestion) },
                        modifier = Modifier.widthIn(max = 960.dp)
                    )
                }
            }
        }
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            shape = ContinuousRoundedRectangle(26.dp),
            title = {
                Text(
                    text = "Leave quiz?",
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "You've answered ${state.answeredCount} of ${state.totalQuestions} questions. Leave now and end this quiz session?",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirm = false
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MasteryClay,
                        contentColor = Color.White
                    ),
                    shape = ContinuousCapsule
                ) {
                    Text("Leave", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) {
                    Text("Keep Going", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun DuolingoQuizTopBar(
    progress: Float,
    correctCount: Int,
    wrongCount: Int,
    elapsedSeconds: Int,
    isTimerPaused: Boolean,
    isSubmitted: Boolean,
    onClose: () -> Unit,
    onToggleTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            onClick = onClose,
            shape = CircleShape,
            color = colors.surfaceContainerLow,
            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close quiz",
                    tint = colors.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        DuolingoProgressBar(
            progress = progress,
            modifier = Modifier.weight(1f)
        )

        // Live right / wrong pills
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = ContinuousCapsule,
                color = MasteryMoss.copy(alpha = 0.14f)
            ) {
                Text(
                    text = "✓ $correctCount",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MasteryMoss,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                )
            }
            Surface(
                shape = ContinuousCapsule,
                color = MasteryClay.copy(alpha = 0.14f)
            ) {
                Text(
                    text = "✗ $wrongCount",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MasteryClay,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                )
            }
        }

        QuestionTimerPill(
            elapsedSeconds = elapsedSeconds,
            isPaused = isTimerPaused,
            isSubmitted = isSubmitted,
            onTogglePause = onToggleTimer
        )
    }
}

@Composable
private fun DuolingoProgressBar(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "DuolingoProgressBar"
    )
    val fillFraction = animatedProgress.coerceAtLeast(0.03f)

    Box(
        modifier = modifier
            .height(14.dp)
            .clip(CircleShape)
            .background(colors.surfaceContainerHighest)
    ) {
        if (animatedProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fillFraction)
                    .clip(CircleShape)
                    .background(MasteryMoss)
            ) {
                // Glossy Duolingo highlight stripe
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                        .height(3.5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.28f))
                )
            }
        }
    }
}

@Composable
private fun QuizMetaRibbon(
    courseTitle: String,
    questionIndex: Int,
    totalQuestions: Int,
    currentStreak: Int,
    runningAvgTimeSeconds: Double,
    answeredCount: Int,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = courseTitle,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Question ${questionIndex + 1} of $totalQuestions",
                fontSize = 12.sp,
                color = colors.onSurfaceVariant
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (currentStreak >= 2) {
                Surface(
                    shape = ContinuousCapsule,
                    color = Flame.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = Flame,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "$currentStreak streak",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Flame
                        )
                    }
                }
            }

            if (answeredCount > 0) {
                Surface(
                    shape = ContinuousCapsule,
                    color = colors.surfaceContainerHigh
                ) {
                    Text(
                        text = "Avg ${formatSecondsOneDecimal(runningAvgTimeSeconds)}/q",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DuolingoQuestionCard(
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
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    question.topics.firstOrNull()?.let { skill ->
                        Surface(
                            shape = ContinuousCapsule,
                            color = colors.primaryContainer.copy(alpha = 0.7f)
                        ) {
                            Text(
                                text = skill,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.onPrimaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Surface(
                        shape = ContinuousCapsule,
                        color = question.difficulty.color.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = question.difficulty.label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = question.difficulty.color,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Surface(
                    shape = ContinuousCapsule,
                    color = MasteryAmber.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "+${question.xpReward} XP",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MasteryAmber,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            if (isTimerPaused) {
                Surface(
                    shape = ContinuousRoundedRectangle(14.dp),
                    color = colors.secondaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Quiz paused — tap the timer pill above to resume.",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.onSecondaryContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                Text(
                    text = question.title,
                    fontSize = 18.sp,
                    lineHeight = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface
                )
            }
        }
    }
}

@Composable
private fun DuolingoQuizBottomBar(
    question: PracticeProblem,
    isSubmitted: Boolean,
    isCorrect: Boolean,
    canCheck: Boolean,
    isLastQuestion: Boolean,
    lastRecordedTimeMs: Long?,
    onCheck: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val accent = if (isCorrect) MasteryMoss else MasteryClay

    Column(modifier = modifier.fillMaxWidth()) {
        AnimatedVisibility(
            visible = isSubmitted,
            enter = fadeIn(tween(200)) + expandVertically(tween(240)),
            label = "DuolingoFeedbackBanner"
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                shape = ContinuousRoundedRectangle(24.dp),
                color = accent.copy(alpha = 0.13f),
                border = BorderStroke(1.5.dp, accent.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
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
                                imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = if (isCorrect) "Nicely done!" else "Correct answer: ${question.correctAnswer}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                        }

                        val timeText = lastRecordedTimeMs?.let { formatSecondsOneDecimal(it / 1000.0) }
                        Surface(
                            shape = ContinuousCapsule,
                            color = accent.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = buildString {
                                    if (isCorrect) append("+${question.xpReward} XP")
                                    else append("Review")
                                    if (timeText != null) append(" · $timeText")
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (question.explanation.isNotBlank()) {
                        Text(
                            text = question.explanation,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = colors.onSurface
                        )
                    }

                    Button(
                        onClick = onNext,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = ContinuousCapsule,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = if (isLastQuestion) "FINISH QUIZ" else "NEXT",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        if (!isSubmitted) {
            AppButton(
                onClick = onCheck,
                enabled = canCheck,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = "CHECK",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp
                )
            }
        }
    }
}

@Composable
private fun QuizCompletionSummaryView(
    metrics: QuizSessionMetrics,
    bestStreak: Int,
    onRestart: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Header Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = ContinuousRoundedRectangle(28.dp),
                color = colors.surfaceContainerLow,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(MasteryMoss.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = MasteryMoss,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Text(
                        text = "Quiz Complete!",
                        style = MaterialTheme.typography.headlineMedium,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )

                    Text(
                        text = metrics.courseTitle,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.onSurfaceVariant
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = ContinuousCapsule,
                            color = MasteryMoss.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "${metrics.accuracyPercent}% Accuracy",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MasteryMoss,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                        if (bestStreak >= 2) {
                            Surface(
                                shape = ContinuousCapsule,
                                color = Flame.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "$bestStreak Best Streak",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Flame,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Metrics Grid (2x2)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuizSummaryMetricTile(
                    label = "RIGHT",
                    value = "${metrics.correctCount}",
                    subtitle = "of ${metrics.totalQuestions} questions",
                    accent = MasteryMoss,
                    icon = Icons.Rounded.CheckCircle,
                    modifier = Modifier.weight(1f)
                )
                QuizSummaryMetricTile(
                    label = "WRONG",
                    value = "${metrics.wrongCount}",
                    subtitle = "needs review",
                    accent = MasteryClay,
                    icon = Icons.Rounded.Close,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuizSummaryMetricTile(
                    label = "AVG TIME / Q",
                    value = formatSecondsOneDecimal(metrics.avgTimePerQuestionSeconds),
                    subtitle = "Total ${formatSecondsOneDecimal(metrics.totalTimeMs / 1000.0)}",
                    accent = colors.primary,
                    icon = Icons.Rounded.Timer,
                    modifier = Modifier.weight(1f)
                )
                QuizSummaryMetricTile(
                    label = "XP EARNED",
                    value = "+${metrics.xpEarned}",
                    subtitle = "Knowledge points",
                    accent = MasteryAmber,
                    icon = Icons.Rounded.AutoAwesome,
                    modifier = Modifier.weight(1f)
                )
            }

            // Stored for KT Model Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = ContinuousRoundedRectangle(20.dp),
                color = colors.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(colors.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Psychology,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Metrics stored for adaptive model",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                        Text(
                            text = "${metrics.questionMetrics.size} attempt events saved · Avg ${metrics.avgTimePerQuestionMs} ms/question",
                            fontSize = 11.sp,
                            color = colors.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = ContinuousCapsule,
                        color = MasteryMoss.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "Saved",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MasteryMoss,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Per-question breakdown
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "QUESTION BREAKDOWN",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                metrics.questionMetrics.forEachIndexed { idx, item ->
                    QuestionMetricRow(
                        index = idx + 1,
                        metric = item
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onRestart,
                shape = ContinuousCapsule,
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
                Text("Practice Again", fontWeight = FontWeight.Bold)
            }

            AppButton(
                onClick = onDone,
                modifier = Modifier
                    .weight(1.2f)
                    .height(48.dp)
            ) {
                Text("Done", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun QuizSummaryMetricTile(
    label: String,
    value: String,
    subtitle: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = ContinuousRoundedRectangle(20.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    color = colors.onSurfaceVariant
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = value,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuestionMetricRow(
    index: Int,
    metric: QuestionAttemptMetric
) {
    val colors = MaterialTheme.colorScheme
    val accent = if (metric.isCorrect) MasteryMoss else MasteryClay

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = ContinuousRoundedRectangle(16.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Q$index",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = metric.skillName,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (metric.isCorrect) {
                        "${metric.questionId} · Answered ${metric.selectedOption}"
                    } else {
                        "${metric.questionId} · You: ${metric.selectedOption}, Correct: ${metric.correctOption}"
                    },
                    fontSize = 11.sp,
                    color = colors.onSurfaceVariant
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = if (metric.isCorrect) "Right" else "Wrong",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                Text(
                    text = formatSecondsOneDecimal(metric.timeTakenMs / 1000.0),
                    fontSize = 11.sp,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

private fun formatSecondsOneDecimal(seconds: Double): String {
    val tenths = (seconds.coerceAtLeast(0.0) * 10.0).roundToInt()
    val whole = tenths / 10
    val frac = tenths % 10
    return "$whole.${frac}s"
}

@Preview(name = "Course Quiz - Mobile", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun CourseQuizMobilePreview() {
    IntelIQTheme {
        val sample = PracticePreviewData.problems[1].copy(
            options = mapOf(
                "A" to "50",
                "B" to "74",
                "C" to "100",
                "D" to "150"
            ),
            correctAnswer = "C",
            explanation = "The median splits the data into two halves, so about 100 students scored above 74."
        )
        CourseQuizScreenContent(
            state = CourseQuizUiState(
                courseId = "course_prob_stats",
                courseTitle = "Data Analysis & Probability",
                categoryId = "data_prob",
                isLoading = false,
                questions = listOf(sample, sample, sample, sample),
                currentIndex = 1,
                selectedOptionKey = "C",
                isCurrentSubmitted = true,
                isCurrentCorrect = true,
                currentElapsedSeconds = 12,
                currentStreak = 2,
                correctCount = 2,
                wrongCount = 0,
                xpEarned = 80,
                questionMetrics = listOf(
                    QuestionAttemptMetric(
                        questionId = "Q0001",
                        skillId = 0,
                        skillName = "Box and Whisker",
                        difficultyScore = 0.2,
                        selectedOption = "B",
                        correctOption = "B",
                        isCorrect = true,
                        timeTakenMs = 9400L,
                        orderIndex = 0
                    ),
                    QuestionAttemptMetric(
                        questionId = "Q0004",
                        skillId = 0,
                        skillName = "Box and Whisker",
                        difficultyScore = 0.4,
                        selectedOption = "C",
                        correctOption = "C",
                        isCorrect = true,
                        timeTakenMs = 12200L,
                        orderIndex = 1
                    )
                )
            ),
            onIntent = {},
            onBack = {}
        )
    }
}
