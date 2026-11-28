/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.domain

/**
 * Pakete mit Systemrollen auf diesem Gerät (F02, »Nicht auswählbar«). Die Android-Schicht ermittelt sie,
 * die Entscheidung trifft [AppSelection.isSelectable].
 */
public data class SystemRoles(
    val ownPackage: String,
    val launchers: Set<String> = emptySet(),
    val dialers: Set<String> = emptySet(),
    val contacts: Set<String> = emptySet(),
    val settings: Set<String> = emptySet(),
    val defaultSms: String? = null,
    val keyboards: Set<String> = emptySet(),
)

/** Ein Abschnitt der App-Auswahl. */
public data class AppSections<T>(val distracting: List<T>, val all: List<T>)

/** Regeln der App-Auswahl (F02). */
public object AppSelection {
    /** Pakete, die auf jedem Gerät ausgeschlossen sind: Systemoberfläche, Einstellungen, Notruf. */
    public val ALWAYS_EXCLUDED: Set<String> = setOf(
        "com.android.systemui",
        "com.android.settings",
        "com.android.emergency",
        "com.android.phone",
    )

    /**
     * Nie sperrbar: Täglich Brot selbst, Launcher, Telefon und Notruf, Kontakte, Einstellungen, Systemoberfläche,
     * Standard-SMS-App und Tastaturen. Der Service prüft dieselbe Liste noch einmal (falls ein Import solche Pakete
     * enthält).
     */
    public fun isSelectable(packageName: String, roles: SystemRoles): Boolean = packageName != roles.ownPackage &&
        packageName !in ALWAYS_EXCLUDED &&
        packageName !in roles.launchers &&
        packageName !in roles.dialers &&
        packageName !in roles.contacts &&
        packageName !in roles.settings &&
        packageName != roles.defaultSms &&
        packageName !in roles.keyboards

    /**
     * Suche nach Namen: Groß- und Kleinschreibung egal (auch bei Umlauten), Teilwort genügt. Umlaute werden nicht
     * umgeschrieben: »yöu« findet nicht »YouTube«.
     */
    public fun matches(name: String, query: String): Boolean {
        val needle = query.trim().lowercase()
        return needle.isEmpty() || needle in name.lowercase()
    }

    /**
     * Teilt [apps] in »Oft ablenkend« (Reihenfolge der Paketliste) und »Alle Apps« (Reihenfolge von [apps], also
     * schon alphabetisch sortiert). Jede App steht nur in einem Abschnitt.
     */
    public fun <T> sections(
        apps: List<T>,
        distractingPackages: List<String>,
        packageOf: (T) -> String,
    ): AppSections<T> {
        val byPackage = apps.associateBy(packageOf)
        val distracting = distractingPackages.distinct().mapNotNull { byPackage[it] }
        val distractingSet = distracting.map(packageOf).toSet()
        return AppSections(distracting, apps.filterNot { packageOf(it) in distractingSet })
    }

    /** Liest die Paketliste (`distracting_packages.txt`): eine Zeile pro Paket, `#` leitet Kommentare ein. */
    public fun parsePackageList(text: String): List<String> = text.lineSequence()
        .map { it.substringBefore('#').trim() }
        .filter { it.isNotEmpty() }
        .toList()
}
