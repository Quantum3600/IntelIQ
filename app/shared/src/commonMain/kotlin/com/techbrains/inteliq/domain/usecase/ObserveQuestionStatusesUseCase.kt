package com.techbrains.inteliq.domain.usecase

import com.techbrains.inteliq.domain.model.QuestionProgressStatus
import com.techbrains.inteliq.domain.repository.PracticeRepository
import kotlinx.coroutines.flow.StateFlow

class ObserveQuestionStatusesUseCase(
    private val practiceRepository: PracticeRepository
) {
    operator fun invoke(): StateFlow<Map<String, QuestionProgressStatus>> {
        return practiceRepository.questionStatuses
    }
}
