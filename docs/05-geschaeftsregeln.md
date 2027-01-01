# 05 · Geschäftsregeln

Alle Regeln hier sind **reine Funktionen** in `:core:domain` (kein Android-Import). Eingaben sind Werte, die Zeit kommt über ein `Clock`-Interface. Jede Regel-ID braucht mindestens einen Unit-Test mit der ID im Testnamen, z. B. `R07_jokerBridgesSingleMissedDay`.

## Begriffe

| Begriff | Bedeutung |
| --- | --- |
| **Tag** | Kalendertag in der Zeitzone des Handys (`LocalDate`), 00:00:00 bis 23:59:59 |
| **Lesezeit (Ziel)** | 1, 5, 10 oder 25 Minuten. Standard 5 |
| **Gelesene Zeit** | Summe der Sekunden, die die Lese-Ansicht an diesem Tag im Vordergrund war |
| **Geschafft** | Gelesene Zeit ≥ Ziel des Tages |
| **Frei** | Gesperrte Apps öffnen ohne Sperrbildschirm |
| **Serie** | Anzahl geschaffter Tage am Stück, Joker-Tage überbrücken, zählen aber nicht mit |

## Tag und Ziel

- **R01** Das Ziel eines Tages wird beim ersten Zugriff auf diesen Tag aus der Einstellung festgeschrieben (`DayRecord.goalSeconds`). Ändert man die Lesezeit, gilt sie erst ab dem nächsten Tag (D28). Die Einstellungen zeigen dann unter dem Segmented Button: »Gilt ab morgen.«
- **R01a** Ausnahme (D36): Solange heute noch nichts gelesen wurde (`readSeconds == 0`) und der Tag nicht geschafft ist, gilt eine geänderte Lesezeit **sofort** (`goalSeconds` des heutigen `DayRecord` wird überschrieben). Das gilt im Onboarding und in den Einstellungen. Ab der ersten gelesenen Sekunde gilt R01. Tests: `R01a_goalChangeBeforeReadingAppliesToday`, `R01a_goalChangeAfterReadingAppliesTomorrow`.
- **R02** Ein Tag ist geschafft, sobald `readSeconds >= goalSeconds`. Der Zeitpunkt wird als `completedAt` gespeichert und danach nicht mehr verändert.
- **R03** Ist der Tag geschafft, ist die App bis zum Ende des Tages (23:59:59) frei. Um 00:00 ist der neue Tag ungeschafft und damit gesperrt.
- **R04** Am Tag der Einrichtung gilt die Sperre sofort, sobald sie eingeschaltet ist. Es gibt keine Schonfrist.

## Lese-Timer

- **R05** Der Timer zählt nur, solange die Lese-Ansicht im Vordergrund ist (`Lifecycle.State.RESUMED`) **und** der Bildschirm an ist. Verlässt man die Ansicht (Home, andere App, Bildschirm aus, Dialog einer anderen App), pausiert er sofort.
- **R06** Eine Lesesitzung beginnt bei `RESUMED` und endet bei `PAUSED`. Die Sekunden einer Sitzung zählen für den Tag, an dem die Sitzung begonnen hat (D27). Beispiel: Start 23:58, Ende 00:03 → 5 Minuten zählen für gestern. Ist der alte Tag dadurch geschafft, gilt »frei« trotzdem nicht für den neuen Tag.
- **R06a** Gemessen wird mit `SystemClock.elapsedRealtime()` (monoton), nicht mit der Wanduhr. Eine einzelne Sitzung zählt höchstens 60 Minuten (Schutz vor vergessenem Handy). Gespeichert wird alle 5 Sekunden und bei `PAUSED`, damit bei einem Absturz höchstens 5 Sekunden verloren gehen.
- **R06b** Weiterlesen nach »geschafft« ist erlaubt. Die Zeit wird weiter gezählt (für die Anzeige »Heute 12 Minuten gelesen«), ändert aber nichts mehr am Status.

## Serie und Joker

Die Serie wird **immer neu berechnet** aus der Liste der geschafften Tage. Es gibt keinen gespeicherten Zähler, der auseinanderlaufen kann. Der Rekord wird gespeichert (er darf nie sinken).

`computeStreak(completedDays: Set<LocalDate>, today: LocalDate): StreakState`

