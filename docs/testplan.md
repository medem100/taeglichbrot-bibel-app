# Testplan

Manueller Testplan vor jedem Release (aus `docs/07-qualitaet.md`). Was automatisch läuft, steht unten unter »Automatisch«; was nur auf einem echten Gerät geprüft werden kann, unter »Manuell offen«. Vor einem Release eine Kopie dieser Checkliste im Release-PR abhaken.

## Vor jedem Release

### Geräte

- [ ] Pixel mit aktuellem Android
- [ ] Samsung (One UI)
- [ ] Xiaomi/Redmi (HyperOS)
- [ ] Altes Gerät mit Android 8 oder 9

### Sperre

- [ ] Instagram, TikTok und YouTube sperren: Sperrbildschirm erscheint, »Jetzt lesen« öffnet die Lese-Ansicht
- [ ] Lesezeit schaffen: alle Apps frei bis Mitternacht
- [ ] Notfall-Pause: 5 Minuten frei, danach Sperre ohne App-Wechsel; zweiter Versuch am selben Tag nicht möglich
- [ ] Split-Screen: nichts stürzt ab (Erkennung ist eine bekannte Grenze, D35)
- [ ] Handy neu starten: Sperre wirkt danach weiter
- [ ] Akku-Sparmodus an: Sperre wirkt weiter, sonst Hersteller-Hinweis auf der Startseite
- [ ] Mitternacht real abwarten (einmal pro Release): gesperrte App, die offen ist, zeigt innerhalb von 5 s den Sperrbildschirm (R14a)

### Barrierefreiheit und Darstellung

- [ ] TalkBack-Durchlauf aller Screens (Onboarding, Startseite, Lese-Ansicht, Sperrbildschirm, Einstellungen, App-Auswahl)
- [ ] Accessibility Scanner auf allen Screens ohne Befund
- [ ] System-Schrift 200 %, Anzeigegröße groß
- [ ] Querformat
- [ ] Hell und Dunkel; »Animationen entfernen« (Splash zeigt das Endbild)

### Daten

- [ ] Backup/Restore mit `adb shell bmgr backupnow <paket>` und `bmgr restore`
- [ ] Export → App-Daten löschen → Import: gleiche Serie, Position und Einstellungen

### Store

- [ ] Screenshots für den Store (`docs/08-play-store.md`)

## Automatisch

