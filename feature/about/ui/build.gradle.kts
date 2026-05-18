plugins {
    alias(libs.plugins.kotlin.jvm)
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(project(":core:analytics"))
    implementation(project(":feature:about:domain"))
    implementation(libs.androidx.lifecycle.viewmodel)
}
