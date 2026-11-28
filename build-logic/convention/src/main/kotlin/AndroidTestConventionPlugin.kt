/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

import com.android.build.api.dsl.TestExtension
import dev.soltau.taeglichbrot.buildlogic.configureAndroidTest
import dev.soltau.taeglichbrot.buildlogic.configureQuality
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** Instrumentierte Test-Module (`com.android.test`), z. B. `:benchmark` (T51). */
class AndroidTestConventionPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.apply("com.android.test")
        extensions.configure<TestExtension> { configureAndroidTest(this) }
        configureQuality()
    }
}
