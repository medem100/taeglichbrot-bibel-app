# 10 · iOS

Stand 29.11.2026, mit André abgestimmt. iOS ist ab jetzt Teil des Projekts (D57). Diese Datei ist die verbindliche Spec für alles, was auf iOS **anders** ist als auf Android. Was hier nicht steht, gilt unverändert aus `docs/` (Geschäftsregeln, Texte, Datenmodell, Design). Arbeitsreihenfolge: Meilensteine I0 … I6 in `TASKS.md`.

## Branches (D78)

Bis 02.12.2026 lebte alles zu iOS im Branch `ios`, damit `main` als reine Android-App unberührt blieb. Mit I64 ist `ios` nach `main` gemergt: Es gibt nur noch `main`, Aufgaben-Branches zweigen davon ab, beide Plattformen werden von `main` veröffentlicht (`v*` für Android, `ios-v*` für iOS). Der iOS-Teil (`ios/`, `:shared:ios`) wird nicht in die Android-App gebaut; die Pfadfilter in CI (D56) sorgen dafür, dass iOS-Änderungen keine Android-Gerätetests auslösen und umgekehrt.

## Eckdaten

| Thema | Festlegung | Entscheidung |
| --- | --- | --- |
| Geräte | Nur iPhone (`TARGETED_DEVICE_FAMILY = 1`), Hoch- und Querformat. iPad führt die App im Kompatibilitätsmodus aus, das muss funktionieren, bekommt aber kein eigenes Layout | D60 |
| Mindestversion | iOS 17.0 | D60 |
| Bundle-ID | `dev.soltau.taeglichbrot` (wie D15), Erweiterungen `….shield-config`, `….shield-action`, `….monitor` | D61 |
| App Group | `group.dev.soltau.taeglichbrot` | D61 |
| Store | Name »Täglich Brot«, kostenlos, nur DE/AT/CH, Altersfreigabe 13+, Datenschutz-Label »Keine Daten erfasst« | D71 |
| Tests | Über TestFlight: André und weitere Tester | D72 |
| Werkzeuge | Kein Mac. Alles, was Xcode braucht, läuft auf GitHub-macOS-Runnern | D58 |

## Architektur

### Geteilter Code (Kotlin Multiplatform, D59)

`:core:model` und `:core:domain` sind KMP-Module mit den Zielen `jvm`, `iosArm64` und `iosSimulatorArm64`. Der teilbare Teil von Daten und Bibel liegt in eigenen KMP-Modulen `:shared:data` und `:shared:bible` mit den Zielen `android`, `iosArm64`, `iosSimulatorArm64` (D79). `:core:data` und `:core:bible` bleiben Android-Module mit Hilt und den Android-Systemteilen und hängen per `api` von den `shared`-Modulen ab. Das Paket bleibt `dev.soltau.taeglichbrot.core.data` bzw. `…core.bible`, deshalb ändern sich in den Features keine Importe.

| Modul | `commonMain` | `androidMain` | `iosMain` |
| --- | --- | --- | --- |
| `:core:model` | alles | – | – |
| `:core:domain` | alles (Regeln R01–R26) | – | – |
| `:shared:data` (+ `:core:data` für Android) | Room `app.db` (Room KMP; Android wie bisher über das System-SQLite, iOS `BundledSQLiteDriver` mit mitgeliefertem SQLite, D80), DataStore `settings` (KMP, Okio-Pfad), Repositories, `LockStateHolder`, Backup (Export/Import, Merge-Regeln) | `DayRolloverScheduler` (AlarmManager), `AccessibilityStatus`, `SystemRestrictions`, `LockedPackagesCleanup`, Dateipfade über `Context` | Dateipfade (Application Support), `ElapsedTimeSource` über `systemUptime`, Tageswechsel-Auslöser (Benachrichtigungen des Systems, siehe »Tageswechsel«) |
| `:shared:bible` (+ `:core:bible` für Android) | Room-DB `luther1912.db` (nur lesen), `BibleRepository`, Vers des Tages | `createFromAsset` | `createFromFile` aus dem App-Bundle (kopiert nach Application Support, vom Backup ausgenommen) |

