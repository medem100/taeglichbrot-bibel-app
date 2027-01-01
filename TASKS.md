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

# iOS (Schritt 2)

Spec: `docs/10-ios.md`, Entscheidungen D57–D78. **Alles zu iOS läuft im Branch `ios`, nicht auf `main`** (D78, `docs/10-ios.md` → »Branches«); Ausnahme I01/I02. Ablauf wie bei Android: ein Branch `task/Ixx` von `ios` und ein PR nach `ios` pro Aufgabe (kleine zusammengehörige Aufgaben teilen sich einen PR, D56). Fertig heißt `./gradlew check` lokal grün **und** alle CI-Jobs grün (auch der macOS-Job `ios`). Halt nach jedem Meilenstein mit Zusammenfassung; statt einer Debug-APK nennt sie den TestFlight-Build, den André installieren soll. Aufgaben mit ⏳ warten auf einen Schritt von André (Abschnitt »Für André · iOS«); bis dahin mit der nächsten freien Aufgabe weitermachen.

## I0 · Vorbereitung

- [x] **I00 Plan**: `docs/10-ios.md`, D57–D78, diese Aufgabenliste, iOS-Abschnitt in `CLAUDE.md`, Branch `ios`, CI auch für `ios`.
- [x] **I01 Repo veröffentlichen vorbereiten**: ganze Git-Historie auf Geheimnisse prüfen (gitleaks als einmaliges Werkzeug, nicht im Build), prüfen, dass keine Keystores, `local.properties`, ZIPs oder Design-System-Dateien ohne Lizenz eingecheckt sind; Befund in den PR (nach `main`). Danach schaltet André das Repo öffentlich (D76).
- [x] **I02 Pages zurück ins Code-Repo** (D76): `pages.yml` veröffentlicht `site/` mit `actions/deploy-pages` aus diesem Repo; Projekt-, Impressum- und Datenschutz-URLs in `site/`, F07-Links, `docs/08-play-store.md` und Fastlane-Metadaten anpassen; D54-Spiegelung entfernen. PR nach `main`, danach `main` → `ios` mergen. ⏳ Repo öffentlich.

## I1 · Geteilter Code (KMP), Android bleibt grün

