/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

plugins {
    alias(libs.plugins.tb.android.application)
}

// Zwei Mini-Apps für die End-to-End-Tests der Sperre und für Store-Screenshots (docs/02). Nie im Release der App.
android {
    namespace = "dev.soltau.taeglichbrot.testapp"
    defaultConfig {
        applicationId = "dev.soltau.taeglichbrot.testapp"
        versionCode = 1
        versionName = "1.0"
    }
    flavorDimensions += "app"
    productFlavors {
        create("a") {
            dimension = "app"
            applicationIdSuffix = ".a"
        }
        create("b") {
            dimension = "app"
            applicationIdSuffix = ".b"
        }
    }
}
