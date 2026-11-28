# Bewegung (Motion)

Täglich Brot nutzt das Motion-System von Material 3. Auf Android laufen Animationen über **Federn** (Springs), im Web und in Mockups über **Kurven und Dauern**. Für die App gilt das **Standard-Motion-Schema** von M3, nicht das Expressive-Schema: Das Expressive-Schema federt sichtbar nach, und das passt nicht zu einer App, die beruhigen soll.

## Grundregeln

1. **Bewegung erklärt, sie schmückt nicht.** Jede Animation zeigt, woher etwas kommt, wohin es geht oder dass etwas passiert ist. Ohne diesen Zweck gibt es keine Animation.
2. **Eine Bewegung zur Zeit.** Auf dem Pausen-Screen bewegt sich nur der Atem-Ring. Alles andere steht still.
3. **Raus schneller als rein.** Ein Element, das den Screen verlässt, braucht weniger Zeit als eins, das kommt. Das Verlassen ist eine Folge der Aktion des Nutzers und soll ihn nicht aufhalten.
4. **Nur `transform` und `opacity` animieren.** Breite, Höhe und Abstände springen nicht animiert.
5. **Keine Endlos-Animationen** außer dem Atem-Ring, solange die Pause läuft. Kein Pulsieren von Buttons, kein Glühen, kein Konfetti.

## Federn (Android, Jetpack Compose)

Sechs Federn aus `MotionScheme.standard()`: **Spatial** bewegt Position und Größe, **Effects** ändert Farbe und Deckkraft. Für Effects ist die Dämpfung 1, also ohne Nachfedern.

| Token | Dämpfung | Steifigkeit | Wofür in Täglich Brot |
| --- | --- | --- | --- |
| `fastSpatial` | 0,9 | 1400 | Kleine Teile bewegen: Checkbox in der App-Auswahl, Haken im Segmented Button |
| `defaultSpatial` | 0,9 | 700 | Bottom-Sheets, Dialoge, der FAB beim Ein- und Ausfahren |
| `slowSpatial` | 0,9 | 300 | Ganze Screens: Übergang zum Pausen-Screen, Vers-Karte öffnet sich |
| `fastEffects` | 1 | 3800 | Drück- und Fokus-Zustände, Wechsel im Segmented Button |
| `defaultEffects` | 1 | 1600 | Farbwechsel von Karten und Sheets, Snackbar ein- und ausblenden |
| `slowEffects` | 1 | 800 | Vers einblenden, Abdunklung (Scrim) hinter Dialogen |

In Compose: `MaterialTheme(motionScheme = MotionScheme.standard())` und dann `MaterialTheme.motionScheme.defaultSpatialSpec()` usw. Federn passen sich automatisch an, wenn eine Animation mittendrin unterbrochen wird.

## Kurven und Dauern (Web, Mockups, Folien, ältere Views)

**Kurven (Easing)**

| Token | Wert | Wofür |
| --- | --- | --- |
| `emphasized` | Pfad (Web-Näherung `cubic-bezier(0.2, 0, 0, 1)`) | Große Bewegungen, die auf dem Screen beginnen und enden |
| `emphasized-decelerate` | `cubic-bezier(0.05, 0.7, 0.1, 1)` | Große Elemente kommen herein (Sheet, Dialog, neuer Screen) |
| `emphasized-accelerate` | `cubic-bezier(0.3, 0, 0.8, 0.15)` | Große Elemente gehen hinaus |
| `standard` | `cubic-bezier(0.2, 0, 0, 1)` | Kleine Zustandswechsel auf dem Screen |
| `standard-decelerate` | `cubic-bezier(0, 0, 0, 1)` | Kleine Elemente kommen herein (Snackbar) |
| `standard-accelerate` | `cubic-bezier(0.3, 0, 1, 1)` | Kleine Elemente gehen hinaus |
| `linear` | `cubic-bezier(0, 0, 1, 1)` | Nur Fortschritt, der gleichmäßig läuft (Atem-Ring außen) |

