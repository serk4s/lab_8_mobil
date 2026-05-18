package edu.lab7.feature.profile.domain.usecase

import edu.lab7.feature.profile.domain.model.Profile
import edu.lab7.feature.profile.domain.repository.ProfileRepository

class UpdateProfileUseCase(private val repository: ProfileRepository) {
    operator fun invoke(profile: Profile) = repository.write(profile)
}
