package com.techbrains.inteliq.domain.usecase

import com.techbrains.inteliq.domain.model.QuizSessionMetrics
import com.techbrains.inteliq.domain.repository.PracticeRepository

class SaveQuizSessionMetricsUseCase(
    private val practiceRepository: PracticeRepository
) {
    suspend operator fun invoke(metrics: QuizSessionMetrics) {
        practiceRepository.saveQuizSessionMetrics(metrics)
    }
}
