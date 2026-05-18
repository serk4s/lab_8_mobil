package edu.lab7.feature.profile.ui

import androidx.lifecycle.ViewModel
import edu.lab7.core.navigation.AppRoute
import edu.lab7.core.navigation.Navigator
import edu.lab7.feature.profile.domain.model.Profile
import edu.lab7.feature.profile.domain.usecase.GetProfileUseCase
import edu.lab7.feature.profile.domain.usecase.UpdateProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProfileViewModel(
    private val getProfileUseCase: GetProfileUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val navigator: Navigator,
) : ViewModel() {

    private val _profileState = MutableStateFlow<Profile>(getProfileUseCase())
    val profileState: StateFlow<Profile> = _profileState.asStateFlow()

    fun updateProfile(userName: String, email: String) {
        val newProfile = Profile(userName, email)
        updateProfileUseCase(newProfile)
        _profileState.value = newProfile
    }

    fun render(): String {
        val profile = profileState.value
        return "Profile screen\n- ${profile.userName} (${profile.email})"
    }

    fun openTasks() {
        navigator.navigate(AppRoute.TASKS)
    }
}
