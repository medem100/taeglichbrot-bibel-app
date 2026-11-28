# 04 · Design System in Compose

Quelle: »Täglich Brot · M3« (Stand 27.11.2026). Der vollständige Leitfaden liegt in `design/README.md`, die Tokens in `design/tokens.json`, die Bewegungsregeln in `design/motion.md`, die Komponenten-Leitfäden in `design/components/`. **Rangfolge (D34):** `design/` ist verbindlich für das **Aussehen**: Farben, Schriften, Typo-Stufen, Formen, Abstände, Elevation, Bewegung und Komponenten-Optik. Für **Verhalten, Abläufe, Screens, Texte und Technik** gilt `docs/`. Bei Widerspruch in diesen Punkten gilt immer `docs/`.

Folgende Teile von `design/` stammen aus dem ersten Konzept und gelten **nicht** für die App v1.0 (`design/` selbst wird nicht verändert, es ist die Kopie des Design Systems):

| Stelle in `design/` | Gilt stattdessen |
| --- | --- |
| README »Grundsätze«: »Weiter zu Instagram ist immer sichtbar« | Sperrbildschirm F04: »Zum Startbildschirm« ist immer sichtbar, »Weiter zu <App>« erst nach geschafftem Ziel (D30) |
| README »Der Pausen-Screen«, Atem-Ring, Komponenten BreathRing/PauseScreen, Atem-Regeln in `motion.md` | Sperrbildschirm F04 und Lese-Ansicht F05; kein Atem-Ring in v1.0 |
| README »Nutzung in Android«: Schriften als Downloadable Fonts | D25: Schriften als Dateien in `res/font` |
| README »Icons«: `timer` auch für Notfall-Pause | `pause_circle` (Icon-Liste unten) |
| `components/ListItem.md`: Gruppen »Sperre, Lesen, Über die App« | F07: Sperre, Lesen, **Daten**, Über die App |
| `components/Button.md`: Beispiele »Merken«, »Teilen«, »Später erinnern«, Extended FAB | Gibt es in v1.0 nicht |
| `components/VerseCard.md`: `--today` auf der Startseite, Merken/Teilen | Startseite nutzt die Standardkarte (F06); kein Merken/Teilen |
| `tokens.json`: Rollen `background`/`on-background` fehlen | `background = surface`, `onBackground = onSurface` (in `Color.kt` setzen, im `ColorContrastTest` prüfen) |

Diese Datei sagt, wie das in Code übersetzt wird und was für die App noch ergänzt wird.

## Theme-Dateien in `:core:designsystem`

| Datei | Inhalt |
| --- | --- |
| `Color.kt` | `LightColors` und `DarkColors` als `lightColorScheme(...)`/`darkColorScheme(...)` mit **allen** Rollen aus `design/tokens.json` (`color.tokens`), Mapping `kebab-case` → `camelCase` (`surface-container-high` → `surfaceContainerHigh`). Dazu `BrandColors(gold = #F2B705, forest = #12372A)` als `CompositionLocal` |
| `Type.kt` | `Typography(...)` mit den Stufen `display-*`, `headline-*` (Bricolage Grotesque), `title-*`, `body-*`, `label-*` (Roboto). Werte exakt aus `tokens.json` (px → sp). Dazu `VerseTypography(hero, title, verse)` (Newsreader) als `CompositionLocal` |
| `Shape.kt` | `Shapes(extraSmall=4, small=8, medium=12, large=16, extraLarge=28)` dp |
| `Spacing.kt` | `Spacing(space1=4, space2=8, space3=12, space4=16, space6=24, space8=32, space12=48)` dp als `CompositionLocal` |
| `Motion.kt` | Federn aus `design/motion.md` (`fastSpatial` 0.9/1400 … `slowEffects` 1/800) als `SpringSpec`-Fabriken; wenn `MotionScheme.standard()` verfügbar, dieses verwenden |
| `Theme.kt` | `TaeglichBrotTheme(themeMode, fontStep, content)`: wählt Hell/Dunkel (System folgen oder fest), **`dynamicColor` gibt es nicht**, setzt Status-/Navigationsleiste edge-to-edge |
| `Fonts.kt` | `FontFamily`s aus `res/font` |
| `Icons.kt` | `object TbIcons` mit `@DrawableRes`-Referenzen auf die Vektoren |