Regeln:

- `commonMain` kennt keine Android- und keine iOS-Typen. `LockState.lockedPackages` bleibt ein einfaches `Set<String>` (Paketnamen, nur Android befüllt es); auf iOS ist es leer, und `enabled` sagt, ob eine Auswahl existiert. Die Auswahl selbst hält iOS als `FamilyActivitySelection` in Swift. So bleibt Android unverändert.
- Hilt bleibt nur auf Android, in `:core:data`/`:core:bible` (`DataModule`, `BibleModule`, Receiver). Geteilte Klassen haben einfache Konstruktoren ohne Annotationen; die Implementierungen bleiben `internal`, nach außen gibt es Fabriken (`settingsRepository(store)`, `AndroidStorage`). Auf iOS baut ein handgeschriebener Graph (`IosGraph` in `:shared:ios`) die Objekte zusammen. Kein DI-Framework auf iOS.
- Die Regel-Tests von `:core:domain` liegen in `commonTest` und laufen auf der JVM **und** im iOS-Simulator (`iosSimulatorArm64Test`). Die Speicher-Tests von `:shared:data` laufen zunächst weiter mit Robolectric in `androidHostTest`; mit I15 kommen Tests in `commonTest` dazu, die Room und DataStore auch auf iOS prüfen. Room-Tests in `commonTest` nutzen `BundledSQLiteDriver` (nur Test-Abhängigkeit), DataStore-Tests ein temporäres Verzeichnis statt Robolectric.
- Room-Schema-Export bleibt (`schemas/`), `app.db` behält Version und Migrationen. Das Schema ist auf beiden Plattformen identisch.

### Brücke zu Swift (`:shared:ios`)

- Neues Modul `:shared:ios` (nur iOS-Ziele), exportiert `:core:model`, `:core:domain`, `:core:data`, `:core:bible` als ein statisches XCFramework `TbShared`.
- Flows kommen über `IosGraph.watch(flow) { wert in … }` nach Swift (Callback auf dem Main-Thread, Ende mit `Watch.cancel()`), `suspend`-Funktionen ruft Swift mit `await` auf (eingebauter Export von Kotlin/Native). Kein SKIE (D62).
- Die Swift-Seite sieht nur eine schmale Fassade (`TbShared.graph.settings`, `.progress`, `.bible`, `.lockState`, `.backup`, `.clock`), keine Room-DAOs.

### iOS-App (`ios/`)

```
ios/
  project.yml                 XcodeGen-Beschreibung (D63), daraus entsteht TaeglichBrot.xcodeproj in CI
  TaeglichBrot/               App-Target (SwiftUI)
    App/                      @main, Navigation, Deep Links, IosGraph-Start
    DesignSystem/             Theme (generiert + Komponenten), Fonts, Icons
    Features/                 Onboarding, Apps, Reader, Home, Settings, Lock
    Resources/                Localizable.xcstrings (generiert), Assets.xcassets, luther1912.db, PrivacyInfo.xcprivacy
  ShieldConfiguration/        Erweiterung: Aussehen des Shields
  ShieldAction/               Erweiterung: Buttons des Shields
  DeviceActivityMonitor/      Erweiterung: Mitternacht, Ende der Notfall-Pause
  LockShared/                 kleines Swift-Framework, das App und Erweiterungen teilen (Snapshot, Store-Zugriff, Texte)
  TaeglichBrotTests/          XCTest + Snapshot-Tests
  TaeglichBrotUITests/        XCUITest der Kernabläufe
```

