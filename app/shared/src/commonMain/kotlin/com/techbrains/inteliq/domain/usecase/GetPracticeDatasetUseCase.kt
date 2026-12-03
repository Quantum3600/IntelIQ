package com.techbrains.inteliq.domain.usecase

import com.techbrains.inteliq.domain.model.PracticeDataset
import com.techbrains.inteliq.domain.repository.PracticeRepository

class GetPracticeDatasetUseCase(
    private val practiceRepository: PracticeRepository
) {
    suspend operator fun invoke(): Result<PracticeDataset> {
        return practiceRepository.getPracticeDataset()
    }
}
