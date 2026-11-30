package ua.edu.chnu.kkn.pagercomponentexample.data.local

import eu.anifantakis.lib.ksafe.KSafe
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.AuthSession
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.AuthTokens

interface TokenStorage {
    suspend fun saveSession(session: AuthSession)
    suspend fun saveTokens(tokens: AuthTokens)
    suspend fun getAccessToken(): String?
    suspend fun getRefreshToken(): String?
    suspend fun isAuthorized(): Boolean
    suspend fun clear()
}

class KSafeTokenStorage(
    private val kSafe: KSafe
) : TokenStorage {

    override suspend fun saveSession(session: AuthSession) {
        saveTokens(session.tokens)
        kSafe.put(KEY_USER_ID, session.user.userId)
        kSafe.put(KEY_USERNAME, session.user.username)
        kSafe.put(KEY_EMAIL, session.user.email)
    }

    override suspend fun saveTokens(tokens: AuthTokens) {
        kSafe.put(KEY_ACCESS_TOKEN, tokens.accessToken)
        kSafe.put(KEY_REFRESH_TOKEN, tokens.refreshToken)
        tokens.expiresAt?.let { kSafe.put(KEY_EXPIRES_AT, it) }
    }

    override suspend fun getAccessToken(): String? {
        val token = kSafe.get(KEY_ACCESS_TOKEN, "")
        return token.ifBlank { null }
    }

    override suspend fun getRefreshToken(): String? {
        val token = kSafe.get(KEY_REFRESH_TOKEN, "")
        return token.ifBlank { null }
    }

    override suspend fun isAuthorized(): Boolean {
        return getAccessToken() != null
    }

    override suspend fun clear() {
        kSafe.delete(KEY_ACCESS_TOKEN)
        kSafe.delete(KEY_REFRESH_TOKEN)
        kSafe.delete(KEY_EXPIRES_AT)
        kSafe.delete(KEY_USER_ID)
        kSafe.delete(KEY_USERNAME)
        kSafe.delete(KEY_EMAIL)
    }

    private companion object {
        const val KEY_ACCESS_TOKEN = "auth_access_token"
        const val KEY_REFRESH_TOKEN = "auth_refresh_token"
        const val KEY_EXPIRES_AT = "auth_expires_at"
        const val KEY_USER_ID = "auth_user_id"
        const val KEY_USERNAME = "auth_username"
        const val KEY_EMAIL = "auth_email"
    }
}
