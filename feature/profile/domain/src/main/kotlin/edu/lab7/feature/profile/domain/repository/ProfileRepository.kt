package edu.lab7.feature.profile.domain.repository

import edu.lab7.feature.profile.domain.model.Profile

interface ProfileRepository {
    fun read(): Profile
    fun write(profile: Profile)
}
