import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.services)
    alias(libs.plugins.kotlin.compose)
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use(::load)
    }
}

fun localProperty(name: String, defaultValue: String = ""): String {
    return localProperties.getProperty(name)
        ?: providers.environmentVariable(name).orNull
        ?: defaultValue
}

fun nonBlankLocalProperty(name: String, defaultValue: String): String {
    return localProperty(name).ifBlank { defaultValue }
}

android {
    namespace = "edu.lab7.taskplanner"
    compileSdk = 36

    defaultConfig {
        applicationId = "edu.lab7.taskplanner"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        buildConfigField("String", "APPMETRICA_API_KEY", "\"${localProperty("APPMETRICA_API_KEY")}\"")
        buildConfigField("String", "YANDEX_CLIENT_ID", "\"${localProperty("YANDEX_CLIENT_ID")}\"")
        buildConfigField("String", "VK_APP_ID", "\"${localProperty("VK_APP_ID")}\"")
        resValue("integer", "com_vk_sdk_AppId", localProperty("VK_APP_ID", "0"))
        manifestPlaceholders["YANDEX_CLIENT_ID"] = nonBlankLocalProperty("YANDEX_CLIENT_ID", "demo-client-id")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        buildConfig = true
        resValues = true
        compose = true
    }
}

dependencies {
    implementation(project(":core"))
    implementation(project(":core:navigation"))
    implementation(project(":core:analytics"))
    implementation(project(":core:remoteconfig"))

    implementation(project(":feature:tasks:domain"))
    implementation(project(":feature:tasks:data"))
    implementation(project(":feature:tasks:ui"))

    implementation(project(":feature:profile:domain"))
    implementation(project(":feature:profile:data"))
    implementation(project(":feature:profile:ui"))

    implementation(project(":feature:auth:domain"))
    implementation(project(":feature:auth:data"))
    implementation(project(":feature:auth:ui"))

    implementation(project(":feature:about:domain"))
    implementation(project(":feature:about:data"))
    implementation(project(":feature:about:ui"))

    implementation(libs.koin.core)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.material)
    implementation(libs.appmetrica.analytics)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.config)
    implementation(libs.firebase.firestore)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
}
