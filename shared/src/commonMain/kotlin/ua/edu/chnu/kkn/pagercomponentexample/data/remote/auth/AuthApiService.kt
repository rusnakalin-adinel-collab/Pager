package ua.edu.chnu.kkn.pagercomponentexample.data.remote.auth

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.http.parseServerSetCookieHeader
import kotlinx.serialization.json.Json

data class AuthApiResult(
    val response: AuthResponseDto,
    val cookieRefreshToken: String? = null
) {
    val effectiveRefreshToken: String
        get() = response.refreshToken?.takeIf { it.isNotBlank() }
            ?: cookieRefreshToken.orEmpty()
}

class AuthApiException(
    val statusCode: Int,
    override val message: String
) : Exception(message)

interface AuthApiService {
    suspend fun login(usernameOrEmail: String, password: String): AuthApiResult
    suspend fun refreshToken(refreshToken: String): AuthApiResult
    suspend fun revokeToken(refreshToken: String)
    suspend fun logout(accessToken: String?)
}

class KtorAuthApiService(
    private val httpClient: HttpClient,
    private val baseUrl: String
) : AuthApiService {

    private val errorJson = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    override suspend fun login(usernameOrEmail: String, password: String): AuthApiResult {
        val response = httpClient.post("$baseUrl/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(
                LoginRequestDto(
                    usernameOrEmail = usernameOrEmail,
                    password = password
                )
            )
        }
        return parseAuthResponse(response)
    }

    override suspend fun refreshToken(refreshToken: String): AuthApiResult {
        val response = httpClient.post("$baseUrl/auth/refresh-token") {
            contentType(ContentType.Application.Json)
            if (refreshToken.isNotBlank()) {
                header(HttpHeaders.Cookie, "refreshToken=$refreshToken")
            }
            setBody(RefreshTokenRequestDto(refreshToken = refreshToken))
        }
        return parseAuthResponse(response)
    }

    override suspend fun revokeToken(refreshToken: String) {
        if (refreshToken.isBlank()) return
        runCatching {
            httpClient.post("$baseUrl/auth/revoke-token") {
                contentType(ContentType.Application.Json)
                setBody(RefreshTokenRequestDto(refreshToken = refreshToken))
            }
        }
    }

    override suspend fun logout(accessToken: String?) {
        runCatching {
            httpClient.post("$baseUrl/auth/logout") {
                if (!accessToken.isNullOrBlank()) {
                    header(HttpHeaders.Authorization, "Bearer $accessToken")
                }
            }
        }
    }

    private suspend fun parseAuthResponse(response: HttpResponse): AuthApiResult {
        if (!response.status.isSuccess()) {
            val rawBody = runCatching { response.bodyAsText() }.getOrDefault("")
            val parsedMessage = runCatching {
                val dto = errorJson.decodeFromString<ApiErrorDto>(rawBody)
                dto.message ?: dto.detail ?: dto.title ?: dto.error
            }.getOrNull()

            val fallbackMessage = when (response.status.value) {
                400 -> "Некоректні дані запиту (400)"
                401 -> "Невірний логін або пароль (401)"
                403 -> "Доступ заборонено (403)"
                404 -> "Сервіс авторизації не знайдено (404)"
                in 500..599 -> "Помилка сервера (${response.status.value})"
                else -> "Помилка авторизації (${response.status.value})"
            }

            throw AuthApiException(
                statusCode = response.status.value,
                message = parsedMessage?.takeIf { it.isNotBlank() } ?: fallbackMessage
            )
        }

        val dto = response.body<AuthResponseDto>()
        val cookieToken = extractRefreshTokenFromCookies(response)
        return AuthApiResult(
            response = dto,
            cookieRefreshToken = cookieToken
        )
    }

    private fun extractRefreshTokenFromCookies(response: HttpResponse): String? {
        return response.headers.getAll(HttpHeaders.SetCookie)
            ?.asSequence()
            ?.mapNotNull { raw -> runCatching { parseServerSetCookieHeader(raw) }.getOrNull() }
            ?.firstOrNull { cookie ->
                cookie.name.equals("refreshToken", ignoreCase = true) ||
                    cookie.name.equals("refresh_token", ignoreCase = true)
            }
            ?.value
            ?.takeIf { it.isNotBlank() }
    }
}
