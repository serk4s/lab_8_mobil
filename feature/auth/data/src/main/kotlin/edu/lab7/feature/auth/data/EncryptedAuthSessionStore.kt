package edu.lab7.feature.auth.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import edu.lab7.feature.auth.domain.model.AuthProvider
import edu.lab7.feature.auth.domain.model.AuthSession
import edu.lab7.feature.auth.domain.repository.AuthSessionStore

class EncryptedAuthSessionStore(context: Context) : AuthSessionStore {
    private val preferences: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        FILE_NAME,
        MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    override fun save(session: AuthSession) {
        preferences.edit()
            .putString(KEY_USER_ID, session.userId)
            .putString(KEY_USER_NAME, session.userName)
            .putString(KEY_EMAIL, session.email)
            .putString(KEY_TOKEN, session.token)
            .putString(KEY_PROVIDER, session.provider.name)
            .putLong(KEY_EXPIRES_AT, session.expiresAtMillis)
            .apply()
    }

    override fun read(): AuthSession? {
        val token = preferences.getString(KEY_TOKEN, null) ?: return null
        val provider = preferences.getString(KEY_PROVIDER, null)?.let(AuthProvider::valueOf) ?: return null
        return AuthSession(
            userId = preferences.getString(KEY_USER_ID, null) ?: return null,
            userName = preferences.getString(KEY_USER_NAME, null) ?: return null,
            email = preferences.getString(KEY_EMAIL, null),
            token = token,
            provider = provider,
            expiresAtMillis = preferences.getLong(KEY_EXPIRES_AT, 0L),
        )
    }

    override fun clear() {
        preferences.edit().clear().apply()
    }

    private companion object {
        const val FILE_NAME = "secure_auth_session"
        const val KEY_USER_ID = "user_id"
        const val KEY_USER_NAME = "user_name"
        const val KEY_EMAIL = "email"
        const val KEY_TOKEN = "access_token"
        const val KEY_PROVIDER = "provider"
        const val KEY_EXPIRES_AT = "expires_at"
    }
}
