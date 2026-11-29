# F07 · Einstellungen (»Ruhig, privat, deins«)

Folie 8 + 9. Vorlage: `design/components/SettingsScreen.md`. Jede Änderung gilt sofort, kein Speichern-Button.

## Aufbau

TopAppBar »Einstellungen« mit Zurück-Pfeil. Darunter `TbStatusCard` kompakt (»Sperre ist aktiv« oder Fehler-Variante mit Button).

**Sperre**
- `TbSwitchListItem` `lock` »Sperre« – Text »Gesperrte Apps warten, bis du gelesen hast.« (D26)
- `block` »Gesperrte Apps« – hinten Anzahl + `chevron_right` → F02
- `timer` »Lesezeit pro Tag (Minuten)« – darunter `TbSegmentedButton` 1 · 5 · 10 · 25. Bei Änderung darunter `body-medium` »Gilt ab morgen.« (R01), solange das heutige Ziel abweicht. Wurde heute noch nichts gelesen, gilt die Änderung sofort und der Hinweis erscheint nicht (R01a).
- `accessibility_new` »Bedienungshilfe« – hinten »An«/»Aus«, öffnet (nach Disclosure, falls nötig) die Systemeinstellung

**Lesen**
- `bookmark` »Leseposition« – hinten »Johannes 3«, `chevron_right` → Bottom-Sheet »Buch und Kapitel«: Buchliste (AT/NT als Gruppen-Überschrift), nach Buchwahl Kapitelraster (Kacheln 48 dp, Zahl `label-large`). Auswahl setzt Position auf Vers 1.
- `format_size` »Schriftgröße« – `TbSegmentedButton` mit vier »A« steigender Größe, contentDescriptions Klein/Normal/Groß/Sehr groß. Darunter Vorschau: ein Vers (Joh 3,16) in der gewählten Größe.
- `dark_mode` »Erscheinungsbild« – `TbSegmentedButton` System · Hell · Dunkel.

**Daten** (F09)
- `upload` »Daten exportieren« – Text »Leseposition, Serie und Einstellungen als Datei sichern.«
- `download` »Daten importieren«

**Über die App**
- `auto_stories` »Bibeltext« – hinten »Luther 1912« → Info-Dialog: `set_bible_info` (Text in `06-texte.md`)
- `policy` »Datenschutz« – öffnet die Datenschutzerklärung **in der App** (Text aus `assets/legal/datenschutz.md`, gleiche Fassung wie auf GitHub Pages; kein Browser nötig).
- `code` »Quellcode (MPL-2.0)« – zeigt die Repo-URL als kopierbaren Text (keine INTERNET-Permission; ein `ACTION_VIEW`-Intent auf die URL ist erlaubt, öffnet den Browser).
- `description` »Open-Source-Lizenzen« → AboutLibraries-Screen im App-Stil, inkl. Schriften (OFL), Material Symbols (Apache 2.0), Luther 1912 (Public Domain).
- Version: `body-small` »Version 1.0.0 (10000)« am Ende, ohne Icon.

Reihenfolge der Gruppen: Sperre, Lesen, Daten, Über die App.

## Akzeptanzkriterien

- [ ] Jede Einstellung wirkt sofort (Theme ohne Neustart, Schriftgröße in der Lese-Ansicht, Lesezeit ab morgen). → manuell, `docs/testplan.md`
- [ ] Erscheinungsbild »System« folgt dem Systemwechsel live. → manuell, `docs/testplan.md`
- [x] Schalter »Sperre« aus → gesperrte Apps öffnen sofort; Statuskarte wird zur Fehler-Variante »Du hast die Sperre ausgeschaltet.« *(Nachweis: `SettingsTest.switchOffShowsErrorCard`, `R16_…`)*
- [ ] Leseposition ändern wirkt auf Startseite und Lese-Ansicht. → manuell, `docs/testplan.md`
- [ ] Alle Einträge ≥ 56 dp hoch, ganze Zeile antippbar, TalkBack liest Titel + Wert. → manuell, `docs/testplan.md`
