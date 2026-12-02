/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

import org.jetbrains.kotlin.gradle.plugin.mpp.apple.XCFramework

plugins {
    alias(libs.plugins.tb.kotlin.multiplatform.ios)
}

// Brücke zu Swift (docs/10-ios.md, D62): ein statisches XCFramework `TbShared` mit model, domain, data und bible.
// Swift sieht nur die Fassade `IosGraph`; Flows über `IosGraph.watch`, `suspend`-Funktionen als `async`.
// Bauen: ./gradlew :shared:ios:assembleTbSharedXCFramework (nur auf macOS, CI-Job ios).

kotlin {
    explicitApi()
    val xcframework = XCFramework("TbShared")
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "TbShared"
            isStatic = true
            export(project(":core:model"))
            export(project(":core:domain"))
            export(project(":shared:data"))
            export(project(":shared:bible"))
            xcframework.add(this)
        }
    }
    sourceSets {
        commonMain.dependencies {
            api(project(":core:model"))
            api(project(":core:domain"))
            api(project(":shared:data"))
            api(project(":shared:bible"))
            api(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
