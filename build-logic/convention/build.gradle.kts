/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

plugins {
    `kotlin-dsl`
}

group = "dev.soltau.taeglichbrot.buildlogic"

kotlin {
    jvmToolchain(17)
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.ksp.gradlePlugin)
    compileOnly(libs.detekt.gradlePlugin)
    compileOnly(libs.ktlint.gradlePlugin)
    compileOnly(libs.spotless.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "tb.android.application"
            implementationClass = "AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "tb.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("androidFeature") {
            id = "tb.android.feature"
            implementationClass = "AndroidFeatureConventionPlugin"
        }
        register("androidTest") {
            id = "tb.android.test"
            implementationClass = "AndroidTestConventionPlugin"
        }
        register("kotlinJvm") {
            id = "tb.kotlin.jvm"
            implementationClass = "KotlinJvmConventionPlugin"
        }
        register("kotlinMultiplatform") {
            id = "tb.kotlin.multiplatform"
            implementationClass = "KotlinMultiplatformConventionPlugin"
        }
        register("kotlinMultiplatformAndroid") {
            id = "tb.kotlin.multiplatform.android"
            implementationClass = "KotlinMultiplatformAndroidConventionPlugin"
        }
        register("kotlinMultiplatformIos") {
            id = "tb.kotlin.multiplatform.ios"
            implementationClass = "KotlinMultiplatformIosConventionPlugin"
        }
        register("compose") {
            id = "tb.compose"
            implementationClass = "ComposeConventionPlugin"
        }
        register("hilt") {
            id = "tb.hilt"
            implementationClass = "HiltConventionPlugin"
        }
    }
}
