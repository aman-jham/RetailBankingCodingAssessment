pluginManagement {
    includeBuild("build-logic")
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

rootProject.name = "RetailBankingCodingAssessment"
include(":app")
include(":core:model")
include(":core:domain")
include(":core:testing")
include(":core:network")
include(":core:data")
include(":core:security")
include(":core:designsystem")
include(":core:ui")
include(":feature:login")
include(":feature:unlock")
include(":feature:home")
include(":feature:profile")
include(":feature:payments")
include(":feature:cards")
include(":baselineprofile")
