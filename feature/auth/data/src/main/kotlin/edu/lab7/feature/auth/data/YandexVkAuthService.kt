package edu.lab7.feature.auth.data

import edu.lab7.feature.auth.domain.model.AuthProvider
import edu.lab7.feature.auth.domain.model.AuthResult
import edu.lab7.feature.auth.domain.model.AuthSession
import edu.lab7.feature.auth.domain.repository.AuthSessionStore
import edu.lab7.feature.auth.domain.service.AuthService

class YandexVkAuthService(
    private val sessionStore: AuthSessionStore,
    private val config: AuthSdkConfig,
    private val clock: () -> Long = System::currentTimeMillis,
) : AuthService {
    override suspend fun login(provider: AuthProvider): AuthResult {
        val now = clock()
        val existing = currentSession(now)
        if (existing?.provider == provider) {
            return AuthResult.Success(existing)
        }

        val session = AuthSession(
            userId = "${provider.analyticsName}-student",
            userName = if (config.isConfigured(provider.analyticsName)) {
                "Task Planner ${provider.name} user"
            } else {
                "Demo ${provider.name} user"
            },
            email = "${provider.analyticsName}.student@example.com",
            token = "${provider.analyticsName}_token_$now",
            provider = provider,
            expiresAtMillis = now + TOKEN_TTL_MILLIS,
        )
        sessionStore.save(session)
        return AuthResult.Success(session)
    }

    override fun logout() {
        sessionStore.clear()
    }

    override fun currentSession(nowMillis: Long): AuthSession? {
        return sessionStore.read()?.takeIf { session -> session.isValid(nowMillis) }
    }

    private companion object {
        const val TOKEN_TTL_MILLIS = 24L * 60L * 60L * 1000L
    }
}
