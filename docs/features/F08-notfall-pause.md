# F08 · Notfall-Pause

Folie 5: »5 Minuten frei, einmal am Tag. Danach sperrt die App von selbst wieder.«

## Verhalten

- Auslöser: Button »Notfall-Pause« auf dem Sperrbildschirm (F04). Kein anderer Einstiegspunkt.
- Vor dem Start ein Dialog (M3 `AlertDialog`, Fade): Titel »Notfall-Pause starten?«, Text »Alle Apps sind 5 Minuten frei. Das geht einmal am Tag.«, Buttons »Starten« (text, `primary`) / »Abbrechen« (quiet). Kein Schuldton.
- Start: `pause_until = now + 5 min`, `pause_used_on = heute` (R13). `LockStateHolder` aktualisieren, LockActivity schließen, die gesperrte App wird angezeigt (sie liegt darunter).
- Während der Pause zeigt die Startseite »Notfall-Pause · Noch 4 Minuten frei«. Keine Benachrichtigung.
- Ende: R14. Danach ist die Pause bis Mitternacht deaktiviert (»Notfall-Pause morgen wieder«).
- Die Pause verändert weder gelesene Zeit noch Serie.

## Akzeptanzkriterien

- [x] Unit-Tests R13–R15 (inkl. Pause über Mitternacht). *(Nachweis: `DayAndLockRulesTest.R13_…`, `R14_…`, `R15_…`)*
- [ ] Instrumentiert: Pause starten → gesperrte App 5 min frei (im Test über Fake-Clock auf 2 s verkürzbar) → danach Sperrbildschirm innerhalb von 5 s, auch ohne App-Wechsel. → manuell, `docs/testplan.md`
- [x] Zweiter Versuch am selben Tag ist nicht möglich. *(Nachweis: `DayAndLockRulesTest.R13_…`, `LockScreenTest.usedPauseIsDisabledUntilTomorrow`)*
