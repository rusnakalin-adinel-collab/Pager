package ua.edu.chnu.kkn.pagercomponentexample.data.remote.auth

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val usernameOrEmail: String,
    val password: String
)

@Serializable
data class RefreshTokenRequestDto(
    val refreshToken: String
)

@Serializable
data class AuthResponseDto(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val expiresAt: String? = null,
    val userId: String? = null,
    val username: String? = null,
    val email: String? = null,
    val roles: List<String>? = null
)

@Serializable
data class ApiErrorDto(
    val message: String? = null,
    val title: String? = null,
    val detail: String? = null,
    val error: String? = null
)
