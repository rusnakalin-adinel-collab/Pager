package ua.edu.chnu.kkn.pagercomponentexample.data.repository

import ua.edu.chnu.kkn.pagercomponentexample.data.local.TokenStorage
import ua.edu.chnu.kkn.pagercomponentexample.data.remote.auth.AuthApiService
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.AuthSession
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.AuthTokens
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.AuthUser
import ua.edu.chnu.kkn.pagercomponentexample.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val authApiService: AuthApiService,
    private val tokenStorage: TokenStorage
) : AuthRepository {

    override suspend fun login(usernameOrEmail: String, password: String): Result<AuthSession> {
        return runCatching {
            val apiResult = authApiService.login(usernameOrEmail, password)
            val dto = apiResult.response
            val accessToken = dto.accessToken?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("Server did not return accessToken")

            val session = AuthSession(
                tokens = AuthTokens(
                    accessToken = accessToken,
                    refreshToken = apiResult.effectiveRefreshToken,
                    expiresAt = dto.expiresAt
                ),
                user = AuthUser(
                    userId = dto.userId.orEmpty(),
                    username = dto.username ?: usernameOrEmail,
                    email = dto.email.orEmpty(),
                    roles = dto.roles.orEmpty()
                )
            )
            tokenStorage.saveSession(session)
            session
        }
    }

    override suspend fun refreshTokens(): Result<AuthTokens> {
        return runCatching {
            val currentRefresh = tokenStorage.getRefreshToken()
                ?: throw IllegalStateException("Refresh token is missing")
            val apiResult = authApiService.refreshToken(currentRefresh)
            val newAccess = apiResult.response.accessToken?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("Server did not return refreshed accessToken")

            val tokens = AuthTokens(
                accessToken = newAccess,
                refreshToken = apiResult.effectiveRefreshToken.ifBlank { currentRefresh },
                expiresAt = apiResult.response.expiresAt
            )
            tokenStorage.saveTokens(tokens)
            tokens
        }
    }

    override suspend fun logout(): Result<Unit> {
        return runCatching {
            val accessToken = tokenStorage.getAccessToken()
            val refreshToken = tokenStorage.getRefreshToken()
            authApiService.logout(accessToken)
            if (!refreshToken.isNullOrBlank()) {
                authApiService.revokeToken(refreshToken)
            }
            tokenStorage.clear()
        }
    }

    override suspend fun isAuthorized(): Boolean {
        return tokenStorage.isAuthorized()
    }
}