- Swift (aktuelle stabile Version mit Xcode-Release), SwiftUI, `@Observable`-ViewModels, `NavigationStack` mit typsicheren Routen. Abhängigkeitsrichtung wie Android: Features hängen nicht voneinander ab.
- **Die Erweiterungen linken `TbShared` nicht.** Sie haben enge Speichergrenzen (DeviceActivityMonitor wenige MB). Sie lesen nur `LockShared` und die App-Group-Daten (siehe »Sperre«).
- Swift-Abhängigkeiten (Swift Package Manager): nur `swift-snapshot-testing` (MIT, nur Test-Target, D64). Sonst nichts außer Apple-Frameworks und `TbShared`. SQLite bringt `TbShared` selbst mit (D80).
- Jede Swift-Datei beginnt mit dem MPL-Kopf als `//`-Kommentar; SwiftLint (`file_header`) prüft das (D65).

### Generierte Ressourcen (D66)

Ein JVM-Tool `:tools:ios-resources` (wie `:tools:bible-import`, nicht Teil der App) erzeugt aus den Android-Quellen:

| Quelle | Ziel |
| --- | --- |
| `core/designsystem/src/main/res/values/strings.xml` (alle Module) | `ios/TaeglichBrot/Resources/Localizable.xcstrings` (Platzhalter `%1$s` → `%1$@`, `%1$d` → `%1$lld`, Plurale → Plural-Varianten). Die iOS-eigenen Texte (unten) stehen in `docs/06-texte.md` unter »iOS« und in `ios/strings-ios.xml` |
| `design/tokens.json` | `ios/TaeglichBrot/DesignSystem/Generated/TbTokens.swift` (Farben hell/dunkel, Typo-Skala, Abstände, Radien, Motion) |
| Icon-Liste aus `docs/04-design-system.md` | SF Symbols mit gleicher Bedeutung (D85, `TbIcon.symbol`); der generierte Asset-Katalog bleibt für die Lizenzliste und als Rückfall |
| `luther1912.db` | Kopie ins App-Bundle |

CI prüft, dass die eingecheckten generierten Dateien aktuell sind (`./gradlew :tools:ios-resources:run` + `git diff --exit-code`). `LockShared` bekommt die Shield-Texte aus derselben generierten Tabelle.

## Design auf iOS (D67, D85, D91)

- **Marke wie Android, Bedienung wie iOS (D85):** Farben, Bildmarke, Bricolage Grotesque (Titel, Zahlen) und Newsreader (Bibeltext) bleiben. Bedienelemente sehen aus wie in iOS-Apps: gruppierte Listen in den Einstellungen, Segmentsteuerelement im iOS-Standard, Schieberegler für die Schriftgröße, Buttons als Kapseln (`filled`, `tonal` grau, `tinted` golden getönt, `text`, `quiet`; keine umrandeten), SF Symbols (Zuordnung zur Icon-Liste in `TbIosStyle.swift`), Bedientexte in der Systemschrift ohne Material-Laufweite, große Navigationstitel in Bricolage Grotesque (`TbAppearance`), Suchfeld in der Buchauswahl.
- **Liquid Glass ab iOS 26 (D91):** Glas nur auf der Funktionsebene (Leisten, Toolbar, Sheets, Alerts, schwebende Bedienleisten); Marken-Flächen und Bibeltext bleiben fest und farbig. Leisten und Sheets ohne eigene Hintergründe, Buttons über System-Styles mit Gold als Tönung, Gold auf Glas nur für die Hauptaktion. Glas-APIs nur in `TbGlass.swift` hinter `#available(iOS 26, *)`; iOS 17–18 sehen aus wie nach D85. Aufgaben I70–I75.
- **Aktionsleiste und Haptik (D92):** »Jetzt lesen« und die Onboarding-Buttons schweben ab iOS 26 als Glas-Buttons unten. Auswahl in Reglern gilt sofort (`TbInstantValue`). Eigene Haptik nur am Segmentsteuerelement, bei erreichtem Leseziel und nach dem Import.
- Marken-Komponenten: `TbButton`, `TbStatusCard`, `TbVerseCard`, `TbReadingTimer`, `TbDoneBanner`, `TbChapterEnd`, `TbStreak`, `TbListItem`. Gleiche Tokens, gleiche Gold-Regel, gleiche Kontraste.
- System-Bedienelemente bleiben iOS: Navigationsleiste mit Zurück-Wischgeste, `Toggle`, Sheets, Alerts, `Picker`, `fileExporter`/`fileImporter`. Sie werden nur mit den Token-Farben eingefärbt.
- Schriften: Bricolage Grotesque (Titel) und Newsreader (Bibeltext) werden eingebettet. Die Roboto-Rollen (UI-Text) übernimmt auf iOS die Systemschrift (SF Pro). Alle Schriften skalieren mit Dynamic Type (`Font.custom(_:size:relativeTo:)`), bis einschließlich der Bedienungshilfe-Größen.
- Kein Dynamic Color gibt es auf iOS ohnehin; kein Tönen durch System-Akzentfarben.
- Startbildschirm: statisch (Bildmarke auf Markenhintergrund, Launch-Screen-Eintrag in `Info.plist`). Die Ring-Animation aus D48 gibt es auf iOS nicht.
- App-Icon: aus der unveränderten Bildmarke in `brand/` auf der Icon-Hintergrundfarbe des Android-Adaptive-Icons, 1024 × 1024 px ohne Transparenz, dazu Varianten »Dunkel« und »Getönt« (D68). André gibt das Icon vor dem ersten Store-Upload frei.

