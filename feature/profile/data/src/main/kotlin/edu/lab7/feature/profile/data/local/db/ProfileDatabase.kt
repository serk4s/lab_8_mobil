package edu.lab7.feature.profile.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import edu.lab7.feature.profile.data.local.dao.ProfileDao
import edu.lab7.feature.profile.data.local.entity.ProfileEntity

@Database(entities = [ProfileEntity::class], version = 1, exportSchema = false)
abstract class ProfileDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
}
