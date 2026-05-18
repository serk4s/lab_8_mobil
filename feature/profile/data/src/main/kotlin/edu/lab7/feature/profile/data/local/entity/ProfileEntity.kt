package edu.lab7.feature.profile.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import edu.lab7.feature.profile.domain.model.Profile

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userName: String,
    val email: String,
) {
    fun toDomain(): Profile {
        return Profile(
            userName = userName,
            email = email,
        )
    }

    companion object {
        fun fromDomain(profile: Profile): ProfileEntity {
            return ProfileEntity(
                userName = profile.userName,
                email = profile.email,
            )
        }
    }
}
