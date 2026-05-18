package edu.lab7.taskplanner.firebase

data class FirebaseUserProfile(
    val userId: String,
    val name: String,
    val email: String,
    val fcmToken: String,
    val updatedAtMillis: Long,
)
