package edu.lab7.core.remoteconfig

interface RemoteConfigService {
    fun current(): RemoteConfigState
    fun fetchAndActivate(onResult: (RemoteConfigState) -> Unit)
}
