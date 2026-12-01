/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.tools.iosresources

import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

/**
 * Android-Vektor-Drawables (Material Symbols Rounded, Icon-Liste in docs/04) → SVG für den Asset-Katalog.
 * Dieselben Pfade wie auf Android, nur das Dateiformat ändert sich. iOS färbt sie als Template ein.
 */
object Icons {
    private const val ANDROID = "http://schemas.android.com/apk/res/android"

    fun svg(vectorXml: String): String {
        val factory = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        val root = factory.newDocumentBuilder().parse(vectorXml.byteInputStream()).documentElement
        val width = root.getAttributeNS(ANDROID, "viewportWidth").trimEnd('f')
        val height = root.getAttributeNS(ANDROID, "viewportHeight").trimEnd('f')
        val paths = root.getElementsByTagName("path")
        return buildString {
            append("""<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 $width $height" width="24" height="24">""")
            for (i in 0 until paths.length) {
                val path = paths.item(i) as Element
                val d = path.getAttributeNS(ANDROID, "pathData")
                val evenOdd = path.getAttributeNS(ANDROID, "fillType") == "evenOdd"
                append("""<path d="$d" fill="#000000"${if (evenOdd) " fill-rule=\"evenodd\"" else ""}/>""")
            }
            append("</svg>\n")
        }
    }

    fun contentsJson(fileName: String): String = """
        {
          "images" : [
            {
              "filename" : "$fileName",
              "idiom" : "universal"
            }
          ],
          "info" : {
            "author" : "xcode",
            "version" : 1
          },
          "properties" : {
            "preserves-vector-representation" : true,
            "template-rendering-intent" : "template"
          }
        }

    """.trimIndent()
}
