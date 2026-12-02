/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.tools.iosresources

/** MPL-Kopf für erzeugte Swift-Dateien (CLAUDE.md, SwiftLint `file_header`). */
const val SWIFT_HEADER: String =
    "// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of " +
        "the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/."

object Names {
    private val swiftKeywords = setOf("default", "private", "public", "return", "continue", "import", "class", "self")

    /** `on-primary-container`, `onb_step` oder `space-1` → `onPrimaryContainer`, `onbStep`, `space1`. */
    fun camel(name: String): String {
        val parts = name.split('-', '_', '.').filter { it.isNotEmpty() }
        val result = parts.first().lowercase() + parts.drop(1).joinToString("") { part ->
            part.replaceFirstChar { it.uppercase() }
        }
        return if (result in swiftKeywords) "`$result`" else result
    }
}
