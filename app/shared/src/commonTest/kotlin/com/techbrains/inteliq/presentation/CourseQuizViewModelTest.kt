package com.techbrains.inteliq.presentation

import com.techbrains.inteliq.data.api.PracticeApi
import com.techbrains.inteliq.data.api.model.MathDatasetDto
import com.techbrains.inteliq.data.local.InMemoryQuizMetricsLocalDataSource
import com.techbrains.inteliq.data.repository.PracticeRepositoryImpl
import com.techbrains.inteliq.domain.usecase.GetCourseQuizQuestionsUseCase
import com.techbrains.inteliq.domain.usecase.RecordLocalAttemptUseCase
import com.techbrains.inteliq.domain.usecase.SaveQuizSessionMetricsUseCase
import com.techbrains.inteliq.presentation.quiz.CourseQuizIntent
import com.techbrains.inteliq.presentation.quiz.CourseQuizViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.json.Json
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CourseQuizViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val json = Json { ignoreUnknownKeys = true }

    private val samplePayload = """
        {
          "metadata": {
            "total_skills": 2,
            "difficulty_levels": [0.2, 0.5, 0.8],
            "questions_per_skill": 2,
            "total_questions": 3,
            "question_type": "MCQ"
          },
          "questions": [
            {
              "id": "Q0624",
              "skill_id": 60,
              "skill_name": "Linear Equations",
              "difficulty": 0.2,
              "type": "MCQ",
              "question": "Solve 2x = 8",
              "options": { "A": "2", "B": "4", "C": "6", "D": "8" },
              "correct_answer": "B",
              "explanation": "Divide both sides by 2."
            },
            {
              "id": "Q0625",
              "skill_id": 60,
              "skill_name": "Linear Equations",
              "difficulty": 0.5,
              "type": "MCQ",
              "question": "Solve x + 5 = 12",
              "options": { "A": "5", "B": "6", "C": "7", "D": "17" },
              "correct_answer": "C",
              "explanation": "Subtract 5 from 12."
            },
            {
              "id": "Q0626",
              "skill_id": 61,
              "skill_name": "Inequalities",
              "difficulty": 0.8,
              "type": "MCQ",
              "question": "Solve 3x > 9",
              "options": { "A": "x > 3", "B": "x < 3", "C": "x > 6", "D": "x = 3" },
              "correct_answer": "A",
              "explanation": "Divide by 3."
            }
          ]
        }
    """.trimIndent()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun progressesThroughCourseQuizCalculatesMetricsAndStoresForModel() = runTest {
        val localSource = object : PracticeApi {
            override suspend fun getDataset(): MathDatasetDto = json.decodeFromString(samplePayload)
        }
        val metricsStorage = InMemoryQuizMetricsLocalDataSource()
        val repository = PracticeRepositoryImpl(
            localDataSource = localSource,
            quizMetricsLocalDataSource = metricsStorage
        )
        val viewModel = CourseQuizViewModel(
            courseId = "course_alg_foundations",
            courseTitle = "Linear Equations & Inequalities",
            categoryId = "algebra",
            featuredQuestionId = "Q0624",
            getCourseQuizQuestionsUseCase = GetCourseQuizQuestionsUseCase(repository),
            recordLocalAttemptUseCase = RecordLocalAttemptUseCase(repository),
            saveQuizSessionMetricsUseCase = SaveQuizSessionMetricsUseCase(repository),
            questionLimit = 3
        )

        try {
            runCurrent()

            val initial = viewModel.uiState.value
            assertFalse(initial.isLoading)
            assertEquals(3, initial.totalQuestions)
            assertEquals("Q0624", initial.currentQuestion?.id)
            assertEquals(0f, initial.progressFraction)

            // Q1: right answer after 4 seconds
            advanceTimeBy(4_000L)
            runCurrent()
            viewModel.onIntent(CourseQuizIntent.SelectOption("B"))
            viewModel.onIntent(CourseQuizIntent.CheckAnswer)
            runCurrent()

            assertTrue(viewModel.uiState.value.isCurrentSubmitted)
            assertEquals(true, viewModel.uiState.value.isCurrentCorrect)
            assertEquals(1, viewModel.uiState.value.correctCount)
            assertEquals(0, viewModel.uiState.value.wrongCount)
            assertEquals(1f / 3f, viewModel.uiState.value.progressFraction)

            viewModel.onIntent(CourseQuizIntent.NextQuestion)
            runCurrent()
            assertEquals(1, viewModel.uiState.value.currentIndex)
            assertFalse(viewModel.uiState.value.isCurrentSubmitted)

            // Q2: wrong answer after 6 seconds
            advanceTimeBy(6_000L)
            runCurrent()
            viewModel.onIntent(CourseQuizIntent.SelectOption("A"))
            viewModel.onIntent(CourseQuizIntent.CheckAnswer)
            runCurrent()

            assertEquals(false, viewModel.uiState.value.isCurrentCorrect)
            assertEquals(1, viewModel.uiState.value.correctCount)
            assertEquals(1, viewModel.uiState.value.wrongCount)

            viewModel.onIntent(CourseQuizIntent.NextQuestion)
            runCurrent()
            assertEquals(2, viewModel.uiState.value.currentIndex)

            // Q3: right answer after 2 seconds
            advanceTimeBy(2_000L)
            runCurrent()
            viewModel.onIntent(CourseQuizIntent.SelectOption("A"))
            viewModel.onIntent(CourseQuizIntent.CheckAnswer)
            runCurrent()

            assertEquals(2, viewModel.uiState.value.correctCount)
            assertEquals(1, viewModel.uiState.value.wrongCount)

            // Finish quiz on last question
            viewModel.onIntent(CourseQuizIntent.NextQuestion)
            runCurrent()

            val completed = viewModel.uiState.value
            assertTrue(completed.isCompleted)
            val saved = completed.savedMetrics
            assertNotNull(saved)
            assertEquals("course_alg_foundations", saved.courseId)
            assertEquals(3, saved.totalQuestions)
            assertEquals(2, saved.correctCount)
            assertEquals(1, saved.wrongCount)
            assertEquals(67, saved.accuracyPercent)
            assertTrue(saved.avgTimePerQuestionMs >= 4_000L)
            assertTrue(saved.avgTimePerQuestionSeconds >= 4.0)
            assertTrue(saved.pendingModelSync)
            assertEquals(3, saved.questionMetrics.size)

            // Verify persisted in local data source & repository for later model usage
            assertEquals(1, repository.quizSessionMetrics.value.size)
            assertEquals(3, metricsStorage.attemptEvents.value.size)
            val exportedJson = repository.exportPendingModelMetricsJson()
            assertTrue(exportedJson.contains("course_alg_foundations"))
            assertTrue(exportedJson.contains("avgTimePerQuestionMs"))
        } finally {
            viewModel.stopTimer()
        }
    }
}
