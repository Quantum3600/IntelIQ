package com.techbrains.inteliq

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.techbrains.inteliq.data.api.AuthApiImpl
import com.techbrains.inteliq.data.api.BundledMathDatasetDataSource
import com.techbrains.inteliq.data.local.InMemoryTokenStorage
import com.techbrains.inteliq.data.local.InMemoryUserSessionLocalDataSource
import com.techbrains.inteliq.data.repository.AuthRepositoryImpl
import com.techbrains.inteliq.data.repository.PracticeRepositoryImpl
import com.techbrains.inteliq.domain.model.LocalAttemptRecord
import com.techbrains.inteliq.domain.usecase.GetAuthStateUseCase
import com.techbrains.inteliq.domain.usecase.GetCourseQuizQuestionsUseCase
import com.techbrains.inteliq.domain.usecase.GetPracticeDatasetUseCase
import com.techbrains.inteliq.domain.usecase.GetQuestionByIdUseCase
import com.techbrains.inteliq.domain.usecase.LoginUseCase
import com.techbrains.inteliq.domain.usecase.LogoutUseCase
import com.techbrains.inteliq.domain.usecase.ObserveAttemptHistoryUseCase
import com.techbrains.inteliq.domain.usecase.ObserveQuestionStatusesUseCase
import com.techbrains.inteliq.domain.usecase.RecordLocalAttemptUseCase
import com.techbrains.inteliq.domain.usecase.RegisterUseCase
import com.techbrains.inteliq.domain.usecase.SaveQuizSessionMetricsUseCase
import com.techbrains.inteliq.presentation.auth.AuthIntent
import com.techbrains.inteliq.presentation.auth.AuthScreen
import com.techbrains.inteliq.presentation.auth.AuthViewModel
import com.techbrains.inteliq.presentation.discover.DiscoverIntent
import com.techbrains.inteliq.presentation.discover.DiscoverScreen
import com.techbrains.inteliq.presentation.discover.DiscoverViewModel
import com.techbrains.inteliq.presentation.home.HomeScreen
import com.techbrains.inteliq.presentation.learn.CourseLearningScreen
import com.techbrains.inteliq.presentation.learn.LearnIntent
import com.techbrains.inteliq.presentation.learn.LearnScreen
import com.techbrains.inteliq.presentation.learn.LearnViewModel
import com.techbrains.inteliq.presentation.navigation.AdaptiveNavigationLayout
import com.techbrains.inteliq.presentation.navigation.BackHandler
import com.techbrains.inteliq.presentation.navigation.ScreenDestination
import com.techbrains.inteliq.presentation.navigation.rememberNavigator
import com.techbrains.inteliq.presentation.practice.PracticeScreen
import com.techbrains.inteliq.presentation.practice.PracticeViewModel
import com.techbrains.inteliq.presentation.profile.ProfileScreen
import com.techbrains.inteliq.presentation.profile.SettingsScreen
import com.techbrains.inteliq.presentation.quiz.CourseQuizScreen
import com.techbrains.inteliq.presentation.quiz.CourseQuizViewModel
import com.techbrains.inteliq.presentation.quiz.QuestionTestScreen
import com.techbrains.inteliq.presentation.quiz.QuestionTestViewModel
import com.techbrains.inteliq.presentation.splash.SplashScreen
import com.techbrains.inteliq.presentation.theme.DarkThemeMode
import com.techbrains.inteliq.presentation.theme.IntelIQTheme
import com.techbrains.inteliq.presentation.theme.ThemeState
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

