/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.roborazzi) apply false
    alias(libs.plugins.aboutlibraries) apply false
    alias(libs.plugins.androidx.baselineprofile) apply false
    alias(libs.plugins.androidx.room) apply false
    alias(libs.plugins.kover) apply false
    alias(libs.plugins.spotless)
}

// Lizenzkopf für die Build-Skripte im Wurzelverzeichnis und in build-logic.
spotless {
    kotlinGradle {
        target("*.gradle.kts", "build-logic/*.gradle.kts", "build-logic/convention/*.gradle.kts")
        licenseHeaderFile(rootProject.file("config/spotless/license-header.txt"), "(plugins|import|pluginManagement|dependencyResolutionManagement|rootProject|dependencies)")
    }
    kotlin {
        target("build-logic/convention/src/**/*.kt")
        licenseHeaderFile(rootProject.file("config/spotless/license-header.txt"))
    }
}
