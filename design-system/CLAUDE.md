# Design System »Täglich Brot · M3« – Anleitung für Claude Code

Dieses Paket ist die Quelle für das Aussehen der App. Bei Fragen zu Farben, Schrift, Formen, Bewegung, Icons, Logo oder Texten gilt, was hier steht, und nicht, was in älteren Notizen steht.

**Hinweis zu `PLAN.md`:** Abschnitt 1b (Terrakotta, Salbei, Inter) ist veraltet. Die App nutzt jetzt die Palette »Weizenfeld«: Gold `#F2B705` auf Waldgrün `#12372A`, Buttons in Braun-Gold `#785900`. Abschnitt 1b soll beim Einbau auf dieses Paket verweisen.

## Was wo liegt

| Pfad | Inhalt |
| --- | --- |
| `README.md` | Leitfaden: Farben, Schrift, Formen, Sprache und Ton, Logo, Komponenten, offene Punkte |
| `motion.md` | Bewegung: Federn, Kurven, Dauern, was nicht animiert wird |
| `tokens.json` | Alle Werte maschinenlesbar (Farbrollen hell/dunkel, Typo, Abstände, Radien, Schatten) |
| `components/` | Komponenten als HTML-Vorschau (`preview.html`) mit Regeln (`README.md`), gemeinsames CSS in `bundle.css` |
| `android/app/src/main/` | Drop-in für das Projekt: Theme in Kotlin, Schriften, Icons, Launcher-Icon |
| `icons/svg/` | Alle genutzten Material Symbols Rounded als SVG (Umriss und `_fill`) |
| `icons/android/drawable/` | Dieselben Icons als VectorDrawable |
| `logo/` | Logo in 4 Stufen und allen Farbvarianten als SVG und PNG, `Logo-Leitfaden.png`, Android-Ressourcen |
| `fonts/` | Bricolage Grotesque und Newsreader (statisch und variabel), Lizenzen (OFL) |
| `screens/` | Referenz-Screens hell und dunkel, so soll es am Ende aussehen |

## Einbau in die App

1. Den Inhalt von `android/app/src/main/` in `app/src/main/` des Projekts kopieren. Vorhandene `Color.kt`, `Type.kt` und `Theme.kt` unter `ui/theme/` werden ersetzt. Dazu kommen `Shape.kt` und `Motion.kt`.
2. Paketname ist `dev.taeglichbrot.app.ui.theme`. Wenn das Projekt anders heißt, Paket und den Import `dev.taeglichbrot.app.R` in `Type.kt` anpassen.
3. Alte Schrift `res/font/inter.ttf` und ihre Verwendungen entfernen.
4. Überall `TaeglichBrotTheme { … }` als äußeres Theme nutzen. Hieß das bisherige Theme anders, die Aufrufe umbenennen.
5. Launcher-Icon: `res/mipmap-anydpi/ic_launcher.xml` (adaptiv, mit Monochrom-Ebene für Themed Icons ab Android 13) im Manifest als `android:icon` setzen. Benachrichtigungs-Icon: `R.drawable.ic_stat_taeglich_brot`. Wenn `minSdk` unter 26 liegt, den Ordner in `mipmap-anydpi-v26` umbenennen.
6. Bauen und hell und dunkel mit `screens/` vergleichen.

## Regeln beim Bauen von UI

- **Farben nur über Rollen:** `MaterialTheme.colorScheme.primary`, `.surfaceContainer` usw. Keine Hex-Werte in Composables. `BrandColors` nur für Logo und Splash.
- **Dynamic Color bleibt aus.** Sonst ersetzt Android die Markenfarben.
- **Schrift:** Überschriften `MaterialTheme.typography.headline*`/`display*` (Bricolage Grotesque), Bedienelemente `title*`/`body*`/`label*` (Roboto). Bibeltext nur mit `VerseStyle.current.body` (Newsreader), nie kursiv, linksbündig.
- **Formen:** `MaterialTheme.shapes.*`, Buttons als Pill. Abstände nur aus `Spacing` (4-dp-Raster).
- **Icons:** Material Symbols Rounded aus `R.drawable.ic_*`. Umriss als Standard, `_fill` nur für den ausgewählten Zustand. Größe 24 dp, Farbe über `tint`.
- **Bewegung:** Werte aus `Motion` (Standard-Schema, nicht Expressive). Nur Lage, Größe und Deckkraft animieren. Kein Konfetti, keine hüpfenden Zahlen.
- **Texte:** Du-Form, kurz, ohne Kanzelton und ohne gespielten Jugendslang. Keine Emojis in der App.
  - Sperrbildschirm-Überschrift: »Dein Brot für heute wartet.«
  - Slogan (Store, Werbung, unter dem Logo): »Was wirklich satt macht.«
  - »Brot« kommt nur im Namen, im Slogan, auf dem Sperrbildschirm und in Mt 4,4 vor.
  - Nie »Unser tägliches Brot« oder »Daily Bread« verwenden (eingetragene Marken).
- **Komponenten:** Erst in `components/` nachsehen, ob es den Baustein schon gibt (Button, VerseCard, TopAppBar, SegmentedButton, ListItem, StatusCard, Screens). `BreathRing` und `PauseScreen` sind nur Ideen und nicht Teil der App.

## Werte ändern

`tokens.json` ist die Quelle. Werden dort Farben geändert, die Kotlin-Dateien daraus neu erzeugen und nicht einzeln von Hand anpassen. Das Design System liegt auch als Artefakt in Claude (»Täglich Brot · M3«). Änderungen dort eintragen, damit beide gleich bleiben.

## Lizenzen

Material Symbols: Apache 2.0 (`icons/LICENSE-Material-Symbols.txt`). Bricolage Grotesque und Newsreader: SIL Open Font License (`fonts/`). Name und Logo »Täglich Brot« sind nicht Teil der Open-Source-Lizenz des App-Codes.
