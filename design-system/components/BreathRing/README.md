# BreathRing

Der Atem-Ring auf dem Pausen-Screen: Der Kreis in der Mitte wächst beim Einatmen (4 s) und schrumpft beim Ausatmen (6 s), der Ring außen zeigt, wie viel von der Pause schon vorbei ist.

## Aufbau

| Teil | Klasse | Farbe |
| --- | --- | --- |
| Spur | `tb-breath__track` | `surface-container-highest` |
| Fortschritt der Pause | `tb-breath__progress` | `primary`, runde Enden |
| Atem-Kreis | `tb-breath__core` | `secondary-container`, skaliert 75 % ↔ 100 % |
| Anweisung | `tb-breath__label` | »Einatmen« / »Ausatmen« in `headline-small` (Bricolage), `on-secondary-container` |
| Restzeit | `tb-breath__hint` | »noch 12 s« in `label-medium`, `on-surface-variant` |

Zustand über die Klassen `is-in` (einatmen) und `is-out` (ausatmen) am `.tb-breath`. Standardgröße 240 px, auf kleinen Handys 200 px.

## Rhythmus

- 4 s einatmen, 6 s ausatmen, ein Zyklus = 10 s. Standardpause 30 s, also drei Atemzüge.
- Kurve: `cubic-bezier(.4, 0, .2, 1)`. Kein Federn, kein Pulsieren, kein Glühen.
- Bei »Bewegung reduzieren« (System-Einstellung) bewegt sich der Kreis nicht. Dann wechseln nur Text und Fortschritt.
- Nach Ablauf steht im Hinweis »Fertig«. Die Buttons darunter sind die ganze Zeit benutzbar.

## Regeln

- Der Ring ist die einzige Animation auf dem Pausen-Screen.
- Kein Countdown in Rot, keine Vibration, keine Töne ohne Einstellung.
- Leise Haptik (ein kurzer Tick beim Wechsel ein/aus) ist erlaubt, wenn der Nutzer sie einschaltet.

## Jetpack Compose

`Canvas` mit `drawArc` für Spur und Fortschritt (`strokeWidth = 12.dp`, `StrokeCap.Round`), innen ein `Box` mit `Modifier.graphicsLayer { scaleX = s; scaleY = s }`, animiert über `animateFloatAsState(tween(4000 / 6000, easing = FastOutSlowInEasing))`. Barrierefreiheit: `semantics { liveRegion = LiveRegionMode.Polite }` für die Anweisung.
