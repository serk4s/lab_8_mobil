package edu.lab7.feature.auth.domain.service

import edu.lab7.feature.auth.domain.model.AuthProvider
import edu.lab7.feature.auth.domain.model.AuthResult
import edu.lab7.feature.auth.domain.model.AuthSession

interface AuthService {
    suspend fun login(provider: AuthProvider): AuthResult
    fun logout()
    fun currentSession(nowMillis: Long = System.currentTimeMillis()): AuthSession?
}
