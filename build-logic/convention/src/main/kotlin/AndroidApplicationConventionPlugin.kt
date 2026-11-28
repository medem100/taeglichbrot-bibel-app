/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

import com.android.build.api.dsl.ApplicationExtension
import dev.soltau.taeglichbrot.buildlogic.VerifyDependenciesTask
import dev.soltau.taeglichbrot.buildlogic.configureAndroidApplication
import dev.soltau.taeglichbrot.buildlogic.configureQuality
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.register

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.apply("com.android.application")
        extensions.configure<ApplicationExtension> { configureAndroidApplication(this) }
        configureQuality()

        val verify = tasks.register<VerifyDependenciesTask>("verifyNoProprietaryDependencies") {
            group = "verification"
            description = "Prüft den Release-Klassenpfad gegen die Sperrliste proprietärer Bibliotheken (D16)."
            blockedGroups.set(VerifyDependenciesTask.DEFAULT_BLOCKED_GROUPS)
            modules.set(
                configurations.named("releaseRuntimeClasspath").flatMap { configuration ->
                    configuration.incoming.resolutionResult.rootComponent.map(VerifyDependenciesTask::collectModules)
                },
            )
        }
        tasks.named("check").configure { dependsOn(verify) }
    }
}
