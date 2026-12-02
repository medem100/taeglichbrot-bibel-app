/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

import dev.soltau.taeglichbrot.buildlogic.configureQuality
import dev.soltau.taeglichbrot.buildlogic.javaVersion
import dev.soltau.taeglichbrot.buildlogic.lib
import dev.soltau.taeglichbrot.buildlogic.libs
import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Reines Kotlin-Multiplatform-Modul ohne Android (D59, docs/10-ios.md): `jvm` für Android und Tests,
 * `iosArm64`/`iosSimulatorArm64` für das XCFramework. Auf Windows und Linux sind die iOS-Ziele abgeschaltet
 * (`kotlin.native.ignoreDisabledTargets`), `check` prüft dort den gemeinsamen Code auf der JVM.
 */
class KotlinMultiplatformConventionPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.multiplatform")
        extensions.configure<KotlinMultiplatformExtension> {
            jvmToolchain(javaVersion)
            jvm()
            iosArm64()
            iosSimulatorArm64()
            compilerOptions {
                allWarningsAsErrors.set(true)
                // Room KMP erzeugt ein actual object (AppDatabaseConstructor).
                freeCompilerArgs.add("-Xexpect-actual-classes")
            }
            sourceSets.getByName("commonTest").dependencies {
                implementation(libs.lib("kotlin-test"))
            }
        }
        configureQuality()
        // Detekt sucht sonst nur in src/main und src/test.
        extensions.configure<DetektExtension> {
            source.setFrom(SOURCE_SETS.map { file("src/$it/kotlin") })
        }
    }
}

private val SOURCE_SETS = listOf("commonMain", "commonTest", "jvmMain", "jvmTest", "iosMain", "iosTest")
