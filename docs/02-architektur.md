# 02 · Architektur

## Stack

| Bereich | Wahl | Hinweis |
| --- | --- | --- |
| Sprache | Kotlin (aktuelle stabile 2.x) | `explicitApi()` in `:core:*` |
| UI | Jetpack Compose, Material 3 (Compose BOM, aktuelle stabile) | `MaterialTheme(motionScheme = MotionScheme.standard())`, falls in der verwendeten M3-Version verfügbar; sonst `spring()`-Werte aus `design/motion.md` |
| Navigation | Navigation Compose mit typsicheren Routen (`@Serializable`) | |
| DI | Hilt (Dagger) | FOSS, F-Droid-tauglich |
| Asynchron | Kotlin Coroutines + Flow | |
| Persistenz Nutzerdaten | Room (`app.db`) + DataStore Preferences (`settings`) | |
| Bibeltext | Vorgefertigte, schreibgeschützte SQLite-Datei `assets/bible/luther1912.db`, über Room `createFromAsset` | ~5 MB |
| Serialisierung | kotlinx.serialization (Export/Import, Routen) | |
| Splash | `androidx.core:core-splashscreen` | |
| Tests | JUnit 4, kotlinx-coroutines-test, Turbine, Truth, Robolectric (für Room/DataStore auf JVM), Compose UI Test | |
| Statische Analyse | Android Lint (warnings as errors), Detekt, ktlint (über Gradle-Plugin), Spotless nur für den MPL-Lizenzkopf (`licenseHeader`) | |
| Screenshot-Tests | Roborazzi (läuft auf der JVM über Robolectric, kein Emulator nötig) | Previews hell/dunkel/200 %, Store-Screenshots, Icon-Masken |
| Zeit | `kotlinx-datetime` (≥ 0.7) für `LocalDate`, `TimeZone`; `kotlin.time.Instant` und `kotlin.time.Clock` für Zeitpunkte | Falls in der Kotlin-Version noch `@ExperimentalTime`: Opt-in nur in `:core:model`/`:core:domain`. Eigene Schnittstelle `AppClock { now(): Instant; timeZone(): TimeZone }` und `ElapsedTimeSource { elapsedRealtimeMs(): Long }` für Tests |
| Lizenzen-Screen | `com.mikepenz.aboutlibraries` (Gradle-Plugin + Compose-UI) | erzeugt die Liste beim Build, offline |
| Build | Gradle Kotlin DSL, Version Catalog `gradle/libs.versions.toml`, Convention Plugins in `build-logic/` | |

**SDK:** `minSdk = 26`, `targetSdk = compileSdk = 36` (oder höher, falls ein neueres stabiles SDK vorliegt). Java 17 Toolchain.

Experimentelle APIs (`@OptIn`, z. B. `ExperimentalMaterial3ExpressiveApi` für `ButtonDefaults.MediumContainerHeight` oder `MotionScheme`) sind erlaubt, wenn die Library-Version stabil ist, aber **nur in `:core:designsystem`** gekapselt. Features sehen nur die Tb-Komponenten.

Versionen: Nimm jeweils die aktuelle **stabile** Version (keine alpha/beta/rc), trag sie in den Version Catalog ein und prüf, dass alles mit dem gewählten AGP/Kotlin zusammen baut. Nicht erlaubt: Google Play Services, Firebase, jede Analytics- oder Crash-Bibliothek, Netzwerk-Bibliotheken.

## Module

```
:app                     Application, MainActivity, NavHost, Hilt-Setup, Manifest
:core:model              Datenklassen (pure Kotlin): BookId, ChapterRef, Settings, DayRecord …
:core:domain             Geschäftsregeln (pure Kotlin, KEIN Android): Streak, Unlock, Timer, Tageswechsel
:core:data               Repositories, Room (app.db), DataStore, Export/Import, Backup-Regeln
:core:bible              Bibel-Datenbank (Room, createFromAsset), BibleRepository
:core:designsystem       Theme (Color.kt, Type.kt, Shape.kt, Motion.kt, Theme.kt), Komponenten, Icons, Fonts
:feature:onboarding      F01 (inkl. F02-Auswahl wiederverwendet)
:feature:apps            F02 App-Auswahl (auch aus Einstellungen erreichbar)
:feature:lock            F03 Accessibility Service + F04 Sperrbildschirm-Activity + F08
:feature:reader          F05 Lese-Ansicht + Timer
:feature:home            F06 Startseite
:feature:settings        F07 Einstellungen, F09 Export/Import, Lizenzen
:tools:bible-import      JVM-Kommandozeilen-Tool: Quelltext → luther1912.db (nicht Teil der App)
:testapps:blocked        Zwei Mini-Apps (»Testapp A«, »Testapp B«, eigene neutrale Icons) für die End-to-End-Tests der Sperre und für Store-Screenshots (nie im Release)
:benchmark               Macrobenchmarks (Startup, Scrollen) und Baseline-Profile-Generator (`androidx.baselineprofile`)
```

