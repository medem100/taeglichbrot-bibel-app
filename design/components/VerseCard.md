# VerseCard

Die Karte für einen Bibelvers, in drei Varianten: der Vers des Tages auf Gold, die ruhige Standardkarte für Listen und der große Hero-Vers ohne Fläche.

## Varianten

| Klasse | Wofür | Fläche |
| --- | --- | --- |
| `tb-verse-card tb-verse-card--today` | Vers des Tages auf dem Startscreen | `primary-container` (das Gold) |
| `tb-verse-card` | Gemerkte Verse, Verlauf, Listen | `surface-container-low` |
| `tb-verse-card tb-verse-card--hero` | Großer Moment: Onboarding, Werbung, Teilen-Bild | keine Fläche (`background: transparent`) |

## Aufbau

1. `tb-verse-card__eyebrow` (optional): `label-medium`, zum Beispiel »Dein Vers für heute« oder »Gemerkt · vor 2 Tagen«.
2. `tb-verse-card__text`: der Vers in `verse` (Newsreader 20/32), beim Hero in `verse-hero` (32/42). Max. 34 Zeichen pro Zeile.
3. `tb-verse-card__ref`: Stellenangabe und Übersetzung in `body-small`, zum Beispiel »Matthäus 4,4 · Luther 1912«.
4. `tb-verse-card__actions` (optional): Text-Buttons wie Merken und Teilen.

Ecken `shape-large` (16 px), Innenabstand `space-6` (24 px).

## Regeln

- **Der Vers steht immer vollständig da.** Kein Abschneiden mit »…«, kein »Mehr lesen« mitten im Vers.
- Der Vers ist nie kursiv, nie fett und hat keine farbigen Hervorhebungen.
- Immer mit Stellenangabe und Übersetzung. Ohne Lizenz nur Luther 1912 oder andere gemeinfreie Übersetzungen.
- `--today` höchstens einmal pro Screen und nicht neben dem FAB.
- Keine Bilder hinter dem Vers.

## Jetpack Compose

`Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer))` für `--today`, `surfaceContainerLow` für die Standardkarte. Der Vers nutzt einen eigenen Textstil `VerseTextStyle` (Newsreader 20.sp, lineHeight 32.sp), weil M3 keine Bibel-Rolle hat.

## Was die App mitbringen muss

Die Schriften Newsreader und Roboto sowie die Versdaten mit Stelle und Übersetzung.
