/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

plugins {
    alias(libs.plugins.tb.android.application)
}

// versionName = Git-Tag ohne »v« (SemVer), versionCode = major*10000 + minor*100 + patch (docs/09-release-ci.md).
val appVersionName: String = providers.gradleProperty("versionName").getOrElse("1.0.0")
val appVersionCode: Int = appVersionName.split(".").map { it.toInt() }.let { (major, minor, patch) ->
    major * 10_000 + minor * 100 + patch
} + providers.gradleProperty("versionCodeOffset").getOrElse("0").toInt()

android {
    namespace = "dev.soltau.taeglichbrot"
    defaultConfig {
        applicationId = "dev.soltau.taeglichbrot"
        versionCode = appVersionCode
        versionName = appVersionName
    }
}
