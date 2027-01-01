# F03 · Sperre über die Bedienungshilfe

Folie 3 + 8: »Du tippst wie immer auf eine gesperrte App. Statt des Feeds wartet dein Brot für heute.« – »Ein Schritt in den Bedienungshilfen, die App führt dich hin.«

## Service-Konfiguration

`res/xml/blocker_accessibility_service.xml`:

```xml
<accessibility-service xmlns:android="http://schemas.android.com/apk/res/android"
    android:accessibilityEventTypes="typeWindowStateChanged"
    android:accessibilityFeedbackType="feedbackGeneric"
    android:accessibilityFlags="flagDefault"
    android:canRetrieveWindowContent="false"
    android:notificationTimeout="0"
    android:description="@string/a11y_service_description"
    android:summary="@string/a11y_service_summary"
    android:settingsActivity="dev.soltau.taeglichbrot.MainActivity" />
```

Nicht setzen: `isAccessibilityTool`, `canPerformGestures`, `flagRequestFilterKeyEvents`, `packageNames` (alle Pakete nötig).

`a11y_service_description`: »Erkennt, wenn du eine von dir gesperrte App öffnest, und zeigt dann zuerst den Sperrbildschirm. Täglich Brot liest keine Bildschirminhalte und sendet keine Daten.«

## Logik im Service

```
onAccessibilityEvent(e):
  if e.eventType != TYPE_WINDOW_STATE_CHANGED: return
  pkg = e.packageName ?: return
  if pkg == ownPackage || pkg in systemExclusions: return
  state = lockStateHolder.current(now)        // rollt bei neuem Datum selbst
  if pkg !in state.lockedPackages: return
  if isUnlocked(state, now): return            // R16–R18
  if lockActivityVisibleFor(pkg): return       // Entprellen
  startLockActivity(pkg)
```

- `startLockActivity`: `Intent(LockActivity)` mit `FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TOP | FLAG_ACTIVITY_NO_ANIMATION`, Extra `blocked_package`. Ein gebundener Accessibility Service darf Activities aus dem Hintergrund starten.
- **Welche Events zählen (L4):** Nur `TYPE_WINDOW_STATE_CHANGED` mit `packageName` ≠ null. Ignoriert werden, **ohne** das zuletzt gesehene Paket zu überschreiben: die aktive Tastatur (IME), `com.android.systemui`, das eigene Paket und Events, deren `className` kein Activity-Klassenname ist (z. B. `android.widget.FrameLayout`, `android.app.Dialog`, Toasts, Popups). Ob ein `className` eine Activity des Pakets ist, wird einmal pro (Paket, Klasse) über `PackageManager.getActivityInfo` geprüft und im Speicher gecacht (erster Aufruf im Hintergrund, bis dahin gilt das Event als Activity). Der Launcher (`CATEGORY_HOME`) setzt das zuletzt gesehene Paket auf »Home«, außer in den ersten 500 ms nach dem Öffnen einer App (Nachzügler, D98). `notificationTimeout` bleibt 0.
- Entprellen: Wurde die LockActivity für dasselbe Paket in den letzten 700 ms gestartet, nichts tun.
- Die Entscheidung läuft auf dem Main-Thread, ohne I/O (nur `StateFlow.value`). Ziel: Sperrbildschirm erscheint < 300 ms nach dem Öffnen der App.
- **Geplanter Zustandswechsel-Check (R14, R14a):** Der Service hält immer genau einen geplanten Check (`Handler.postDelayed`, nach jedem `LockState`-Wechsel neu berechnet) auf den nächsten Zeitpunkt, an dem eine gesperrte App von »frei« zu »gesperrt« wechseln kann: Ende der Notfall-Pause (`pauseUntil`) oder nächste Mitternacht (Ortszeit), je nachdem, was früher kommt. Bei Zeit- oder Zeitzonenwechsel wird neu geplant. Zum Zeitpunkt prüfen, welche App im Vordergrund ist (`rootInActiveWindow` ist nicht erlaubt → stattdessen das zuletzt gesehene `packageName` aus dem letzten Event merken, nur im Speicher) und ggf. sperren.
- Der Service speichert **nichts** über App-Nutzung. Das zuletzt gesehene Paket lebt nur im Speicher.

## Status »Sperre aktiv«

