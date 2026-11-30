# 01 · Entscheidungen

Festgelegt am 28.11.2026 mit dem Product Owner (André). Status »fest« heißt: nicht ohne Rücksprache ändern.

| ID | Thema | Entscheidung | Status |
| --- | --- | --- | --- |
| D01 | Plattform | Android zuerst, iOS in Schritt 2 | fest |
| D02 | Tech-Stack | Kotlin, Jetpack Compose, Material 3, nativ. Fachlogik in einem reinen Kotlin-Modul (`:core:domain`), damit sie später per Kotlin Multiplatform mit iOS geteilt werden kann | fest |
| D03 | Sperr-Mechanismus | `AccessibilityService` (nur Fensterwechsel-Events, kein Fensterinhalt), mit Prominent Disclosure und Play-Console-Erklärung | fest |
| D04 | Spec-Format | Markdown im Repo, `CLAUDE.md` + `docs/` + `TASKS.md` | fest |
| D05 | Design System | »Täglich Brot · M3« (Stand 27.11.2026), Kopie unter `design/` | fest |
| D06 | Tagesziel | Tag ist geschafft, sobald die Lesezeit voll ist, egal wo im Kapitel | fest |
| D07 | Startpunkt | Frei wählbar (Buch + Kapitel), Standard 1. Mose 1, danach der Reihe nach. Nach Offenbarung 22 weiter bei 1. Mose 1 | fest |
| D08 | Serie | Ein Joker: ein verpasster Tag wird automatisch überbrückt, wenn in den 7 Tagen davor kein Joker genutzt wurde. Rekord wird gespeichert | fest |
| D09 | Ausschalten | Jederzeit, ohne Hürde, ohne Wartezeit | fest |
| D10 | Code-Lizenz | **MPL-2.0** (geändert am 28.11.2026, vorher GPL-3.0). Name, Logo und Design sind ausgenommen (`TRADEMARK.md`, `brand/LICENSE`). Gründe: App-Store-tauglich für iOS, später ein geschlossenes Premium-Modul möglich, kein CLA nötig. Jede Quelldatei trägt den MPL-Kopfkommentar (Exhibit A). Premium-Käufe bräuchten Google Play Billing → dann eigene Build-Variante `play`, die freie Variante `foss` bleibt ohne proprietäre Libraries (D16) | fest |
| D11 | Sprache | Nur Deutsch, alle Texte in `strings.xml` | fest |
| D12 | Absturzberichte | Nur Play Console Vitals, kein Crash-SDK | fest |
| D13 | Release | GitHub Actions + Fastlane, Tag → signiertes AAB in den internen Test-Track | fest |
| D14 | Mindest-Android | Android 8.0 (API 26). Target/Compile: aktuelles stabiles SDK, mindestens API 36 (Play-Pflicht seit 31.08.2026) | fest |
| D15 | Paket-ID | `dev.soltau.taeglichbrot` | fest |
| D16 | F-Droid | Später möglich halten: keine proprietären Libraries, reproduzierbarer Build, Fastlane-Metadaten im F-Droid-kompatiblen Format | fest |
| D17 | Play-Konto | Privates Konto, neu. Pflicht: geschlossener Test mit ≥ 12 Testern über 14 Tage vor Produktion | fest |
| D18 | Erinnerungen | Keine Benachrichtigungen | fest |
| D19 | Backup | Android Auto Backup + manueller Export/Import als JSON-Datei | fest |
| D20 | Datenschutz/Impressum | GitHub Pages aus dem Ordner `site/` im Repo | fest |
| D21 | Geräte | Handy, Hoch- und Querformat. Tablets ohne eigenes Layout | fest |
| D22 | App-Auswahl | Bekannte ablenkende Apps oben, aber **nicht** vorausgewählt | fest |
| D23 | Tests | Unit-Tests der Logik (vollständig) + Compose-UI-Tests der Kernabläufe | fest |
| D24 | Bibeltext | Luther 1912 (gemeinfrei), Quelle: OSIS-Datei `deu-luther1912.osis.xml` aus GitHub `seven1m/open-bibles` (geändert am 28.11.2026, vorher eBible.org USFM), eingecheckt unter `tools/bible-import/source/`, nur die 66 Bücher des Kanons. Eine moderne zweite Übersetzung (z. B. Open Translation Bible, CC BY-SA 4.0) ist frühestens für v1.1 vorgesehen, nach Klärung der Herkunft | fest |
| D25 | Schriften | Bricolage Grotesque, Newsreader, Roboto als Dateien in `res/font` (SIL OFL / Apache 2.0). Keine Downloadable Fonts (bräuchten Play Services und Netz) | fest |
| D26 | Sperr-Schalter | Zusätzlich zur Bedienungshilfe gibt es in den Einstellungen einen Schalter »Sperre«. Ergänzung zum Design System (M3 Switch im ListItem) | vorläufig |
| D27 | Mitternacht | Tageswechsel 00:00 Ortszeit des Handys. Eine laufende Lesesitzung zählt bis zu ihrem Ende für den Tag, an dem sie begonnen hat | fest |
| D28 | Lesezeit ändern | Gilt ab dem nächsten Tag | fest |
| D29 | Notfall-Pause | 5 Minuten alle Apps frei, einmal pro Kalendertag, zählt nicht als gelesen | fest |
| D30 | Rückkehr zur App | Wurde die Lese-Ansicht vom Sperrbildschirm geöffnet, zeigt der »Geschafft«-Banner zusätzlich »Weiter zu <App>« | vorläufig |
| D31 | Mitternacht bei offener App | Ist um 00:00 eine gesperrte App offen, erscheint der Sperrbildschirm sofort (≤ 5 s), nicht erst beim nächsten Öffnen (R14a) | fest |
| D32 | Uhr und Zeitzone | Vereinfacht: Es gilt immer das Datum des Handys; wegen Zeitänderungen wird nie ein Tag gelöscht; Zukunftstage zählen erst, wenn sie erreicht sind; Uhrverstellen wird nicht verhindert (R19–R22) | fest |
| D33 | Ein Filled-Button pro Screen | Bei »Sperre aus« ist der Button in der Fehler-Karte filled, »Jetzt lesen« auf der Startseite tonal | fest |
| D34 | Rangfolge Spec/Design | `design/` (neueste Fassung, Stand 27.11.2026) gilt für das Aussehen, `docs/` für Verhalten, Abläufe, Texte, Technik. Veraltete Konzept-Stellen in `design/` sind in `04-design-system.md` aufgelistet | fest |
| D35 | Split-Screen/Bild-in-Bild | Bekannte Grenze: Sperre nur über Fensterwechsel-Events, kein Fensterinhalt. Wird nicht versprochen | fest |
| D36 | Lesezeit am selben Tag | Solange heute nichts gelesen wurde, gilt eine geänderte Lesezeit sofort (R01a), sonst ab morgen | fest |
| D37 | Länder | Play-Vertrieb nur in DE, AT, CH | fest |
| D38 | Zielgruppe Play | 13 Jahre und älter (13–15, 16–17, 18+) | fest |
| D39 | Datumsformat | Wochentag mit Punkt: »Mo., 7.12.« | fest |
| D40 | Repo-URL | `https://github.com/medem100/taeglichbrot-bibel-app`. Wird in F07 unter »Quellcode (MPL-2.0)« angezeigt | fest |
| D41 | Werkzeuge des Bibel-Imports | `:tools:bible-import` nutzt `org.xerial:sqlite-jdbc` (Apache 2.0) zum Schreiben der SQLite-Datei und kotlinx.serialization zum Lesen des Room-Schemas. Beides nur im Tool, nicht in der App | vorläufig |
| D42 | Kurznamen der Bücher | Spalte `short_name`: übliche deutsche Abkürzungen (1Mo, 2Mo … Mt, Mk, Lk, Joh … Offb), Liste in `tools/bible-import/…/BookCatalog.kt` | vorläufig |
| D43 | Onboarding fortsetzen | Der zuletzt offene Schritt liegt als `onboarding_step` in `device_state` (nicht im Backup): nach einem Abbruch geht es dort weiter, auf einem neuen Gerät beginnt das Onboarding nur, wenn `onboarding_done` fehlt. Das Onboarding ist eine Route mit internem Schritt; Schritt 2 bindet die App-Auswahl als Slot aus `:app` ein, damit Features nicht voneinander abhängen | vorläufig |
| D44 | Eingeschränkte Einstellungen erkennen | Hinweis `restricted_settings` erscheint ab Android 13, wenn die App nicht aus dem Play Store installiert wurde (`getInstallSourceInfo`) und die Bedienungshilfe nach Rückkehr aus der Systemeinstellung noch aus ist | vorläufig |
| D45 | Erweiterter Schutz | Abfrage über `AdvancedProtectionManager` ab API 36 (dort eingeführt), Berechtigung `QUERY_ADVANCED_PROTECTION_MODE` im Manifest von `:core:data` | vorläufig |
| D46 | Datenschutz in der App | `:feature:settings` kopiert `site/datenschutz.md` beim Build nach `assets/legal/` (eine Quelle für App und GitHub Pages) und zeigt sie mit einem kleinen Markdown-Leser (Überschriften, Absätze, Aufzählungen) | vorläufig |
| D47 | Lizenzliste | AboutLibraries-Plugin in `:app`, Offline-Modus; eigene Einträge für Schriften (OFL), Material Symbols (Apache 2.0) und Luther 1912 (gemeinfrei) in `config/aboutlibraries/` | vorläufig |
| D48 | Splash-Animation | Statt `trimPathEnd` (das Zeichen besteht aus Flächen, nicht aus Strichen) erscheint der Ring über eine animierte Clip-Fläche von 0° bis 250°; Ring und Korn sind die unveränderten Pfade aus `brand/android/res`. Ruhezustand des Drawables = Endbild | vorläufig |
| D49 | Deaktivierte Buttons | Outlined, Text und Quiet zeigen deaktiviert den Text in `on-surface-variant` statt 38 % (Rand `outline-variant`), weil der Text dort eine Information trägt (»Notfall-Pause morgen wieder«) und der Accessibility Scanner ohne Befund bleiben muss (docs/07 geht vor `design/`). Filled/Tonal bleiben M3-Standard | vorläufig |
| D50 | Accessibility-Prüfung auf der JVM | `roborazzi-accessibility-check` (Apache 2.0, nur Tests) führt die ATF-Regeln des Accessibility Scanners auf jedem Screen-Screenshot aus; Warnungen lassen den Test scheitern | vorläufig |
| D51 | Benchmark-Setup | `:benchmark` als `com.android.test`-Modul mit Convention-Plugin `tb.android.test`, minSdk 28. Die vom Baseline-Profile-Plugin erzeugten Varianten `benchmarkRelease`/`nonMinifiedRelease` werden mit dem Debug-Schlüssel signiert (nur lokal). Benchmarks laufen nicht in `check` und nicht in CI, das Baseline Profile wird lokal auf einem Emulator (API 33+) erzeugt und eingecheckt | vorläufig |
| D52 | Ende-zu-Ende-Test der Sperre | Ein Durchlauf in `app/src/androidTest` mit UiAutomator (`FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES`, sonst schaltet UiAutomation unseren Service ab). Ohne Fake-Clock: Mitternacht und Pausenende bleiben Unit-Tests plus manueller Testplan. Latenz am Systemlog gemessen (START Testapp → START LockActivity), CI-Grenze 1,5 s, unter API 29 5,5 s (D55); die 300 ms aus F03 gelten für das Gerät | vorläufig |
| D53 | Lizenztexte | Die Lizenzliste enthält die vollen Texte: Apache 2.0 (apache.org) für alle Apache-Bibliotheken und Material Symbols, BSD-3-Clause (Protobuf), je Schrift die OFL-Datei mit Copyright aus `design-system/fonts/` (Roboto: Copyright der Roboto Project Authors). `LegalTest` prüft Vollständigkeit | vorläufig |
| D54 | Veröffentlichung der Rechtstexte | **Ersetzt durch D76 (30.11.2026, Repo öffentlich): Pages kommt aus diesem Repo.** Solange das Code-Repo privat ist (André entscheidet später über die Veröffentlichung des Quellcodes), erscheinen Projektseite, Impressum und Datenschutz über GitHub Pages des öffentlichen Repos `https://github.com/medem100/impressum` (Adresse `https://medem100.github.io/impressum/`, Datenschutz unter `…/impressum/datenschutz/`). `site/` bleibt die einzige Quelle (D20, D46); `pages.yml` (T62) spiegelt `site/` dorthin. Wird das Code-Repo öffentlich, kann Pages zurück ins Code-Repo ziehen | vorläufig |
| D55 | Sperr-Latenz auf Android 8/9 | Android 8/9 verzögern nach »Home« Activity-Starts aus dem Hintergrund um bis zu 5 s (App-Wechsel-Sperre); die LockActivity kommt dort erst danach (CI API 26: Median 4,5 s, API 34 unter 1 s). Ohne Overlay (`SYSTEM_ALERT_WINDOW` verboten) gibt es dafür keine einfache Lösung; denkbar wäre ein `TYPE_ACCESSIBILITY_OVERLAY` im Service. Bis André entscheidet: hinnehmen, der Ende-zu-Ende-Test erlaubt unter API 29 bis 5,5 s | vorläufig |
| D56 | Schnellerer Entwicklungsablauf | Lokal nur `./gradlew check`; instrumentierte Tests laufen nur in CI und dort nur im Pull Request (nicht noch einmal nach dem Merge auf `main`), Job-Timeout 30 min. Kleine zusammengehörige Aufgaben teilen sich einen PR | vorläufig |
| D76 | Öffentliches Repo | Das Code-Repo ist seit 30.11.2026 öffentlich (Historie geprüft, `docs/11-repo-oeffentlich.md`). GitHub Pages kommt aus `site/` dieses Repos (`https://medem100.github.io/taeglichbrot-bibel-app/`); ersetzt D54 | fest |
