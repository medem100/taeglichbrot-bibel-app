# 10 · Ausblick iOS (Schritt 2, nicht Teil von v1.0)

Nur zur Orientierung, damit Android-Entscheidungen iOS nicht verbauen.

- **Sperre:** Auf iOS über die Screen-Time-Frameworks `FamilyControls` (Auswahl der Apps mit `FamilyActivityPicker`, Nutzer sieht nur Tokens, keine Paketnamen), `ManagedSettings` (Shield setzen/aufheben) und `DeviceActivity` (Zeitpläne, z. B. Sperre ab Mitternacht).
- **Berechtigung:** Für die Verteilung im App Store braucht die App das Entitlement `com.apple.developer.family-controls` (Distribution), das bei Apple beantragt werden muss. Früh beantragen, Bearbeitung kann Wochen dauern.
- **Sperrbildschirm:** Der Shield ist systemseitig; Gestaltung über eine `ShieldConfiguration`-Extension (Titel, Text, Farben, Icon), Aktionen über `ShieldAction`. Der Shield kann die eigene App nicht direkt öffnen; üblich ist eine lokale Benachrichtigung »Tippe, um zu lesen«.
- **Geteilte Logik:** `:core:domain` + `:core:model` werden zu einem KMP-Modul (`commonMain`), deshalb heute schon `kotlinx-datetime` statt `java.time`. Export für iOS als XCFramework.
- **Bibel-DB:** dieselbe SQLite-Datei.
- **UI:** SwiftUI, gleiche Tokens (aus `design/tokens.json` generieren).
- **Texte:** aus `docs/06-texte.md` / `strings.xml` generieren.
- **Benachrichtigungen:** Der Shield kann die App nicht öffnen. Für »Jetzt lesen« braucht iOS eine lokale Benachrichtigung. D18 (»keine Benachrichtigungen«) bekommt für iOS eine Ausnahme: genau eine lokale Benachrichtigung als Antwort auf »Jetzt lesen« im Shield, keine Erinnerungen.
- **App-Auswahl:** Nur `FamilyActivityPicker`, keine Liste »Oft ablenkend« (F02 gilt nicht). Gesperrte Apps sind gerätegebundene Tokens und kommen nicht in den Export (Feld `lockedPackages` fehlt, siehe `03-datenmodell.md`).
- **Daten:** Room und DataStore laufen unter Kotlin Multiplatform. Repository-Schnittstellen in `:core:data` deshalb ohne Android-Typen halten, damit auch die Datenschicht geteilt werden kann.
- **Lizenz:** MPL-2.0 ist mit dem App Store vereinbar (D10).
