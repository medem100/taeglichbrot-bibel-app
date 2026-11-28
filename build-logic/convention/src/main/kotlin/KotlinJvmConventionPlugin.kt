/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

import dev.soltau.taeglichbrot.buildlogic.configureQuality
import dev.soltau.taeglichbrot.buildlogic.javaVersion
import dev.soltau.taeglichbrot.buildlogic.lib
import dev.soltau.taeglichbrot.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

/** Reines Kotlin/JVM-Modul ohne Android (z. B. :core:model, :core:domain, :tools:bible-import). */
class KotlinJvmConventionPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.jvm")
        extensions.configure<KotlinJvmProjectExtension> {
            jvmToolchain(javaVersion)
            compilerOptions {
                allWarningsAsErrors.set(true)
            }
        }
        dependencies {
            add("testImplementation", libs.lib("junit4"))
            add("testImplementation", libs.lib("truth"))
        }
        configureQuality()
    }
}
