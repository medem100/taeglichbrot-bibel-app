# Täglich Brot

> Der Mensch lebt nicht vom Brot allein, sondern von einem jeglichen Wort, das durch den Mund Gottes geht.
> Matthäus 4,4 (Luther 1912)

Das Design System für **Täglich Brot**. Bevor jemand Instagram, TikTok oder eine andere gesperrte App öffnet, zeigt Täglich Brot einen Bibelvers und eine kurze Atemübung. Danach geht es weiter. Die Zielgruppe ist **Gen Z und Gen Alpha**, also ungefähr 10 bis 28 Jahre.

Die technische Basis ist **Material Design 3** (m3.material.io). Farbrollen, Typo-Stufen, Formen und Elevation tragen die M3-Namen und lassen sich direkt in ein Android-Theme (Jetpack Compose `MaterialTheme`) übernehmen. Das Erkennungszeichen ist **Gold auf Waldgrün**: die reife Ähre auf dem Halm.

## Grundsätze

- **Eine Portion pro Pause.** Ein Vers, ein Atemzug, dann ist Schluss. Es gibt keinen Feed, kein Weiterwischen und keinen zweiten Vers auf Knopfdruck.
- **Laut ist nur eine Sache.** Das Signatur-Element ist das Gold. Alles andere (Flächen, Schrift, Formen) bleibt zurückhaltend, damit das Gold wirkt.
- **Wer gehen will, darf gehen.** »Weiter zu Instagram« ist immer sichtbar und braucht nur einen Tipp. Keine Schuldgefühle, keine Countdowns, die Druck machen.
- **Der Bibeltext sieht anders aus als die App.** Nur Gottes Wort steht in einer Serifenschrift. Daran erkennt man auf jedem Screen sofort, was Bibel ist und was Bedienung.

## Farben

### Die Idee: vom Halm zum Brot

> Denn die Erde bringt von selbst zum ersten das Gras, darnach die Ähren, darnach den vollen Weizen in den Ähren.
> Markus 4,28 (Luther 1912)

**Grün ist der Halm, Gold ist die reife Ähre, daraus wird das Brot.** Wer jeden Tag ein Stück liest, wächst langsam, so wie Weizen. Das Grün steht für das Wachsen und die Ruhe, das Gold für das, was man geschafft hat. Darum bekommt man Gold genau dann zu sehen, wenn der Tag geschafft ist (»Frei bis Mitternacht«, »Geschafft!«).

Es gibt nur zwei Farbtöne. Eine dritte Akzentfarbe gibt es bewusst nicht.

| Schlüsselfarbe | Hex | M3-Rolle | Rolle in der Marke |
| --- | --- | --- | --- |
| Gold | `#F2B705` | Primary | die reife Ähre: Signatur, Hauptaktion |
| Waldgrün | `#12372A` | Secondary, Tertiary, Neutral | der Halm: Grund, Dunkelmodus, Ruhe |
| Fehlerrot | `#B3261E` | Error | M3-Standard |

Die dritte M3-Rolle (`tertiary`) ist aus dem Waldgrün abgeleitet, nur etwas kräftiger, und bringt keinen neuen Farbton ins Spiel. Die neutralen Flächen kommen ebenfalls aus dem Waldgrün: Im Hellmodus ein kühles Grünweiß (`surface` `#F8FAF6`), im Dunkelmodus ein tiefes Waldgrün (`surface` `#00170F`). Bewusst vermieden: Creme- und Beigetöne, Terrakotta, reines Schwarz.

### So verwenden

