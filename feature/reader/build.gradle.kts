/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

plugins {
    alias(libs.plugins.tb.android.feature)
}

android {
    namespace = "dev.soltau.taeglichbrot.feature.reader"
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

dependencies {
    implementation(project(":core:bible"))
    implementation(project(":core:data"))

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}
