# F06 · Startseite (»Jeden Tag ein Stück«)

Folie 7: »Die Startseite zeigt auf einen Blick, ob deine Apps warten und wie viele Tage du schon am Stück gelesen hast.« Vorlage: `design/components/HomeScreen.md`.

## Aufbau (von oben)

1. **TopAppBar:** »Täglich Brot« (Bricolage 600), rechts Icon-Button `settings` (contentDescription »Einstellungen«).
2. **StatusCard** (`TbStatusCard`):
   - Gesperrt: `lock`, »4 Apps warten« (Anzahl gesperrter Apps, Plural »1 App wartet«), Text »Noch 5 Minuten lesen«.
   - Frei: Gold (`--free`), `lock_open`, »Frei bis Mitternacht«, Text »Heute 5 Minuten gelesen« (tatsächliche Minuten, abgerundet).
   - Notfall-Pause läuft: `pause_circle`, »Notfall-Pause«, Text »Noch 4 Minuten frei« (live).
   - Sperre aus: Fehler-Varianten aus F03.
3. **Serie** (`TbStreak`): »8« + »Tage am Stück gelesen«. Bei 1: »Tag am Stück gelesen«. Bei 0: »0« + »Lies heute und starte deine Serie.« Darunter in `label-medium`:
   - Joker verfügbar: »Joker bereit: Ein verpasster Tag unterbricht die Serie nicht.«
   - Joker benutzt: »Joker genutzt · wieder bereit ab Mo., 7.12.«
   - Rekord, wenn größer als aktuelle Serie: »Rekord: 21 Tage«
4. **Weiterlesen-Karte** (`TbVerseCard` Standard): Eyebrow »Weiter bei« / »Morgen weiter bei«, Titel `verse-title` »Johannes 3«, Text: erster Vers der aktuellen Position (vollständig), Stellenangabe.
5. **Button** (volle Breite, Icon `menu_book`): »Jetzt lesen«
   - Gesperrt: **filled**.
   - Sperre aus (eine der drei Fehler-Varianten): **tonal**, weil der Filled-Button »Einschalten« bzw. »Apps auswählen« in der Fehler-Karte die Hauptaktion ist (ein Filled-Button pro Screen).
   - Frei und Notfall-Pause: text-Button »Weiterlesen« (kein Filled-Button, Gold ist schon die Status-Karte).

Hinweise (über der StatusCard, nur wenn zutreffend): Hersteller hat Service beendet (F03, `oem_killed`) bzw. erweiterter Schutz hat die Sperre entzogen (F01, `advanced_protection_revoked`).

## Verhalten

- Alle Werte live über `StateFlow` (Timer läuft hier nicht; Statuswechsel um Mitternacht sichtbar, wenn die Startseite offen ist).
- Wechsel gesperrt → frei: Inhalt blendet mit `defaultEffects` über; keine Bewegung, kein Konfetti.
- Pull-to-refresh gibt es nicht.

## Akzeptanzkriterien

- [x] Alle Zustände (gesperrt, frei, Pause, 3× Sperre aus) als Compose-Previews und UI-Tests mit festen `UiState`s. *(Nachweis: `HomeScreenTest`, `HomeStateMapperTest`)*
- [x] Höchstens eine Gold-Fläche (Test: im freien Zustand kein Filled-Button). *(Nachweis: `HomeStateMapperTest.atMostOneFilledButtonInEveryState`)*
- [x] In jedem Zustand höchstens ein Filled-Button (Test über alle `UiState`s; bei »Sperre aus« ist »Jetzt lesen« tonal). *(Nachweis: `HomeStateMapperTest.atMostOneFilledButtonInEveryState`)*
- [x] Serie und Joker-Text entsprechen `computeStreak` für die Beispiele A–I aus `05-geschaeftsregeln.md`. *(Nachweis: `StreakRulesTest` (Beispiele A–I))*
- [x] Pluralformen über `plurals` in `strings.xml`. *(Nachweis: `plurals` in `strings.xml`, `LockScreenTest.oneMinuteLeftUsesSingular`)*
