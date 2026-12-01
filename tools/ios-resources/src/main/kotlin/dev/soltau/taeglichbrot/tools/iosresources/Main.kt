/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

@file:Suppress("MaxLineLength") // Erzeugter Swift-Quelltext

package dev.soltau.taeglichbrot.tools.iosresources

import java.io.File
import kotlinx.serialization.json.Json

/**
 * Erzeugt die iOS-Ressourcen aus den Android-Quellen (D66). Aufruf aus dem Wurzelordner des Repos:
 * `./gradlew :tools:ios-resources:run`.
 *
 * - `ios/TaeglichBrot/Generated/` (eingecheckt, CI prüft, dass sie aktuell sind): Texte, Swift-Zugriffe, Tokens, Icons.
 * - `ios/TaeglichBrot/Bundled/` (nicht eingecheckt): Kopien von Schriften und Bibel-Datenbank.
 */
fun main(args: Array<String>) {
    val root = File(args.firstOrNull() ?: ".").canonicalFile
    IosResources(root).generate()
}

class IosResources(private val root: File) {
    private val generated = root.resolve("ios/TaeglichBrot/Generated")
    private val bundled = root.resolve("ios/TaeglichBrot/Bundled")
    private val json = Json { prettyPrint = true }

    fun generate() {
        val strings = strings()
        write("Localizable.xcstrings", json.encodeToString(IosStrings.catalog(strings)) + "\n")
        write("L10n.swift", IosStrings.swift(strings))
        write("TbTokens.swift", Tokens.swift(root.resolve("design/tokens.json").readText()))
        icons()
        brand()
        write("licenses.json", Licenses.json(root))
        copies()
        println(
            "iOS-Ressourcen erzeugt: ${strings.size} Texte, ${iconFiles().size} Icons → ${generated.relativeTo(root)}",
        )
    }

    /** Alle Texte der App (ohne Debug- und Test-Apps) plus die iOS-eigenen aus `ios/strings-ios.xml`. */
    fun strings(): List<AndroidString> {
        val files = (listOf("app", "core/designsystem") + featureModules())
            .map { root.resolve("$it/src/main/res/values/strings.xml") }
            .filter { it.exists() } + root.resolve("ios/strings-ios.xml").takeIf { it.exists() }
        // Android führt gleiche Schlüssel aus mehreren Modulen zusammen; das geht nur, wenn der Text gleich ist.
        val all = files.filterNotNull().flatMap { AndroidStrings.parse(it) }.distinct()
        val conflicts = all.groupBy { it.key }.filterValues { it.size > 1 }.keys
        require(conflicts.isEmpty()) { "Gleicher Schlüssel mit verschiedenem Text: $conflicts" }
        return all
    }

    private fun featureModules(): List<String> = root.resolve("feature").listFiles { f ->
        f.isDirectory
    }.orEmpty().sortedBy { it.name }.map { "feature/${it.name}" }

    private fun iconFiles(): List<File> = root.resolve("core/designsystem/src/main/res/drawable")
        .listFiles { f -> f.name.startsWith("ic_") && f.extension == "xml" }.orEmpty().sortedBy { it.name }

    private fun icons() {
        val catalog = generated.resolve("Icons.xcassets")
        catalog.deleteRecursively()
        catalog.mkdirs()
        catalog.resolve("Contents.json").writeText(CATALOG_CONTENTS)
        iconFiles().forEach { file ->
            val name = file.nameWithoutExtension
            val set = catalog.resolve("$name.imageset").apply { mkdirs() }
            set.resolve("$name.svg").writeText(Icons.svg(file.readText()))
            set.resolve("Contents.json").writeText(Icons.contentsJson("$name.svg"))
        }
        write("TbIcon.swift", Icons.swiftEnum(iconFiles().map { it.nameWithoutExtension }))
    }

    /**
     * App-Icon und Startbildschirm (D68, I25), nur übernommen, nie nachgezeichnet: `Brand.xcassets` mit der Farbe
     * `brand-forest`, der Bildmarke `taeglich-brot-zeichen-negativ.svg` und dem Rahmen für das App-Icon. Das PNG des
     * Icons (1024 px aus `brand/3-Bildmarke/app-icon.svg`) rendert `ios/scripts/ci.sh` auf macOS hinein.
     */
    private fun brand() {
        val catalog = generated.resolve("Brand.xcassets")
        catalog.deleteRecursively()
        catalog.mkdirs()
        catalog.resolve("Contents.json").writeText(CATALOG_CONTENTS)
        catalog.resolve("LaunchBackground.colorset").apply { mkdirs() }.resolve("Contents.json")
            .writeText(colorSet(BRAND_FOREST))
        val mark = catalog.resolve("LaunchMark.imageset").apply { mkdirs() }
        root.resolve("brand/3-Bildmarke/taeglich-brot-zeichen-negativ.svg").copyTo(mark.resolve("LaunchMark.svg"))
        mark.resolve(
            "Contents.json",
        ).writeText(Icons.contentsJson("LaunchMark.svg").replace("\"template\"", "\"original\""))
        catalog.resolve("AppIcon.appiconset").apply { mkdirs() }.resolve("Contents.json").writeText(APP_ICON_CONTENTS)
    }

    private fun colorSet(hex: String): String {
        val (r, g, b) = hex.removePrefix("#").chunked(2).map { "0x$it" }
        return """
            {
              "colors" : [
                {
                  "color" : {
                    "color-space" : "srgb",
                    "components" : { "alpha" : "1.000", "blue" : "$b", "green" : "$g", "red" : "$r" }
                  },
                  "idiom" : "universal"
                }
              ],
              "info" : { "author" : "xcode", "version" : 1 }
            }

        """.trimIndent()
    }

    private fun copies() {
        bundled.deleteRecursively()
        val fonts = root.resolve("core/designsystem/src/main/res/font")
        listOf("bricolage_grotesque.ttf", "newsreader.ttf").forEach {
            fonts.resolve(it).copyTo(bundled.resolve("Fonts/$it"))
        }
        // Datenschutzerklärung: dieselbe Fassung wie auf GitHub Pages (D46).
        root.resolve("site/datenschutz.md").copyTo(bundled.resolve("Legal/datenschutz.md"))
        val assets = root.resolve("core/bible/src/main/assets/bible")
        listOf("luther1912.db", "verses_of_the_day.txt").forEach {
            assets.resolve(it).copyTo(bundled.resolve("Bible/$it"))
        }
    }

    private fun write(name: String, text: String) {
        generated.mkdirs()
        generated.resolve(name).writeText(text)
    }

    private companion object {
        const val BRAND_FOREST = "#12372A"

        val APP_ICON_CONTENTS = """
            {
              "images" : [
                {
                  "filename" : "AppIcon-1024.png",
                  "idiom" : "universal",
                  "platform" : "ios",
                  "size" : "1024x1024"
                }
              ],
              "info" : { "author" : "xcode", "version" : 1 }
            }

        """.trimIndent()

        val CATALOG_CONTENTS = """
            {
              "info" : {
                "author" : "xcode",
                "version" : 1
              }
            }

        """.trimIndent()
    }
}
