plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "edu.lab7.feature.auth.data"
    compileSdk = 36

    defaultConfig {
        minSdk = 24
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":feature:auth:domain"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.security.crypto)
    implementation(libs.yandex.authsdk)
    implementation(libs.vk.android.sdk.core)
}
