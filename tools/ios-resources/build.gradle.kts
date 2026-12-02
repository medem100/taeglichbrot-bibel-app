/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

plugins {
    alias(libs.plugins.tb.kotlin.jvm)
    application
}

application {
    mainClass.set("dev.soltau.taeglichbrot.tools.iosresources.MainKt")
}

// ./gradlew :tools:ios-resources:run erzeugt die iOS-Ressourcen aus den Android-Quellen (docs/10-ios.md, D66):
// Texte (Localizable.xcstrings + L10n.swift), Design-Tokens (TbTokens.swift), Icons (Asset-Katalog),
// dazu Kopien von Schriften und Bibel-Datenbank (nicht eingecheckt). Nicht Teil der App.
tasks.named<JavaExec>("run") {
    workingDir = rootProject.projectDir
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
}
