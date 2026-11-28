# StatusCard

Zeigt auf einen Blick, ob die Apps gerade warten oder frei sind, und ob die Sperre überhaupt läuft.

| Zustand | Klasse | Fläche | Wo |
| --- | --- | --- | --- |
| Gesperrt | `tb-status` | `surface-container-high`, Icon `lock` | Startseite |
| Frei | `tb-status tb-status--free` | `primary-container` (das Gold), Icon `lock_open` | Startseite |
| Sperre aktiv | `tb-status tb-status--ok tb-status--compact` | `surface-container-low`, Icon `check_circle` in `primary` | Einstellungen |
| Sperre aus | `tb-status tb-status--error tb-status--compact` + Filled-Button »Einschalten« | `error-container`, Icon `error` | Startseite und Einstellungen |

- Titel in Bricolage 600 (22), kompakt in Roboto 500 (16). Text darunter `body-medium`.
- Ecken `shape-large`, Innenabstand 16 px, kein Schatten.
- `--free` zählt als **die** Gold-Fläche des Screens.
- »Sperre aus« ist der einzige Fall, in dem die Fehlerfarbe vorkommt, und immer mit Text und Button, nie Farbe allein.
- Wechsel gesperrt → frei: Inhalt blendet mit `defaultEffects` über, keine Bewegung.
