/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

plugins {
    alias(libs.plugins.tb.kotlin.multiplatform.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidx.room)
    alias(libs.plugins.kotlin.serialization)
}

// Geteilter Speicher für Android und iOS (D59, D79, docs/10-ios.md): Room `app.db`, DataStore, Repositories,
// Backup und LockStateHolder. Paket bleibt dev.soltau.taeglichbrot.core.data; Hilt und Android-Systemteile
// (Receiver, Bedienungshilfe, PackageManager) liegen weiter in :core:data.

kotlin {
    explicitApi()
    android {
        namespace = "dev.soltau.taeglichbrot.shared.data"
    }
    sourceSets {
        commonMain.dependencies {
            api(project(":core:domain"))
            api(libs.kotlinx.coroutines.core)
            api(libs.androidx.datastore.preferences.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.androidx.room.runtime)
        }
        androidMain.dependencies {
            implementation(libs.androidx.datastore.preferences)
        }
        iosMain.dependencies {
            implementation(libs.androidx.sqlite.framework)
            implementation(libs.okio)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.junit4)
            implementation(libs.truth)
            implementation(libs.robolectric)
            implementation(libs.androidx.test.core)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.turbine)
        }
    }
}

// Schema-Export für app.db (docs/03): jede Änderung braucht eine Migration und einen Test.
room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    add("kspAndroid", libs.androidx.room.compiler)
    add("kspIosArm64", libs.androidx.room.compiler)
    add("kspIosSimulatorArm64", libs.androidx.room.compiler)
}
