/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

plugins {
    alias(libs.plugins.tb.kotlin.multiplatform)
    alias(libs.plugins.kover)
}

kotlin {
    explicitApi()
    sourceSets.commonMain.dependencies {
        api(project(":core:model"))
    }
}

// Jede Regel aus docs/05 ist getestet: 100 % Zeilenabdeckung, sonst schlägt ./gradlew check fehl (T31).
kover {
    reports {
        verify {
            rule {
                minBound(100)
            }
        }
    }
}