Abhängigkeitsrichtung: `feature → core:data/core:bible → core:domain → core:model`. Features hängen nie voneinander ab; Navigation läuft über Routen im `:app`-Modul. `:core:designsystem` hängt nur von Compose ab.

`:core:domain` und `:core:model` sind reine Kotlin/JVM-Module (`kotlin("jvm")`), damit sie für iOS später ohne Umbau auf Kotlin Multiplatform umgestellt werden können.

## Schichten

- **UI**: Compose-Screens bekommen einen `UiState` (immutable data class) und Lambdas. Kein Repository-Zugriff in Composables.
- **ViewModel** pro Screen (`@HiltViewModel`), stellt `StateFlow<UiState>` bereit, `SharingStarted.WhileSubscribed(5_000)`.
- **Repository** kapselt Room/DataStore und gibt `Flow`s heraus.
- **Domain** enthält nur Funktionen und Werttypen, keine Coroutines-Scopes, keine Zeitquelle außer injiziertem `Clock`/`TimeSource`.

## Zentrale Laufzeit-Komponenten

### `LockStateHolder` (Singleton in `:core:data`)

Hält einen `StateFlow<LockState>` im Speicher, damit der Accessibility Service ohne Datenbankzugriff in < 5 ms entscheiden kann.

```kotlin
data class LockState(
    val enabled: Boolean,              // Schalter + mind. eine App
    val lockedPackages: Set<String>,
    val today: LocalDate,
    val todayCompleted: Boolean,
    val pauseUntil: Instant?,          // Notfall-Pause
    val pauseUsedToday: Boolean,
    val remainingSeconds: Int,         // für »Noch 3 Minuten lesen«
)
```

Wird aktualisiert bei: Änderung der Einstellungen, Timer-Fortschritt, Tageswechsel, Pause Start/Ende, Zeitänderung.

### Tageswechsel

`DayRolloverScheduler` plant per `AlarmManager.setWindow` (kein Exact-Alarm-Permission nötig) einen Broadcast kurz nach 00:00 und reagiert auf `ACTION_TIME_CHANGED`, `ACTION_TIMEZONE_CHANGED`, `ACTION_DATE_CHANGED`, `ACTION_BOOT_COMPLETED` (über Manifest-Receiver, nur diese erlaubten impliziten Broadcasts). Zusätzlich prüft der Accessibility Service bei jedem Event `LocalDate.now() != lockState.today` und stößt den Wechsel selbst an. Damit ist die Sperre um Mitternacht auch ohne Alarm korrekt.

### Accessibility Service (`BlockerAccessibilityService` in `:feature:lock`)

Siehe `features/F03-sperre.md`. Er liest nur `event.packageName` bei `TYPE_WINDOW_STATE_CHANGED` und startet bei Bedarf `LockActivity`.

## Persistenz-Überblick

Details in `03-datenmodell.md`.

| Daten | Ort | Im Backup |
| --- | --- | --- |
| Einstellungen (Lesezeit, Schrift, Theme, Sperre an/aus, Onboarding fertig) | DataStore `settings` | ja |
| Gesperrte Apps (Paketnamen) | DataStore `settings` | ja |
| Tage (`DayRecord`), Leseposition, Rekord, Runden | Room `app.db` | ja |
| Bibeltext | Asset `luther1912.db` (Kopie in `databases/`) | nein |

## Manifest-Vorgaben

- Keine `INTERNET`-Permission (Test in CI prüft das gemergte Manifest).
- `RECEIVE_BOOT_COMPLETED` (Tageswechsel nach Neustart).
- `<queries>` mit `<intent><action MAIN/><category LAUNCHER/></intent>` für die App-Liste (kein `QUERY_ALL_PACKAGES`).
- Accessibility Service mit `BIND_ACCESSIBILITY_SERVICE`, `exported="true"` (Pflicht), Config-XML siehe F03.
- `LockActivity`: `launchMode="singleInstance"`, `excludeFromRecents="true"`, `taskAffinity=".lock"`, `noHistory="false"`, Theme ohne Start-Animation.
- `android:allowBackup="true"`, `android:dataExtractionRules` (API 31+), `android:fullBackupContent` (API 26–30).
- `android:localeConfig` nur mit `de`.
- `android:enableOnBackInvokedCallback="true"` (Predictive Back).

## iOS-Fähigkeit (Vorbereitung)

- Alles, was Regeln sind, liegt in `:core:domain` ohne Android-Typen. Datum und Zeit dort und in `:core:model` mit **`kotlinx-datetime`** (nicht `java.time`), damit das Modul später ohne Umbau nach KMP `commonMain` wandern kann.
- Die Bibel-Datenbank ist eine normale SQLite-Datei und kann von iOS unverändert genutzt werden.
- Texte liegen zusätzlich als Tabelle in `docs/06-texte.md` (Quelle für iOS-`Localizable.strings`).