- **`primary`** (hell `#785900`, dunkel `#F9BD14`) ist die Hauptaktion: gefüllter Button »Jetzt lesen«, Fortschritt im Lese-Timer, Versnummern, gewählte Haken. Im Hellmodus ist das ein dunkles Braun-Gold, weil reines Gold als Button mit weißem Text nicht lesbar wäre. Es gehört zur selben Farbfamilie wie das Gold.
- **`primary-container`** (hell und dunkel `#F2B705`) **ist das Gold als Fläche**: Status »Frei bis Mitternacht«, Banner »Geschafft!«, Vers-des-Tages-Karte. **Höchstens eine Gold-Fläche pro Screen.** Text darauf in `on-primary-container`.
- **`secondary` und `secondary-container`** für alles Zweitrangige: Tonal-Buttons, das gewählte Segment im Segmented Button.
- **`tertiary`** wird im Design kaum genutzt. Es gibt die Rolle, weil Compose sie verlangt. Die Serie (»7 Tage am Stück«) steht in `on-surface`, nicht farbig.
- **`surface-container-*`** zeigen Höhe durch Ton: `surface` für die Seite, `surface-container-low` für Karten, `surface-container-high` für Sheets und Dialoge.
- **`on-surface-variant`** für Stellenangaben, Hinweise und leise Buttons wie »Zum Startbildschirm«.
- **Feste Markenfarben** `brand-gold` und `brand-forest` ändern sich nicht mit dem Theme. Sie sind für Logo, App-Icon, Werbung und Folien da.
- **M3-Fixed-Rollen** (`primary-fixed`, `primary-fixed-dim`, `on-primary-fixed`, `on-primary-fixed-variant`, ebenso für secondary und tertiary) sind in hell und dunkel gleich. Sie füllen das Compose-`ColorScheme` vollständig. Dazu kommen `surface-tint` und `surface-variant`.

### Lesbarkeit (nachgerechnet, WCAG AA)

| Paar | Hell | Dunkel |
| --- | --- | --- |
| `on-primary` auf `primary` | 6,5 | 7,7 |
| `on-primary-container` auf `primary-container` | 9,4 | 9,4 |
| `on-surface` auf `surface` | 16,4 | 14,4 |
| `on-surface-variant` auf `surface` | 8,9 | 10,9 |
| `primary` auf `surface` (Ring, Versnummern) | 6,2 | 10,9 |
| `outline` (Rahmen) auf `surface` | 4,3 | 5,9 |
| `brand-gold` auf `brand-forest` | 7,2 | 7,2 |

Nicht erlaubt: `brand-gold` oder `primary-container` als Textfarbe auf hellem Grund.

## Schrift

Drei Familien mit klar getrennten Aufgaben, alle kostenlos bei Google Fonts:

| Familie | Aufgabe | Stufen |
| --- | --- | --- |
| **Bricolage Grotesque** | Überschriften und große Zahlen | `display-*`, `headline-*` |
| **Newsreader** | nur der Bibeltext | `verse-hero`, `verse-title`, `verse` |
| **Roboto** | alles, was man bedient | `title-*`, `body-*`, `label-*` |

- **Bricolage Grotesque** hat leicht eigenwillige Formen und wirkt jung, ohne verspielt zu sein. Display in 700, Headlines in 600, mit enger Laufweite. Höchstens drei Zeilen.
- **Newsreader** steht nie in Menüs, Buttons oder Screen-Titeln. Der Vers steht in `verse` (20/32), linksbündig, nie kursiv, mit `space-12` Luft darüber und darunter. Hervorhebungen im Vers gibt es nicht.
- **Roboto** ist auf Android die Systemschrift. Sie sorgt dafür, dass sich Einstellungen und Listen vertraut anfühlen.
- Satzanfang groß bei Buttons und Überschriften. Großbuchstaben-Wörter nur bei Abkürzungen.

## Formen und Abstände

Die Ecken richten sich nach der Rolle des Elements (M3-Formstufen):

| Token | Wert | Wofür |
| --- | --- | --- |
| `shape-small` | 8 px | Chips, Menüs |
| `shape-medium` | 12 px | Karten |
| `shape-large` | 16 px | Vers-Karte, FAB |
| `shape-extra-large` | 28 px | Bottom-Sheets, Dialoge |
| `shape-full` | rund | Buttons, Atem-Ring, Avatare |

Abstände im 4-px-Raster: `space-4` (16) als Seitenrand am Handy, `space-6` (24) am Tablet, `space-12` (48) als Luft um den Vers. Sektionen bekommen unterschiedlich viel Abstand, je nach Gewicht. Der Vers bekommt am meisten.

