package edu.lab7.feature.auth.domain.repository

import edu.lab7.feature.auth.domain.model.AuthSession

interface AuthSessionStore {
    fun save(session: AuthSession)
    fun read(): AuthSession?
    fun clear()
}
