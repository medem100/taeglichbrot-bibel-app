/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

import com.android.build.api.variant.LibraryAndroidComponentsExtension

plugins {
    alias(libs.plugins.tb.android.feature)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "dev.soltau.taeglichbrot.feature.settings"
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

roborazzi {
    outputDir.set(file("src/test/snapshots"))
}

/** F07: Die Datenschutzerklärung ist dieselbe Fassung wie auf GitHub Pages (`site/datenschutz.md`). */
abstract class CopyLegalTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val privacy: RegularFileProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun copy() {
        val target = outputDir.get().dir("legal").asFile.apply { mkdirs() }
        privacy.get().asFile.copyTo(target.resolve("datenschutz.md"), overwrite = true)
    }
}

val copyLegal = tasks.register<CopyLegalTask>("copyLegalAssets") {
    privacy.set(rootProject.layout.projectDirectory.file("site/datenschutz.md"))
}

extensions.configure<LibraryAndroidComponentsExtension> {
    onVariants { variant ->
        variant.sources.assets?.addGeneratedSourceDirectory(copyLegal, CopyLegalTask::outputDir)
    }
}

dependencies {
    implementation(project(":core:bible"))
    implementation(project(":core:data"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.aboutlibraries.compose.m3)

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.accessibility.check)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
