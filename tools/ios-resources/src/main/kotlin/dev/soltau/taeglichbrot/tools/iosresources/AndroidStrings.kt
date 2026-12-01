/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.tools.iosresources

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

/** Ein Text aus `strings.xml`: einfacher String oder Plural mit Mengenformen (`one`, `other`, …). */
sealed interface AndroidString {
    val key: String

    data class Text(override val key: String, val value: String) : AndroidString

    data class Plural(override val key: String, val forms: Map<String, String>) : AndroidString
}

/** Liest `<string>` und `<plurals>` aus einer Android-Ressourcendatei und löst Android-Escapes auf. */
object AndroidStrings {
    fun parse(file: File): List<AndroidString> {
        val factory = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        val root = factory.newDocumentBuilder().parse(file).documentElement
        val result = mutableListOf<AndroidString>()
        val children = root.childNodes
        for (i in 0 until children.length) {
            val node = children.item(i) as? Element ?: continue
            val key = node.getAttribute("name")
            when (node.tagName) {
                "string" -> result += AndroidString.Text(key, unescape(node.textContent))

                "plurals" -> {
                    val items = node.getElementsByTagName("item")
                    val forms = (0 until items.length).associate {
                        val item = items.item(it) as Element
                        item.getAttribute("quantity") to unescape(item.textContent)
                    }
                    result += AndroidString.Plural(key, forms)
                }
            }
        }
        return result
    }

    /** Android-Escapes (`\'`, `\"`, `\n`, `\t`, `\@`, `\?`, `\\`) und einschließende Anführungszeichen. */
    fun unescape(raw: String): String {
        var text = raw.trim()
        if (text.length >= 2 && text.startsWith('"') && text.endsWith('"')) text = text.substring(1, text.length - 1)
        val out = StringBuilder()
        var i = 0
        while (i < text.length) {
            val c = text[i]
            if (c == '\\' && i + 1 < text.length) {
                when (val next = text[i + 1]) {
                    'n' -> out.append('\n')
                    't' -> out.append('\t')
                    else -> out.append(next)
                }
                i += 2
            } else {
                out.append(c)
                i++
            }
        }
        return out.toString()
    }
}