- **R07** Man geht vom letzten abgeschlossenen Tag rückwärts. Heute zählt mit, wenn geschafft. Ist heute noch nicht geschafft, bricht das die Serie nicht (heute ist noch nicht vorbei).
- **R08** Ein einzelner verpasster Tag wird durch einen **Joker** überbrückt, wenn in den 7 Tagen davor kein Joker benutzt wurde. Der Joker-Tag zählt nicht als gelesener Tag, unterbricht die Serie aber nicht.
- **R09** Zwei verpasste Tage hintereinander beenden die Serie immer (der Joker deckt nur einen Tag). In diesem Fall wird **kein** Joker verbraucht. Weil die Serie immer neu berechnet wird, gilt das auch rückwirkend: Ein gestern angezeigter Joker ist wieder frei, wenn heute auch verpasst wird (Fall I).
- **R10** Joker werden in zeitlicher Reihenfolge vergeben (vorwärts berechnet vom ersten geschafften Tag an), damit das Ergebnis eindeutig ist. Ein Joker wird nur vergeben, wenn vor dem verpassten Tag eine laufende Serie existiert (mindestens ein geschaffter Tag).
- **R11** `StreakState` enthält: `current: Int` (geschaffte Tage in der laufenden Serie), `jokerAvailable: Boolean`, `jokerAvailableAgainOn: LocalDate?`, `lastJokerDay: LocalDate?`. Der Joker ist wieder verfügbar am Tag `lastJokerDay + 8` (also nach 7 vollen Tagen dazwischen).
- **R12** Der Rekord ist `max(gespeicherter Rekord, current)`. Er wird nach jeder Berechnung gespeichert.

### Beispiele (als Tests umsetzen)

`G` = geschafft, `–` = nicht geschafft, `J` = vom Joker überbrückt. Letzte Spalte ist heute.

| Fall | Tage (alt → heute) | current | Joker verfügbar |
| --- | --- | --- | --- |
| A | G G G G | 4 | ja |
| B | G G G – (heute noch offen) | 3 | ja |
| C | G G – G | 3 (J in der Mitte) | nein, wieder ab J+8 |
| D | G – – G | 1 | ja |
| E | G – G G – G (erste Lücke = J) | 1 | nein (zweite Lücke liegt nur 3 Tage nach dem Joker) |
| F | G – G G G G G G G – G (Lücken 8 Tage auseinander) | 9 | nein (zweiter Joker gerade benutzt) |
| G | – – – (nie gelesen) | 0 | ja |
| H | G G – ○ (gestern verpasst, heute ○ = noch offen) | 2 (gestern = J) | nein |
| I | G G – ○, am Folgetag weiter ohne Lesen: G G – – ○ | 0 | ja (Lücke von 2 Tagen, kein Joker verbraucht) |

## Notfall-Pause

- **R13** Einmal pro Tag kann man für 5 Minuten (300 s, gemessen mit Wanduhr ab Start, `pauseUntil = now + 5 min`) alle Apps freigeben. Die Pause zählt nicht als gelesen und hat keinen Einfluss auf die Serie.
- **R14** Ist die Pause abgelaufen, gilt sofort wieder die Sperre. Ist gerade eine gesperrte App offen, erscheint der Sperrbildschirm beim nächsten Fensterwechsel-Event dieser App oder spätestens nach 5 s (der Service plant beim Pausenstart einen Check zum Ablaufzeitpunkt).
- **R14a** Dasselbe gilt um Mitternacht (D31): Ist um 00:00 eine gesperrte App offen und der neue Tag noch nicht geschafft, erscheint der Sperrbildschirm spätestens 5 s nach 00:00, auch ohne App-Wechsel. Eine laufende Lesesitzung zählt weiter für den alten Tag (R06), ändert daran aber nichts.
- **R15** Eine Pause, die vor Mitternacht beginnt, endet trotzdem nach 5 Minuten. Am neuen Tag ist wieder eine Pause verfügbar.

## Frei oder gesperrt?

`isUnlocked(state, now): Boolean` ist wahr, wenn **eines** gilt:

- **R16** Sperre ist ausgeschaltet (Schalter aus oder keine App ausgewählt) → alles frei.
- **R17** Heute ist geschafft und das Tageslimit ist aus oder nicht aufgebraucht (R28).
- **R18** Eine Notfall-Pause läuft (`now < pauseUntil`).

Sonst sind die ausgewählten Apps gesperrt.

## Tageslimit (F11, freiwillig)

