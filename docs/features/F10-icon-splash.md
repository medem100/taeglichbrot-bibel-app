# F10 · App-Icon und Splash

Folie 4: »Gold auf Waldgrün fällt zwischen allen anderen Apps auf. Beim Start füllt sich der Ring um das Korn.« – »Hell, dunkel und als einfarbiges Icon ab Android 13.«

## Voraussetzung

Die Logo-Dateien liegen in `brand/` (siehe `brand/README.md`). Sie werden **nicht neu gezeichnet**, nur in Android-Formate übertragen (SVG → Vector Drawable mit Android Studio »Vector Asset« oder `vd-tool`; Ergebnis visuell mit dem SVG vergleichen).

## App-Icon

- `mipmap-anydpi-v26/ic_launcher.xml` und `ic_launcher_round.xml`: `<adaptive-icon>` mit
  - `<background>`: Farbe `#12372A`
  - `<foreground>`: Zeichen (Ring + Korn) in Gold `#F2B705`, exakt in der 66-dp-Sicherheitszone des 108-dp-Rasters (Proportionen aus `brand/LOGOS-LEITFADEN.md`)
  - `<monochrome>`: gleiches Zeichen einfarbig (aus `taeglich-brot-zeichen-mono-weiss.svg`)
- Legacy-PNGs werden nicht benötigt (minSdk 26).
- Play-Store-Icon 512 × 512 PNG aus `brand/app-icon.svg` (32-bit, ohne Transparenz außen) → `fastlane/metadata/android/de-DE/images/icon.png`.

## Splash

- `Theme.TaeglichBrot.Starting` mit `windowSplashScreenBackground = #12372A`, `windowSplashScreenAnimatedIcon = @drawable/avd_splash`, `windowSplashScreenAnimationDuration = 800`, `postSplashScreenTheme`.
- `avd_splash`: Korn steht von Anfang an; der Ring zeichnet sich von 0° bis 250° (`trimPathEnd` 0 → 1), Interpolator `fast_out_slow_in`, 800 ms, einmal.
- Bei »Animationen entfernen« zeigt Android das Endbild.
- Splash nicht künstlich verlängern (»Ohne Werbung, ohne Wartezeit«): `setKeepOnScreenCondition` nur, bis die Einstellungen (DataStore) geladen sind, maximal 500 ms.

## Akzeptanzkriterien

- [ ] Icon in allen Masken (Kreis, Squircle, Quadrat) vollständig sichtbar, Ring nicht beschnitten. → manuell, `docs/testplan.md`
- [ ] Themed Icon ab Android 13 zeigt das einfarbige Zeichen. → manuell, `docs/testplan.md`
- [ ] Kaltstart bis erster Frame der Startseite < 800 ms auf Mittelklasse-Gerät (Macrobenchmark `StartupBenchmark`). → manuell, `docs/testplan.md`
