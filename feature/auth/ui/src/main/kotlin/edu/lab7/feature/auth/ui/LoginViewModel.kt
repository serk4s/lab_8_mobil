package edu.lab7.feature.auth.ui

import androidx.lifecycle.ViewModel
import edu.lab7.core.analytics.AnalyticsService
import edu.lab7.feature.auth.domain.model.AuthProvider
import edu.lab7.feature.auth.domain.model.AuthResult
import edu.lab7.feature.auth.domain.model.AuthSession
import edu.lab7.feature.auth.domain.service.AuthService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LoginViewModel(
    private val authService: AuthService,
    private val analyticsService: AnalyticsService,
) : ViewModel() {

    private val _sessionState = MutableStateFlow<AuthSession?>(authService.currentSession())
    val sessionState: StateFlow<AuthSession?> = _sessionState.asStateFlow()

    fun currentSession(): AuthSession? = authService.currentSession()

    suspend fun login(provider: AuthProvider): AuthResult {
        val result = authService.login(provider)
        when (result) {
            is AuthResult.Success -> {
                analyticsService.trackEvent(
                    name = "user_logged_in",
                    params = mapOf("provider" to provider.analyticsName),
                )
                _sessionState.value = result.session
            }
            is AuthResult.Error -> analyticsService.trackError(result.message, result.cause)
            AuthResult.Cancelled -> analyticsService.trackEvent(
                name = "login_cancelled",
                params = mapOf("provider" to provider.analyticsName),
            )
        }
        return result
    }

    fun logout() {
        authService.logout()
        analyticsService.trackEvent("user_logged_out")
        _sessionState.value = null
    }

    fun render(): String {
        val session = sessionState.value
        return if (session == null) {
            "Auth screen\n- Choose Yandex ID or VK to continue"
        } else {
            "Signed in\n- ${session.userName}\n- provider=${session.provider.analyticsName}"
        }
    }
}
