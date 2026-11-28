/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

import com.android.build.api.artifact.SingleArtifact

plugins {
    alias(libs.plugins.tb.android.application)
    alias(libs.plugins.tb.compose)
    alias(libs.plugins.tb.hilt)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.aboutlibraries)
    alias(libs.plugins.androidx.baselineprofile)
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
    buildFeatures {
        buildConfig = true
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    // T51: Die Varianten des Baseline-Profile-Plugins laufen nur lokal auf Emulator/Gerät und brauchen eine Signatur.
    buildTypes.configureEach {
        if (name == "benchmarkRelease" ||
            name == "nonMinifiedRelease"
        ) {
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}

// F07: Lizenzliste beim Build, offline. Eigene Einträge für Schriften, Icons und Bibeltext in config/aboutlibraries.
aboutLibraries {
    collect {
        configPath = rootProject.file("config/aboutlibraries")
        offlineMode = true
    }
}

dependencies {
    implementation(project(":core:designsystem"))
    implementation(project(":core:data"))
    implementation(project(":core:bible"))
    implementation(project(":feature:apps"))
    implementation(project(":feature:home"))
    implementation(project(":feature:lock"))
    implementation(project(":feature:onboarding"))
    implementation(project(":feature:settings"))
    implementation(project(":feature:reader"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.profileinstaller)
    baselineProfile(project(":benchmark"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit4)
    testImplementation(libs.truth)

    // T53: Ende-zu-Ende-Tests der Sperre mit den Test-Apps aus :testapps:blocked (nur CI/Emulator).
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.uiautomator)
    androidTestImplementation(libs.truth)
}

// ManifestPermissionsTest (docs/07-qualitaet.md) prüft das gemergte Release-Manifest.
androidComponents {
    onVariants(selector().withBuildType("release")) { variant ->
        val mergedManifest = variant.artifacts.get(SingleArtifact.MERGED_MANIFEST)
        val xmlConfigs = rootProject.fileTree(rootProject.layout.projectDirectory) {
            include("**/src/main/res/xml/*.xml")
            exclude("**/build/**", ".gradle/**", "build-logic/**", "design-system/**")
        }
        tasks.withType<Test>().matching { it.name == "testDebugUnitTest" }.configureEach {
            inputs.file(mergedManifest).withPathSensitivity(PathSensitivity.NONE)
            inputs.files(xmlConfigs).withPathSensitivity(PathSensitivity.RELATIVE)
            jvmArgumentProviders += CommandLineArgumentProvider {
                listOf(
                    "-Dtb.mergedManifest=${mergedManifest.get().asFile.absolutePath}",
                    "-Dtb.xmlConfigs=${xmlConfigs.files.joinToString(File.pathSeparator) { it.absolutePath }}",
                )
            }
        }
    }
}
