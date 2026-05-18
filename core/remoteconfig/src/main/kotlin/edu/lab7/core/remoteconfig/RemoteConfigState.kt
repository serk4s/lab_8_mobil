package edu.lab7.core.remoteconfig

data class RemoteConfigState(
    val welcomeBanner: String,
    val experimentalFeatureEnabled: Boolean,
)
