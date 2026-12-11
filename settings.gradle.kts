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
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "Vedic"

include(":app")
include(":core:model")
include(":core:common")
include(":core:security")
include(":core:datastore")
include(":core:database")
include(":core:navigation")
include(":core:designsystem")
include(":core:ui")
include(":core:localisation")
include(":core:network")
include(":core:rag")
include(":core:ai")
include(":core:artwork")
include(":core:audio")
include(":data:scripture")
include(":data:notes")
include(":data:learning")
include(":feature:home")
include(":feature:library")
include(":feature:reader")
include(":feature:search")
include(":feature:notes")
include(":feature:settings")
include(":feature:ai")
include(":feature:learning")
include(":feature:widgets")
include(":feature:research-browser")
