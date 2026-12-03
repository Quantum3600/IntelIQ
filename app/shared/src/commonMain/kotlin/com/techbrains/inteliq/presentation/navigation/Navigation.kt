package com.techbrains.inteliq.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

sealed interface ScreenDestination {
    data object Splash : ScreenDestination
    data object Auth : ScreenDestination

    sealed interface Main : ScreenDestination {
        data object Home : Main          // dashboard
        data object Learn : Main         // courses / mastery map
        data object Discover : Main      // recommendations / analytics / explore
        data object Practice : Main      // quiz / arena
        data object Profile : Main       // profile / settings
    }

    data class CourseDetail(val courseId: String) : ScreenDestination
    data class TopicDetail(val topicId: String) : ScreenDestination
    data class Question(val questionId: String) : ScreenDestination
    data class CourseLearning(
        val courseId: String,
        val moduleId: String
    ) : ScreenDestination
    data class CourseQuiz(
        val courseId: String,
        val courseTitle: String,
        val categoryId: String,
        val featuredQuestionId: String,
        val moduleId: String? = null
    ) : ScreenDestination
    data class AnswerFeedback(val attemptId: String) : ScreenDestination
}

class Navigator(initialDestination: ScreenDestination = ScreenDestination.Auth) {
    private val backStack = mutableStateListOf<ScreenDestination>(initialDestination)

    var currentDestination by mutableStateOf<ScreenDestination>(initialDestination)
        private set

    var currentMainTab by mutableStateOf<ScreenDestination.Main>(
        (initialDestination as? ScreenDestination.Main) ?: ScreenDestination.Main.Home
    )
        private set

    val canGoBack: Boolean
        get() {
            if (backStack.size > 1) return true
            if (currentDestination is ScreenDestination.Main && currentDestination != ScreenDestination.Main.Home) return true
            return false
        }

    fun navigateTo(destination: ScreenDestination) {
        if (destination == currentDestination) return

        if (destination is ScreenDestination.Main) {
            currentMainTab = destination
            if (destination == ScreenDestination.Main.Home) {
                backStack.clear()
                backStack.add(ScreenDestination.Main.Home)
            } else {
                if (backStack.isEmpty() || backStack.first() != ScreenDestination.Main.Home) {
                    backStack.clear()
                    backStack.add(ScreenDestination.Main.Home)
                }
                backStack.removeAll { it == destination }
                backStack.add(destination)
            }
        } else {
            if (destination is ScreenDestination.Auth || destination is ScreenDestination.Splash) {
                backStack.clear()
            }
            backStack.add(destination)
        }

        currentDestination = destination
    }

    fun popBackStack(): Boolean {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
            val previous = backStack.last()
            currentDestination = previous
            if (previous is ScreenDestination.Main) {
                currentMainTab = previous
            }
            return true
        } else if (currentDestination is ScreenDestination.Main && currentDestination != ScreenDestination.Main.Home) {
            backStack.clear()
            backStack.add(ScreenDestination.Main.Home)
            currentMainTab = ScreenDestination.Main.Home
            currentDestination = ScreenDestination.Main.Home
            return true
        }
        return false
    }
}

@Composable
fun rememberNavigator(initialDestination: ScreenDestination = ScreenDestination.Auth): Navigator {
    return remember { Navigator(initialDestination) }
}
