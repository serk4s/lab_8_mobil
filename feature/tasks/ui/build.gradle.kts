plugins {
    alias(libs.plugins.kotlin.jvm)
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(project(":core:analytics"))
    implementation(project(":core:navigation"))
    implementation(project(":feature:tasks:domain"))
    implementation(libs.androidx.lifecycle.viewmodel)

    testImplementation(libs.kotlin.test)
}
