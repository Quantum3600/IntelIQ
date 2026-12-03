package com.techbrains.inteliq.domain.usecase

import com.techbrains.inteliq.domain.repository.PracticeRepository

class RecordLocalAttemptUseCase(
    private val practiceRepository: PracticeRepository
) {
    suspend operator fun invoke(
        questionId: String,
        isCorrect: Boolean,
        responseTimeSeconds: Int = 0
    ) {
        practiceRepository.recordLocalAttempt(
            questionId = questionId,
            isCorrect = isCorrect,
            responseTimeSeconds = responseTimeSeconds
        )
    }
}
