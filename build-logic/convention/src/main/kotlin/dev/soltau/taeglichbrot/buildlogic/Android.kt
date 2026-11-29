/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.buildlogic

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import com.android.build.api.dsl.TestExtension
import com.android.build.api.dsl.Lint
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.jvm.toolchain.JavaToolchainService
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

internal fun Project.configureAndroidApplication(extension: ApplicationExtension) {
    extension.apply {
        compileSdk = libs.version("compileSdk").toInt()
        compileSdkMinor = libs.version("compileSdkMinor").toInt()
        defaultConfig {
            minSdk = libs.version("minSdk").toInt()
            targetSdk = libs.version("targetSdk").toInt()
            testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
        compileOptions {
            sourceCompatibility = JavaVersion.toVersion(javaVersion)
            targetCompatibility = JavaVersion.toVersion(javaVersion)
        }
        lint { configureLint() }
    }
    configureKotlinAndroid()
    configureUnitTestLauncher()
}

internal fun Project.configureAndroidLibrary(extension: LibraryExtension) {
    extension.apply {
        compileSdk = libs.version("compileSdk").toInt()
        compileSdkMinor = libs.version("compileSdkMinor").toInt()
        defaultConfig {
            minSdk = libs.version("minSdk").toInt()
            testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
        compileOptions {
            sourceCompatibility = JavaVersion.toVersion(javaVersion)
            targetCompatibility = JavaVersion.toVersion(javaVersion)
        }
        lint { configureLint() }
    }
    configureKotlinAndroid()
    configureUnitTestLauncher()
}

/** `com.android.test`-Module wie `:benchmark`: gleiche SDK-Stufen, Lint und Kotlin wie die App. */
internal fun Project.configureAndroidTest(extension: TestExtension) {
    extension.apply {
        compileSdk = libs.version("compileSdk").toInt()
        compileSdkMinor = libs.version("compileSdkMinor").toInt()
        defaultConfig {
            minSdk = libs.version("minSdk").toInt()
            targetSdk = libs.version("targetSdk").toInt()
            testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
        compileOptions {
            sourceCompatibility = JavaVersion.toVersion(javaVersion)
            targetCompatibility = JavaVersion.toVersion(javaVersion)
        }
        lint { configureLint() }
    }
    configureKotlinAndroid()
}

internal fun Lint.configureLint() {
    warningsAsErrors = true
    abortOnError = true
    checkReleaseBuilds = true
    // Versionshinweise hängen vom Tag ab, an dem gebaut wird, nicht vom Code:
    // sie würden einen grünen Build ohne Änderung rot werden lassen.
    disable += setOf(
        "GradleDependency",
        "NewerVersionAvailable",
        "AndroidGradlePluginVersion",
        "OldTargetApi",
    )
}

private fun Project.configureKotlinAndroid() {
    extensions.configure<KotlinAndroidProjectExtension> {
        jvmToolchain(javaVersion)
        compilerOptions {
            allWarningsAsErrors.set(true)
        }
    }
}

/** Unit-Tests laufen auf Java 21 (Robolectric ab Android 16), der Code bleibt bei Java 17. */
internal fun Project.configureUnitTestLauncher() {
    val toolchains = extensions.getByType(JavaToolchainService::class.java)
    tasks.withType(Test::class.java).configureEach {
        javaLauncher.set(
            toolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(libs.version("javaTest").toInt())) },
        )
    }
}