Schatten (`elevation-1` bis `-3`) nur für Elemente, die wirklich schweben: FAB, Menüs, Dialoge. Karten liegen flach und heben sich durch ihren Ton ab.

## Bewegung

M3-Motion im Standard-Schema, ohne Nachfedern: auf Android über die sechs Federn aus `MotionScheme.standard()`, im Web über die M3-Kurven und -Dauern (CSS-Variablen `--motion-*` in `bundle.css`). Eine Bewegung zur Zeit, Raus schneller als rein, nur `transform` und `opacity`. Alle Regeln, Tabellen und Übergangsmuster stehen im Abschnitt **Bewegung** (`motion.md`).

## Der Pausen-Screen

1. Hintergrund `surface`. Oben in `label-medium`: »Instagram ist pausiert«.
2. Der Atem-Ring (`shape-full`): Spur in `surface-container-highest`, Fortschritt in `primary`. 4 s einatmen, 6 s ausatmen.
3. Darunter der Vers in `verse`, die Stellenangabe in `body-small`.
4. Gefüllter Button in `primary`: »Ich lese weiter«.
5. Text-Button in `on-surface-variant`: »Weiter zu Instagram«.

Auf diesem Screen gibt es keine Gold-Fläche. Die Farbe steckt nur im Ring und im Button.

## Sprache und Ton

Du-Form, kurze Sätze, konkret. Kein Kanzelton und kein gespielter Jugendslang: Gen Z merkt sofort, wenn Erwachsene jung klingen wollen.

| So | Nicht so |
| --- | --- |
| »Kurz durchatmen?« | »Hey Fam, ready für deinen Daily Vibe? 🔥« |
| »Dein Vers für heute« | »Tägliche Challenge!« |
| »7 Tage am Stück« | »Krass!!! 7 Tage Streak 🎉🎉« |
| »Weiter zu Instagram« | »Willst du Gott wirklich warten lassen?« |
| »Du hast heute 3 Pausen gemacht.« | »Du bist auf einer spirituellen Reise.« |

### Slogan und Sperrbildschirm

- **Slogan:** »Was wirklich satt macht.« Er steht unter dem Logo, auf der Titelfolie, im App-Store und in Werbung. Er greift Mt 4,4 auf: Satt macht nicht der Feed, sondern das Wort.
- **Sperrbildschirm:** »Dein Brot für heute wartet.« Das ist eine kurze Ansage, keine Werbung, deshalb steht dort nicht der Slogan.
- Bewusst nicht verwendet, weil Konkurrenz-Apps das schon nutzen: »Erst lesen, dann scrollen« und alles nach dem Muster »vor dem Scrollen«, »Das Wort zuerst« und »Feed your soul«.

Weitere Regeln:
- Brot kommt nur im Namen, im Slogan, auf dem Sperrbildschirm und in Mt 4,4 vor. Sonst gibt es in der App keine Brot-Wortspiele und keine Brot-Emojis.
- Zahlen sind echt und genau (»3 Pausen«, »12 Minuten weniger Instagram«), nie gerundete Werbezahlen.
- Keine Drohungen mit dem Verlust des Streaks.

## Icons und Bilder

**Material Symbols Rounded** (fonts.google.com/icons, Apache-Lizenz 2.0): Outline, Gewicht 400, Grade 0, 24 px. Keine anderen Icon-Sets mischen.

Die App nutzt nur diese Icons. Ein neues Icon kommt erst in diese Liste und dann in die App.

| Name | Wofür |
| --- | --- |
| `lock` | Status »Apps warten«, Sperrbildschirm |
| `lock_open` | Status »Frei bis Mitternacht« |
| `menu_book` | Lesen, »Jetzt lesen« |
| `timer` | Lesezeit, Notfall-Pause |
| `block` | Gesperrte Apps |
| `settings` | Einstellungen (Icon-Button auf der Startseite) |
| `arrow_back` | Zurück in der Top App Bar |
| `chevron_right` | Listen-Eintrag öffnet eine Unterseite |
| `check` | Gewähltes Segment, Checkbox |
| `check_circle` | »Geschafft!«, »Sperre ist aktiv« |
| `error` | »Sperre ist aus« |
| `search` | App-Suche |
| `home` | »Zum Startbildschirm« |
| `format_size` | Schriftgröße |
| `dark_mode` | Erscheinungsbild |
| `auto_stories` | Bibeltext |
| `description` | Open-Source-Lizenzen |

