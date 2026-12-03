package com.techbrains.inteliq.domain.usecase

import com.techbrains.inteliq.domain.model.PracticeQuestion
import com.techbrains.inteliq.domain.repository.PracticeRepository

class GetQuestionByIdUseCase(
    private val practiceRepository: PracticeRepository
) {
    suspend operator fun invoke(questionId: String): Result<PracticeQuestion> {
        return practiceRepository.getQuestionById(questionId)
    }
}