@Composable
fun App(
    onThemeChanged: @Composable (isDark: Boolean) -> Unit = {}
) {
    var themeState by remember { mutableStateOf(ThemeState()) }

    val isDark = when (themeState.darkThemeMode) {
        DarkThemeMode.SYSTEM -> isSystemInDarkTheme()
        DarkThemeMode.LIGHT -> false
        DarkThemeMode.DARK -> true
    }

    onThemeChanged(isDark)

    IntelIQTheme(
        seedColor = themeState.seedColor,
        darkTheme = isDark,
        style = themeState.paletteStyle
    ) {
        val navigator = rememberNavigator(initialDestination = ScreenDestination.Auth)

        BackHandler(enabled = navigator.canGoBack) {
            navigator.popBackStack()
        }

        // Setup Dependencies
        val httpClient = remember {
            HttpClient(CIO) {
                install(ContentNegotiation) {
                    json(Json {
                        ignoreUnknownKeys = true
                        prettyPrint = true
                    })
                }
            }
        }
        val authApi = remember { AuthApiImpl(client = httpClient, baseUrl = getPlatform().defaultBaseUrl) }
        val tokenStorage = remember { InMemoryTokenStorage() }
        val sessionLocalDataSource = remember { InMemoryUserSessionLocalDataSource() }
        val authRepository = remember {
            AuthRepositoryImpl(
                authApi = authApi,
                tokenStorage = tokenStorage,
                userSessionLocalDataSource = sessionLocalDataSource
            )
        }

        val loginUseCase = remember { LoginUseCase(authRepository) }
        val registerUseCase = remember { RegisterUseCase(authRepository) }
        val logoutUseCase = remember { LogoutUseCase(authRepository) }
        val getAuthStateUseCase = remember { GetAuthStateUseCase(authRepository) }

        val authViewModel = remember {
            AuthViewModel(loginUseCase, registerUseCase, getAuthStateUseCase)
        }

        val practiceDataSource = remember { BundledMathDatasetDataSource() }
        val practiceRepository = remember {
            PracticeRepositoryImpl(localDataSource = practiceDataSource)
        }
        val getPracticeDatasetUseCase = remember { GetPracticeDatasetUseCase(practiceRepository) }
        val observeQuestionStatusesUseCase = remember { ObserveQuestionStatusesUseCase(practiceRepository) }
        val observeAttemptHistoryUseCase = remember { ObserveAttemptHistoryUseCase(practiceRepository) }
        val getQuestionByIdUseCase = remember { GetQuestionByIdUseCase(practiceRepository) }
        val getCourseQuizQuestionsUseCase = remember { GetCourseQuizQuestionsUseCase(practiceRepository) }
        val recordLocalAttemptUseCase = remember { RecordLocalAttemptUseCase(practiceRepository) }
        val saveQuizSessionMetricsUseCase = remember { SaveQuizSessionMetricsUseCase(practiceRepository) }
        val practiceViewModel = remember {
            PracticeViewModel(
                getPracticeDatasetUseCase = getPracticeDatasetUseCase,
                observeQuestionStatusesUseCase = observeQuestionStatusesUseCase
            )
        }
        val discoverViewModel = remember { DiscoverViewModel() }
        val learnViewModel = remember { LearnViewModel() }

        val authState by authViewModel.uiState.collectAsState()
        val attemptHistory by observeAttemptHistoryUseCase().collectAsState()

        val topLevelTarget = remember(navigator.currentDestination) {
            if (navigator.currentDestination is ScreenDestination.Main) "MAIN_SHELL"
            else navigator.currentDestination
        }

        AnimatedContent(
            targetState = topLevelTarget,
            transitionSpec = { fadeIn(animationSpec = tween(250)) togetherWith fadeOut(animationSpec = tween(250)) },
            label = "ScreenTransition"
        ) { target ->
            when (target) {
                is ScreenDestination.Splash -> {
                    SplashScreen(
                        onSplashFinished = {
                            navigator.navigateTo(ScreenDestination.Auth)
                        }
                    )
                }

                is ScreenDestination.Auth -> {
                    AuthScreen(
                        state = authState,
                        onIntent = { intent ->
                            authViewModel.onIntent(intent)
                            if ((intent is AuthIntent.SubmitAuth || intent is AuthIntent.DebugSkipAuth) && authState.authenticatedUser != null) {
                                navigator.navigateTo(ScreenDestination.Main.Home)
                            }
                        },
                        isDarkTheme = isDark,
                        onToggleDarkTheme = {
                            val nextMode = if (isDark) DarkThemeMode.LIGHT else DarkThemeMode.DARK
                            themeState = themeState.copy(darkThemeMode = nextMode)
                        }
                    )
                }

                is ScreenDestination.Question -> {
                    val questionViewModel = remember(target.questionId) {
                        QuestionTestViewModel(
                            initialQuestionId = target.questionId,
                            getQuestionByIdUseCase = getQuestionByIdUseCase,
                            recordLocalAttemptUseCase = recordLocalAttemptUseCase
                        )
                    }
                    QuestionTestScreen(
                        viewModel = questionViewModel,
                        onBack = { navigator.popBackStack() }
                    )
                }

                is ScreenDestination.CourseLearning -> {
                    val learnState by learnViewModel.uiState.collectAsState()
                    val (track, module) = remember(learnState, target.courseId, target.moduleId) {
                        learnState.findTrackAndModule(target.courseId, target.moduleId)
                    }
                    if (module != null) {
                        CourseLearningScreen(
                            track = track,
                            module = module,
                            onBack = { navigator.popBackStack() },
                            onStartModuleQuiz = {
                                navigator.navigateTo(
                                    ScreenDestination.CourseQuiz(
                                        courseId = track.courseId,
                                        courseTitle = "${track.shortLabel}: ${module.shortTitle}",
                                        categoryId = track.categoryId,
                                        featuredQuestionId = module.featuredQuestionId,
                                        moduleId = module.id
                                    )
                                )
                            },
                            onPracticeSingleQuestion = { questionId ->
                                navigator.navigateTo(ScreenDestination.Question(questionId))
                            }
                        )
                    }
                }

                is ScreenDestination.CourseQuiz -> {
                    val courseQuizViewModel = remember(
                        target.courseId,
                        target.categoryId,
                        target.featuredQuestionId,
                        target.moduleId
                    ) {
                        CourseQuizViewModel(
                            courseId = target.courseId,
                            courseTitle = target.courseTitle,
                            categoryId = target.categoryId,
                            featuredQuestionId = target.featuredQuestionId,
                            getCourseQuizQuestionsUseCase = getCourseQuizQuestionsUseCase,
                            recordLocalAttemptUseCase = recordLocalAttemptUseCase,
                            saveQuizSessionMetricsUseCase = saveQuizSessionMetricsUseCase,
                            onSessionSaved = { metrics ->
                                discoverViewModel.onIntent(
                                    DiscoverIntent.RecordCourseQuizProgress(
                                        courseId = metrics.courseId,
                                        correctCount = metrics.correctCount
                                    )
                                )
                                learnViewModel.onIntent(
                                    LearnIntent.RecordQuizOutcome(
                                        courseId = metrics.courseId,
                                        moduleId = target.moduleId,
                                        correctCount = metrics.correctCount,
                                        xpEarned = metrics.xpEarned
                                    )
                                )
                            }
                        )
                    }
                    CourseQuizScreen(
                        viewModel = courseQuizViewModel,
                        onBack = { navigator.popBackStack() }
                    )
                }

                else -> {
                    MainAppShell(
                        currentTab = navigator.currentMainTab,
                        userName = authState.authenticatedUser?.name ?: "Student",
                        userEmail = authState.authenticatedUser?.email ?: "student@inteliq.edu",
                        themeState = themeState,
                        practiceViewModel = practiceViewModel,
                        discoverViewModel = discoverViewModel,
                        learnViewModel = learnViewModel,
                        attemptHistory = attemptHistory,
                        onUpdateThemeState = { themeState = it },
                        onTabSelected = { tab ->
                            navigator.navigateTo(tab)
                        },
                        onOpenQuestion = { questionId ->
                            navigator.navigateTo(ScreenDestination.Question(questionId))
                        },
                        onOpenLearningMaterial = { courseId, moduleId ->
                            navigator.navigateTo(
                                ScreenDestination.CourseLearning(
                                    courseId = courseId,
                                    moduleId = moduleId
                                )
                            )
                        },
                        onOpenCourseQuiz = { courseId, courseTitle, categoryId, featuredQuestionId ->
                            navigator.navigateTo(
                                ScreenDestination.CourseQuiz(
                                    courseId = courseId,
                                    courseTitle = courseTitle,
                                    categoryId = categoryId,
                                    featuredQuestionId = featuredQuestionId
                                )
                            )
                        },
                        onLogout = {
                            authViewModel.onIntent(AuthIntent.ClearError)
                            navigator.navigateTo(ScreenDestination.Auth)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun MainAppShell(
    currentTab: ScreenDestination.Main,
    userName: String,
    userEmail: String,
    themeState: ThemeState,
    practiceViewModel: PracticeViewModel,
    discoverViewModel: DiscoverViewModel,
    learnViewModel: LearnViewModel,
    attemptHistory: List<LocalAttemptRecord>,
    onUpdateThemeState: (ThemeState) -> Unit,
    onTabSelected: (ScreenDestination.Main) -> Unit,
    onOpenQuestion: (String) -> Unit,
    onOpenLearningMaterial: (courseId: String, moduleId: String) -> Unit,
    onOpenCourseQuiz: (courseId: String, courseTitle: String, categoryId: String, featuredQuestionId: String) -> Unit,
    onLogout: () -> Unit
) {
    val isDark = when (themeState.darkThemeMode) {
        DarkThemeMode.SYSTEM -> isSystemInDarkTheme()
        DarkThemeMode.LIGHT -> false
        DarkThemeMode.DARK -> true
    }

    var isSettingsOpen by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = isSettingsOpen) {
        isSettingsOpen = false
    }

    AdaptiveNavigationLayout(
        currentTab = currentTab,
        onTabSelected = { tab ->
            isSettingsOpen = false
            onTabSelected(tab)
        },
        onLogout = {
            isSettingsOpen = false
            onLogout()
        },
        userName = userName,
        userEmail = userEmail,
        isDarkTheme = isDark,
        onToggleDarkTheme = {
            val nextMode = if (isDark) DarkThemeMode.LIGHT else DarkThemeMode.DARK
            onUpdateThemeState(themeState.copy(darkThemeMode = nextMode))
        },
        isSettingsOpen = isSettingsOpen,
        onOpenSettings = { isSettingsOpen = true }
    ) {
        AnimatedContent(
            targetState = isSettingsOpen,
            transitionSpec = {
                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
            },
            label = "SettingsOverlayTransition"
        ) { settingsOpen ->
            if (settingsOpen) {
                SettingsScreen(
                    userName = userName,
                    userEmail = userEmail,
                    themeState = themeState,
                    onUpdateThemeState = onUpdateThemeState,
                    onLogout = {
                        isSettingsOpen = false
                        onLogout()
                    },
                    onBackToProfile = { isSettingsOpen = false }
                )
            } else {
                MainTabContent(
                    currentTab = currentTab,
                    userName = userName,
                    userEmail = userEmail,
                    themeState = themeState,
                    practiceViewModel = practiceViewModel,
                    discoverViewModel = discoverViewModel,
                    learnViewModel = learnViewModel,
                    attemptHistory = attemptHistory,
                    onUpdateThemeState = onUpdateThemeState,
                    onTabSelected = onTabSelected,
                    onOpenSettings = { isSettingsOpen = true },
                    onOpenQuestion = onOpenQuestion,
                    onOpenLearningMaterial = onOpenLearningMaterial,
                    onOpenCourseQuiz = onOpenCourseQuiz,
                    onLogout = onLogout
                )
            }
        }
    }
}

private fun getTabOrder(tab: ScreenDestination.Main): Int = when (tab) {
    is ScreenDestination.Main.Home -> 0
    is ScreenDestination.Main.Learn -> 1
    is ScreenDestination.Main.Discover -> 2
    is ScreenDestination.Main.Practice -> 3
    is ScreenDestination.Main.Profile -> 4
}

@Composable
private fun MainTabContent(
    currentTab: ScreenDestination.Main,
    userName: String,
    userEmail: String,
    themeState: ThemeState,
    practiceViewModel: PracticeViewModel,
    discoverViewModel: DiscoverViewModel,
    learnViewModel: LearnViewModel,
    attemptHistory: List<LocalAttemptRecord>,
    onUpdateThemeState: (ThemeState) -> Unit,
    onTabSelected: (ScreenDestination.Main) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenQuestion: (String) -> Unit,
    onOpenLearningMaterial: (courseId: String, moduleId: String) -> Unit,
    onOpenCourseQuiz: (courseId: String, courseTitle: String, categoryId: String, featuredQuestionId: String) -> Unit,
    onLogout: () -> Unit
) {
    val discoverState by discoverViewModel.uiState.collectAsState()
    val practiceState by practiceViewModel.uiState.collectAsState()
    val learnState by learnViewModel.uiState.collectAsState()

    AnimatedContent(
        targetState = currentTab,
        transitionSpec = {
            val isForward = getTabOrder(targetState) > getTabOrder(initialState)
            val directionMultiplier = if (isForward) 1 else -1

            val enterSlide = slideInHorizontally(
                animationSpec = tween(220, easing = FastOutSlowInEasing)
            ) { fullWidth -> directionMultiplier * (fullWidth / 6) }

            val exitSlide = slideOutHorizontally(
                animationSpec = tween(180, easing = FastOutSlowInEasing)
            ) { fullWidth -> -directionMultiplier * (fullWidth / 6) }

            (fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing)) + enterSlide)
                .togetherWith(
                    fadeOut(animationSpec = tween(180, easing = FastOutSlowInEasing)) + exitSlide
                )
        },
        label = "MainTabTransition"
    ) { tab ->
        when (tab) {
            ScreenDestination.Main.Home -> HomeScreen(
                userName = userName,
                seedColor = themeState.seedColor,
                streakAndXp = learnState.streakAndXp,
                activeTrack = learnState.activeTrack,
                allTracks = learnState.tracks,
                potdProblem = practiceState.potdProblem,
                popularCourses = discoverState.popularCourses,
                solvedPracticeCount = practiceState.allProblems.count {
                    it.status == com.techbrains.inteliq.presentation.practice.ProblemStatus.SOLVED
                },
                attemptHistory = attemptHistory,
                onStartPractice = {
                    onOpenCourseQuiz(
                        "course_alg_foundations",
                        "Linear Equations & Inequalities",
                        "algebra",
                        "Q0624"
                    )
                },
                onOpenQuestion = onOpenQuestion,
                onOpenLearningMaterial = onOpenLearningMaterial,
                onOpenCourseQuiz = onOpenCourseQuiz,
                onNavigateToLearn = { onTabSelected(ScreenDestination.Main.Learn) },
                onNavigateToDiscover = { onTabSelected(ScreenDestination.Main.Discover) },
                onNavigateToPractice = { onTabSelected(ScreenDestination.Main.Practice) },
                onNavigateToProfile = { onTabSelected(ScreenDestination.Main.Profile) }
            )
            ScreenDestination.Main.Learn -> LearnScreen(
                viewModel = learnViewModel,
                onOpenLearningMaterial = onOpenLearningMaterial,
                onOpenCourseQuiz = onOpenCourseQuiz
            )
            ScreenDestination.Main.Discover -> DiscoverScreen(
                viewModel = discoverViewModel,
                onOpenCourseQuiz = onOpenCourseQuiz
            )
            ScreenDestination.Main.Practice -> PracticeScreen(
                viewModel = practiceViewModel,
                onQuestionClick = onOpenQuestion
            )
            ScreenDestination.Main.Profile -> ProfileScreen(
                modifier = Modifier,
                themeState = themeState,
                onUpdateThemeState = onUpdateThemeState,
                onLogout = onLogout,
                userName = userName,
                userEmail = userEmail,
                myCourses = discoverState.enrolledCourses,
                attemptHistory = attemptHistory,
                onOpenQuestion = onOpenQuestion,
                onContinueCourseQuiz = { course ->
                    onOpenCourseQuiz(
                        course.id,
                        course.title,
                        course.categoryId,
                        course.featuredQuestionId
                    )
                },
                onExploreCourses = { onTabSelected(ScreenDestination.Main.Discover) },
                onOpenSettings = onOpenSettings
            )
        }
    }
}
