# ListItem

Listen-Einträge nach M3 für Einstellungen und Auswahllisten, mit Gruppen-Überschrift, festem Aufbau und Platz für eine Auswahl darunter.

## Aufbau

| Teil | Klasse | Stil |
| --- | --- | --- |
| Gruppen-Überschrift | `tb-list-header` | `title-small` (Roboto 500, 14) in `primary`, 24 px Abstand darüber |
| Eintrag | `tb-list-item` | mind. 56 px hoch, Seitenrand 16 px |
| Icon vorne | `tb-list-item__lead` | 24 px, `on-surface-variant`. **Jeder** Eintrag einer Gruppe hat eins, oder keiner |
| Text | `tb-list-item__headline` / `__support` | `body-large` in `on-surface` / `body-medium` in `on-surface-variant` |
| Wert hinten | `tb-list-item__trail` | `body-medium` in `on-surface-variant`, `chevron_right` nur wenn der Eintrag eine Unterseite öffnet |
| Auswahl darunter | `tb-list-item--stacked` + `tb-segmented` | Die Auswahl beginnt bündig mit dem Text, nicht mit dem Icon |

## Regeln

- Keine Trennlinien zwischen Einträgen. Gruppen trennen sich durch die Überschrift und den Abstand.
- Keine Karten um einzelne Einträge.
- Ein Eintrag mit Unterseite ist als Ganzes antippbar (M3-Drück-Schicht über die volle Breite).
- Reihenfolge in den Einstellungen: **Sperre**, **Lesen**, **Über die App**. Das Wichtigste zuerst.

## Jetpack Compose

`ListItem(headlineContent = { Text("Gesperrte Apps") }, leadingContent = { Icon(…) }, trailingContent = { Text("4") })`. Gruppen-Überschrift: `Text(style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp))`.
