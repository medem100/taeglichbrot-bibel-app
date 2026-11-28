/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

plugins {
    alias(libs.plugins.tb.android.library)
    alias(libs.plugins.tb.hilt)
}

android {
    namespace = "dev.soltau.taeglichbrot.core.data"
}

kotlin {
    explicitApi()
}

dependencies {
    api(project(":core:domain"))
    implementation(libs.kotlinx.coroutines.core)
}
