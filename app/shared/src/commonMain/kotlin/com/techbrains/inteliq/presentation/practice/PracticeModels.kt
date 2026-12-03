package com.techbrains.inteliq.presentation.practice

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.techbrains.inteliq.domain.model.MathCategoryId
import com.techbrains.inteliq.domain.model.PracticeQuestion
import com.techbrains.inteliq.domain.model.QuestionDifficultyTier
import com.techbrains.inteliq.domain.model.QuestionProgressStatus
import com.techbrains.inteliq.presentation.theme.MasteryAmber
import com.techbrains.inteliq.presentation.theme.MasteryClay
import com.techbrains.inteliq.presentation.theme.MasteryMoss

enum class PracticeDifficulty(
    val label: String,
    val color: Color
) {
    EASY("Easy", MasteryMoss),
    MEDIUM("Medium", MasteryAmber),
    HARD("Hard", MasteryClay)
}

enum class ProblemStatus(val label: String) {
    SOLVED("Solved"),
    ATTEMPTED("Attempted"),
    TODO("Todo")
}

enum class PracticeSortOption(val label: String) {
    RECOMMENDED("Default Order"),
    DIFFICULTY_ASC("Difficulty: Easy -> Hard"),
    DIFFICULTY_DESC("Difficulty: Hard -> Easy"),
    XP_DESC("Highest XP")
}

@Immutable
data class PracticeCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val solvedCount: Int,
    val totalCount: Int,
    val accentColor: Color
) {
    val progress: Float
        get() = if (totalCount > 0) (solvedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f) else 0f
}

@Immutable
data class PracticeTopic(
    val id: String,
    val label: String,
    val count: Int
)

@Immutable
data class PracticeProblem(
    val id: String,
    val number: Int,
    val title: String,
    val categoryId: String,
    val skillId: Int,
    val topics: List<String>,
    val difficultyScore: Double,
    val difficulty: PracticeDifficulty,
    val status: ProblemStatus,
    val xpReward: Int,
    val options: Map<String, String> = emptyMap(),
    val correctAnswer: String = "",
    val explanation: String = "",
    val isPotd: Boolean = false
)

@Immutable
data class StreakAndXpSummary(
    val streakDays: Int = 21,
    val totalXp: Int = 1250,
    val dailyXpEarned: Int = 180,
    val dailyXpGoal: Int = 250,
    val weekProgress: List<Boolean> = listOf(true, true, true, true, true, false, false)
)

fun PracticeQuestion.toUiProblem(): PracticeProblem = PracticeProblem(
    id = id,
    number = number,
    title = questionText,
    categoryId = categoryId,
    skillId = skillId,
    topics = listOf(skillName),
    difficultyScore = difficultyScore,
    difficulty = when (difficultyTier) {
        QuestionDifficultyTier.EASY -> PracticeDifficulty.EASY
        QuestionDifficultyTier.MEDIUM -> PracticeDifficulty.MEDIUM
        QuestionDifficultyTier.HARD -> PracticeDifficulty.HARD
    },
    status = when (status) {
        QuestionProgressStatus.SOLVED -> ProblemStatus.SOLVED
        QuestionProgressStatus.ATTEMPTED -> ProblemStatus.ATTEMPTED
        QuestionProgressStatus.TODO -> ProblemStatus.TODO
    },
    xpReward = xpReward,
    options = options,
    correctAnswer = correctAnswer,
    explanation = explanation,
    isPotd = isPotd
)

fun buildCategoriesFromProblems(problems: List<PracticeProblem>): List<PracticeCategory> {
    return MathCategoryId.entries.map { category ->
        val matching = if (category == MathCategoryId.ALL) {
            problems
        } else {
            problems.filter { it.categoryId == category.id }
        }
        val solved = matching.count { it.status == ProblemStatus.SOLVED }
        PracticeCategory(
            id = category.id,
            title = category.title,
            subtitle = category.subtitle,
            solvedCount = solved,
            totalCount = matching.size,
            accentColor = categoryAccentColor(category)
        )
    }
}

fun buildTopicsForCategory(
    problems: List<PracticeProblem>,
    categoryId: String
): List<PracticeTopic> {
    val scoped = if (categoryId == MathCategoryId.ALL.id) {
        problems
    } else {
        problems.filter { it.categoryId == categoryId }
    }
    val topicCounts = linkedMapOf<String, Int>()
    scoped.forEach { problem ->
        problem.topics.forEach { topic ->
            topicCounts[topic] = (topicCounts[topic] ?: 0) + 1
        }
    }

    val allTopic = PracticeTopic(
        id = "all",
        label = "All Skills",
        count = scoped.size
    )
    val skillTopics = topicCounts.entries
        .sortedBy { it.key }
        .map { (skill, count) ->
            PracticeTopic(id = skill, label = skill, count = count)
        }

    return listOf(allTopic) + skillTopics
}

private fun categoryAccentColor(category: MathCategoryId): Color = when (category) {
    MathCategoryId.ALL -> Color(0xFF10B981)
    MathCategoryId.DATA_PROBABILITY -> Color(0xFF14B8A6)
    MathCategoryId.GEOMETRY -> Color(0xFFF59E0B)
    MathCategoryId.NUMBER_ARITHMETIC -> Color(0xFF3B82F6)
    MathCategoryId.ALGEBRA -> Color(0xFF8B5CF6)
}

object PracticePreviewData {
    val problems: List<PracticeProblem> = listOf(
        PracticeProblem(
            id = "Q0001",
            number = 1,
            title = "A box-and-whisker plot has its whiskers ending at 12 and 40, the left edge at 18, right at 30, and line at 24. What is the median?",
            categoryId = MathCategoryId.DATA_PROBABILITY.id,
            skillId = 0,
            topics = listOf("Box and Whisker"),
            difficultyScore = 0.1,
            difficulty = PracticeDifficulty.EASY,
            status = ProblemStatus.SOLVED,
            xpReward = 10
        ),
        PracticeProblem(
            id = "Q0004",
            number = 4,
            title = "The test scores of 200 students are summarised by a box plot with median 74. About how many scored more than 74?",
            categoryId = MathCategoryId.DATA_PROBABILITY.id,
            skillId = 0,
            topics = listOf("Box and Whisker"),
            difficultyScore = 0.4,
            difficulty = PracticeDifficulty.MEDIUM,
            status = ProblemStatus.TODO,
            xpReward = 40,
            isPotd = true
        ),
        PracticeProblem(
            id = "Q0205",
            number = 205,
            title = "A right triangle has legs of length 6 cm and 8 cm. What is the length of the hypotenuse?",
            categoryId = MathCategoryId.GEOMETRY.id,
            skillId = 20,
            topics = listOf("Pythagorean Theorem"),
            difficultyScore = 0.5,
            difficulty = PracticeDifficulty.MEDIUM,
            status = ProblemStatus.ATTEMPTED,
            xpReward = 50
        ),
        PracticeProblem(
            id = "Q1049",
            number = 1049,
            title = "Solve x^2 - 5x + 6 = 0 using the quadratic formula.",
            categoryId = MathCategoryId.ALGEBRA.id,
            skillId = 104,
            topics = listOf("Quadratic Formula to Solve Quadratic Equation"),
            difficultyScore = 0.9,
            difficulty = PracticeDifficulty.HARD,
            status = ProblemStatus.TODO,
            xpReward = 90
        )
    )

    val categories: List<PracticeCategory> = buildCategoriesFromProblems(problems)
    val topics: List<PracticeTopic> = buildTopicsForCategory(problems, MathCategoryId.ALL.id)
}
