# TopAppBar

Die obere Leiste nach M3 (Small Top App Bar, 64 px): auf Unterseiten mit Zurück-Pfeil und Titel, auf der Startseite mit dem Namen der App und dem Zahnrad für die Einstellungen.

## Regeln

- Die App hat **keine Navigationsleiste unten**. Es gibt nur die Startseite; Lesen und Einstellungen sind Unterseiten mit Zurück-Pfeil.
- Titel auf Unterseiten: `title-large` (Roboto 22). Auf der Startseite steht der Name »Täglich Brot« in Bricolage 600.
- Icon-Buttons (`tb-icon-btn`): 48 × 48 px Tippfläche, Icon 24 px in `on-surface-variant`, runde Drück-Schicht.
- Höchstens ein Icon-Button rechts. Die Leseansicht zeigt rechts den Lese-Timer statt eines Buttons.
- Hintergrund `surface`. Beim Scrollen darf die Leiste auf `surface-container` wechseln (M3 »on scroll«), Übergang mit `defaultEffects`.

## Jetpack Compose

`TopAppBar(title = { Text("Einstellungen") }, navigationIcon = { IconButton(onClick = onBack) { Icon(painterResource(R.drawable.arrow_back), "Zurück") } })`.
