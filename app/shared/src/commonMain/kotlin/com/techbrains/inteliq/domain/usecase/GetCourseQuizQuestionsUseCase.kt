package com.techbrains.inteliq.domain.usecase

import com.techbrains.inteliq.domain.model.PracticeQuestion
import com.techbrains.inteliq.domain.repository.PracticeRepository

class GetCourseQuizQuestionsUseCase(
    private val practiceRepository: PracticeRepository
) {
    suspend operator fun invoke(
        categoryId: String,
        featuredQuestionId: String? = null,
        limit: Int = 8
    ): Result<List<PracticeQuestion>> = practiceRepository.getQuestionsForCourse(
        categoryId = categoryId,
        featuredQuestionId = featuredQuestionId,
        limit = limit
    )
}
