package com.techbrains.inteliq.presentation.home

import androidx.compose.runtime.Immutable
import com.techbrains.inteliq.presentation.learn.MasteryBand

enum class DailyQuestAction {
    OPEN_POTD,
    OPEN_LEARN_MODULE,
    OPEN_PRACTICE
}

@Immutable
data class HomeDailyQuest(
    val id: String,
    val title: String,
    val subtitle: String,
    val currentProgress: Int,
    val targetProgress: Int,
    val xpReward: Int,
    val action: DailyQuestAction
) {
    val isCompleted: Boolean
        get() = currentProgress >= targetProgress

    val progressFraction: Float
        get() = if (targetProgress > 0) (currentProgress.toFloat() / targetProgress.toFloat()).coerceIn(0f, 1f) else 0f
}

@Immutable
data class HomeWeakSkillFocus(
    val skillName: String,
    val courseShortLabel: String,
    val masteryScore: Float,
    val weeklyDeltaPercent: Int,
    val questionId: String
) {
    val band: MasteryBand
        get() = MasteryBand.fromScore(masteryScore)

    val masteryPercent: Int
        get() = (masteryScore * 100).toInt().coerceIn(0, 100)
}

object HomeSeedData {
    fun buildDailyQuests(
        isPotdSolved: Boolean,
        solvedPracticeCount: Int,
        completedModulesToday: Int
    ): List<HomeDailyQuest> {
        val potdCount = if (isPotdSolved) 1 else 0
        val practiceCount = solvedPracticeCount.coerceAtMost(3)
        val moduleCount = completedModulesToday.coerceAtMost(1)
        return listOf(
            HomeDailyQuest(
                id = "quest_potd",
                title = "Solve Problem of the Day",
                subtitle = "Keep your daily streak alive with today's challenge",
                currentProgress = potdCount,
                targetProgress = 1,
                xpReward = 50,
                action = DailyQuestAction.OPEN_POTD
            ),
            HomeDailyQuest(
                id = "quest_learn_node",
                title = "Complete 1 Roadmap Module",
                subtitle = "Review learning material & pass a module quiz",
                currentProgress = moduleCount,
                targetProgress = 1,
                xpReward = 75,
                action = DailyQuestAction.OPEN_LEARN_MODULE
            ),
            HomeDailyQuest(
                id = "quest_practice_3",
                title = "Solve 3 Practice Problems",
                subtitle = "Sharpen speed across any math domain",
                currentProgress = practiceCount,
                targetProgress = 3,
                xpReward = 60,
                action = DailyQuestAction.OPEN_PRACTICE
            )
        )
    }
}
