pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "lab7-firebase-services"

include(":app")
include(":core")
include(":core:navigation")
include(":core:analytics")
include(":core:remoteconfig")

include(":feature:tasks:domain")
include(":feature:tasks:data")
include(":feature:tasks:ui")

include(":feature:profile:domain")
include(":feature:profile:data")
include(":feature:profile:ui")

include(":feature:auth:domain")
include(":feature:auth:data")
include(":feature:auth:ui")

include(":feature:about:domain")
include(":feature:about:data")
include(":feature:about:ui")

include(":architecture-test")