| Bereich | Wo |
| --- | --- |
| Regeln R01–R26, Mitternacht, Zeitzonen, Sommerzeit | `:core:domain` (JUnit) |
| Repositories, Migrationen, Export/Import-Regeln | `:core:data` (Robolectric) |
| Alle Screens als Screenshot, ATF-Regeln des Accessibility Scanners (D50) | Roborazzi in den Feature-Modulen |
| Onboarding-Durchlauf mit simuliertem Service | `OnboardingTest` |
| Berechtigungen im Release-Manifest, Service-XML | `ManifestPermissionsTest` |
| Lizenzliste vollständig, Datenschutz = `site/` | `LegalTest`, `SettingsTest` |
| Sperre Ende-zu-Ende auf API 26 und 34 | `LockEndToEndTest` (CI) |
| Kaltstart und Scrollen | `:benchmark` (lokal mit Gerät, nicht in CI) |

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
| F02 | Liste mit 150 Apps in < 500 ms, Scrollen ohne Frames > 32 ms | Auf einem Gerät mit vielen Apps »Gesperrte Apps« öffnen; Macrobenchmark für die Liste fehlt noch |
| F03 | Sperrbildschirm < 300 ms nach Öffnen der gesperrten App (Median) | Gerät: `adb logcat -s ActivityTaskManager` (START App → START LockActivity); CI prüft nur ≤ 1,5 s, unter API 29 ≤ 5,5 s (D55) |
| F03 | Tastatur und Dialog in einer nicht gesperrten App lösen keinen Sperrbildschirm aus | Testapp B (oder Notizen-App): ins Feld tippen, Tastatur offen; »Dialog zeigen« |
| F03 | Nach »Geschafft« öffnet die gesperrte App direkt | Gesperrte App öffnen, »Jetzt lesen«, Ziel 1 Minute lesen, Zurück-Link im Banner |
| F03 | Service aus → Startseite zeigt binnen 1 s die Fehler-Karte | Bedienungshilfe in Android ausschalten, zurück zur App |
| F04 | Alle drei Aktionen; Zurück wirkt wie »Zum Startbildschirm«; TalkBack-Reihenfolge; hell/dunkel abgenommen | Sperrbildschirm in beiden Modi, mit TalkBack durchwischen |
| F05 | R05: App in den Hintergrund → Timer steht | Lesen, Home drücken, nach 30 s zurück: Timer hat nicht weitergezählt (Unit-Tests R05 vorhanden, UI-Test mit `moveToState` fehlt) |
| F05 | Vier Schriftgrößen ändern nur den Bibeltext; 200 % System-Schrift schneidet nichts ab | Schriftgröße in den Einstellungen und in Android ändern |
| F07 | Leseposition ändern wirkt auf Startseite und Lese-Ansicht | Leseposition auf Psalm 23 setzen, Startseite und »Jetzt lesen« prüfen |
| F08 | Pausenende nach 5 min: Sperrbildschirm binnen 5 s ohne App-Wechsel | Pause starten, gesperrte App offen lassen (instrumentierter Test mit Fake-Clock fehlt) |
| F09 | Export → App-Daten löschen → Import ergibt dieselbe Serie, Position und Einstellungen | Instrumentierter Test fehlt noch (im Projekt gibt es noch keinen androidx-Test-Runner, siehe M4-Zusammenfassung). Auf dem Gerät: exportieren, App-Daten löschen, Onboarding durchlaufen, importieren |
| F09 | Auto Backup nach Gerätewechsel | `adb shell bmgr backupnow dev.soltau.taeglichbrot.debug`, App-Daten löschen, `adb shell bmgr restore …` |
| F10 | Icon in allen Masken (Kreis, Squircle, Quadrat) vollständig, Themed Icon ab Android 13 | Launcher-Form wechseln; »Designsymbole« einschalten |
| F10 | Splash: Ring füllt sich von 0° bis 250° um das stehende Korn; mit »Animationen entfernen« das Endbild | Kaltstart nach `adb shell am force-stop`, ggf. Bildschirmaufnahme |
| F10 | Kaltstart bis erster Frame < 800 ms (Macrobenchmark `StartupBenchmark`) | `./gradlew :benchmark:connectedBenchmarkReleaseAndroidTest` auf einem Mittelklasse-Gerät (D51) |
| Alle (T50) | Accessibility Scanner auf dem Gerät ohne Befund; TalkBack-Durchlauf; System-Schrift 200 %; Anzeigegröße groß | Auf der JVM prüfen die ATF-Regeln jeden Screen-Screenshot (D50); der Scanner-Durchlauf auf dem Gerät bleibt manuell |
| T51 | Kaltstart < 800 ms und flüssiges Scrollen auf einem Mittelklasse-Gerät | `./gradlew :benchmark:connectedBenchmarkReleaseAndroidTest` mit Gerät. Emulator (28.11.2026, API 37): Kaltstart Median 654 ms mit Baseline Profile, 726 ms ohne |
| T52 | Release-Build mit R8 | Erledigt auf dem Emulator mit `benchmarkRelease` (minifiziert, Debug-Schlüssel): Onboarding, Startseite, Lese-Ansicht, Einstellungen, Lizenzen, Datenschutz, Export, Import. Gefunden und behoben: leere Lizenzliste (Resource Shrinking), Bedienungshilfe wurde nicht als »an« erkannt |
| T53 | Sperre Ende-zu-Ende (F03/F08) | `LockEndToEndTest` läuft in CI auf API 26 und 34 (Test-Apps A/B). Lokal (Emulator API 37) grün; Systemlog START Testapp → START LockActivity: 28.11.2026 280–320 ms, 29.11.2026 Median 633 ms (CI-Grenze 1,5 s). Kriterium < 300 ms auf dem Gerät prüfen. API 26 in CI: Median 4,5 s wegen der App-Wechsel-Sperre von Android 8/9 nach »Home« (D55) – auf einem Android-8/9-Gerät prüfen, wie lange die gesperrte App sichtbar ist. Offen auf dem Gerät: Mitternacht (R14a), Pausenende nach 5 min, Tastatur/Dialog in Testapp B |
| F11 | Offene App wird spätestens 5 s nach Erreichen des Limits gesperrt | Lesezeit 1, Limit 15, lesen, 15 Minuten in gesperrten Apps bleiben (auch mit Wechsel zwischen zwei gesperrten Apps) |
| F11 | Lesen in Täglich Brot, Startbildschirm und ausgeschalteter Bildschirm zählen nicht | Restzeit auf der Startseite merken, je 2 Minuten warten, Restzeit ist gleich |
| F11 | »Nochmal lesen« gibt nach einer vollen Lesezeit wieder das ganze Limit, »Gesperrt bleiben« nicht | Beide Modi nach erreichtem Limit durchspielen; Notfall-Pause geht in beiden einmal |
| F11 | Mitternacht setzt Zeit und Runden zurück | Mit erreichtem Limit über 00:00 warten: Sperrbildschirm verlangt wieder die normale Lesezeit |
| F11 | Hinweis beim ersten Einschalten nach einem Update | Alte Version mit eingeschalteter Bedienungshilfe aktualisieren, Limit wählen: Hinweis erscheint; »Nicht jetzt« lässt das Limit aus |

