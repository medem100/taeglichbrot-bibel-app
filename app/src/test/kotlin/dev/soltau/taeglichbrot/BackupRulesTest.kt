/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot

import com.google.common.truth.Truth.assertThat
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Test
import org.w3c.dom.Element

/** F09: Die Backup-Regeln enthalten genau die Pfade aus der Spec. */
class BackupRulesTest {
    private val expected = setOf(
        Rule("include", "database", "."),
        Rule("exclude", "database", "luther1912.db"),
        Rule("exclude", "database", "luther1912.db-shm"),
        Rule("exclude", "database", "luther1912.db-wal"),
        Rule("exclude", "database", "luther1912.db-journal"),
        Rule("include", "file", "datastore/settings.preferences_pb"),
    )

    @Test
    fun dataExtractionRulesCoverCloudBackupAndDeviceTransfer() {
        val root = parse("data_extraction_rules.xml")
        listOf("cloud-backup", "device-transfer").forEach { section ->
            val element = root.getElementsByTagName(section).item(0) as Element
            assertThat(rules(element)).containsExactlyElementsIn(expected)
        }
        val cloud = root.getElementsByTagName("cloud-backup").item(0) as Element
        assertThat(cloud.getAttribute("disableIfNoEncryptionCapabilities")).isEqualTo("false")
    }

    @Test
    fun fullBackupContentMatchesForOlderAndroid() {
        assertThat(rules(parse("backup_rules.xml"))).containsExactlyElementsIn(expected)
    }

    @Test
    fun deviceStateIsNeverIncluded() {
        listOf("data_extraction_rules.xml", "backup_rules.xml").forEach { file ->
            val text = File(RES_XML, file).readText()
            assertThat(text).doesNotContain("path=\"datastore/device_state")
            assertThat(text).doesNotContain("path=\"datastore/\"")
        }
    }

    private data class Rule(val kind: String, val domain: String, val path: String)

    private fun parse(name: String): Element =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File(RES_XML, name)).documentElement

    private fun rules(parent: Element): List<Rule> = listOf("include", "exclude").flatMap { kind ->
        val nodes = parent.getElementsByTagName(kind)
        (0 until nodes.length).map { nodes.item(it) as Element }
            .map { Rule(kind, it.getAttribute("domain"), it.getAttribute("path")) }
    }

    private companion object {
        val RES_XML = File("src/main/res/xml")
    }
}
