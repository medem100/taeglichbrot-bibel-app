# 07 · Qualität, Datenschutz, Barrierefreiheit, Tests

## Definition of Done (für jede Aufgabe)

1. Akzeptanzkriterien der Feature-Spec erfüllt.
2. `./gradlew check` grün (Unit-Tests, Lint ohne Warnungen, Detekt, ktlint).
3. Betroffene UI-Tests grün (`connectedDebugAndroidTest` oder Robolectric).
4. Keine hartcodierten Strings/Farben, keine neuen Abhängigkeiten ohne Entscheidung.
5. Compose-Previews für neue Screens in Hell und Dunkel.

## Teststrategie (D23)

| Ebene | Werkzeug | Pflicht-Abdeckung |
| --- | --- | --- |
| Domain (`:core:domain`) | JUnit + Truth, Fake-`Clock` | Jede Regel R01–R26, Beispiele A–I, Randfälle Mitternacht, Zeitzonenwechsel, Sommer-/Winterzeit (29.03. und 25.10.2026 bzw. 28.03./31.10.2027) |
| Daten (`:core:data`, `:core:bible`) | Robolectric, In-Memory-Room, Test-DataStore | Repositories, Migrationen, Export/Import |
| Bibel-Import | JUnit | Parser-Fixtures, Validierung |
| ViewModels | Turbine, coroutines-test | Zustandsübergänge |
| UI | Compose UI Test | Onboarding-Durchlauf, Startseite alle Zustände, Lese-Timer pause/resume, Sperrbildschirm-Aktionen, Einstellungen |
| Sperre end-to-end | Instrumentiert (Emulator API 34 + API 26), UiAutomator, Test-App `:testapps:blocked` | F03/F08-Akzeptanzkriterien. Service im Test per `adb shell settings put secure enabled_accessibility_services …` aktivieren |
| Leistung | Macrobenchmark + Baseline Profile (`:benchmark`) | Kaltstart, Scrollen in Lese-Ansicht und App-Liste |

Ein Test `ManifestPermissionsTest` prüft das gemergte Release-Manifest (L11):
- **Sperrliste (nie):** `INTERNET`, `ACCESS_NETWORK_STATE`, `QUERY_ALL_PACKAGES`, `SYSTEM_ALERT_WINDOW`, `PACKAGE_USAGE_STATS`, `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`, `SCHEDULE_EXACT_ALARM`, `USE_EXACT_ALARM`, `POST_NOTIFICATIONS`, `BIND_DEVICE_ADMIN`, `READ_EXTERNAL_STORAGE`, `WRITE_EXTERNAL_STORAGE`.
- **Allowlist (`<uses-permission>`):** `RECEIVE_BOOT_COMPLETED`; `<applicationId>.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (fügt androidx.core selbst ein); `QUERY_ADVANCED_PROTECTION_MODE` nur falls nötig (F01). Jede weitere Berechtigung lässt den Test scheitern und braucht einen Eintrag in `01-entscheidungen.md`.
- `BIND_ACCESSIBILITY_SERVICE` steht als `android:permission` am Service, nicht als `<uses-permission>`. Der `ProfileInstallReceiver` (androidx.profileinstaller, geschützt mit `DUMP`) ist erlaubt.
- Zusätzlich: Service-XML hat `canRetrieveWindowContent="false"` und kein `isAccessibilityTool`.

## Manueller Testplan (vor jedem Release, `docs/testplan.md` anlegen und abhaken)

- Geräte: ein Pixel (aktuelles Android), ein Samsung (One UI), ein Xiaomi/Redmi (HyperOS), ein altes Gerät mit Android 8/9.
- Sperre mit Instagram, TikTok, YouTube; Split-Screen (nur prüfen, dass nichts abstürzt; Erkennung ist eine bekannte Grenze, D35); Neustart des Handys; Akku-Sparmodus; Mitternacht real abwarten (einmal pro Release).
- TalkBack-Durchlauf aller Screens; System-Schrift 200 %; Anzeigegröße groß; Querformat.
- Hell/Dunkel; »Animationen entfernen«.
- Backup/Restore mit `bmgr`; Export/Import.
- Screenshots für den Store (siehe `08-play-store.md`).

## Barrierefreiheit

- Kontrast nach Design System (WCAG AA, Tabelle in `design/README.md`).
- Tippflächen ≥ 48 × 48 dp.
- Alle Icons ohne Text haben `contentDescription`; dekorative Icons `null`.
- Überschriften mit `semantics { heading() }`.
- Fokus-Reihenfolge logisch; Sperrbildschirm setzt beim Öffnen den Fokus auf die Überschrift.
- Kein Inhalt nur über Farbe (Fehler-Karte immer mit Text und Button).
- Accessibility Scanner (Google) ohne Befund auf allen Screens.

## Datenschutz

- Keine Daten verlassen das Gerät (außer Androids eigenes Backup und vom Nutzer exportierte Dateien).
- Keine Protokollierung von App-Nutzung. `Log.*` nur im Debug-Build (Timber-artig über eigene `Logger`-Schnittstelle, im Release No-Op; keine Paketnamen loggen).
- Keine Werbe-ID, keine Gerätekennungen.
- ProGuard/R8 im Release aktiv (`minifyEnabled true`, `shrinkResources true`), Keep-Regeln für kotlinx.serialization und Room.

## Robustheit

- StrictMode im Debug-Build (Disk/Network auf Main-Thread → Absturz).
- Prozess-Tod: Alle Zustände überleben (`SavedStateHandle`, Persistenz alle 5 s).
- `LockStateHolder` wird beim Prozessstart aus DataStore/Room befüllt, bevor der Service die erste Entscheidung trifft; bis dahin **sperrt der Service nicht** (lieber einmal frei als fälschlich gesperrt).
- ANR-frei: keine Arbeit > 16 ms auf dem Main-Thread im Service.
