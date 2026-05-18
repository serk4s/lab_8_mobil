package edu.lab7.feature.auth.data

data class AuthSdkConfig(
    val yandexClientId: String,
    val vkAppId: String,
) {
    fun isConfigured(providerName: String): Boolean {
        return when (providerName.lowercase()) {
            "yandex" -> yandexClientId.isNotBlank()
            "vk" -> vkAppId.isNotBlank() && vkAppId != "0"
            else -> false
        }
    }
}
