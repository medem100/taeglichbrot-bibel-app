# F05 · Lese-Ansicht (»Kapitel für Kapitel«)

Folie 6: »Du liest der Reihe nach durch die ganze Bibel. Wenn der Timer voll ist, ist der Tag geschafft.« – »Die ganze Bibel, offline« · »Timer läuft nur beim Lesen« · »Morgen geht's weiter«.

## Aufbau

- **TopAppBar:** Zurück-Pfeil, Titel `title-large` »Johannes 3«, rechts `TbReadingTimer` (Restzeit des Tagesziels, z. B. »3:12«; nach Erreichen `check_circle` + »Geschafft«). Kein weiterer Button. Beim Scrollen Wechsel auf `surfaceContainer`.
- **Kapitelkopf:** `verse-title` (Newsreader 500) »Johannes 3«, darunter `body-small` »Luther 1912«.
- **Text:** Ein Kapitel als `LazyColumn`, ein Item pro Vers. Versnummer klein vorangestellt (`label-small`, Farbe `primary`, hochgestellt wirkend durch `baselineShift`), Verstext `verse` (skaliert nach Schriftgröße), linksbündig, nie kursiv. Fließender Absatz: Verse werden als Folge gesetzt, nicht als einzelne Karten. Kein Zeilenabstand zwischen Versen außer der normalen Zeilenhöhe.
- **Kapitelende:** `TbChapterEnd` mit »Weiter zu Johannes 4« (R24). Beim letzten Kapitel der Bibel: »Weiter zu 1. Mose 1«.
- **Geschafft-Banner:** Sobald das Ziel erreicht ist, erscheint oben unter der TopAppBar `TbDoneBanner` »Geschafft! · Frei bis Mitternacht.« (Fade, `defaultEffects`). Bei Herkunft Sperrbildschirm mit Button »Weiter zu Instagram« (D30). Banner lässt sich wegtippen (`close`), kommt an diesem Tag nicht wieder.
- **Kapitelwahl:** Tipp auf den Titel in der TopAppBar öffnet ein Bottom-Sheet »Buch und Kapitel« (gleiche Komponente wie F07 »Leseposition«). Ein Wechsel setzt die Leseposition (R26).

## Timer

- Umsetzung nach R05–R06b in `ReadingSessionTracker` (`:feature:reader`, nutzt Domain-Funktionen). Start bei `ON_RESUME`, Stopp bei `ON_PAUSE`; zusätzlich Stopp bei `ACTION_SCREEN_OFF` (dynamisch registrierter Receiver während der Sitzung).
- Tick jede Sekunde für die Anzeige; Persistenz alle 5 s in `DayRecord.readSeconds` (Upsert, Transaktion).
- Bei Erreichen des Ziels: `completedAt` setzen, `LockStateHolder` aktualisieren → gesperrte Apps sofort frei. Leichte Haptik `HapticFeedbackType.Confirm` (API 30+), sonst keine.
- `TalkBack`: Der Timer ist eine `liveRegion = Polite`, meldet aber nur volle Minuten (»Noch 3 Minuten«) und »Geschafft«.

## Leseposition

- Öffnen der Ansicht scrollt zum gespeicherten Vers (R23), ohne Animation.
- Startseite zeigt »Weiter bei Johannes 3«; nach geschafftem Tag »Morgen weiter bei Johannes 3«.

## Leistung

- Kapitel aus der DB laden < 50 ms (Psalm 119 als längstes Kapitel: 176 Verse).
- Kein Ruckeln beim Scrollen (Baseline Profile für die Lese-Ansicht, siehe `07-qualitaet.md`).

## Akzeptanzkriterien

- [ ] R05: Timer läuft nur, solange die Ansicht sichtbar ist; App in den Hintergrund → Timer steht (UI-Test mit `ActivityScenario.moveToState`). → manuell, `docs/testplan.md`
- [x] R06: Sitzung über Mitternacht zählt zum Starttag (Unit-Test mit Fake-Clock). *(Nachweis: `ReadingRulesTest.R06_…`, `ReaderViewModelTest.R06_…`)*
- [x] Ziel 1 Minute: nach 60 s Lesen erscheint der Banner und gesperrte Apps sind frei. *(Nachweis: `ReaderViewModelTest.goalOfOneMinuteShowsBannerAndEmitsEventAfterSixtySeconds`)*
- [x] Kapitelende-Button wechselt korrekt, auch über Buchgrenzen (Maleachi 3 → Matthäus 1) und vom Ende zum Anfang (Offenbarung 22 → 1. Mose 1). *(Nachweis: `ChapterNavigationTest`, `ReaderViewModelTest.R24_R25_…`)*
- [x] Nach Neustart der App öffnet die Ansicht am zuletzt sichtbaren Vers (±1 Vers). *(Nachweis: `ReaderViewModelTest.R23_R26_…`, `ProgressRepositoryTest.R23_…`)*
- [ ] Alle vier Schriftgrößen ändern nur den Bibeltext; bei 200 % System-Schrift wird nichts abgeschnitten. → manuell, `docs/testplan.md`
- [x] Ganze Bibel ohne Netz lesbar (App hat keine INTERNET-Permission). *(Nachweis: `ManifestPermissionsTest`, Bibel als Asset (`BibleDatabaseTest`))*