- **R27** Das Limit ist standardmäßig aus. Ist es aus, gelten R01–R26 unverändert, und es wird keine App-Zeit gemessen.
- **R28** Ist es an, ist die App nach »geschafft« (R17) nur frei, solange `usedSeconds < allowedSeconds` gilt. `allowedSeconds = limitSeconds × (1 + extraRounds)`. Alle gewählten Apps teilen sich ein Limit.
- **R29** `usedSeconds` ist die Zeit, in der heute eine gewählte App im Vordergrund war, auch während der Notfall-Pause. Um 00:00 beginnen `usedSeconds`, `extraRounds` und `readMark` neu.
- **R30** Modus »Nochmal lesen«: Ist das Limit erreicht, wird `readMark = readSeconds` gesetzt. Sobald `readSeconds − readMark ≥ goalSeconds` gilt, steigt `extraRounds` um 1 und `readMark` wird gelöscht. Beliebig oft am Tag.
- **R31** Vorauslesen zählt nicht: Was vor dem Erreichen des Limits gelesen wurde, gibt keine weitere Runde. Pflicht-Test: Ziel 5, Limit 30, 10 Minuten am Stück gelesen → 30 Minuten frei; nach dem Limit 5 Minuten lesen → wieder 30 Minuten.
- **R32** Modus »Gesperrt bleiben«: Nach dem Limit bleibt bis 00:00 gesperrt. Notfall-Pause (R18) und ausgeschaltete Sperre (R16) geben weiterhin frei.
- **R33** Änderungen an Limit und Modus gelten sofort. Ist das Limit dadurch nicht mehr erreicht, wird `readMark` gelöscht. Serie, Joker und `completedAt` hängen nie vom Limit ab.

## Uhrzeit und Zeitzonen (vereinfacht, D32)

- **R19** Es gilt immer das aktuelle Datum des Handys: Systemuhr in der aktuellen Zeitzone (`AppClock`). Es gibt keinen gespeicherten »zuletzt gesehenen« Tag.
- **R20** Wegen einer Zeit- oder Zeitzonenänderung wird **nie** ein `DayRecord` gelöscht oder verändert. Einträge mit Datum > heute bleiben gespeichert, werden aber von `computeStreak` und `isUnlocked` ignoriert, bis ihr Datum erreicht ist. Bei `ACTION_TIME_CHANGED`, `ACTION_TIMEZONE_CHANGED` und `ACTION_DATE_CHANGED` wird nur `today` neu berechnet, `LockState` aktualisiert und der Zustandswechsel-Check (F03) neu geplant.
- **R21** Ein Zeitzonenwechsel (Reise) ist erlaubt. Es gilt immer die aktuelle Zeitzone. Ein Tag kann dadurch kürzer oder länger sein; das ist in Ordnung.
- **R22** Uhrverstellen wird bewusst **nicht** verhindert: Die Sperre lässt sich ohnehin jederzeit ausschalten (D09), wer die Uhr verstellt, betrügt nur die eigene Serie. Kein Hinweis, keine Warnung.
- Pflicht-Tests: `R20_timezoneTravelWestKeepsCompletedDay` (29.11. um 00:30 in Berlin geschafft, Ankunft in New York 28.11. 20:00 → heute = 28.11., der 29.11. bleibt gespeichert und zählt, sobald er erreicht ist; die Serie bricht nicht), `R21_timezoneTravelEast` (Tag wird kürzer, nichts geht verloren), `R20_clockForwardAndBackKeepsRecordsButIgnoresFuture`, `R19_unlockUsesCurrentDeviceDate`.

## Lesefortschritt

- **R23** Position = `(bookId, chapter, verse)`. Gespeichert wird der oberste sichtbare Vers beim Scrollen (gedrosselt, max. 1× pro Sekunde) und beim Verlassen der Ansicht.
- **R24** Am Ende eines Kapitels steht der Button »Weiter zu <Buch> <Kapitel+1>«. Erst damit wechselt die Position zum nächsten Kapitel, Vers 1. Kein automatischer Wechsel beim Scrollen.
- **R25** Nach dem letzten Kapitel eines Buches folgt Kapitel 1 des nächsten Buches. Nach Offenbarung 22 folgt 1. Mose 1 (D07). Ein Zähler `completedBibleRounds` wird dann um 1 erhöht (nur gespeichert, in v1 nicht angezeigt).
- **R26** Den Startpunkt kann man jederzeit in den Einstellungen ändern (»Leseposition«). Das hat keinen Einfluss auf Serie oder gelesene Zeit.
