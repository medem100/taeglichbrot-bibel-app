/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element

/**
 * Prüft das gemergte Release-Manifest gegen Sperr- und Allowlist (docs/07-qualitaet.md, L11).
 * Jede neue Berechtigung braucht einen Eintrag in docs/01-entscheidungen.md und hier in [ALLOWED].
 */
class ManifestPermissionsTest {
    private val manifest: Document = parse(File(requireNotNull(System.getProperty("tb.mergedManifest"))))
    private val packageName: String = manifest.documentElement.getAttribute("package")

    @Test
    fun noBlockedPermissionIsRequested() {
        assertThat(requestedPermissions()).containsNoneIn(BLOCKED)
    }

    @Test
    fun onlyAllowedPermissionsAreRequested() {
        val allowed = ALLOWED + "$packageName.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
        assertWithMessage("Neue Berechtigung? Erst in docs/01-entscheidungen.md festhalten.")
            .that(requestedPermissions().filterNot { it in allowed })
            .isEmpty()
    }

    @Test
    fun accessibilityPermissionIsOnlyUsedToProtectTheService() {
        val holders = elements("*").filter { it.getAttributeNS(ANDROID, "permission") == BIND_ACCESSIBILITY }
        assertThat(holders.map { it.tagName }.filterNot { it == "service" }).isEmpty()
        assertThat(requestedPermissions()).doesNotContain(BIND_ACCESSIBILITY)
    }

    @Test
    fun noComponentUsesBlockedPermission() {
        val used = elements("*").map { it.getAttributeNS(ANDROID, "permission") }.filter { it.isNotEmpty() }
        assertThat(used).containsNoneIn(BLOCKED)
    }

    @Test
    fun accessibilityServiceConfigsDoNotReadWindowContent() {
        val configs = System.getProperty("tb.xmlConfigs").orEmpty()
            .split(File.pathSeparator)
            .filter { it.isNotBlank() }
            .map { File(it).let { file -> file to parse(file) } }
            .filter { (_, doc) -> doc.documentElement.tagName == "accessibility-service" }
            .toList()
        configs.forEach { (file, doc) ->
            val service = doc.documentElement
            assertWithMessage("canRetrieveWindowContent in $file")
                .that(service.getAttributeNS(ANDROID, "canRetrieveWindowContent"))
                .isEqualTo("false")
            assertWithMessage("isAccessibilityTool in $file")
                .that(service.hasAttributeNS(ANDROID, "isAccessibilityTool"))
                .isFalse()
            // D98: Mit Wartezeit verschluckt Android das Event der geöffneten App, und die Sperre fehlt.
            assertWithMessage("notificationTimeout in $file")
                .that(service.getAttributeNS(ANDROID, "notificationTimeout"))
                .isEqualTo("0")
        }
    }

    private fun requestedPermissions(): List<String> =
        (elements("uses-permission") + elements("uses-permission-sdk-23")).map { it.getAttributeNS(ANDROID, "name") }

    private fun elements(tag: String): List<Element> {
        val nodes = manifest.getElementsByTagName(tag)
        return (0 until nodes.length).map { nodes.item(it) as Element }
    }

    private companion object {
        const val ANDROID = "http://schemas.android.com/apk/res/android"
        const val BIND_ACCESSIBILITY = "android.permission.BIND_ACCESSIBILITY_SERVICE"

        val BLOCKED = listOf(
            "android.permission.INTERNET",
            "android.permission.ACCESS_NETWORK_STATE",
            "android.permission.QUERY_ALL_PACKAGES",
            "android.permission.SYSTEM_ALERT_WINDOW",
            "android.permission.PACKAGE_USAGE_STATS",
            "android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS",
            "android.permission.SCHEDULE_EXACT_ALARM",
            "android.permission.USE_EXACT_ALARM",
            "android.permission.POST_NOTIFICATIONS",
            "android.permission.BIND_DEVICE_ADMIN",
            "android.permission.READ_EXTERNAL_STORAGE",
            "android.permission.WRITE_EXTERNAL_STORAGE",
        )

        val ALLOWED = setOf(
            "android.permission.RECEIVE_BOOT_COMPLETED",
            "android.permission.QUERY_ADVANCED_PROTECTION_MODE",
        )

        fun parse(file: File): Document = DocumentBuilderFactory.newInstance()
            .apply { isNamespaceAware = true }
            .newDocumentBuilder()
            .parse(file)
    }
}