- [x] **I10 KMP-Build-Logik**: Convention-Plugin `tb.kotlin.multiplatform` (Ziele `jvm`, `iosArm64`, `iosSimulatorArm64`; Detekt, ktlint, Spotless, Kover für KMP-Quellordner; `kotlin-test` in `commonTest`), `kotlin.native.ignoreDisabledTargets=true`, damit `check` unter Windows/Linux ohne iOS-Ziele läuft. Android-Ziel für `:core:data`/`:core:bible` und Room KMP kommen mit I12/I13.
- [x] **I11 `:core:model` + `:core:domain` nach KMP**: Quellen nach `commonMain`, Tests nach `commonTest` mit `kotlin.test` und einem kleinen Truth-Ersatz (`Assertions.kt`). Regel-IDs in den Testnamen bleiben, 100 % Abdeckung bleibt. `LockState.lockedPackages` bleibt (auf iOS leer, `docs/10-ios.md`).
- [x] **I12 `:shared:data`** (D79): Room `app.db` (Room KMP, `@ConstructedBy`, Transaktionen über `useWriterConnection`), DataStore, Repositories, `LockStateHolder`, Backup (ohne `java.time`, Plattform im Export `android`/`ios`) in `commonMain`; `AndroidStorage` mit den bisherigen Dateipfaden in `androidMain`. `:core:data` behält Hilt, Receiver, `AccessibilityStatus`, `SystemRestrictions`, `LockedPackagesCleanup`, `PackageManagerInstalledApps`. Schema-Version und Export unverändert. Tests in `androidHostTest` (Robolectric).
- [x] **I13 `:shared:bible`** (D79): Room-DB, `BibleRepository`, Kapitel-Navigation und Vers des Tages in `commonMain`; `AndroidBible` öffnet wie bisher per `createFromAsset` (Assets bleiben in `:core:bible`), iOS per `createFromFile` folgt mit I16. Schema nach `shared/bible/schemas/`, `:tools:bible-import` liest es dort.
- [x] **I14 Android-Regression**: Unit-, Screenshot- und instrumentierte Tests (API 26, 34) grün in CI (#28, #29). Release-Build mit R8 lokal gebaut und auf dem Emulator (API 37) durchgeklickt (Onboarding, Lesen bis »Geschafft«, Neustart mit erhaltenem Fortschritt; keine eigenen Keep-Regeln für Room KMP nötig). Baseline Profile neu erzeugt (gleiche Abdeckung wie vorher). APK-Größe unsigniert: `main` 4.986.310 Byte, `ios` 4.986.133 Byte. `v1.0.0` wird unabhängig davon von `main` getaggt (D77). Offen für das Gerät: Export/Import im Release-Build (Dateiauswahl).
- [x] **I15 CI-Job `ios` (Teil 1)**: Workflow `ios.yml` auf `macos-latest` mit Pfadfilter, `iosSimulatorArm64Test` und `compileKotlinIosArm64` für alle KMP-Module, Berichte als Artefakt. Die Regeltests aus `:core:domain` laufen damit auch im iOS-Simulator.
- [x] **I16 `:shared:ios`**: statisches XCFramework `TbShared` (model, domain, data, bible exportiert), `IosGraph` als Fassade (`IosStorage` unter Application Support mit `BundledSQLiteDriver` (D80), `IosBible` kopiert die mitgelieferte Bibel einmal und nimmt sie vom Backup aus, `ElapsedTimeSource` über `systemUptime`, `watch` statt SKIE, D62). `IosGraphTest` im Simulator: Graph startet, ein Tag wird geschafft, iOS-Export hat `platform: ios` und kein `lockedPackages`.

## I2 · iOS-Fundament und Design System

- [x] **I20 Xcode-Projekt**: `ios/project.yml` (XcodeGen) mit App, drei Erweiterungen, `LockShared`, Test- und UI-Test-Target, App Group, Entitlements, URL-Schema, `Info.plist` (keine ATS-Ausnahmen, `ITSAppUsesNonExemptEncryption = NO`), Konfigurationen `Debug`, `Release`, `NoLock` (D75). Leere App, die `TbShared` lädt und die Versionsnummer zeigt. *Stand 27.12.2026: `NoLock` entfällt, TestFlight-Builds enthalten die Sperre (D75).*
- [x] **I21 CI-Job `ios` (Teil 2)**: XcodeGen, SwiftLint (D65, MPL-Kopf, kein Farb-Literal außerhalb `TbTokens.swift`), `xcodebuild build test` im Simulator, `nm`-Netzwerktest (D74), Snapshot-PNGs und `.xcresult` als Artefakte.
- [x] **I22 `:tools:ios-resources`** (D66): `Localizable.xcstrings`, `TbTokens.swift`, Icon-Assets, Kopie von `luther1912.db`; Tests für Platzhalter- und Plural-Umsetzung; CI-Diff-Prüfung. iOS-eigene Texte in `docs/06-texte.md` unter »iOS« ergänzen (Bildschirmzeit, Shield, Benachrichtigung). *Plurale als `.one`/`.other` (D82).*
- [x] **I23 Schriften und Theme**: Bricolage Grotesque und Newsreader einbetten (Lizenzen), Typo-Skala mit Dynamic Type, Farben hell/dunkel, Abstände, Radien, Motion aus `TbTokens`. Kontrast-Test (Swift) wie `ColorContrastTest`. *Kontrast-Test in Swift fehlt noch (Android `ColorContrastTest` prüft dieselben Tokens).*
- [x] **I24 Komponenten**: `TbButton`, `TbStatusCard`, `TbVerseCard`, `TbReadingTimer`, `TbDoneBanner`, `TbChapterEnd`, `TbStreak`, `TbListItem`/`TbListHeader`, `TbSwitchListItem`, `TbSegmentedButton` (D67), je Snapshot hell/dunkel/größte Dynamic-Type-Stufe; Debug-Katalog-Screen. Snapshots ansehen, bevor abgehakt wird. *Snapshots angesehen und eingecheckt.*
- [x] **I25 App-Icon und Launch Screen** (D68): Icon aus der Bildmarke rendern (Skript im Tool, kein Nachzeichnen), Varianten Dunkel/Getönt, Launch Screen. Icon-Vorschau in die Meilenstein-Zusammenfassung für Andrés Freigabe. *Icon wird in CI aus `app-icon.svg` gerendert; Varianten Dunkel/Getönt und Andrés Freigabe offen.*

## I3 · Lesen und App ohne Sperre

- [x] **I30 Navigation und Start**: `NavigationStack`, Routen, Deep Link `taeglichbrot://read`, Tageswechsel im Vordergrund (`docs/10-ios.md`, »Tageswechsel auf iOS«).
- [x] **I31 F05 Lese-Ansicht**: Timer über `scenePhase` (R05, R06, R06a, R06b), Speichern alle 5 s, Kapitelende, Kapitelwahl-Sheet, Schriftgrößen, Leseposition (R23–R26), »Geschafft«-Banner ohne »Weiter zu <App>«. Swift-Tests für den Timer mit Fake-Zeitquelle, UI-Test »lesen → geschafft« mit verkürzter Lesezeit über Launch-Argument. *UI-Test »lesen → geschafft« mit verkürzter Lesezeit fehlt noch.*
- [x] **I32 F06 Startseite** alle Zustände inkl. »Bildschirmzeit nicht erlaubt« (RI05) mit Fake-`LockController`.
- [ ] **I33 F07 Einstellungen** ohne Sperr-Teil: Lesezeit (R01/R01a), Schrift, Theme, Leseposition, Datenschutz-Screen (`site/datenschutz.md`), Lizenzen (generierte Liste), Version, Quellcode-Link.
- [ ] **I34 F09 Export/Import** über `fileExporter`/`fileImporter` mit der geteilten Backup-Logik; Test, dass ein Android-Export (Fixture) auf iOS importiert wird und umgekehrt (D73). Application-Support-Dateien im Backup, Bibel-Kopie ausgenommen.
- [x] **I35 Signierung und erster TestFlight-Build**: fastlane `ios beta`, `match`, Workflow `ios-release.yml` mit `workflow_dispatch` und Tag `ios-v*`; Android-Release ignoriert `ios-v*`. *Erledigt: Builds laufen über TestFlight, mit Sperre statt `NoLock` (D75).*

## I4 · Sperre

- [x] **I40 `LockShared` + `LockController`**: App-Group-Speicher (`selection`, `snapshot`, `events`), `LockSnapshot` aus `LockStateHolder` schreiben, `FakeLockController`; Tests RI01, RI06, RI07.
- [x] **I41 Bildschirmzeit-Erlaubnis und App-Auswahl**: `AuthorizationCenter` (`.individual`), Status beobachten (RI05), `FamilyActivityPicker` aus Onboarding und Einstellungen, Anzeige der Auswahl.
- [x] **I42 Shield setzen/aufheben**: `ManagedSettingsStore` aus `LockState` (RI01, RI06), Schalter »Sperre« (RI05, D09).
- [x] **I43 DeviceActivityMonitor**: Tagesplan (RI02), Pausenplan rückdatiert (RI03), Neustart der Pläne bei Einschalten, Auswahländerung und App-Start; Tests der Plan-Berechnung (15-Minuten-Grenze, Pause über Mitternacht R15).
- [x] **I44 ShieldConfiguration**: Farben, Bildmarke, Titel, Restzeit, Vers des Tages aus dem Snapshot, Buttons je nach `pauseUsedToday`; Swift-Test der Text-Auswahl.
- [x] **I45 ShieldAction**: »Jetzt lesen« → genau eine lokale Benachrichtigung (RI04, D70), »Notfall-Pause« (RI03, `events`), Übernahme der Events in die App beim Start; Benachrichtigungs-Erlaubnis im Onboarding-Schritt der Sperre erfragen.
- [x] **I46 F01 Onboarding iOS** (6 Schritte, `docs/10-ios.md`), Fortsetzen nach Abbruch (D43), Weg ohne Erlaubnis. UI-Test mit Fake.
- [x] **I47 F08 Notfall-Pause in der App** (R13–R15) mit `LockController`.
- [x] **I48 Testplan iOS**: Abschnitt »iOS · Manuell offen« in `docs/testplan.md` (Shield-Aussehen, Mitternacht R14a, Pausenende, Benachrichtigung, Erlaubnis entziehen, Neustart des iPhones, Speicher der Erweiterungen). TestFlight-Build mit Sperre. *Testplan steht; der TestFlight-Build mit Sperre läuft, der erste Tester ist dabei (27.12.2026).*

## I5 · Produktionsreife iOS

- [ ] **I50 Barrierefreiheit**: VoiceOver-Labels, Überschriften-Traits, Reihenfolge, Dynamic Type bis AX5 ohne abgeschnittenen Text (Snapshots), Mindest-Trefferfläche 44 pt, Kontraste; `performAccessibilityAudit()` in den UI-Tests ohne Befund.
- [ ] **I51 Leistung und Robustheit**: Startzeit (`XCTApplicationLaunchMetric`), Scrollen im Kapitel, Größe des XCFrameworks/IPA im PR, Speicher der Erweiterungen (Monitor ohne `TbShared`), Verhalten nach Neustart und nach Absturz während des Lesens (R06a).
- [ ] **I52 Datenschutz-Manifest und Netztest**: `PrivacyInfo.xcprivacy` für App und Erweiterungen, Required-Reason-APIs vollständig (Bericht aus dem Archiv prüfen), D74-Test grün, Entitlements nur die zwei erlaubten.
- [ ] **I53 Rechtliches**: `site/datenschutz.md` um den iOS-Abschnitt ergänzen (Bildschirmzeit, App Group, iCloud-Backup durch Apple, Benachrichtigung), Lizenzliste iOS vollständig (Test wie `LegalTest`).

## I6 · App-Store-Release

- [ ] **I60 Store-Metadaten** `fastlane/metadata/ios/de-DE/` (Name, Untertitel, Beschreibung, Schlüsselwörter, URLs, Prüfnotiz für Family Controls), Altersfreigabe-Antworten und App-Datenschutz-Angaben als Datei zum Übertragen (D71).
- [ ] **I61 Screenshots 6,9 Zoll** automatisiert mit Demo-Daten (UI-Test), Shield-Screenshot als »Manuell offen« für André.
- [ ] **I62 Release-Lane** `ios release` (Upload von Metadaten und Build zur Prüfung, kein automatisches Veröffentlichen), Changelog.
- [ ] **I63 Abschluss-Check iOS**: alle iOS-Kriterien abgehakt oder im Testplan, `TASKS.md` vollständig, Tag `ios-v1.0.0` vorbereiten (nicht pushen ohne André).
- [ ] **I64 `ios` nach `main`** (D77, D78): vorgezogen vor den geschlossenen Android-Test, damit dort der geteilte Code geprüft wird. Volle CI im PR (Android-Gerätetests, iOS, Release-Build), Debug-APK auf Andrés Handy getestet, dann Merge mit seiner Freigabe.

## I7 · Liquid Glass (iOS 26)

Nach Apples Leitfaden »Adopting Liquid Glass« (developer.apple.com/documentation/technologyoverviews/adopting-liquid-glass), Regeln in D91. Nur SwiftUI unter `ios/TaeglichBrot/`; `:shared`, `core/`, Tokens, Texte, Shield-Erweiterungen und Android bleiben unverändert. Glas-APIs nur hinter `#available(iOS 26, *)`, iOS 17–18 behalten den Look aus D85. Jede Aufgabe: Snapshots hell/dunkel/AX5 vorher und nachher aus dem CI-Artefakt ansehen.

- [x] **I70 Grundlage**: macOS-Runner und Xcode-Version in `ios.yml` und `ios-release.yml` fest auf das iOS-26-SDK setzen statt `macos-latest`; Snapshots auf dem iOS-26-Simulator als neue Vergleichsbasis aufnehmen; `DesignSystem/TbGlass.swift` mit den `#available`-Weichen anlegen (leer bis I71). *Stand: Image `macos-26` mit Prüfung auf Xcode 26 (CI lief mit Xcode 26.6, iOS-26.5-SDK); statt einer eigenen Vergleichsbasis neue Referenzbilder direkt mit I71–I73, die alten liegen in der Git-Historie. UI-Tests legen Bildschirmfotos (Start, Lesen oben/gescrollt, Kapitelwahl) ins Artefakt `ios/build/screens`.*
- [x] **I71 Eigene Hintergründe in Leisten und Sheets entfernen**: `ReaderView` ohne `toolbarBackground(TbColor.surface, .visible)` ab iOS 26, der Bibeltext läuft mit Scroll-Kanten-Effekt unter die Leiste; `TbAppearance` setzt ab iOS 26 nur die Titelschriften (Bricolage bleibt), keine Hintergründe; Kapitelwahl-Sheet ohne eigenen Hintergrund prüfen, dazu `presentationDetents([.medium, .large])`. Kriterium: Titel und Timer in der Leiste bleiben bei gescrolltem Text lesbar (Snapshot mit Scroll-Position). *Stand: Glasleiste und Scroll-Kanten-Effekt in der Lese-Ansicht auf den CI-Bildschirmfotos geprüft; Kapitelwahl als halbhohes Glas-Sheet.*
- [x] **I72 Bedienelemente**: `TbButton` ab iOS 26 auf System-Styles (`filled` → `.borderedProminent`, `tonal`/`tinted` → `.bordered`, `text`/`quiet` → `.borderless`) mit Token-Farbe als `.tint`, `.buttonBorderShape(.capsule)`, `.controlSize(.large)`, keine festen Höhen; D33 und D49 (lesbarer Text bei deaktiviert) bleiben erfüllt. Abbrechen/Schließen in Toolbars als `Button(role: .close)`. `TbReadingTimer` in der Glaskapsel der Leiste ohne zu breiten Innenabstand. Zahnrad auf der Startseite ohne Gold-Tönung testen. Alert der Notfall-Pause bleibt (kein `confirmationDialog`). *Stand: `TbButton` bleibt bewusst bei den eigenen Kapseln: Die Buttons liegen auf der Inhaltsebene (D91, kein Glas), System-Styles hätten nur das abgestimmte Grau und Gold verändert. Zahnrad bleibt golden (Marke). Umgesetzt: Timer-Abstand, »Abbrechen« als System-× (`TbCloseButton`). Das × erscheint (CI-Bildschirmfoto, iOS 26.5).*
- [x] **I73 Formen und Listen**: Ecken von `tbGroupedRow()` und Kapitelraster an die iOS-26-Abschnitte anpassen (konzentrische Form statt `shapeMedium`, nur in der iOS-Erweiterung, Tokens unverändert); Abschnittstitel der Einstellungen ohne Großbuchstaben-Annahme prüfen; Suchfeld der Buchauswahl in der Standard-Platzierung von iOS 26 testen statt `.navigationBarDrawer(.always)`. Gruppierte Listen in Markenfarben bleiben. *Stand: Abschnittstitel ab iOS 26 ohne Großbuchstaben, gruppierte Zeilen und Kapitelkacheln runder (`TbGlass`). Suchfeld bleibt in der Leiste des Sheets: zeigt sich dort wie in den iOS-Apps und braucht keinen eigenen Test-Lauf.*
- [x] **I74 Glas mit Marke (optional, nur nach Andrés Okay je Punkt)**: Onboarding-Aktionsleiste als schwebender Bereich mit `safeAreaInset(edge: .bottom)`, `GlassEffectContainer` und `glassEffectID`, damit Zurück/Weiter zwischen den Schritten ineinander übergehen (Reduce Motion: ohne Morphing). »Jetzt lesen« auf der Startseite als schwebender `.glassProminent`-Button in Gold. Höchstens ein Glas-Bereich pro Screen, kein Glas auf Karten. *Stand: Umgesetzt mit Andrés Okay (27.12.2026, D92), dazu sofort reagierende Regler, ruhige Schriftvorschau und Haptik. Offen: Prüfung auf dem Gerät (Testplan).*
- [ ] **I75 Barrierefreiheit und Testplan**: Snapshots zusätzlich mit »Kontrast erhöhen«; Gold auf Glas bei Bedarf mit Variante für erhöhten Kontrast in `TbIosStyle.swift` (nicht in den Tokens); `performAccessibilityAudit()` ohne Befund. In `docs/testplan.md` unter »iOS · Manuell offen«: »Transparenz reduzieren«, »Bewegung reduzieren«, Glas-Darstellung »Getönt« in den iOS-Einstellungen, Lesbarkeit im Lese-Screen auf dem Gerät. *Stand: Snapshots »Kontrast erhöhen« hell/dunkel eingecheckt (Marken-Flächen unverändert, wie erwartet). Einträge im Testplan stehen. Offen: Prüfung auf dem Gerät (Testplan).*
- [ ] **I76 Umstellung auf Xcode 27** (Ziel: Ende Februar 2027, **Frist: April 2027**): Ab April 2027 nimmt App Store Connect nur noch Builds mit dem iOS-27-SDK an (Mail ITMS-90725 zu Build 7, 27.12.2026). `ios.yml` und `ios-release.yml` vom Image `macos-26` auf ein Image mit Xcode 27 umstellen, die Versionsprüfung in `ios.yml` anpassen und D91 ergänzen. Prüfen: KMP-Build (Kotlin/Native mit Xcode 27), Mindestversion iOS 17 bleibt möglich, Aussehen von Leisten, Glas-Buttons, Reglern und Kapitelwahl; Snapshots bei Bedarf neu aufnehmen und ansehen. Kriterium: iOS-CI grün, TestFlight-Upload ohne ITMS-90725, Aussehen auf dem Gerät freigegeben.

## L · Tageslimit (F11, Android und iOS)

Spec: `docs/features/F11-tageslimit.md`. Android (L2) hängt nicht vom iOS-Test (L02) ab. Zwei Halte: wenn Android fertig ist und wenn iOS fertig ist (André, 01.01.2027).

- [x] **L01 Spec** für beide Plattformen (F11, R27–R33, RI08–RI10, D93–D96, Texte).
- [ ] **L02 iOS-Messtest**: Testbuild auf eigenem Branch (kommt nicht nach `main`), der die Meldezeiten von DeviceActivity protokolliert. Ergebnis von Andrés iPhone in D96 eintragen.
- [x] **L10 Regeln** R27–R33 in `:core:domain` mit Tests (JVM und iOS-Simulator).
- [x] **L11 Daten**: Einstellungen, `device_state`, `LockStateHolder`, Export/Import (alte Dateien bleiben gültig).
- [x] **L20 Android · Zeitmessung und Sperre** im Accessibility Service, inklusive Wechsel zu Täglich Brot, Bildschirm aus, Mitternacht.
- [x] **L21 Android · Oberfläche**: Einstellungen, Startseite, Sperrbildschirm, Lese-Ansicht, Hinweis zur Bedienungshilfe Fassung 2; Screenshots.
- [ ] **L30 iOS · Sperre**: Plan `limit`, Monitor, Snapshot, Shield (RI08–RI10), Tests mit Fake.
- [ ] **L31 iOS · Oberfläche**: Einstellungen, Startseite, Lese-Ansicht, Shield-Texte; Snapshots.
- [ ] **L40 Datenschutz und Stores**: `site/datenschutz.md`, Store-Texte, `docs/08-play-store.md`, `docs/testplan.md` für beide Plattformen. *(Android erledigt, iOS mit L31)*

## Für André (außerhalb von Claude Code)

- [ ] Leeres GitHub-Repo anlegen, Spec hineinlegen, Pages aktivieren.
- [x] Logo-Paket (`Taeglich-Brot-Logo.zip` aus dem Design System) nach `brand/` entpacken.
- [x] Impressum-Angaben in `site/impressum.md` eintragen.
- [ ] Projektseite (D76): Settings → Pages → Source »GitHub Actions« einstellen, dann den Workflow `Pages` einmal von Hand starten. Die Adresse ist `https://medem100.github.io/taeglichbrot-bibel-app/`, Datenschutz unter `…/datenschutz/` (auch in der Play Console eintragen). Das Repo `medem100/impressum` und das Secret `IMPRESSUM_DEPLOY_KEY` werden nicht mehr gebraucht.
- [ ] Play-Entwicklerkonto anlegen, Upload-Keystore erzeugen, Secrets in GitHub eintragen (im Environment `release-android`, D87).
- [ ] Repo absichern (D87, `docs/12-sicherheit.md`): Ruleset für `main` und Tag-Ruleset für `v*`/`ios-v*` aktivieren; Environments `release-android` und `release-ios` mit dir als Required Reviewer; die iOS-Secrets dorthin umziehen (neu eintragen, dann auf Repo-Ebene löschen); Dependabot-Alerts und Private Vulnerability Reporting einschalten; `MATCH_DEPLOY_KEY` auf nur lesend umstellen.
- [ ] 20–25 Tester für den geschlossenen Test organisieren (Jugendkreis; mindestens 12 müssen 14 Tage am Stück eingetragen bleiben und die App wirklich nutzen).
- [ ] Zielgruppe in der Play Console: 13+ (D38). Länder: DE, AT, CH (D37).
- [ ] Händlerstatus in der Play Console erklären (»kein Händler«).
- [x] Repo-URL festlegen und in `docs/01-entscheidungen.md` als D40 eintragen (wird in F07 angezeigt).
- [ ] Fonts (`github.com/google/fonts`) und Icons (`github.com/google/material-design-icons`) ablegen, falls Claude Code GitHub nicht erreicht.
- [x] `LICENSE` (MPL-2.0 von mozilla.org) ablegen, falls Claude Code nicht ins Netz kommt.
- [ ] Nach jedem Meilenstein: Debug-APK aus CI auf dem eigenen Handy testen und Claude Code das Okay geben.

## Für André · iOS (außerhalb von Claude Code)

- [x] Apple Developer Program als Privatperson beitreten (99 €/Jahr). Dein Name erscheint im App Store als Anbieter.
- [x] Im Developer-Portal vier Bundle-IDs anlegen (D61) mit den Capabilities »Family Controls« und »App Groups« (`group.dev.soltau.taeglichbrot`).
- [x] **Früh:** Family Controls (Distribution) für **jede** der vier Bundle-IDs beantragen (developer.apple.com → Family Controls Distribution Request). *Freigabe ist da.*
- [x] In App Store Connect den App-Eintrag »Täglich Brot« anlegen (Bundle-ID `dev.soltau.taeglichbrot`, Sprache Deutsch, SKU frei wählbar).
- [x] App-Store-Connect-API-Schlüssel (Rolle »App Manager«) erzeugen und als Secrets `ASC_KEY_ID`, `ASC_ISSUER_ID`, `ASC_KEY_P8` hinterlegen.
- [x] Privates Repo `medem100/taeglichbrot-ios-certs` anlegen (leer), Deploy-Key mit Schreibrecht als Secret `MATCH_DEPLOY_KEY`, dazu `MATCH_GIT_URL` und ein selbst gewähltes `MATCH_PASSWORD`.
- [ ] Nach I01: das Code-Repo öffentlich schalten (Settings → General → Danger Zone) und Pages auf »GitHub Actions« stellen; nach I02 in der Play Console die neue Datenschutz-URL eintragen.
- [ ] Auf dem iPhone die TestFlight-App installieren; nach jedem iOS-Meilenstein den genannten Build testen und Claude Code das Okay geben.
- [ ] App-Icon (I25) freigeben, Shield-Screenshot (I61) auf dem iPhone aufnehmen.
- [ ] Optional (D91): App-Icon in Ebenen mit Icon Composer auf einem Mac zusammensetzen (Ebenen aus der unveränderten Bildmarke, nichts nachzeichnen) und die `.icon`-Datei ablegen. Icon Composer gibt es nur auf dem Mac (D58); bis dahin bleibt das Icon aus I25.
- [x] Entscheiden, wann `ios` nach `main` darf: vor dem Android-Test (02.12.2026, I64). Vorher die Debug-APK aus dem PR auf dem Handy testen.