`AccessibilityStatus` (in `:core:data`) ermittelt, ob der Service eingeschaltet ist: `AccessibilityManager.getEnabledAccessibilityServiceList(FEEDBACK_ALL_MASK)` enthält unseren `ComponentName`. Aktualisiert über `AccessibilityManager.addAccessibilityStateChangeListener` und bei jedem `onResume` der App. Der Service meldet sich zusätzlich in `onServiceConnected`/`onUnbind` beim `LockStateHolder`.

| Zustand | Bedingung | Anzeige (StatusCard) |
| --- | --- | --- |
| Aktiv | Service an, Schalter an, ≥ 1 App | Startseite: gesperrt/frei; Einstellungen: »Sperre ist aktiv« |
| Bedienungshilfe aus | Service aus | Fehler-Karte »Sperre ist aus« · »Die Bedienungshilfe ist nicht eingeschaltet.« · Button »Einschalten« (→ Disclosure falls nötig → Systemeinstellung) |
| Ausgeschaltet | Schalter aus | Fehler-Karte »Sperre ist aus« · »Du hast die Sperre ausgeschaltet.« · Button »Einschalten« (setzt Schalter an) |
| Keine Apps | 0 Apps | Fehler-Karte »Sperre ist aus« · »Du hast noch keine Apps ausgewählt.« · Button »Apps auswählen« |

## Hersteller-Besonderheiten

- Einige Hersteller (Xiaomi, Huawei, Oppo, Samsung mit »Akku-Optimierung«) beenden Bedienungshilfen. Erkennt die App beim Start, dass der Service vorher aktiv war (`service_was_enabled`-Flag) und jetzt aus ist, zeigt die Startseite zusätzlich: »Android hat die Sperre beendet. Schalte sie wieder ein und nimm Täglich Brot von der Akku-Optimierung aus.« mit Button zu `ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS` (keine `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`-Permission).
- **Split-Screen / Bild-in-Bild (bekannte Grenze, D35):** Gesperrt wird, wenn eine gesperrte App ein `TYPE_WINDOW_STATE_CHANGED`-Event auslöst (Start, Fokus, neue Activity). Liegt sie bereits in einer geteilten Bildschirmhälfte oder als Bild-in-Bild-Fenster und bekommt kein neues Event, wird sie nicht erkannt. Das wird nicht über `canRetrieveWindowContent` oder `getWindows()` umgangen. Keine Tests darauf schreiben, die das Gegenteil fordern.

## Akzeptanzkriterien

- [ ] Instrumentierter Test mit zwei Test-Apps (`:testapps:blocked`): gesperrte App öffnen → LockActivity sichtbar in < 300 ms (Median über 10 Läufe auf Emulator). → manuell, `docs/testplan.md`
- [x] Nicht gesperrte App öffnen → kein Sperrbildschirm. *(Nachweis: `LockEndToEndTest` (CI, API 26 und 34))*
- [ ] In einer nicht gesperrten App die Tastatur öffnen, einen Dialog öffnen, die Benachrichtigungsleiste herunterziehen → kein Sperrbildschirm, und das zuletzt gesehene Paket bleibt die nicht gesperrte App (Testapp B zeigt Dialog/Tastatur). → Benachrichtigungsleiste automatisch (`LockEndToEndTest`), Tastatur und Dialog manuell, `docs/testplan.md`
- [ ] Nach »geschafft« → gesperrte App öffnet direkt. → manuell, `docs/testplan.md`
- [ ] Um 00:00 (Uhr im Test über `Clock` verstellt) → eine gesperrte App, die schon vor Mitternacht frei offen war, zeigt innerhalb von 5 s den Sperrbildschirm, ohne App-Wechsel (R14a). → manuell, `docs/testplan.md`
- [ ] Service aus → Startseite zeigt innerhalb von 1 s nach Rückkehr die Fehler-Karte. → manuell, `docs/testplan.md`
- [x] Lint-Check/Test: Service-XML enthält `canRetrieveWindowContent="false"` und kein `isAccessibilityTool`. *(Nachweis: `ManifestPermissionsTest.accessibilityServiceConfigsDoNotReadWindowContent`)*
- [x] Kein Speicherzugriff (Disk) im `onAccessibilityEvent` (StrictMode-Test im Debug-Build). *(Nachweis: StrictMode mit `penaltyDeath` im Debug-Build; `LockEndToEndTest` läuft auf dem Debug-Build)*
