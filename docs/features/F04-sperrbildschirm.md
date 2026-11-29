# F04 · Sperrbildschirm

Folie 5: »Öffnest du eine gesperrte App, kommt erst das Wort. Freundlich, aber bestimmt.«

## Aufbau (`LockActivity`, eigener Task, Vollbild)

Von oben nach unten, Hintergrund `surface`, Seitenrand `space-6`:

1. Echtes Icon der gesperrten App (48 dp) + `label-medium` in `onSurfaceVariant`: »Instagram wartet« (App-Name dynamisch).
2. `space-12`
3. `display-small` (Bricolage 700): **»Dein Brot für heute wartet.«**
4. `TbVerseCard` (Standardkarte, `surfaceContainerLow`): Vers des Tages (siehe unten) + Stellenangabe.
5. `body-large` in `onSurfaceVariant`: »Noch 5 Minuten lesen, dann ist alles frei bis Mitternacht.« (Restminuten aufgerundet, Singular »Noch 1 Minute«). Wurde heute schon gelesen: »Heute schon 2 von 5 Minuten gelesen.«
6. Abstand flexibel (Buttons unten verankert)
7. filled medium, volle Breite, Icon `menu_book`: **»Jetzt lesen«** → öffnet Lese-Ansicht im Haupt-Task (Fade Through), Extra `from_lock = <package>`.
8. outlined, volle Breite, Icon `pause_circle`: **»Notfall-Pause«** → F08. Ist sie heute genutzt: deaktiviert mit Text »Notfall-Pause morgen wieder«.
9. quiet: **»Zum Startbildschirm«**, Icon `home` → Home-Intent (`ACTION_MAIN` + `CATEGORY_HOME`), Activity `finish()`.

Keine Gold-Fläche auf diesem Screen. Keine Animation außer Einblenden (`slowEffects`, Fade über die ganze Fläche).

## Zurück-Taste / Geste

Wie »Zum Startbildschirm« (Folie: »Auch mit der Zurück-Taste. Kein Druck.«). Predictive Back mit Standard-Animation.

## Vers des Tages

Aus einer festen Liste `core/bible/src/main/assets/bible/verses_of_the_day.txt` (Stellenangaben, z. B. `40:4:4`, mindestens 120 Einträge, ausgewählt aus bekannten ermutigenden Versen; Text immer aus der DB). Auswahl: `index = epochDay % list.size` – also derselbe Vers für alle am selben Tag, wechselt um Mitternacht. Liste beim Build validieren (jede Stelle existiert in der DB).

## Verhalten

- Ist der Tag während der Anzeige geschafft oder die Pause gestartet worden, schließt sich die Activity und gibt die App frei (Beobachtung von `LockState`).
- Wird die Lese-Ansicht vom Sperrbildschirm geöffnet und dort geschafft, zeigt der Banner »Weiter zu Instagram« (D30), der die gesperrte App per `getLaunchIntentForPackage` startet.
- Erscheint nicht in den »Letzten Apps« (`excludeFromRecents`).
- Bildschirm-Drehung: Zustand bleibt (ViewModel).
- Kein Ton, keine Vibration.

## Akzeptanzkriterien

- [ ] Alle drei Aktionen funktionieren; Zurück wirkt wie »Zum Startbildschirm«. → manuell, `docs/testplan.md`
- [x] Restzeit stimmt mit dem Timer überein (Test mit 2 Min 10 s gelesen bei Ziel 5 → »Noch 3 Minuten lesen«). *(Nachweis: `LockScreenTest.progressTextAfterTwoMinutesTenSeconds`)*
- [x] Notfall-Pause-Button ist nach Benutzung bis Mitternacht deaktiviert. *(Nachweis: `LockScreenTest.usedPauseIsDisabledUntilTomorrow`)*
- [ ] TalkBack-Reihenfolge: App-Hinweis, Überschrift, Vers, Restzeit, Buttons. → manuell, `docs/testplan.md`
- [ ] Screenshot-Vergleich hell/dunkel manuell abgenommen (siehe `07-qualitaet.md`). → manuell, `docs/testplan.md`
