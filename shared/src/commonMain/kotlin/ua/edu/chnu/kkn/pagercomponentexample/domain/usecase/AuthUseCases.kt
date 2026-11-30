package ua.edu.chnu.kkn.pagercomponentexample.domain.usecase

import ua.edu.chnu.kkn.pagercomponentexample.domain.model.AuthSession
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.AuthTokens
import ua.edu.chnu.kkn.pagercomponentexample.domain.repository.AuthRepository

class LoginUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(usernameOrEmail: String, password: String): Result<AuthSession> {
        return authRepository.login(usernameOrEmail = usernameOrEmail, password = password)
    }
}

class RefreshTokenUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Result<AuthTokens> {
        return authRepository.refreshTokens()
    }
}

class LogoutUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return authRepository.logout()
    }
}

class IsUserAuthorizedUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Boolean {
        return authRepository.isAuthorized()
    }
}
