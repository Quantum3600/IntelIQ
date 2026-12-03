package com.techbrains.inteliq.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MathDatasetDto(
    val metadata: DatasetMetadataDto,
    val questions: List<QuestionDto>
)

@Serializable
data class DatasetMetadataDto(
    @SerialName("total_skills")
    val totalSkills: Int,
    @SerialName("difficulty_levels")
    val difficultyLevels: List<Double> = emptyList(),
    @SerialName("questions_per_skill")
    val questionsPerSkill: Int = 0,
    @SerialName("total_questions")
    val totalQuestions: Int,
    @SerialName("question_type")
    val questionType: String = "MCQ"
)

@Serializable
data class QuestionDto(
    val id: String,
    @SerialName("skill_id")
    val skillId: Int,
    @SerialName("skill_name")
    val skillName: String,
    val difficulty: Double,
    val type: String = "MCQ",
    val question: String,
    val options: Map<String, String> = emptyMap(),
    @SerialName("correct_answer")
    val correctAnswer: String,
    val explanation: String = ""
)
