/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

plugins {
    alias(libs.plugins.tb.kotlin.jvm)
    application
}

application {
    mainClass.set("dev.soltau.taeglichbrot.tools.bibleimport.MainKt")
}

// ./gradlew :tools:bible-import:run erzeugt core/bible/src/main/assets/bible/luther1912.db neu (docs/03-datenmodell.md).
tasks.named<JavaExec>("run") {
    workingDir = rootProject.projectDir
}

dependencies {
    implementation(libs.sqlite.jdbc)
    implementation(libs.kotlinx.serialization.json)
}
