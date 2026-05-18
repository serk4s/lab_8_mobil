package edu.lab7.feature.auth.domain.model

data class AuthSession(
    val userId: String,
    val userName: String,
    val email: String?,
    val token: String,
    val provider: AuthProvider,
    val expiresAtMillis: Long,
) {
    fun isValid(nowMillis: Long): Boolean = token.isNotBlank() && expiresAtMillis > nowMillis
}
