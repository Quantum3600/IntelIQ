package com.techbrains.inteliq.data.local

import com.techbrains.inteliq.domain.model.QuestionAttemptMetric
import com.techbrains.inteliq.domain.model.QuizSessionMetrics
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.json.Json

interface QuizMetricsLocalDataSource {
    val sessions: StateFlow<List<QuizSessionMetrics>>
    val attemptEvents: StateFlow<List<QuestionAttemptMetric>>
    suspend fun saveSession(metrics: QuizSessionMetrics)
    fun exportPendingModelMetricsJson(): String
    suspend fun markAllSynced()
}

class InMemoryQuizMetricsLocalDataSource(
    private val json: Json = Json {
        prettyPrint = false
        encodeDefaults = true
    }
) : QuizMetricsLocalDataSource {

    private val _sessions = MutableStateFlow<List<QuizSessionMetrics>>(emptyList())
    override val sessions: StateFlow<List<QuizSessionMetrics>> = _sessions.asStateFlow()

    private val _attemptEvents = MutableStateFlow<List<QuestionAttemptMetric>>(emptyList())
    override val attemptEvents: StateFlow<List<QuestionAttemptMetric>> = _attemptEvents.asStateFlow()

    override suspend fun saveSession(metrics: QuizSessionMetrics) {
        _sessions.update { current -> listOf(metrics) + current }
        _attemptEvents.update { current -> current + metrics.questionMetrics }
    }

    override fun exportPendingModelMetricsJson(): String {
        val pending = _sessions.value.filter { it.pendingModelSync }
        return json.encodeToString(pending)
    }

    override suspend fun markAllSynced() {
        _sessions.update { current ->
            current.map { it.copy(pendingModelSync = false) }
        }
    }
}
