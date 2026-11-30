package ua.edu.chnu.kkn.pagercomponentexample.domain.repository

import ua.edu.chnu.kkn.pagercomponentexample.domain.model.AuthSession
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.AuthTokens

interface AuthRepository {
    suspend fun login(usernameOrEmail: String, password: String): Result<AuthSession>
    suspend fun refreshTokens(): Result<AuthTokens>
    suspend fun logout(): Result<Unit>
    suspend fun isAuthorized(): Boolean
}