Eine Kontrolltabelle (`ColorContrastTest`) prüft in einem Unit-Test die Paare aus `design/README.md` → »Lesbarkeit« gegen WCAG-Werte (≥ 4,5:1 Text, ≥ 3:1 Rahmen).

## Schriften

Als Dateien in `core/designsystem/src/main/res/font/` (Lizenzen in `assets/licenses/` und im Lizenzen-Screen):

- **Bricolage Grotesque** 600 und 700 (SIL OFL 1.1)
- **Newsreader** 400 und 500 (SIL OFL 1.1), optische Größe »Text«
- **Roboto** 400 und 500 (SIL OFL 1.1 / Apache 2.0, je nach Bezugsquelle; Lizenz der tatsächlich genutzten Datei mitliefern)

Bezugsquelle: das Repository `github.com/google/fonts`, Ordner `ofl/bricolagegrotesque/`, `ofl/newsreader/`, `ofl/roboto/` (jeweils mit `OFL.txt`). Dort liegen Variable Fonts. Verwendet werden diese Dateien unverändert mit festen Achsen über `FontVariation.Settings` (`wght`, bei Newsreader `opsz` = Text-Größe), unterstützt ab API 26. Kein Subsetting, kein Nachbauen. Ist GitHub aus der Umgebung nicht erreichbar: André bitten, die Dateien abzulegen.

## Schriftgröße (vier Stufen, Folie 9)

`font_step` skaliert **die Bibeltext-Stile** (`verse`, `verse-title`) und den Fließtext in der Lese-Ansicht. Die Bedienoberfläche folgt nur der System-Schriftgröße.

| Stufe | Name (Screenreader) | `verse` Größe/Zeilenhöhe |
| --- | --- | --- |
| 0 | Klein | 17 / 28 sp |
| 1 | Normal | 20 / 32 sp (Token `verse`) |
| 2 | Groß | 23 / 36 sp |
| 3 | Sehr groß | 27 / 42 sp |

Die System-Schriftgröße wirkt zusätzlich (sp). Bei 200 % System-Schrift darf nichts abgeschnitten werden.

## Icons

Material Symbols **Rounded**, Outline, Gewicht 400, Grade 0, 24 px, als Android-Vektor aus dem Repository `github.com/google/material-design-icons`, Pfad `symbols/android/<name>/materialsymbolsrounded/<name>_24px.xml` (Stil Rounded, FILL 0, wght 400, GRAD 0, opsz 24), kopiert nach `core/designsystem/src/main/res/drawable/ic_<name>.xml`. Lizenz Apache 2.0 aus demselben Repository. Nicht `material-icons-extended` verwenden.

Liste aus dem Design System plus Ergänzungen für die App (Ergänzungen sind markiert und gehören nach Freigabe auch ins Design System):

`lock`, `lock_open`, `menu_book`, `timer`, `block`, `settings`, `arrow_back`, `chevron_right`, `check`, `check_circle`, `error`, `search`, `home`, `format_size`, `dark_mode`, `auto_stories`, `description`, **neu:** `bookmark` (Leseposition), `upload` (Export), `download` (Import), `policy` (Datenschutz), `code` (Quellcode), `close` (Suche leeren), `pause_circle` (Notfall-Pause), `accessibility_new` (Hinweis Bedienungshilfe).

Fremde Apps werden mit ihrem echten Icon gezeigt (`PackageManager.getApplicationIcon`), nie nachgezeichnet.

## Komponenten

Umsetzen nach `design/components/*.md` (Compose-Hinweise stehen jeweils am Ende):

