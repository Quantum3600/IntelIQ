package com.techbrains.inteliq.data.api

import com.techbrains.inteliq.data.api.model.MathDatasetDto
import inteliq.app.shared.generated.resources.Res
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.ExperimentalResourceApi

interface PracticeApi {
    suspend fun getDataset(): MathDatasetDto
}

/**
 * Remote Ktor API implementation for fetching questions from `/api/v1/questions`.
 * Will be enabled once the server exposes the question library endpoint.
 */
class RemotePracticeApiImpl(
    private val client: HttpClient,
    private val baseUrl: String = "http://localhost:8080"
) : PracticeApi {
    override suspend fun getDataset(): MathDatasetDto {
        return client.get("$baseUrl/api/v1/questions").body()
    }
}

/**
 * Local bundled JSON data source reading `composeResources/files/math_dataset.json`
 * as a temporary stand-in until the server serves the dataset.
 */
class BundledMathDatasetDataSource(
    private val json: Json = Json { ignoreUnknownKeys = true }
) : PracticeApi {
    @OptIn(ExperimentalResourceApi::class)
    override suspend fun getDataset(): MathDatasetDto = withContext(Dispatchers.Default) {
        val bytes = Res.readBytes("files/math_dataset.json")
        json.decodeFromString<MathDatasetDto>(bytes.decodeToString())
    }
}
