pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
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

rootProject.name = "WyshCareMobile"

include(":app")
include(":core:model")
include(":core:domain")
include(":core:data")
include(":core:database")
include(":core:ble")
include(":core:designsystem")
include(":core:ui")
include(":core:testing")

include(":feature:dashboard")
include(":feature:devices")
include(":feature:history")
include(":feature:profile")