`TbButton` (filled, tonal, outlined, text, quiet; Größen small/medium), `TbTopAppBar`, `TbSegmentedButton`, `TbListItem` + `TbListHeader`, `TbStatusCard` (gesperrt, frei, ok, fehler; kompakt), `TbVerseCard` (today, standard, hero).

**Neu für die App** (gleiche Regeln, nur Tokens):

| Komponente | Aufbau |
| --- | --- |
| `TbSwitchListItem` | `TbListItem` mit M3 `Switch` hinten. Eingeschaltet: Daumen `onPrimary`, Spur `primary` (Standard-M3-Farben aus dem Scheme). Für den Schalter »Sperre« (D26) |
| `TbReadingTimer` | In der TopAppBar rechts: kleiner Ring 24 dp (Spur `surfaceContainerHighest`, Fortschritt `primary`, Strich 3 dp, runde Enden) + Restzeit `label-large` »3:12«. Nach »geschafft«: Icon `check_circle` in `primary` + »Geschafft« |
| `TbDoneBanner` | Fläche `primaryContainer`, Ecken `shape-large`, Innenabstand 16 dp, Icon `check_circle`, Titel `headline-small` »Geschafft!«, Text `body-medium` »Frei bis Mitternacht.«. Optional ein `text`-Button. Zählt als die Gold-Fläche des Screens |
| `TbAppRow` | ListItem mit echtem App-Icon 40 dp (rund beschnitten), Name `body-large`, Checkbox hinten (M3 `Checkbox`, Haken-Animation `fastSpatial`). Ganze Zeile antippbar, `Role.Checkbox` |
| `TbChapterEnd` | Am Kapitelende: Trennabstand `space-12`, dann `tonal`-Button »Weiter zu Johannes 4« (volle Breite) |
| `TbStreak` | Zahl `display-large`, darunter `body-large` »Tage am Stück gelesen«, darunter `label-medium` in `onSurfaceVariant` für Joker/Rekord. Neue Zahl blendet mit `defaultEffects` ein, kein Hochzählen |
| `TbDisclosure` | Vollbild-Hinweis zur Bedienungshilfe (F01), Icon `accessibility_new` 48 dp, Überschrift `headline-medium`, Text `body-large`, zwei Buttons unten (filled »Zustimmen«, quiet »Nicht jetzt«) |

## Layout

- Seitenrand 16 dp (Handy), Inhalt maximal 600 dp breit und zentriert (Querformat, Tablet).
- Lese-Ansicht: Textspalte maximal ~34 Zeichen pro Zeile bei Stufe Normal im Hochformat; im Querformat Textspalte max. 560 dp, zentriert.
- Edge-to-edge mit `WindowInsets` (Status- und Navigationsleiste, Display Cutout).
- Keine Navigationsleiste unten. Startseite ist der einzige Hauptbildschirm.

## Bewegung

Nach `design/motion.md`. Übergänge:

| Von → nach | Muster |
| --- | --- |
| Onboarding-Schritte, Startseite → Einstellungen → Unterseite | Shared Axis X |
| Sperrbildschirm → Lese-Ansicht | Fade Through |
| Startseite → Lese-Ansicht | Fade Through |
| Dialoge, Snackbar | Fade |

Bei »Animationen entfernen« (`Settings.Global.ANIMATOR_DURATION_SCALE == 0`) nur Ein-/Ausblenden.

## Splash und App-Icon (F10)

- App-Icon: Adaptive Icon aus `brand/` (Vordergrund Zeichen Gold, Hintergrund `#12372A`, Monochrom-Ebene für Themed Icons ab Android 13). Zeichen in der 66-dp-Sicherheitszone.
- Splash (`core-splashscreen`): Hintergrund `#12372A`, animiertes Icon: der Ring füllt sich um das Korn (`AnimatedVectorDrawable`, 800 ms, `slowEffects`-Gefühl, einmal, kein Loop). Ab Android 12 über `windowSplashScreenAnimatedIcon`, darunter statisch.
