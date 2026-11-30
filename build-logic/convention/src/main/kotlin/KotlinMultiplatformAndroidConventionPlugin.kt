/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryExtension
import dev.soltau.taeglichbrot.buildlogic.configureLint
import dev.soltau.taeglichbrot.buildlogic.configureQuality
import dev.soltau.taeglichbrot.buildlogic.configureUnitTestLauncher
import dev.soltau.taeglichbrot.buildlogic.javaVersion
import dev.soltau.taeglichbrot.buildlogic.lib
import dev.soltau.taeglichbrot.buildlogic.libs
import dev.soltau.taeglichbrot.buildlogic.version
import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.ExtensionAware
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

/**
 * Kotlin-Multiplatform-Modul mit Android-Ziel (D59, D79, docs/10-ios.md): `android` statt `jvm`, dazu
 * `iosArm64`/`iosSimulatorArm64`. Für geteilten Code, der Android-Bibliotheken wie Room oder DataStore nutzt.
 * Host-Tests (`androidHostTest`) laufen wie bisher mit Robolectric auf Java 21.
 */
class KotlinMultiplatformAndroidConventionPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.multiplatform")
        pluginManager.apply("com.android.kotlin.multiplatform.library")
        extensions.configure<KotlinMultiplatformExtension> {
            jvmToolchain(javaVersion)
            (this as ExtensionAware).extensions.configure<KotlinMultiplatformAndroidLibraryExtension>("android") {
                compileSdk = libs.version("compileSdk").toInt()
                minSdk = libs.version("minSdk").toInt()
                lint { configureLint() }
                withHostTest { isIncludeAndroidResources = true }
            }
            iosArm64()
            iosSimulatorArm64()
            compilerOptions {
                allWarningsAsErrors.set(true)
                // Room KMP erzeugt ein actual object (AppDatabaseConstructor).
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
        configureUnitTestLauncher()
        configureQuality()
        extensions.configure<DetektExtension> {
            source.setFrom(SOURCE_SETS.map { file("src/$it/kotlin") })
        }
    }
}

private val SOURCE_SETS =
    listOf("commonMain", "commonTest", "androidMain", "androidHostTest", "iosMain", "iosTest")
