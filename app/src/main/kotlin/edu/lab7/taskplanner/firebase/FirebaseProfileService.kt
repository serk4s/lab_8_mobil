package edu.lab7.taskplanner.firebase

import android.content.Context
import android.util.Log
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import edu.lab7.feature.auth.domain.model.AuthSession
import edu.lab7.feature.auth.domain.repository.AuthSessionStore

class FirebaseProfileService(
    private val context: Context,
    private val authSessionStore: AuthSessionStore,
) {
    private val firestore = FirebaseFirestore.getInstance()

    fun saveCurrentUser(session: AuthSession, fcmToken: String? = readFcmToken()) {
        val data = mapOf(
            "userId" to session.userId,
            "name" to session.userName,
            "email" to (session.email ?: ""),
            "fcmToken" to fcmToken.orEmpty(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        users().document(session.userId)
            .set(data, SetOptions.merge())
            .addOnSuccessListener { Log.d(TAG, "Profile saved for ${session.userId}") }
            .addOnFailureListener { error -> Log.w(TAG, "Profile save failed", error) }
    }

    fun updateFcmToken(token: String) {
        saveFcmToken(context, token)
        val session = authSessionStore.read()?.takeIf { it.isValid(System.currentTimeMillis()) } ?: return
        users().document(session.userId)
            .set(
                mapOf(
                    "fcmToken" to token,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
                SetOptions.merge(),
            )
            .addOnSuccessListener { Log.d(TAG, "FCM token updated for ${session.userId}") }
            .addOnFailureListener { error -> Log.w(TAG, "FCM token update failed", error) }
    }

    fun observeCurrentUser(
        onChanged: (FirebaseUserProfile) -> Unit,
        onError: (Throwable) -> Unit,
    ): ListenerRegistration? {
        val session = authSessionStore.read()?.takeIf { it.isValid(System.currentTimeMillis()) } ?: return null
        return users().document(session.userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(error)
                    return@addSnapshotListener
                }
                if (snapshot == null || !snapshot.exists()) {
                    return@addSnapshotListener
                }
                onChanged(
                    FirebaseUserProfile(
                        userId = session.userId,
                        name = snapshot.getString("name").orEmpty(),
                        email = snapshot.getString("email").orEmpty(),
                        fcmToken = snapshot.getString("fcmToken").orEmpty(),
                        updatedAtMillis = snapshot.getTimestamp("updatedAt")?.toDate()?.time ?: 0L,
                    ),
                )
            }
    }

    fun readFcmToken(): String? {
        return context.getSharedPreferences(PUSH_PREFS, Context.MODE_PRIVATE)
            .getString(KEY_FCM_TOKEN, null)
    }

    private fun users() = firestore.collection("users")

    companion object {
        private const val TAG = "FirebaseProfileService"
        private const val PUSH_PREFS = "push"
        private const val KEY_FCM_TOKEN = "fcm_token"

        fun saveFcmToken(context: Context, token: String) {
            context.getSharedPreferences(PUSH_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_FCM_TOKEN, token)
                .apply()
        }
    }
}
