package com.techbrains.inteliq.data

import com.techbrains.inteliq.data.api.PracticeApi
import com.techbrains.inteliq.data.api.model.MathDatasetDto
import com.techbrains.inteliq.data.repository.PracticeRepositoryImpl
import com.techbrains.inteliq.domain.model.MathCategoryId
import com.techbrains.inteliq.domain.model.QuestionDifficultyTier
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PracticeRepositoryTest {

    private val json = Json { ignoreUnknownKeys = true }

    private val samplePayload = """
        {
          "metadata": {
            "total_skills": 111,
            "difficulty_levels": [0.1, 0.5, 0.9],
            "questions_per_skill": 10,
            "total_questions": 1110,
            "question_type": "MCQ"
          },
          "questions": [
            {
              "id": "Q0001",
              "skill_id": 0,
              "skill_name": "Box and Whisker",
              "difficulty": 0.1,
              "type": "MCQ",
              "question": "What is the median?",
              "options": { "A": "18", "B": "24", "C": "30", "D": "40" },
              "correct_answer": "B",
              "explanation": "Inside line is 24."
            },
            {
              "id": "Q0205",
              "skill_id": 20,
              "skill_name": "Pythagorean Theorem",
              "difficulty": 0.5,
              "type": "MCQ",
              "question": "Find hypotenuse of 3-4 triangle.",
              "options": { "A": "5", "B": "6", "C": "7", "D": "8" },
              "correct_answer": "A",
              "explanation": "3^2 + 4^2 = 5^2."
            },
            {
              "id": "Q1050",
              "skill_id": 104,
              "skill_name": "Quadratic Formula to Solve Quadratic Equation",
              "difficulty": 0.9,
              "type": "MCQ",
              "question": "Solve x^2 - 5x + 6 = 0.",
              "options": { "A": "2, 3", "B": "1, 6", "C": "-2, -3", "D": "0, 5" },
              "correct_answer": "A",
              "explanation": "(x-2)(x-3)=0."
            }
          ]
        }
    """.trimIndent()

    @Test
    fun parsesDatasetAndMapsCategoriesAndDifficulties() = runTest {
        val localSource = object : PracticeApi {
            override suspend fun getDataset(): MathDatasetDto {
                return json.decodeFromString(samplePayload)
            }
        }
        val repository = PracticeRepositoryImpl(localDataSource = localSource)

        val result = repository.getPracticeDataset()
        assertTrue(result.isSuccess)

        val dataset = result.getOrThrow()
        assertEquals(111, dataset.totalSkills)
        assertEquals(1110, dataset.totalQuestions)
        assertEquals(3, dataset.questions.size)

        val q1 = dataset.questions[0]
        assertEquals(MathCategoryId.DATA_PROBABILITY.id, q1.categoryId)
        assertEquals(QuestionDifficultyTier.EASY, q1.difficultyTier)
        assertEquals(10, q1.xpReward)

        val q2 = dataset.questions[1]
        assertEquals(MathCategoryId.GEOMETRY.id, q2.categoryId)
        assertEquals(QuestionDifficultyTier.MEDIUM, q2.difficultyTier)
        assertEquals(50, q2.xpReward)

        val q3 = dataset.questions[2]
        assertEquals(MathCategoryId.ALGEBRA.id, q3.categoryId)
        assertEquals(QuestionDifficultyTier.HARD, q3.difficultyTier)
        assertEquals(90, q3.xpReward)
    }

    @Test
    fun fallsBackToLocalSourceWhenRemoteApiFails() = runTest {
        val failingRemote = object : PracticeApi {
            override suspend fun getDataset(): MathDatasetDto {
                throw IllegalStateException("Server offline")
            }
        }
        val localSource = object : PracticeApi {
            override suspend fun getDataset(): MathDatasetDto {
                return json.decodeFromString(samplePayload)
            }
        }
        val repository = PracticeRepositoryImpl(
            localDataSource = localSource,
            remoteApi = failingRemote
        )

        val result = repository.getPracticeDataset()
        assertTrue(result.isSuccess)
        assertEquals(3, result.getOrThrow().questions.size)
    }
}
