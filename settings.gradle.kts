pluginManagement {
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

rootProject.name = "CalorieCalculator"
include(":app")

include(":core")
include(":core:designsystem")
include(":core:data")
include(":core:util")
include(":core:domain")
include(":core:platform")
include(":core:model")

include(":feature")
include(":feature:onboarding")
include(":feature:home")
include(":feature:statistics")
include(":feature:profile")
include(":core:datastore")
include(":core:network")
include(":core:database")
