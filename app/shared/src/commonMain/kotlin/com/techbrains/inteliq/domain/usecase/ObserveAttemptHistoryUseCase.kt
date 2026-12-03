package com.techbrains.inteliq.domain.usecase

import com.techbrains.inteliq.domain.model.LocalAttemptRecord
import com.techbrains.inteliq.domain.repository.PracticeRepository
import kotlinx.coroutines.flow.StateFlow

class ObserveAttemptHistoryUseCase(
    private val practiceRepository: PracticeRepository
) {
    operator fun invoke(): StateFlow<List<LocalAttemptRecord>> {
        return practiceRepository.attemptHistory
    }
}
