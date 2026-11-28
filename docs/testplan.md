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
