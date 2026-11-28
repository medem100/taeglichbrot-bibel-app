# SegmentedButton

Die eine Art, in Täglich Brot einen Wert aus wenigen festen Werten zu wählen (M3 Segmented Button, Einfachauswahl): Lesezeit, Schriftgröße, Erscheinungsbild.

## Regeln

- **Immer dieses Element**, wenn es 2 bis 4 feste Werte gibt und genau einer gilt. Keine Chips, keine Radio-Listen, keine Dropdowns für diesen Fall.
- Höhe 40 px, runde Enden (`shape-full`), Rand und Trennlinien in `outline`.
- Gewählt: Fläche `secondary-container`, Text `on-secondary-container`, **mit Haken** (`check`, 18 px) vor dem Text.
- Beschriftung kurz, höchstens ein Wort (»System«, »Hell«, »Dunkel«). Die Einheit steht in der Überschrift darüber (»Lesezeit pro Tag (Minuten)«), nicht in jedem Segment.
- Schriftgröße zeigt vier »A« in steigender Größe (Bricolage 600). Jedes Segment hat dafür einen Namen für Screenreader (`aria-label` bzw. `contentDescription`: Klein, Normal, Groß, Sehr groß).
- Wechsel der Auswahl: Farbe mit `fastEffects`, kein Verschieben.
- Die Änderung gilt sofort, es gibt keinen Speichern-Button.

## Jetpack Compose

`SingleChoiceSegmentedButtonRow { options.forEachIndexed { i, o -> SegmentedButton(selected = i == sel, onClick = { … }, shape = SegmentedButtonDefaults.itemShape(i, options.size)) { Text(o) } } }`. Den Haken zeichnet M3 bei `selected = true` selbst.