Die App hat **keine Navigationsleiste**: Die Startseite ist der einzige Hauptbildschirm, Lesen und Einstellungen sind Unterseiten mit Zurück-Pfeil. Gefüllte Icons (`FILL 1`, Web-Klasse `tb-icon--filled`) gibt es deshalb nur, wenn ein Zustand betont werden soll.

- **Web:** `bundle.css` lädt die Icon-Schrift nur mit diesen Namen (Parameter `icon_names`, alphabetisch). Kommt ein Icon dazu, muss es dort ergänzt werden.
- **Android:** Jedes Icon auf fonts.google.com/icons im Stil Rounded als Android-Vektor herunterladen und unter `res/drawable` ablegen. Das Compose-Paket `material-icons-extended` enthält die alten Material Icons und passt nicht.
- **Fremde Apps:** Instagram, TikTok usw. immer mit ihrem echten App-Icon zeigen, das Android für jede installierte App liefert. Material Symbols enthält keine Fremd-Logos.
- **Lizenzen:** Unter »Einstellungen → Open-Source-Lizenzen« die Apache-Lizenz 2.0 (Material Symbols) und die Lizenzen der Schriften Bricolage Grotesque, Newsreader und Roboto aufführen.
- Keine Emojis in der Oberfläche.
- Keine Stockfotos (betende Hände, Sonnenuntergänge, Bergpanoramen) und keine KI-generierten Bilder.
- Formen nur, wenn sie etwas bedeuten. Der Kreis ist der Atem-Ring, die Pille ist der Button. Reine Deko-Kreise gibt es nicht.

## Logo

Ein dünner offener Ring mit einem Weizenkorn. Das Korn ist das stärkere Element, der Ring tritt zurück. Der Ring ist der Lese-Timer, der sich jeden Tag füllt. Das Korn mit seiner Kerbe steht für das Wort, das nährt (Mk 4,28; Joh 12,24); die Kerbe erinnert zugleich an den Einschnitt im Brotlaib. Alle Dateien und Regeln stehen in der Asset-Gruppe **Logos** (mit `Logo-Leitfaden.png`).

- **Vier Stufen:** Primärlogo (Zeichen über Schriftzug), Sekundärlogo (nebeneinander), Bildmarke (App-Icon), Mikro (Favicon, Benachrichtigung).
- **Hauptversion ist Gold auf Waldgrün** (Datei-Variante `negativ`). Wo immer möglich steht das Logo auf Waldgrün.
- **Auf hellem Grund** steht es auf einer waldgrünen **Plakette** (`plakette`; bei Bildmarke und Mikro sind das App-Icon und Favicon). Die braun-goldene **Positiv**-Version ist nur die Notlösung, wenn keine Fläche möglich ist. Dazu kommt **Monochrom** in Schwarz oder Weiß. Gold nie direkt auf hellem Grund.
- **Schutzzone** 1 x, x = Länge des Korns. **Mindestgrößen:** Primär 96 px, Sekundär 120 px, Bildmarke 32 px, darunter Mikro.
- **App-Icon:** Gold auf Waldgrün, Zeichen genau in der 66-dp-Sicherheitszone. Für Android 13+ gibt es eine Monochrom-Ebene (Themed Icons).
- **Bewegung:** Auf dem Splash-Screen füllt sich der Ring um das Korn (`slowEffects`, einmal, kein Loop).

## Werbung und Folien

- Hintergrund `brand-forest` oder `surface`. Auf Waldgrün stehen Überschriften in `brand-gold` und Text in Weiß.
- Überschriften in Bricolage Grotesque 700, der Vers in Newsreader 400, Text in Roboto 400.
- Pro Folie ein Blickfang: entweder ein großer Vers, eine große Zahl oder ein echter App-Screen.
- Handy-Mockups zeigen echte Screens aus diesem System mit echten Versen und echten Zahlen.
- Keine dritte Farbe. Gold und Waldgrün reichen.

