package edu.lab7.feature.auth.domain.model

sealed interface AuthResult {
    data class Success(val session: AuthSession) : AuthResult
    data class Error(val message: String, val cause: Throwable? = null) : AuthResult
    data object Cancelled : AuthResult
}
