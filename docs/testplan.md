# Testplan

Was automatisch geprüft wird, steht in `docs/07-qualitaet.md`. Hier stehen die Kriterien, die ein echtes Gerät brauchen (CLAUDE.md, »Prüfen, was du nicht selbst prüfen kannst«).

## Manuell offen

| Feature | Kriterium | Wie prüfen |
| --- | --- | --- |
| F01 | Nach Aktivierung in der Systemeinstellung erkennt Schritt 5 den Service innerhalb von 1 s | Onboarding bis Schritt 5, »Zustimmen«, Bedienungshilfe einschalten, zurück: »Alles bereit.« erscheint sofort |
| F01 | Alle Schritte im Querformat und mit TalkBack (Reihenfolge Titel, Inhalt, Button) | Gerät drehen; TalkBack an und jeden Schritt durchwischen |
| F01 | Eingeschränkte Einstellungen (Android 13+, APK nicht aus dem Play Store) | Debug-APK aus CI installieren, Bedienungshilfe versuchen, zurück: Hinweis mit »App-Info öffnen« |
| F01 | Erweiterter Schutz (Android 16+) | Erweiterten Schutz einschalten: Schritt 5 und Startseite zeigen die Meldung statt des Hinweises |
| F01 | Abbruch und Fortsetzen | App im Schritt 4 schließen und neu starten: es geht bei Schritt 4 weiter |
| F04 | »Jetzt lesen« vom Sperrbildschirm öffnet die Lese-Ansicht (nicht den Debug-Katalog) | Gesperrte Testapp öffnen, »Jetzt lesen« |
| F07 | Erscheinungsbild »System« folgt dem Systemwechsel live; Schriftgröße wirkt in der Lese-Ansicht | Einstellung »System«, Dunkelmodus in Android umschalten; Schriftgröße ändern und Kapitel öffnen |
| F07 | Alle Einträge ≥ 56 dp, ganze Zeile antippbar, TalkBack liest Titel + Wert | TalkBack durch die Einstellungen; Accessibility Scanner |
| F07 | »Im Browser öffnen« und »Link kopieren« beim Quellcode | Beides antippen; Link einfügen |
| F09 | Export → App-Daten löschen → Import ergibt dieselbe Serie, Position und Einstellungen | Instrumentierter Test fehlt noch (im Projekt gibt es noch keinen androidx-Test-Runner, siehe M4-Zusammenfassung). Auf dem Gerät: exportieren, App-Daten löschen, Onboarding durchlaufen, importieren |
| F09 | Auto Backup nach Gerätewechsel | `adb shell bmgr backupnow dev.soltau.taeglichbrot.debug`, App-Daten löschen, `adb shell bmgr restore …` |
| F10 | Icon in allen Masken (Kreis, Squircle, Quadrat) vollständig, Themed Icon ab Android 13 | Launcher-Form wechseln; »Designsymbole« einschalten |
| F10 | Splash: Ring füllt sich von 0° bis 250° um das stehende Korn; mit »Animationen entfernen« das Endbild | Kaltstart nach `adb shell am force-stop`, ggf. Bildschirmaufnahme |
| F10 | Kaltstart bis erster Frame < 800 ms (Macrobenchmark `StartupBenchmark`) | Kommt mit T51 |
| Alle (T50) | Accessibility Scanner auf dem Gerät ohne Befund; TalkBack-Durchlauf; System-Schrift 200 %; Anzeigegröße groß | Auf der JVM prüfen die ATF-Regeln jeden Screen-Screenshot (D50); der Scanner-Durchlauf auf dem Gerät bleibt manuell |
| T51 | Kaltstart < 800 ms und flüssiges Scrollen auf einem Mittelklasse-Gerät | `./gradlew :benchmark:connectedBenchmarkReleaseAndroidTest` mit Gerät. Emulator (28.11.2026, API 37): Kaltstart Median 654 ms mit Baseline Profile, 726 ms ohne |
| T52 | Release-Build mit R8 | Erledigt auf dem Emulator mit `benchmarkRelease` (minifiziert, Debug-Schlüssel): Onboarding, Startseite, Lese-Ansicht, Einstellungen, Lizenzen, Datenschutz, Export, Import. Gefunden und behoben: leere Lizenzliste (Resource Shrinking), Bedienungshilfe wurde nicht als »an« erkannt |
| T53 | Sperre Ende-zu-Ende (F03/F08) | `LockEndToEndTest` läuft in CI auf API 26 und 34 (Test-Apps A/B). Lokal (Emulator API 37) grün; Systemlog START Testapp → START LockActivity: 28.11.2026 280–320 ms, 29.11.2026 Median 633 ms (CI-Grenze 1,5 s). Kriterium < 300 ms auf dem Gerät prüfen. API 26 in CI: Median 4,5 s wegen der App-Wechsel-Sperre von Android 8/9 nach »Home« (D55) – auf einem Android-8/9-Gerät prüfen, wie lange die gesperrte App sichtbar ist. Offen auf dem Gerät: Mitternacht (R14a), Pausenende nach 5 min, Tastatur/Dialog in Testapp B |
