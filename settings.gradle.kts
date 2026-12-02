/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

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

rootProject.name = "taeglich-brot"

include(":app")
include(":core:model")
include(":core:domain")
include(":core:data")
include(":core:bible")
include(":core:designsystem")
include(":shared:data")
include(":shared:bible")
include(":shared:ios")
include(":feature:onboarding")
include(":feature:apps")
include(":feature:lock")
include(":feature:reader")
include(":feature:home")
include(":feature:settings")
include(":tools:bible-import")
include(":tools:ios-resources")
include(":testapps:blocked")
include(":benchmark")