## Features auf iOS

### Sperre (statt F03, D69)

Bausteine (Screen-Time-Frameworks):

- `FamilyControls`: `AuthorizationCenter.shared.requestAuthorization(for: .individual)`; Auswahl der Apps mit `FamilyActivityPicker` (Apps, Kategorien, Webseiten). Die App sieht nur Tokens, keine Namen.
- `ManagedSettings`: ein `ManagedSettingsStore` (Name `main`) setzt den Shield auf die gewählten Apps, Kategorien und Webseiten.
- `DeviceActivity`: Zeitpläne, auf die die Erweiterung `DeviceActivityMonitor` reagiert.

Daten in der App Group (`LockShared`):

| Schlüssel | Inhalt | Schreibt | Liest |
| --- | --- | --- | --- |
| `selection` | `FamilyActivitySelection` (Codable) | App | App, Monitor, ShieldAction |
| `snapshot` | `LockSnapshot { lockEnabled, hasSelection, today, todayCompleted, pauseUntil, pauseUsedToday, remainingSeconds, verseOfDay, verseReference, writtenAt }` als JSON | App (nach jeder `LockState`-Änderung) | alle Erweiterungen |
| `events` | Liste `{ type: pauseStarted, at }` | ShieldAction | App (übernimmt beim nächsten Start ins `DeviceState` und leert die Liste) |

Regeln (Tests in Swift tragen die ID im Namen):

