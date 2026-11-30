package ua.edu.chnu.kkn.pagercomponentexample.data.remote.reviews

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess

interface ReviewApiService {
    suspend fun getReviews(page: Int, pageSize: Int): ReviewPagedResultDto
}

class KtorReviewApiService(
    private val httpClient: HttpClient,
    private val baseUrl: String
) : ReviewApiService {

    override suspend fun getReviews(page: Int, pageSize: Int): ReviewPagedResultDto {
        val response = httpClient.get("$baseUrl/api/reviews") {
            parameter("page", page)
            parameter("pageSize", pageSize)
        }

        if (!response.status.isSuccess()) {
            val detail = runCatching { response.bodyAsText() }.getOrDefault("")
            val message = when (response.status.value) {
                401 -> "Сесія недійсна або закінчилась (401)"
                403 -> "Немає доступу до відгуків (403)"
                404 -> "Ендпоінт /api/reviews не знайдено (404)"
                else -> "Помилка API (${response.status.value})" + if (detail.isNotBlank()) ": $detail" else ""
            }
            throw IllegalStateException(message)
        }

        return response.body<ReviewPagedResultDto>()
    }
}
