/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

import dev.soltau.taeglichbrot.buildlogic.configureQuality
import dev.soltau.taeglichbrot.buildlogic.lib
import dev.soltau.taeglichbrot.buildlogic.libs
import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

/**
 * Kotlin-Multiplatform-Modul nur für iOS (`iosArm64`, `iosSimulatorArm64`), z. B. :shared:ios mit dem XCFramework
 * `TbShared` (docs/10-ios.md). Auf Windows und Linux sind die Ziele abgeschaltet; gebaut wird im CI-Job `ios`.
 */
class KotlinMultiplatformIosConventionPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.multiplatform")
        extensions.configure<KotlinMultiplatformExtension> {
            iosArm64()
            iosSimulatorArm64()
            compilerOptions {
                allWarningsAsErrors.set(true)
                freeCompilerArgs.add("-Xexpect-actual-classes")
            }
            // Room auf iOS nutzt das System-SQLite (NativeSQLiteDriver, D59): jede iOS-Binärdatei linkt libsqlite3.
            // sqlite3_load_extension fehlt im iOS-SQLite; der Treiber verweist darauf, ruft es aber nie auf.
            targets.withType(KotlinNativeTarget::class.java).configureEach {
                binaries.all { linkerOpts("-lsqlite3", "-Wl,-U,_sqlite3_load_extension") }
            }
            sourceSets.getByName("commonTest").dependencies {
                implementation(libs.lib("kotlin-test"))
            }
        }
        configureQuality()
        extensions.configure<DetektExtension> {
            source.setFrom(listOf("commonMain", "commonTest", "iosMain", "iosTest").map { file("src/$it/kotlin") })
        }
    }
}