- **RI01** Der Shield ist gesetzt genau dann, wenn `!isUnlocked(...)` aus `:core:domain` gilt (R16–R18). Die App wendet das nach jeder `LockState`-Änderung an (`LockController.apply(state)`).
- **RI02** Mitternacht (R03, R14a): Beim Einschalten startet die App einen täglichen Zeitplan `day` (00:00:00–23:59:59, `repeats: true`). `intervalDidStart` im Monitor setzt den Shield, wenn `snapshot.lockEnabled && hasSelection`. Der neue Tag ist nie schon geschafft, deshalb braucht der Monitor keine Regeln aus `:core:domain`. Ist die App beim Tageswechsel im Vordergrund, wendet sie RI01 selbst an.
- **RI03** Notfall-Pause (R13–R15): Der Shield-Button »Notfall-Pause« (nur sichtbar, wenn `!pauseUsedToday`) und der Button in der App heben den Shield auf, schreiben `pauseStarted` und starten einen einmaligen Zeitplan `pause`, der rückdatiert beginnt (`now − 10 min` bis `now + 5 min`), weil DeviceActivity-Zeitpläne mindestens 15 Minuten lang sein müssen. `intervalDidEnd` setzt den Shield wieder (wenn der Tag laut Snapshot nicht geschafft ist). Startet die App in der Pause, gilt `pauseUntil` aus den Events.
- **RI04** »Jetzt lesen« im Shield kann die App nicht öffnen. ShieldAction plant **eine** lokale Benachrichtigung »Tippe, um zu lesen« (sofort, gleiche ID, ersetzt eine ältere) und antwortet `.close`. Tippen öffnet die Lese-Ansicht über den Deep Link `taeglichbrot://read`. Sonst schickt die App keine Benachrichtigungen (D70, Ausnahme zu D18). Ohne Erlaubnis für Benachrichtigungen schließt der Shield nur; der Shield-Text sagt dann »Öffne Täglich Brot, um zu lesen.«
- **RI05** Ausschalten (D09): Schalter »Sperre« aus → Shield sofort weg, alle Zeitpläne gestoppt. Entzieht die Person die Bildschirmzeit-Erlaubnis in den iOS-Einstellungen, zeigen Startseite und Einstellungen den Fehlerzustand »Sperre aus« mit Button zur erneuten Erlaubnis (statt Bedienungshilfe).
- **RI06** Tag geschafft (R02): Die App hebt den Shield sofort auf (sie ist dabei im Vordergrund). Weiterlesen ändert nichts (R06b).
- **RI07** Die Erweiterungen verlassen sich nur auf den Snapshot. Ist `snapshot.today` nicht das heutige Datum (App lange nicht offen), zählt er als »heute nicht geschafft, Pause verfügbar«.
- **RI08** Tageslimit (F11, R28): Ein eigener täglicher Zeitplan `limit` meldet über `DeviceActivityEvent` Vielfache des Limits für die gesamte Auswahl. Der Monitor speichert die höchste gemeldete Schwelle als genutzte Zeit und setzt den Shield, wenn sie die erlaubte Zeit im Snapshot erreicht. Der Plan wird nur bei geänderter Auswahl oder geändertem Limit neu gestartet, nicht bei jedem App-Start (das könnte die Zählung zurücksetzen).
- **RI09** Eine Schwelle, die nach der vergangenen Zeit seit dem ersten Freigeben des Tages nicht möglich ist, wird verworfen und der Plan neu gestartet.
- **RI10** Ist das Limit aus, läuft der Plan `limit` nicht.

Bekannte Grenzen (werden nicht versprochen): Der Zeitpunkt von `intervalDidStart` um Mitternacht liegt bei iOS, meist Sekunden, manchmal länger (Manuell offen: R14a auf dem Gerät messen). Die Pause endet frühestens, wenn iOS `intervalDidEnd` liefert. Gesperrte Apps sind gerätegebunden und kommen nicht ins Backup.

### Sperrbildschirm (statt F04)

Der Shield ist systemseitig, Gestaltung über `ShieldConfigurationDataSource`:

- Hintergrund und Farben aus den Tokens (`TbTokens` in `LockShared`), Icon = Bildmarke.
- Titel: `lock_title` (wie Android), Untertitel: Restzeit (»Noch 3 Minuten lesen«) und darunter der Vers des Tages mit Stellenangabe aus dem Snapshot. Passt der Vers nicht, wird er abgeschnitten; der Restzeit-Text hat Vorrang.
- Primärer Button: »Jetzt lesen« (RI04). Sekundärer Button: »Notfall-Pause (5 Min.)« oder ausgeblendet, wenn heute schon benutzt (RI03).
- F04-Teile ohne Gegenstück: Zurück-Geste, »Weiter zu <App>« (D30) – iOS kann eine gesperrte App nicht per Token öffnen. Der »Geschafft«-Banner zeigt auf iOS nur den normalen Text.

