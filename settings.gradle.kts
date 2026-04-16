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
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "dojoLearn"
include(":app")
include(":core:network")
include(":core:database")
include(":core:datastore")
include(":core:ui")
include(":core:common")
include(":feature:auth")
include(":feature:dashboard")
include(":feature:course")
include(":feature:profile")
include(":feature:quiz")
include(":feature:forum")
include(":feature:certificate")
