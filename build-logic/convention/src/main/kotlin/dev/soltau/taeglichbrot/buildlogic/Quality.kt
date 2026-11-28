/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.buildlogic

import com.diffplug.gradle.spotless.SpotlessExtension
import io.gitlab.arturbosch.detekt.Detekt
import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jlleitschuh.gradle.ktlint.KtlintExtension

/** Kotlin-Version, mit der Detekt gebaut ist. Detekt bringt seinen eigenen Compiler mit und verträgt keine andere. */
private const val DETEKT_KOTLIN = "2.0.21"

/** Detekt, ktlint und der MPL-Lizenzkopf (Spotless) für jedes Modul. */
internal fun Project.configureQuality() {
    pluginManager.apply("io.gitlab.arturbosch.detekt")
    pluginManager.apply("org.jlleitschuh.gradle.ktlint")
    pluginManager.apply("com.diffplug.spotless")

    extensions.configure<DetektExtension> {
        buildUponDefaultConfig = true
        parallel = true
        config.setFrom(rootProject.file("config/detekt/detekt.yml"))
    }
    tasks.withType<Detekt>().configureEach {
        jvmTarget = javaVersion.toString()
        exclude { it.file.invariantSeparatorsPath.contains("/build/") }
    }
    configurations.matching { it.name == "detekt" }.configureEach {
        resolutionStrategy.eachDependency {
            if (requested.group == "org.jetbrains.kotlin") useVersion(DETEKT_KOTLIN)
        }
    }

    extensions.configure<KtlintExtension> {
        version.set(libs.version("ktlint"))
        filter {
            exclude { it.file.invariantSeparatorsPath.contains("/build/") }
        }
    }

    val header = rootProject.file("config/spotless/license-header.txt")
    extensions.configure<SpotlessExtension> {
        kotlin {
            target("src/**/*.kt")
            licenseHeaderFile(header)
        }
        kotlinGradle {
            target("*.gradle.kts")
            licenseHeaderFile(header, "(plugins|import|android|dependencies|kotlin)")
        }
    }
}