## iOS · Manuell offen

Kriterien aus `docs/10-ios.md`, die ein echtes iPhone brauchen (Screen Time läuft im Simulator nicht). Prüfen über einen Development-Build oder TestFlight auf Andrés iPhone.

| Kriterium | Was prüfen | Stand |
| --- | --- | --- |
| RI01, RI06 | Gewählte App öffnen, solange heute nicht gelesen: Shield erscheint. Nach dem Lesen bis »Geschafft«: App öffnet sich frei. | offen |
| RI02, R14a | Um 00:00 mit gesperrter App im Vordergrund: Shield erscheint (Zeit bis zum Shield notieren). | offen |
| RI03, R13–R15 | Notfall-Pause im Shield und in der App: 5 Minuten frei, danach Shield wieder da; am selben Tag kein zweites Mal; Pause über Mitternacht. | offen |
| RI04, D70 | »Jetzt lesen« im Shield: genau eine Benachrichtigung, Tippen öffnet die Lese-Ansicht. Ohne Erlaubnis für Benachrichtigungen: Hinweis im Shield. | offen |
| RI05, D09 | Schalter »Sperre« aus: Shield sofort weg. Bildschirmzeit-Erlaubnis in den iOS-Einstellungen entziehen: Startseite zeigt »Bildschirmzeit ist nicht erlaubt.« | offen |
| RI07 | iPhone neu starten, App mehrere Tage nicht öffnen: Shield gilt trotzdem jeden Tag. | offen |
| Shield-Aussehen (I44) | Waldgrün, Gold, Bildmarke, Restzeit, Vers des Tages; Buttons lesbar. Screenshot für den Store (I61). | offen |
| D91, I71 | Lese-Ansicht: Text läuft beim Scrollen lesbar unter die Glasleiste; Titel und Timer bleiben lesbar, hell und dunkel. | offen |
| D91, I75 | »Transparenz reduzieren« und »Kontrast erhöhen« (Bedienungshilfen → Anzeige & Textgröße): Leisten und Kapitelwahl werden fest und gut lesbar. »Bewegung reduzieren«: keine störenden Übergänge. | offen |
| D91, I75 | Liquid Glass »Getönt« (Einstellungen → Anzeige & Helligkeit): Leisten, Timer, Zahnrad und × der Kapitelwahl lesbar. | offen |
| D92, I74 | Einstellungen: Lesezeit und Erscheinungsbild mehrmals umschalten. Keine zweite Zahl über oder unter der Auswahl, genau ein leichtes Ticken pro Auswahl. Schriftregler: ein Ticken pro Stufe, die Liste darunter bleibt stehen. | offen |
| D92, I74 | Startseite und Onboarding: Glas-Buttons unten lesbar, hell und dunkel; der Inhalt lässt sich ganz darüber hinaus scrollen. | offen |
| I50 | VoiceOver-Durchlauf (Onboarding, Startseite, Lesen, Einstellungen); größte Schrift (AX5): nichts abgeschnitten, Titel bleiben lesbar. Kontrast der Kapitelüberschrift in der Lese-Ansicht mit dem Accessibility Inspector prüfen (der Audit im Simulator meldet dort einen Kontrastfehler, vermutlich ein Messfehler an der Serifenschrift). | offen |
| I51 | Speicher der Erweiterungen (Monitor, Shield) im Rahmen; Kaltstart flüssig. | offen |
| F09 (D73) | Export auf dem iPhone, Import auf Android und umgekehrt: Tage und Serie kommen an, gesperrte Apps nicht. | offen |
