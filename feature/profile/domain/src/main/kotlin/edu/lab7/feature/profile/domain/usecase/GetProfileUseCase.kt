package edu.lab7.feature.profile.domain.usecase

import edu.lab7.feature.profile.domain.model.Profile
import edu.lab7.feature.profile.domain.repository.ProfileRepository

class GetProfileUseCase(private val repository: ProfileRepository) {
    operator fun invoke(): Profile = repository.read()
}
