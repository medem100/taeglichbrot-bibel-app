# Button

Die M3-Buttons von Täglich Brot: Filled für die eine Hauptaktion, Tonal, Outlined und Text für alles andere, dazu ein leiser Button für »Weiter zu Instagram« und der FAB.

## Varianten

| Klasse | M3 | Wofür | Farben |
| --- | --- | --- | --- |
| `tb-btn--filled` | Filled | Die eine Hauptaktion pro Screen (»Ich lese weiter«) | `primary` / `on-primary` |
| `tb-btn--tonal` | Filled tonal | Zweitrangige Aktion mit Gewicht (»Merken«) | `secondary-container` / `on-secondary-container` |
| `tb-btn--outlined` | Outlined | Alternative Aktion (»Später erinnern«) | Rand `outline`, Text `primary` |
| `tb-btn--text` | Text | Kleine Aktionen in Karten (»Teilen«) | `primary` |
| `tb-btn--quiet` | Text, neutral | Nur »Weiter zu Instagram« und Abbrechen | `on-surface-variant` |
| `tb-fab` | Extended FAB | Pause manuell starten, Startscreen | `primary-container` / `on-primary-container`, `elevation-3` |

Größen nach M3 Expressive: Standard ist **Small** (40 px hoch); `tb-btn--medium` ist **Medium** (56 px) und nur für die Hauptaktion auf dem Pausen-Screen gedacht; `tb-btn--block` für volle Breite. Extra Small, Large und Extra Large nutzt die App nicht. Die Tippfläche ist immer mindestens 48 × 48 px.

## Regeln

- **Ein Filled-Button pro Screen.** Zwei gleich starke Buttons nebeneinander gibt es nicht.
- **»Weiter zu Instagram« ist immer `tb-btn--quiet`**: sichtbar, ein Tipp, aber nie farbig.
- Der FAB zählt als die eine Gold-Fläche des Screens. Daneben keine Vers-Karte in `--today`.
- Text: `label-large` (Roboto 500), Satzanfang groß, höchstens drei Wörter. Ein Icon nur, wenn es die Aktion klarer macht (Material Symbols Rounded, 18 px, nur aus der Icon-Liste im Haupt-Leitfaden).
- Zustände (M3 State Layer): Hover 8 %, Gedrückt 10 % der Textfarbe; Fokus 3 px Ring in `secondary`; Deaktiviert 38 % Text, 12 % Fläche.

## Jetpack Compose

`Button` (filled), `FilledTonalButton`, `OutlinedButton`, `TextButton`, `ExtendedFloatingActionButton` mit `containerColor = MaterialTheme.colorScheme.primaryContainer`. Für `tb-btn--quiet`: `TextButton(colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant))`. `tb-btn--medium`: mit M3 Expressive `Modifier.heightIn(ButtonDefaults.MediumContainerHeight)` und `contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MediumContainerHeight)`.

## Was die App mitbringen muss

Die Schrift Roboto und die Icon-Schrift Material Symbols Rounded. Im Web lädt `bundle.css` beide von Google Fonts.
