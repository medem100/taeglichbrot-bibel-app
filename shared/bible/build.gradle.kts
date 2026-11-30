/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

plugins {
    alias(libs.plugins.tb.kotlin.multiplatform.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidx.room)
}

// Geteilte Bibel-Datenbank für Android und iOS (D59, D79, docs/10-ios.md). Paket bleibt
// dev.soltau.taeglichbrot.core.bible; Hilt und die Assets liegen weiter in :core:bible.

kotlin {
    explicitApi()
    android {
        namespace = "dev.soltau.taeglichbrot.shared.bible"
    }
    sourceSets {
        commonMain.dependencies {
            api(project(":core:model"))
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.androidx.room.runtime)
        }
        iosMain.dependencies {
            implementation(libs.androidx.sqlite.framework)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.junit4)
            implementation(libs.truth)
        }
    }
}

// Das exportierte Schema ist die Vorlage für :tools:bible-import (docs/03-datenmodell.md, L8).
room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    add("kspAndroid", libs.androidx.room.compiler)
    add("kspIosArm64", libs.androidx.room.compiler)
    add("kspIosSimulatorArm64", libs.androidx.room.compiler)
}