### Onboarding (statt F01)

Schritte: 1 Willkommen → 2 Lesezeit → 3 Startpunkt → 4 Bildschirmzeit erlauben (eigener Erklärtext, dann System-Dialog) → 5 Apps wählen (`FamilyActivityPicker`) → 6 Fertig. Lehnt die Person die Erlaubnis ab, geht es ohne Sperre weiter (`onb_done_later`). Die Android-Sonderfälle (eingeschränkte Einstellungen, Advanced Protection, Hersteller-Hinweise, Prominent Disclosure im Play-Wortlaut) entfallen. Der Fortsetzungs-Mechanismus aus D43 gilt unverändert.

### App-Auswahl (statt F02)

Nur `FamilyActivityPicker`, keine Liste »Oft ablenkend« (D22 gilt nicht). Die Einstellungen zeigen die Anzahl der gewählten Apps/Kategorien (`Label(token)` für die ersten drei).

### Lesen, Startseite, Einstellungen, Backup (F05, F06, F07, F09)

- F05: Timer zählt nur bei `scenePhase == .active` (R05). Monotone Zeit über `ElapsedTimeSource` (iOS: `ProcessInfo.systemUptime`). Speichern alle 5 s und bei `.inactive` (R06a). Alle anderen Regeln unverändert aus `:core:domain`.
- F06: Alle Zustände wie Android; »Bedienungshilfe aus« heißt auf iOS »Bildschirmzeit nicht erlaubt« (RI05).
- F07: Wie Android ohne die Android-Hinweise. Lizenzliste aus einer generierten Datei (Kotlin-Bibliotheken aus AboutLibraries-Export, SQLite, Schriften, Material Symbols, Luther 1912). Datenschutz zeigt dieselbe `site/datenschutz.md` (D46).
- F09: iOS sichert die App-Daten über das normale iCloud-/Geräte-Backup. Zusätzlich Export/Import als JSON über die Dateien-App (`fileExporter`/`fileImporter`), gleiches Format wie Android mit `platform: "ios"` und ohne `lockedPackages`. Ein Android-Export lässt sich auf dem iPhone importieren und umgekehrt; gesperrte Apps werden nie übertragen (D73).

### Tageswechsel auf iOS

Im Vordergrund: Timer bis 00:00 plus `UIApplication.significantTimeChangeNotification` und `NSSystemTimeZoneDidChange` → `LockStateHolder` neu berechnen (R19–R21). Im Hintergrund braucht es nur den Shield (RI02). Beim Start und bei jeder Rückkehr in den Vordergrund wird der Zustand neu berechnet.

## Datenschutz und Berechtigungen

- Keine Netzwerkzugriffe. Prüfung in CI: Das gebaute App-Binary und die Erweiterungen dürfen keine Symbole aus `URLSession`/`Network.framework`/`CFNetwork` referenzieren (`nm`-Test), und `Info.plist` enthält keine `NSAppTransportSecurity`-Ausnahmen (D74).
- Entitlements nur: `com.apple.developer.family-controls`, `com.apple.security.application-groups`. Keine weiteren Capabilities.
- `PrivacyInfo.xcprivacy` in App und Erweiterungen: keine Tracking-Domains, `NSPrivacyTracking = false`, keine erfassten Daten, Required-Reason-APIs mit Begründung (UserDefaults in App Group: `1C8F.1`; weitere, falls der Build sie meldet).
- `ITSAppUsesNonExemptEncryption = NO`.

## Tests und Prüfung ohne Mac (D58)

