package com.techbrains.inteliq.domain.usecase

import com.techbrains.inteliq.domain.model.QuizSessionMetrics
import com.techbrains.inteliq.domain.repository.PracticeRepository
import kotlinx.coroutines.flow.StateFlow

class ObserveQuizMetricsUseCase(
    private val practiceRepository: PracticeRepository
) {
    operator fun invoke(): StateFlow<List<QuizSessionMetrics>> = practiceRepository.quizSessionMetrics
}
