package com.techbrains.inteliq.data.repository

import com.techbrains.inteliq.data.api.PracticeApi
import com.techbrains.inteliq.data.api.model.QuestionDto
import com.techbrains.inteliq.data.local.InMemoryQuizMetricsLocalDataSource
import com.techbrains.inteliq.data.local.QuizMetricsLocalDataSource
import com.techbrains.inteliq.domain.model.LocalAttemptRecord
import com.techbrains.inteliq.domain.model.MathCategoryId
import com.techbrains.inteliq.domain.model.PracticeDataset
import com.techbrains.inteliq.domain.model.PracticeQuestion
import com.techbrains.inteliq.domain.model.QuestionDifficultyTier
import com.techbrains.inteliq.domain.model.QuestionProgressStatus
import com.techbrains.inteliq.domain.model.QuizSessionMetrics
import com.techbrains.inteliq.domain.repository.PracticeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.math.roundToInt

class PracticeRepositoryImpl(
    private val localDataSource: PracticeApi,
    private val remoteApi: PracticeApi? = null,
    private val quizMetricsLocalDataSource: QuizMetricsLocalDataSource = InMemoryQuizMetricsLocalDataSource()
) : PracticeRepository {

    private val cacheMutex = Mutex()
    private var cachedDataset: PracticeDataset? = null
    private var attemptSequence = 100

    private val _questionStatuses = MutableStateFlow<Map<String, QuestionProgressStatus>>(emptyMap())
    override val questionStatuses: StateFlow<Map<String, QuestionProgressStatus>> = _questionStatuses.asStateFlow()

    private val _attemptHistory = MutableStateFlow(defaultAttemptHistory())
    override val attemptHistory: StateFlow<List<LocalAttemptRecord>> = _attemptHistory.asStateFlow()

    override val quizSessionMetrics: StateFlow<List<QuizSessionMetrics>> =
        quizMetricsLocalDataSource.sessions

    override suspend fun getPracticeDataset(): Result<PracticeDataset> = cacheMutex.withLock {
        cachedDataset?.let { return@withLock Result.success(it) }

        return@withLock runCatching {
            val dto = remoteApi?.let { api ->
                runCatching { api.getDataset() }.getOrNull()
            } ?: localDataSource.getDataset()

            val questions = dto.questions.mapIndexed { index, questionDto ->
                questionDto.toDomain(index = index)
            }

            PracticeDataset(
                totalSkills = dto.metadata.totalSkills,
                totalQuestions = dto.metadata.totalQuestions,
                questions = questions
            ).also { dataset ->
                cachedDataset = dataset
            }
        }
    }

    override suspend fun getQuestionById(questionId: String): Result<PracticeQuestion> {
        return getPracticeDataset().mapCatching { dataset ->
            val question = dataset.questions.firstOrNull {
                it.id.equals(questionId, ignoreCase = true)
            } ?: throw NoSuchElementException("Question '$questionId' not found")

            val currentStatus = _questionStatuses.value[question.id] ?: question.status
            question.copy(status = currentStatus)
        }
    }

    override suspend fun getQuestionsForCourse(
        categoryId: String,
        featuredQuestionId: String?,
        limit: Int
    ): Result<List<PracticeQuestion>> {
        val safeLimit = limit.coerceAtLeast(1)
        return getPracticeDataset().mapCatching { dataset ->
            val statuses = _questionStatuses.value
            val allWithStatus = dataset.questions.map { q ->
                q.copy(status = statuses[q.id] ?: q.status)
            }

            val featured = featuredQuestionId?.let { targetId ->
                allWithStatus.firstOrNull { it.id.equals(targetId, ignoreCase = true) }
            }

            val categoryPool = when (categoryId.lowercase()) {
                "all" -> allWithStatus
                "calculus" -> allWithStatus.filter {
                    it.categoryId == MathCategoryId.ALGEBRA.id && it.difficultyScore >= 0.5
                }.ifEmpty {
                    allWithStatus.filter { it.categoryId == MathCategoryId.ALGEBRA.id }
                }
                "discrete" -> allWithStatus.filter {
                    it.categoryId == MathCategoryId.DATA_PROBABILITY.id ||
                        it.categoryId == MathCategoryId.ALGEBRA.id
                }
                else -> allWithStatus.filter { it.categoryId.equals(categoryId, ignoreCase = true) }
            }.ifEmpty { allWithStatus }

            // Spread across skills and ramp difficulty progressively like Duolingo
            val diverseOrdered = buildList {
                if (featured != null) add(featured)
                val bySkill = categoryPool
                    .filter { it.id != featured?.id }
                    .sortedBy { it.difficultyScore }
                    .groupBy { it.skillId }
                val queues = bySkill.values.map { it.toMutableList() }.toMutableList()
                while (size < safeLimit && queues.isNotEmpty()) {
                    val iterator = queues.iterator()
                    while (iterator.hasNext() && size < safeLimit) {
                        val queue = iterator.next()
                        if (queue.isNotEmpty()) {
                            add(queue.removeAt(0))
                        }
                        if (queue.isEmpty()) iterator.remove()
                    }
                }
                if (size < safeLimit) {
                    val existingIds = map { it.id }.toSet()
                    for (q in allWithStatus) {
                        if (size >= safeLimit) break
                        if (q.id !in existingIds) add(q)
                    }
                }
            }

            diverseOrdered
        }
    }

    override suspend fun recordLocalAttempt(
        questionId: String,
        isCorrect: Boolean,
        responseTimeSeconds: Int
    ) {
        _questionStatuses.update { current ->
            val existing = current[questionId]
            val nextStatus = when {
                existing == QuestionProgressStatus.SOLVED -> QuestionProgressStatus.SOLVED
                isCorrect -> QuestionProgressStatus.SOLVED
                else -> QuestionProgressStatus.ATTEMPTED
            }
            current + (questionId to nextStatus)
        }

        val matchedQuestion = cachedDataset?.questions?.firstOrNull {
            it.id.equals(questionId, ignoreCase = true)
        }
        val seq = ++attemptSequence
        val newRecord = LocalAttemptRecord(
            id = "att_$seq",
            questionId = matchedQuestion?.id ?: questionId,
            questionTitle = matchedQuestion?.questionText ?: "Practice Problem $questionId",
            skillName = matchedQuestion?.skillName ?: "Mathematics",
            difficultyTier = matchedQuestion?.difficultyTier ?: QuestionDifficultyTier.MEDIUM,
            isCorrect = isCorrect,
            responseTimeSeconds = responseTimeSeconds.coerceAtLeast(1),
            xpEarned = if (isCorrect) (matchedQuestion?.xpReward ?: 30) else 0,
            timestampLabel = "Just now"
        )
        _attemptHistory.update { history ->
            listOf(newRecord) + history
        }
    }

    override suspend fun saveQuizSessionMetrics(metrics: QuizSessionMetrics) {
        quizMetricsLocalDataSource.saveSession(metrics)
    }

    override fun exportPendingModelMetricsJson(): String {
        return quizMetricsLocalDataSource.exportPendingModelMetricsJson()
    }

    private fun QuestionDto.toDomain(index: Int): PracticeQuestion {
        val number = id.removePrefix("Q").toIntOrNull() ?: (index + 1)
        val tier = when {
            difficulty <= 0.35 -> QuestionDifficultyTier.EASY
            difficulty <= 0.70 -> QuestionDifficultyTier.MEDIUM
            else -> QuestionDifficultyTier.HARD
        }
        val xp = (difficulty * 100.0).roundToInt().coerceAtLeast(10)

        return PracticeQuestion(
            id = id,
            number = number,
            skillId = skillId,
            skillName = normalizeSkillName(skillName),
            categoryId = mapSkillToCategory(skillId).id,
            difficultyScore = difficulty,
            difficultyTier = tier,
            type = type,
            questionText = question,
            options = options,
            correctAnswer = correctAnswer,
            explanation = explanation,
            status = _questionStatuses.value[id] ?: QuestionProgressStatus.TODO,
            xpReward = xp,
            isPotd = id == POTD_QUESTION_ID
        )
    }

    private fun normalizeSkillName(raw: String): String {
        val trimmed = raw.trim()
        return if (trimmed.equals("D.4.8-understanding-concept-of-probabilities", ignoreCase = true)) {
            "Understanding Probabilities"
        } else {
            trimmed
        }
    }

    private fun mapSkillToCategory(skillId: Int): MathCategoryId {
        return when (skillId) {
            in 0..14, 56 -> MathCategoryId.DATA_PROBABILITY
            in 15..21, in 23..26, 28, in 72..84, 89, 100 -> MathCategoryId.GEOMETRY
            22, 27, in 29..54, 57, in 63..65, in 67..71, 85, 86, 90, 91 -> MathCategoryId.NUMBER_ARITHMETIC
            else -> MathCategoryId.ALGEBRA
        }
    }

    companion object {
        private const val POTD_QUESTION_ID = "Q0004"

        fun defaultAttemptHistory(): List<LocalAttemptRecord> = listOf(
            LocalAttemptRecord(
                id = "att_5",
                questionId = "Q0001",
                questionTitle = "A box-and-whisker plot has its whiskers ending at 12 and 40, the left edge at 18, right at 30, and line at 24. What is the median?",
                skillName = "Box and Whisker",
                difficultyTier = QuestionDifficultyTier.EASY,
                isCorrect = true,
                responseTimeSeconds = 14,
                xpEarned = 10,
                timestampLabel = "2h ago"
            ),
            LocalAttemptRecord(
                id = "att_4",
                questionId = "Q0205",
                questionTitle = "A right triangle has legs of length 6 cm and 8 cm. What is the length of the hypotenuse?",
                skillName = "Pythagorean Theorem",
                difficultyTier = QuestionDifficultyTier.MEDIUM,
                isCorrect = false,
                responseTimeSeconds = 32,
                xpEarned = 0,
                timestampLabel = "5h ago"
            ),
            LocalAttemptRecord(
                id = "att_3",
                questionId = "Q1049",
                questionTitle = "Solve x^2 - 5x + 6 = 0 using the quadratic formula.",
                skillName = "Quadratic Formula",
                difficultyTier = QuestionDifficultyTier.HARD,
                isCorrect = true,
                responseTimeSeconds = 41,
                xpEarned = 90,
                timestampLabel = "Yesterday"
            ),
            LocalAttemptRecord(
                id = "att_2",
                questionId = "Q0004",
                questionTitle = "The test scores of 200 students are summarised by a box plot with median 74. About how many scored more than 74?",
                skillName = "Box and Whisker",
                difficultyTier = QuestionDifficultyTier.MEDIUM,
                isCorrect = true,
                responseTimeSeconds = 19,
                xpEarned = 40,
                timestampLabel = "Yesterday"
            ),
            LocalAttemptRecord(
                id = "att_1",
                questionId = "Q0624",
                questionTitle = "Solve the linear equation 3x + 7 = 22 for x.",
                skillName = "Linear Equations",
                difficultyTier = QuestionDifficultyTier.EASY,
                isCorrect = true,
                responseTimeSeconds = 11,
                xpEarned = 15,
                timestampLabel = "2 days ago"
            )
        )
    }
}
