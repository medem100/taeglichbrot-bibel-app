/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

// D85: Bekannte CVEs in Bibliotheken, die AGP 9.5.3 und Kover 0.9.11 in den Build-Klassenpfad ziehen (nur Build-Zeit,
// nicht im APK). Die Plugins hängen davon ab; hier werden die Versionen auf die behobenen angehoben. Entfernen, sobald
// AGP bzw. Kover selbst mindestens diese Versionen mitbringen (der Workflow »Security« meldet neue Funde).
buildscript {
    dependencies {
        constraints {
            classpath("org.bouncycastle:bcprov-jdk18on:1.87") { because("CVE-2026-8763, CVE-2026-13506") }
            classpath("org.bouncycastle:bcpkix-jdk18on:1.87") { because("CVE-2026-5588") }
            classpath("org.bouncycastle:bcutil-jdk18on:1.87") { because("gleiche Version wie bcprov/bcpkix") }
            classpath("com.google.guava:guava:33.8.0-jre") { because("CVE-2026-102554") }
            classpath("org.bitbucket.b_c:jose4j:0.9.7") { because("CVE-2024-29371") }
            classpath("org.jdom:jdom2:2.0.6.1") { because("CVE-2021-33813") }
            classpath("org.apache.commons:commons-lang3:3.22.0") { because("CVE-2025-48924") }
            classpath("org.freemarker:freemarker:2.3.35") { because("CVE-2026-84939") }
        }
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.roborazzi) apply false
    alias(libs.plugins.aboutlibraries) apply false
    alias(libs.plugins.androidx.baselineprofile) apply false
    alias(libs.plugins.androidx.room) apply false
    alias(libs.plugins.kover) apply false
    alias(libs.plugins.spotless)
}

// Lizenzkopf für die Build-Skripte im Wurzelverzeichnis und in build-logic.
spotless {
    kotlinGradle {
        target("*.gradle.kts", "build-logic/*.gradle.kts", "build-logic/convention/*.gradle.kts")
        licenseHeaderFile(rootProject.file("config/spotless/license-header.txt"), "(plugins|import|pluginManagement|dependencyResolutionManagement|rootProject|dependencies)")
    }
    kotlin {
        target("build-logic/convention/src/**/*.kt")
        licenseHeaderFile(rootProject.file("config/spotless/license-header.txt"))
    }
}
