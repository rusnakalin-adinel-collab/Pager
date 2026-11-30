package ua.edu.chnu.kkn.pagercomponentexample.data.remote

import co.touchlab.kermit.Logger
import io.ktor.client.HttpClient
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.cookies.HttpCookies
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import ua.edu.chnu.kkn.pagercomponentexample.createPlatformHttpClient
import ua.edu.chnu.kkn.pagercomponentexample.data.local.TokenStorage
import ua.edu.chnu.kkn.pagercomponentexample.data.remote.auth.AuthApiService
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.AuthTokens

object HttpClientFactory {

    private val defaultJson = Json {
        ignoreUnknownKeys = true
        isLenient = true
        explicitNulls = false
    }

    fun createAuthClient(): HttpClient {
        return createPlatformHttpClient {
            install(ContentNegotiation) {
                json(defaultJson)
            }
            install(HttpCookies)
            install(Logging) {
                logger = object : io.ktor.client.plugins.logging.Logger {
                    override fun log(message: String) {
                        Logger.d(tag = "KtorAuth") { message }
                    }
                }
                level = LogLevel.INFO
            }
        }
    }

    fun createAuthorizedClient(
        tokenStorage: TokenStorage,
        authApiService: AuthApiService
    ): HttpClient {
        return createPlatformHttpClient {
            install(ContentNegotiation) {
                json(defaultJson)
            }
            install(HttpCookies)
            install(Logging) {
                logger = object : io.ktor.client.plugins.logging.Logger {
                    override fun log(message: String) {
                        Logger.d(tag = "KtorApi") { message }
                    }
                }
                level = LogLevel.INFO
            }
            install(Auth) {
                bearer {
                    loadTokens {
                        val access = tokenStorage.getAccessToken()
                        val refresh = tokenStorage.getRefreshToken().orEmpty()
                        if (!access.isNullOrBlank()) {
                            BearerTokens(accessToken = access, refreshToken = refresh)
                        } else {
                            null
                        }
                    }

                    refreshTokens {
                        val currentRefresh = oldTokens?.refreshToken?.takeIf { it.isNotBlank() }
                            ?: tokenStorage.getRefreshToken()
                            ?: return@refreshTokens null

                        runCatching {
                            val refreshed = authApiService.refreshToken(currentRefresh)
                            val newAccess = refreshed.response.accessToken
                                ?.takeIf { it.isNotBlank() }
                                ?: return@runCatching null
                            val newRefresh = refreshed.effectiveRefreshToken
                                .ifBlank { currentRefresh }

                            tokenStorage.saveTokens(
                                AuthTokens(
                                    accessToken = newAccess,
                                    refreshToken = newRefresh,
                                    expiresAt = refreshed.response.expiresAt
                                )
                            )
                            BearerTokens(accessToken = newAccess, refreshToken = newRefresh)
                        }.getOrElse {
                            tokenStorage.clear()
                            null
                        }
                    }
                }
            }
        }
    }
}
