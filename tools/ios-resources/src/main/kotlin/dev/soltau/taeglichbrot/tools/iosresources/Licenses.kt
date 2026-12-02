/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.tools.iosresources

import java.io.File
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

/**
 * Lizenzliste der iOS-App (I53, wie D47/D53 auf Android): Schriften, Icons und Bibeltext aus
 * `config/aboutlibraries/`, dazu die Bibliotheken, die in `TbShared` stecken. Roboto fehlt, iOS nutzt die
 * Systemschrift (D67). Ausgabe: `licenses.json` mit Name, Beschreibung, Lizenzname und vollem Lizenztext.
 */
object Licenses {
    /** Bibliotheken im XCFramework `TbShared` (Kotlin/Native, Room KMP, DataStore, SQLite). */
    private val shared = listOf(
        Triple("Kotlin Standard Library", "JetBrains", "Apache-2.0"),
        Triple("kotlinx.coroutines", "JetBrains", "Apache-2.0"),
        Triple("kotlinx-datetime", "JetBrains", "Apache-2.0"),
        Triple("kotlinx.serialization", "JetBrains", "Apache-2.0"),
        Triple("AndroidX Room", "Google", "Apache-2.0"),
        Triple("AndroidX SQLite", "Google", "Apache-2.0"),
        Triple("AndroidX DataStore", "Google", "Apache-2.0"),
        Triple("Okio", "Square", "Apache-2.0"),
        Triple("SQLite", "SQLite Consortium", "sqlite-public-domain"),
    )

    private const val SQLITE_TEXT = "The SQLite source code is in the public domain. " +
        "See https://www.sqlite.org/copyright.html"

    fun json(root: File): String {
        val config = root.resolve("config/aboutlibraries")
        val licenses = config.resolve("licenses").listFiles { f -> f.extension == "json" }.orEmpty()
            .map { Json.parseToJsonElement(it.readText()).jsonObject }
            .associateBy { it["hash"]!!.jsonPrimitive.content }
        val fromConfig = config.resolve("libraries").listFiles { f -> f.extension == "json" }.orEmpty()
            .sortedBy { it.name }
            .map { Json.parseToJsonElement(it.readText()).jsonObject }
            .filterNot { it["uniqueId"]!!.jsonPrimitive.content == "fonts:roboto" }
        val entries: JsonArray = buildJsonArray {
            shared.forEach { (name, developer, license) ->
                add(entry(name, developer, license, licenses))
            }
            fromConfig.forEach { library ->
                val license = library["licenses"]!!.jsonArray.first().jsonPrimitive.content
                val developer = library["developers"]?.jsonArray?.firstOrNull()?.jsonObject
                    ?.get("name")?.jsonPrimitive?.content.orEmpty()
                add(entry(library["name"]!!.jsonPrimitive.content, developer, license, licenses))
            }
        }
        return Json { prettyPrint = true }.encodeToString(JsonArray.serializer(), entries) + "\n"
    }

    private fun entry(name: String, developer: String, license: String, licenses: Map<String, JsonObject>) =
        buildJsonObject {
            put("name", name)
            put("developer", developer)
            val text = licenses[license]
            put("license", text?.get("name")?.jsonPrimitive?.content ?: "Public Domain")
            put("text", text?.get("content")?.jsonPrimitive?.content ?: SQLITE_TEXT)
        }
}
