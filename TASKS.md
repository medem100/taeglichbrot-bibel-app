# TASKS – Täglich Brot Android 1.0

Von oben nach unten abarbeiten. Jede Aufgabe: Akzeptanzkriterien erfüllen, `./gradlew check` grün, committen, abhaken. Verweise zeigen auf die verbindliche Spec.

## M0 · Fundament

- [x] **T00 Repo-Basis**: `.gitignore` (Android, Gradle, IDE, `keystore.properties`), `.editorconfig`, `LICENSE` mit dem **offiziellen, unveränderten MPL-2.0-Text** von mozilla.org (`https://www.mozilla.org/media/MPL/2.0/index.txt`), `README.md` prüfen, `CONTRIBUTING.md` (kurz: DCO/Sign-off, Beiträge stehen unter MPL-2.0, Commit-Stil, Marken-Hinweis).
- [x] **T01 Gradle-Projekt** nach `docs/02-architektur.md`: Module anlegen, Version Catalog, Convention Plugins (`android-library`, `android-feature`, `kotlin-jvm`, `compose`, `hilt`), Java 17, `minSdk 26`, `targetSdk/compileSdk ≥ 36`, Detekt + ktlint + Lint (`warningsAsErrors`), Gradle-Wrapper mit SHA-256. `:testapps:blocked` und `:benchmark` entstehen erst mit T43 bzw. T51.
- [x] **T02 CI** `.github/workflows/ci.yml` (`docs/09-release-ci.md`), Abhängigkeits-Sperrliste, `ManifestPermissionsTest` (`docs/07-qualitaet.md`).
- [x] **T03 App-Gerüst**: `Application` (Hilt), `MainActivity` (edge-to-edge, Splash vorerst statisch), leerer NavHost, Debug-Suffix, StrictMode im Debug.

## M1 · Design System

- [x] **T10 Tokens → Theme**: `Color.kt`, `Type.kt`, `Shape.kt`, `Spacing.kt`, `Motion.kt`, `Theme.kt` exakt aus `design/tokens.json` (`docs/04-design-system.md`). `ColorContrastTest`.
- [x] **T11 Schriften** in `res/font` + Lizenzen (D25).
- [x] **T12 Icons** als Vektoren (Liste in `docs/04-design-system.md`).
- [x] **T13 Komponenten** `TbButton`, `TbTopAppBar`, `TbSegmentedButton`, `TbListItem`/`TbListHeader`, `TbSwitchListItem`, `TbStatusCard`, `TbVerseCard`, `TbReadingTimer`, `TbDoneBanner`, `TbAppRow`, `TbChapterEnd`, `TbStreak`, `TbDisclosure` – je mit Previews hell/dunkel und Schriftgröße 200 %. Ein Debug-only-Katalog-Screen zeigt alle Komponenten.

## M2 · Bibel

- [x] **T20 Import-Tool** `:tools:bible-import` (`docs/03-datenmodell.md`, Abschnitt Import): OSIS-Parser + Bereinigung + Tests mit Fixtures, SHA-256-Prüfung der eingecheckten Quelle `tools/bible-import/source/deu-luther1912.osis.xml`, `quote_fixes.tsv` für die 6 Bücher mit unpaarigen Anführungszeichen, Validierung, Ausgabe `luther1912.db`. Die Quelldatei liegt im Repo; fehlt sie trotzdem, aus der URL in `03-datenmodell.md` laden (GitHub) und den Hash prüfen.
- [x] **T21 `:core:bible`**: Room mit `createFromAsset`, `BibleRepository` (Bücher, Kapitel, Verse, nächstes/vorheriges Kapitel mit Buchgrenzen und Rundlauf), Tests.
- [x] **T22 Vers des Tages**: `verses_of_the_day.txt` (≥ 120 Stellen, ermutigende bekannte Verse), Validierungstest gegen die DB, Auswahl nach `epochDay`.

## M3 · Domain und Daten

- [x] **T30 `:core:model`** Werttypen (`kotlinx-datetime`).
- [x] **T31 `:core:domain`** alle Regeln R01–R26 aus `docs/05-geschaeftsregeln.md` als reine Funktionen; Tests mit Regel-ID im Namen; Beispiele A–I; Sommer-/Winterzeit; Zeitzonenwechsel. Ziel: 100 % Zeilenabdeckung im Modul (Kover).
- [x] **T32 `:core:data`** DataStore `settings`, Room `app.db` (Schema-Export), Repositories, `LockStateHolder`, `AccessibilityStatus`, `DayRolloverScheduler` + Receiver (Boot, Zeit, Zeitzone, Datum).
- [x] **T33 Backup-Regeln** (`data_extraction_rules.xml`, `backup_rules.xml`) und Bereinigung nach Restore (F09 Teil 1).

## M4 · Features

