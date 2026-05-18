plugins {
    alias(libs.plugins.kotlin.jvm)
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(project(":core:analytics"))
    implementation(project(":feature:auth:domain"))
    implementation(libs.coroutines.core)
    implementation(libs.androidx.lifecycle.viewmodel)
}