## Nutzung in Android und Claude Code

**Jetpack Compose:** Alle Rollen von `ColorScheme` sind vorhanden. Jede Farbrolle entspricht einem Feld in `lightColorScheme()` und `darkColorScheme()`, zum Beispiel `primary-container` → `primaryContainer` oder `surface-container-high` → `surfaceContainerHigh`. Die Stufen `display-*` bis `label-*` entsprechen `Typography(displayLarge = …)`, die Formen `Shapes(small = RoundedCornerShape(8.dp), …)`. `verse-*` und `brand-*` sind eigene Erweiterungen, etwa über ein eigenes `CompositionLocal`. Die Schriften lassen sich als Downloadable Fonts über Google Fonts einbinden.

**Dynamic Color:** Ausschalten (`dynamicColor = false`). Sonst ersetzt Android die Markenfarben durch Farben aus dem Hintergrundbild.

**Claude Code:** »Nutze das Design System *Täglich Brot · M3*«. Claude liest diesen Leitfaden und `tokens.json` und kann daraus `Color.kt`, `Type.kt` und `Theme.kt` erzeugen.

## Komponenten

Jede Komponente hat eine Live-Vorschau und einen eigenen Leitfaden mit der passenden Compose-Umsetzung. Die Web-Klassen stehen in `components/bundle.css` (Präfix `tb-`).

| Komponente | Inhalt |
| --- | --- |
| **Button** | Filled, Tonal, Outlined, Text, Leise (»Weiter zu Instagram«), Größen Small und Medium (M3 Expressive), Extended FAB |
| **VerseCard** | Vers des Tages auf Gold, Standardkarte, Hero-Vers |
| **BreathRing** | Atem-Kreis 4 s ein / 6 s aus, Fortschritt der Pause im Ring |
| **PauseScreen** | Beispiel-Screen mit allen drei zusammen |
| **Motion** | M3-Kurven und -Dauern zum Abspielen und Vergleichen |
| **TopAppBar** | Obere Leiste mit Zurück oder Zahnrad, keine Navigationsleiste unten |
| **SegmentedButton** | Die eine Art, aus 2 bis 4 Werten zu wählen (mit Haken) |
| **ListItem** | Einstellungs-Einträge mit Gruppen-Überschrift |
| **StatusCard** | Gesperrt, frei, Sperre aktiv, Sperre aus |
| **HomeScreen**, **SettingsScreen** | Beispiel-Screens aus diesen Bausteinen |

## Offen

- **Markenprüfung (Stand 27.11.2026, TMview: DE, EU, AT, CH, international):** Name und Slogan sind für eine App frei. Zu »Was wirklich satt macht« gibt es keinen Treffer. Bei »Täglich Brot« gibt es keine aktive Marke in Klasse 9. **Achtung:** Die EU-Wortmarke »UNSER TÄGLICHES BROT« (Nr. 003275881, Our Daily Bread Ministries, gültig bis 2033) deckt Klasse 41 ab, darunter elektronisches Publizieren. Deshalb nie »Unser tägliches Brot« verwenden und vor einer eigenen Markenanmeldung in Klasse 41 Rat einholen. Bei der Bildsuche zum Zeichen gibt es keinen Ring mit Korn in Klasse 9 oder 41. Die Suche ordnet das Zeichen allerdings oft Augen-Logos zu, das gehört in den 5-Sekunden-Test.
- **Noch offen:** 5-Sekunden-Test mit fünf Leuten aus der Zielgruppe (»Was ist das?«).

- Der Pausen-Screen mit Atem-Ring stammt aus dem ersten Konzept. Die App arbeitet mit Sperrbildschirm und Lese-Timer (siehe Folien und HomeScreen). Atem-Ring und PauseScreen sind deshalb vorerst Ideen, kein fester Teil der App.
- Weitere Komponenten: Sperrbildschirm, Lese-Ansicht mit Timer, App-Auswahl im Onboarding.
- Bibelübersetzung: Luther 1912 ist gemeinfrei. Luther 2017 und Hoffnung für alle brauchen eine Lizenz.
