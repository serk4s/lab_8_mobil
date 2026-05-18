package edu.lab7.taskplanner.firebase

import android.content.Context
import edu.lab7.core.remoteconfig.RemoteConfigService
import edu.lab7.core.remoteconfig.RemoteConfigState
import edu.lab7.taskplanner.R
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings

class FirebaseRemoteConfigService(context: Context) : RemoteConfigService {
    private val remoteConfig = FirebaseRemoteConfig.getInstance()

    init {
        val settings = FirebaseRemoteConfigSettings.Builder()
            .setMinimumFetchIntervalInSeconds(0)
            .build()
        remoteConfig.setConfigSettingsAsync(settings)
        remoteConfig.setDefaultsAsync(R.xml.remote_config_defaults)
    }

    override fun current(): RemoteConfigState = RemoteConfigState(
        welcomeBanner = remoteConfig.getString(KEY_WELCOME_BANNER).ifBlank {
            "Welcome to Task Planner Firebase"
        },
        experimentalFeatureEnabled = remoteConfig.getBoolean(KEY_EXPERIMENTAL_FEATURE),
    )

    override fun fetchAndActivate(onResult: (RemoteConfigState) -> Unit) {
        remoteConfig.fetchAndActivate()
            .addOnCompleteListener { onResult(current()) }
    }

    private companion object {
        const val KEY_WELCOME_BANNER = "welcome_banner"
        const val KEY_EXPERIMENTAL_FEATURE = "experimental_feature_enabled"
    }
}