- [x] **T40 F05 Lese-Ansicht** inkl. Timer, Banner, Kapitelende, Kapitelwahl-Sheet, Schriftgrößen. (Zuerst, weil alles andere darauf zeigt.)
- [x] **T41 F06 Startseite** alle Zustände.
- [x] **T42 F02 App-Auswahl** inkl. Ausschlussliste (`isSelectable` in Domain) und Paketliste.
- [x] **T43 F03 Accessibility Service** + Status + Hersteller-Hinweis. Test-App `:testapps:blocked`.
- [x] **T44 F04 Sperrbildschirm** (`LockActivity`).
- [x] **T45 F08 Notfall-Pause.**
- [x] **T46 F01 Onboarding** inkl. Disclosure (wörtlicher Text), eingeschränkte Einstellungen, Advanced Protection.
- [x] **T47 F07 Einstellungen** inkl. Leseposition, Datenschutz-Screen, Lizenzen (AboutLibraries), Version.
- [x] **T48 F09 Export/Import.**
- [x] **T49 F10 Icon + Splash** aus `brand/`. ⚠️ Benötigt die Logo-Dateien in `brand/` (siehe `brand/README.md`). Fehlen sie: Platzhalter **nur** als einfarbiger Kreis in `#F2B705` auf `#12372A` mit Kommentar `TODO(brand)`, nie ein nachgezeichnetes Logo.

## M5 · Produktionsreife

- [x] **T50 Barrierefreiheit**: TalkBack-Semantik, Überschriften, Fokus, Accessibility-Scanner ohne Befund (`docs/07-qualitaet.md`).
- [x] **T51 Leistung**: `:benchmark` mit Startup- und Scroll-Benchmarks, Baseline Profile generieren und einchecken.
- [x] **T52 R8/ProGuard** Release-Build mit Minify; App vollständig im Release-Build durchtesten (Serialisierung, Room).
- [x] **T53 Instrumentierte End-to-End-Tests** Sperre (F03/F08) auf API 26 und 34 im CI.
- [x] **T54 Rechtliches in der App**: `assets/legal/datenschutz.md` = `site/datenschutz.md`; Lizenzen vollständig (Schriften, Icons, Bibeltext, alle Libraries).
- [x] **T55 `docs/testplan.md`** aus `docs/07-qualitaet.md` anlegen.

## M6 · Release

- [x] **T60 Release-Workflow + Fastlane** (`docs/09-release-ci.md`), Signierung über Secrets, Changelog `fastlane/metadata/android/de-DE/changelogs/10000.txt`.
- [x] **T61 Store-Grafiken**: Screenshots automatisiert mit Demo-Daten, Feature-Grafik, Icon 512 px (`docs/08-play-store.md`).
- [x] **T62 GitHub Pages** `site/` + `pages.yml`.
- [x] **T63 Abschluss-Check**: Alle Feature-Akzeptanzkriterien abgehakt, `TASKS.md` vollständig, Tag `v1.0.0` vorbereiten (nicht pushen ohne André). *Automatisch belegte Kriterien sind abgehakt; die übrigen brauchen ein Gerät und stehen in `docs/testplan.md` unter »Manuell offen«.*

## Für André (außerhalb von Claude Code)

- [ ] Leeres GitHub-Repo anlegen, Spec hineinlegen, Pages aktivieren.
- [x] Logo-Paket (`Taeglich-Brot-Logo.zip` aus dem Design System) nach `brand/` entpacken.
- [x] Impressum-Angaben in `site/impressum.md` eintragen.
- [ ] Projektseite (D76): Settings → Pages → Source »GitHub Actions« einstellen, dann den Workflow `Pages` einmal von Hand starten. Die Adresse ist `https://medem100.github.io/taeglichbrot-bibel-app/`, Datenschutz unter `…/datenschutz/` (auch in der Play Console eintragen). Das Repo `medem100/impressum` und das Secret `IMPRESSUM_DEPLOY_KEY` werden nicht mehr gebraucht.
- [ ] Play-Entwicklerkonto anlegen, Upload-Keystore erzeugen, Secrets in GitHub eintragen.
- [ ] 20–25 Tester für den geschlossenen Test organisieren (Jugendkreis; mindestens 12 müssen 14 Tage am Stück eingetragen bleiben und die App wirklich nutzen).
- [ ] Zielgruppe in der Play Console: 13+ (D38). Länder: DE, AT, CH (D37).
- [ ] Händlerstatus in der Play Console erklären (»kein Händler«).
- [x] Repo-URL festlegen und in `docs/01-entscheidungen.md` als D40 eintragen (wird in F07 angezeigt).
- [ ] Fonts (`github.com/google/fonts`) und Icons (`github.com/google/material-design-icons`) ablegen, falls Claude Code GitHub nicht erreicht.
- [x] `LICENSE` (MPL-2.0 von mozilla.org) ablegen, falls Claude Code nicht ins Netz kommt.
- [ ] Nach jedem Meilenstein: Debug-APK aus CI auf dem eigenen Handy testen und Claude Code das Okay geben.
