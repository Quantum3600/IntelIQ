package com.techbrains.inteliq.presentation

import com.techbrains.inteliq.data.api.PracticeApi
import com.techbrains.inteliq.data.api.model.MathDatasetDto
import com.techbrains.inteliq.data.repository.PracticeRepositoryImpl
import com.techbrains.inteliq.domain.model.QuestionProgressStatus
import com.techbrains.inteliq.domain.usecase.GetQuestionByIdUseCase
import com.techbrains.inteliq.domain.usecase.RecordLocalAttemptUseCase
import com.techbrains.inteliq.presentation.practice.ProblemStatus
import com.techbrains.inteliq.presentation.quiz.QuestionTestIntent
import com.techbrains.inteliq.presentation.quiz.QuestionTestViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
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
class QuestionTestViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val json = Json { ignoreUnknownKeys = true }

    private val samplePayload = """
        {
          "metadata": {
            "total_skills": 1,
            "difficulty_levels": [0.4],
            "questions_per_skill": 1,
            "total_questions": 1,
            "question_type": "MCQ"
          },
          "questions": [
            {
              "id": "Q0004",
              "skill_id": 0,
              "skill_name": "Box and Whisker",
              "difficulty": 0.4,
              "type": "MCQ",
              "question": "About how many scored more than median?",
              "options": { "A": "50", "B": "74", "C": "100", "D": "150" },
              "correct_answer": "C",
              "explanation": "Median splits the data in half."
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
    fun loadsQuestionByIdAndEvaluatesCorrectSubmission() = runTest {
        val localSource = object : PracticeApi {
            override suspend fun getDataset(): MathDatasetDto = json.decodeFromString(samplePayload)
        }
        val repository = PracticeRepositoryImpl(localDataSource = localSource)
        val viewModel = QuestionTestViewModel(
            initialQuestionId = "Q0004",
            getQuestionByIdUseCase = GetQuestionByIdUseCase(repository),
            recordLocalAttemptUseCase = RecordLocalAttemptUseCase(repository)
        )

        try {
            runCurrent()

            val loaded = viewModel.uiState.value
            assertFalse(loaded.isLoading)
            val q = loaded.question
            assertNotNull(q)
            assertEquals("Q0004", q.id)

            viewModel.onIntent(QuestionTestIntent.SelectOption("C"))
            viewModel.onIntent(QuestionTestIntent.SubmitAnswer)
            runCurrent()

            val submitted = viewModel.uiState.value
            assertTrue(submitted.isSubmitted)
            assertEquals(true, submitted.isCorrect)
            assertEquals(ProblemStatus.SOLVED, submitted.question?.status)
            assertEquals(QuestionProgressStatus.SOLVED, repository.questionStatuses.value["Q0004"])
            assertEquals("Q0004", repository.attemptHistory.value.first().questionId)
            assertTrue(repository.attemptHistory.value.first().isCorrect)
        } finally {
            viewModel.stopTimer()
        }
    }

    @Test
    fun recordsAttemptedOnWrongAnswerAndAllowsRetry() = runTest {
        val localSource = object : PracticeApi {
            override suspend fun getDataset(): MathDatasetDto = json.decodeFromString(samplePayload)
        }
        val repository = PracticeRepositoryImpl(localDataSource = localSource)
        val viewModel = QuestionTestViewModel(
            initialQuestionId = "Q0004",
            getQuestionByIdUseCase = GetQuestionByIdUseCase(repository),
            recordLocalAttemptUseCase = RecordLocalAttemptUseCase(repository)
        )

        try {
            runCurrent()

            viewModel.onIntent(QuestionTestIntent.SelectOption("A"))
            viewModel.onIntent(QuestionTestIntent.SubmitAnswer)
            runCurrent()

            assertEquals(false, viewModel.uiState.value.isCorrect)
            assertEquals(QuestionProgressStatus.ATTEMPTED, repository.questionStatuses.value["Q0004"])

            viewModel.onIntent(QuestionTestIntent.RetryQuestion)
            val retried = viewModel.uiState.value
            assertFalse(retried.isSubmitted)
            assertEquals(null, retried.selectedOptionKey)
        } finally {
            viewModel.stopTimer()
        }
    }
}
