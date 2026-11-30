package ua.edu.chnu.kkn.pagercomponentexample.domain.model

data class AuthTokens(
    val accessToken: String,
    val refreshToken: String,
    val expiresAt: String? = null
)

data class AuthUser(
    val userId: String,
    val username: String,
    val email: String,
    val roles: List<String> = emptyList()
)

data class AuthSession(
    val tokens: AuthTokens,
    val user: AuthUser
)
