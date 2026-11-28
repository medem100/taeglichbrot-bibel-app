/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

plugins {
    alias(libs.plugins.tb.android.test)
    alias(libs.plugins.androidx.baselineprofile)
}

// T51: Macrobenchmarks (Kaltstart, Scrollen) und der Generator des Baseline Profile für :app.
android {
    namespace = "dev.soltau.taeglichbrot.benchmark"
    targetProjectPath = ":app"
    defaultConfig {
        minSdk = 28
    }
}

// Benchmarks messen nur die Release-Varianten; ohne Debug-Variante bleiben sie aus `connectedDebugAndroidTest` (CI).
androidComponents {
    beforeVariants(selector().withBuildType("debug")) { it.enable = false }
}

baselineProfile {
    useConnectedDevices = true
}

dependencies {
    implementation(libs.androidx.benchmark.macro.junit4)
    implementation(libs.androidx.test.uiautomator)
    implementation(libs.androidx.test.ext.junit)
}