- `./gradlew check` lokal (Windows) prüft Android und den gemeinsamen Code auf der JVM.
- CI-Job `ios` (macOS-Runner, nur bei Änderungen unter `core/`, `shared/`, `ios/`, `tools/ios-resources/`, `design/`): `iosSimulatorArm64Test` der KMP-Module, XCFramework bauen, XcodeGen, SwiftLint, Generator-Diff, `xcodebuild test` (Unit, Snapshot, UI-Tests im Simulator), `nm`-Netzwerktest. Snapshot-PNGs kommen als Artefakt; Claude lädt sie mit `gh run download` und schaut sie an, bevor eine UI-Aufgabe abgehakt wird.
- Die Screen-Time-Frameworks funktionieren im Simulator nicht zuverlässig. Deshalb liegt alles hinter dem Protokoll `LockController` (echt: ManagedSettings/DeviceActivity; Test: `FakeLockController`). Die Swift-Tests prüfen RI01–RI07 gegen den Fake; das echte Verhalten steht im `docs/testplan.md` unter »iOS · Manuell offen« und prüft André auf seinem iPhone über TestFlight.
- Kriterien, die ein Gerät brauchen (Shield-Aussehen, Mitternacht, Pausenende, Benachrichtigung, VoiceOver-Durchlauf, Speicher der Erweiterungen), hakt Claude nicht ab, sondern trägt sie in den Testplan ein.

## Build, Signierung, Release (D75)

- Signierung: fastlane `match` (Speicher: privates Repo `medem100/taeglichbrot-ios-certs`, verschlüsselt mit `MATCH_PASSWORD`), Zugriff auf App Store Connect über einen API-Schlüssel (Secrets `ASC_KEY_ID`, `ASC_ISSUER_ID`, `ASC_KEY_P8`, `MATCH_GIT_URL`, `MATCH_PASSWORD`, `MATCH_DEPLOY_KEY`).
- Lanes in `fastlane/Fastfile` (Plattform `ios`): `ios beta` (Build, Upload nach TestFlight; Tester werden in App Store Connect zugeordnet), `ios release` (Metadaten + Build zur Prüfung, nicht automatisch veröffentlichen).
- Workflow `ios-release.yml`: Tag `ios-v*` → `ios beta`. Zusätzlich manuell startbar (`workflow_dispatch`) für Meilenstein-Builds. Der Android-Workflow reagiert weiter nur auf `v*` und muss Tags `ios-v*` ignorieren.
- Version: `CFBundleShortVersionString` folgt der App-Version (1.0.0), Build-Nummer = `github.run_number`.
- Die Freigabe für Family Controls (Distribution) ist da: `ios beta` baut die Konfiguration `Release` mit Sperre und allen Erweiterungen. Die App läuft über TestFlight vollständig, der erste Tester ist dabei (Stand 27.12.2026). Die früher geplante Ersatzvariante `NoLock` wird nicht gebraucht.

## App Store (D71)

- Metadaten de-DE unter `fastlane/metadata/ios/de-DE/` (Name, Untertitel, Beschreibung, Schlüsselwörter, Support- und Datenschutz-URL, Prüfnotiz). Texte aus `docs/08-play-store.md` übernommen und an iOS angepasst (Bildschirmzeit statt Bedienungshilfe).
- Screenshots 6,9 Zoll automatisiert per UI-Test mit Demo-Daten im Simulator. Den Shield kann der Simulator nicht zeigen; dafür macht André einen Screenshot auf dem iPhone (Manuell offen).
- Altersfreigabe: Fragebogen ehrlich beantworten (ergibt voraussichtlich 4+); da Android 13+ hat, wird die Freigabe in App Store Connect auf 13+ angehoben (D71).
- App-Datenschutz: »Keine Daten erfasst«. Datenschutzerklärung `site/datenschutz.md` bekommt einen iOS-Abschnitt (Bildschirmzeit-Erlaubnis, App Group, iCloud-Backup durch Apple, eine lokale Benachrichtigung).
- Prüfnotiz für Apple: wozu Family Controls dient, dass nichts das Gerät verlässt, wie man die Sperre ausschaltet.
