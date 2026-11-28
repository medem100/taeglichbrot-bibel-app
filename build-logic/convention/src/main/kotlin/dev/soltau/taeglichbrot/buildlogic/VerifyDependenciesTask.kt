/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.buildlogic

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.artifacts.component.ModuleComponentIdentifier
import org.gradle.api.artifacts.result.ResolvedComponentResult
import org.gradle.api.artifacts.result.ResolvedDependencyResult
import org.gradle.api.provider.ListProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.CacheableTask

/**
 * Sperrliste für proprietäre Abhängigkeiten (D16, docs/09-release-ci.md): Die App muss später auf F-Droid bauen.
 * Bricht ab, sobald eine Gruppe aus [blockedGroups] im Laufzeit-Klassenpfad der App auftaucht.
 */
@CacheableTask
abstract class VerifyDependenciesTask : DefaultTask() {
    @get:Input
    abstract val blockedGroups: ListProperty<String>

    @get:Input
    abstract val modules: ListProperty<String>

    @TaskAction
    fun verify() {
        val blocked = blockedGroups.get()
        val hits = modules.get().filter { module ->
            val group = module.substringBefore(':')
            blocked.any { group == it || group.startsWith("$it.") }
        }
        if (hits.isNotEmpty()) {
            throw GradleException(
                "Proprietäre Abhängigkeiten gefunden (D16, nicht erlaubt):\n" + hits.joinToString("\n") { "  - $it" },
            )
        }
    }

    companion object {
        val DEFAULT_BLOCKED_GROUPS = listOf(
            "com.google.android.gms",
            "com.google.firebase",
            "com.google.android.play",
        )

        /** Alle externen Module (group:name:version), die vom Wurzel-Knoten aus erreichbar sind. */
        fun collectModules(root: ResolvedComponentResult): List<String> {
            val seen = mutableSetOf<ResolvedComponentResult>()
            val queue = ArrayDeque(listOf(root))
            val result = sortedSetOf<String>()
            while (queue.isNotEmpty()) {
                val component = queue.removeFirst()
                if (!seen.add(component)) continue
                (component.id as? ModuleComponentIdentifier)?.let { result += "${it.group}:${it.module}:${it.version}" }
                component.dependencies.filterIsInstance<ResolvedDependencyResult>().forEach { queue += it.selected }
            }
            return result.toList()
        }
    }
}
