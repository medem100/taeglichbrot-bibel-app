/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

plugins {
    alias(libs.plugins.tb.android.library)
    alias(libs.plugins.tb.compose)
}

android {
    namespace = "dev.soltau.taeglichbrot.core.designsystem"
}

kotlin {
    explicitApi()
}

dependencies {
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.material3)
    implementation(libs.androidx.core.ktx)

    testImplementation(libs.junit4)
    testImplementation(libs.truth)
    testImplementation(libs.kotlinx.serialization.json)
}
