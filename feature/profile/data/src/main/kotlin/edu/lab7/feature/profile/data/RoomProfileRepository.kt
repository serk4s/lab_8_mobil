package edu.lab7.feature.profile.data

import android.content.Context
import androidx.room.Room
import edu.lab7.feature.profile.data.local.db.ProfileDatabase
import edu.lab7.feature.profile.data.local.entity.ProfileEntity
import edu.lab7.feature.profile.domain.model.Profile
import edu.lab7.feature.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.runBlocking

class RoomProfileRepository(
    private val database: ProfileDatabase
) : ProfileRepository {

    private val profileDao = database.profileDao()

    override fun read(): Profile {
        return runBlocking {
            val entity = profileDao.getProfile()
            if (entity != null) {
                entity.toDomain()
            } else {
                val defaultEntity = ProfileEntity(
                    userName = "student",
                    email = "student@example.com",
                )
                profileDao.insertProfile(defaultEntity)
                defaultEntity.toDomain()
            }
        }
    }

    override fun write(profile: Profile) {
        runBlocking {
            val existing = profileDao.getProfile()
            if (existing != null) {
                profileDao.updateProfile(existing.copy(
                    userName = profile.userName,
                    email = profile.email
                ))
            } else {
                profileDao.insertProfile(ProfileEntity(
                    userName = profile.userName,
                    email = profile.email
                ))
            }
        }
    }

    companion object {
        fun create(context: Context): ProfileRepository {
            val db = Room.databaseBuilder(
                context.applicationContext,
                ProfileDatabase::class.java,
                "profile-database"
            )
            .fallbackToDestructiveMigration()
            .build()
            return RoomProfileRepository(db)
        }
    }
}