**Dauern:** M3 hat 16 Stufen. Short 1–4 sind 50/100/150/200 ms, Medium 1–4 sind 250/300/350/400 ms, Long 1–4 sind 450/500/550/600 ms und Extra Long 1–4 sind 700/800/900/1000 ms. Täglich Brot nutzt nur diese sechs:

| Was | Rein | Raus |
| --- | --- | --- |
| Drück-, Hover-, Fokus-Zustand | Short 3 (150 ms), `standard` | Short 3 (150 ms), `standard` |
| Segmented Button, Checkbox | Medium 1 (250 ms), `standard` | Medium 1 (250 ms), `standard` |
| Snackbar | Medium 1 (250 ms), `standard-decelerate` | Short 4 (200 ms), `standard-accelerate` |
| Bottom-Sheet, Dialog | Medium 4 (400 ms), `emphasized-decelerate` | Short 4 (200 ms), `emphasized-accelerate` |
| Screen-Wechsel | Long 2 (500 ms), `emphasized` | (gleicher Übergang) |
| Vers einblenden | Medium 4 (400 ms), `standard` | Short 4 (200 ms), `standard` |

Die Zuordnung der Federn zu diesen Dauern ist unsere Näherung für das Web. Auf Android gelten immer die Federn.

## Übergänge zwischen Screens

M3 kennt vier Übergangsmuster. Täglich Brot nutzt sie so:

| Muster | Wann | Beispiel |
| --- | --- | --- |
| **Container Transform** | Ein Element wird zum neuen Screen | Vers-Karte → Vers-Detail |
| **Shared Axis (X)** | Vor und zurück in einer Abfolge | Onboarding-Schritte, Einstellungen → Unterseite |
| **Fade Through** | Zwischen Bereichen ohne Bezug | Sperrbildschirm → Lese-Ansicht |
| **Fade** | Etwas erscheint auf dem aktuellen Screen | Dialog, Snackbar, Menü |

**Sonderfall Pausen-Screen:** Er erscheint, wenn jemand Instagram & Co. öffnet. Er blendet mit `slowEffects` (Web: Long 2, `standard`) über die ganze Fläche ein, ohne Rutschen oder Zoomen. Erst danach startet der Atem-Ring, und der Vers blendet mit `slowEffects` ein. Der Vers erscheint immer als Ganzes, ohne Schreibmaschinen-Effekt und nicht Wort für Wort.

## Der Atem-Ring (bewusste Ausnahme)

Atmen ist kein UI-Zustand, darum folgt der Ring nicht den M3-Dauern:

- Innerer Kreis: 4 s größer, 6 s kleiner, Kurve `cubic-bezier(0.4, 0, 0.2, 1)` (weich an beiden Enden, wie ein Atemzug).
- Äußerer Ring: läuft gleichmäßig (`linear`) über die ganze Pause.
- Der Wechsel zwischen »Einatmen« und »Ausatmen« blendet mit `fastEffects` (Web: Short 3).

## Weniger Bewegung

- Android: Hat jemand in den Bedienungshilfen »Animationen entfernen« eingeschaltet, oder steht die Animationsgeschwindigkeit auf 0, dann gibt es nur Ein- und Ausblenden. Im Web gilt dasselbe bei `prefers-reduced-motion: reduce`.
- Der Atem-Ring bewegt sich dann nicht. Es wechseln nur der Text »Einatmen« / »Ausatmen« und die Restzeit.
- Bewegung wird nie durch etwas Lauteres ersetzt, also nicht durch Blinken oder Vibration.

## Was es nicht gibt

- Nachfedern (Bounce) bei Buttons, Karten oder Screens
- Parallax, Scroll-Animationen, Elemente, die beim Scrollen hereinfliegen
- Konfetti, Feuerwerk oder springende Zahlen beim Streak. Die neue Zahl blendet mit `defaultEffects` ein, das Häkchen füllt sich mit `fastEffects`.
- Lade-Spinner, wenn der Inhalt in unter 300 ms da ist. Bei längerer Ladezeit ein Platzhalter in der Form des Inhalts (`surface-container-high`), ohne Schimmer-Effekt.
