# F02 · App-Auswahl

Folie 8: »Alle Apps mit Suche, ablenkende oben.«

## Verhalten

- Liste aller **startbaren** Apps (`PackageManager.queryIntentActivities(Intent(ACTION_MAIN).addCategory(CATEGORY_LAUNCHER), 0)`), je Paket ein Eintrag, Name über `loadLabel`, echtes Icon über `loadIcon`. Laden im Hintergrund (`Dispatchers.IO`), Icons als `ImageBitmap` mit 40 dp gecacht. Während des Ladens Platzhalter-Zeilen in `surfaceContainerHigh` (kein Spinner, kein Schimmer) – erst nach 300 ms zeigen.
- Abschnitt **»Oft ablenkend«** oben (Gruppenüberschrift), darunter **»Alle Apps«** alphabetisch (`Collator` Deutsch). Eine App steht nur in einem Abschnitt.
- **Nichts ist vorausgewählt** (D22).
- Suchfeld oben (M3 `SearchBar` oder `OutlinedTextField` mit `search`-Icon, `close` zum Leeren), filtert beide Abschnitte nach Namen (Groß/Klein und Umlaute egal, `contains`).
- Zeile: `TbAppRow`. Antippen schaltet die Checkbox um. Änderungen gelten sofort (kein Speichern-Button).
- Unten fixiert (nur im Onboarding): filled »Weiter«. In den Einstellungen: TopAppBar »Gesperrte Apps« mit Zurück-Pfeil, Titel zeigt Anzahl als Untertitel »4 ausgewählt«.

## »Oft ablenkend« – Paketliste

Datei `feature/apps/src/main/res/raw/distracting_packages.txt` (eine Zeile pro Paket, Kommentar mit `#`), nur angezeigt, wenn installiert:

```
com.instagram.android
com.instagram.barcelona        # Threads
com.zhiliaoapp.musically       # TikTok
com.ss.android.ugc.trill       # TikTok (Asien)
com.google.android.youtube
com.facebook.katana
com.facebook.lite
com.twitter.android            # X
com.snapchat.android
com.reddit.frontpage
com.pinterest
tv.twitch.android.app
com.netflix.mediaclient
com.amazon.avod.thirdpartyclient   # Prime Video
com.disney.disneyplus
com.discord
com.tumblr
com.bereal.ft
com.linkedin.android
```

## Nicht auswählbar (nie in der Liste)

- Täglich Brot selbst
- Alle Launcher (`CATEGORY_HOME`-Auflösung)
- Telefon/Dialer (Standard-Dialer-Paket), Notruf, Kontakte
- Android-Einstellungen (`com.android.settings` und Hersteller-Pendants, über `Settings.ACTION_SETTINGS`-Auflösung)
- Systemoberfläche (`com.android.systemui`)
- Standard-SMS-App (`Telephony.Sms.getDefaultSmsPackage`) – Notfälle
- Die aktive Tastatur (IMEs)

Diese Regel liegt als reine Funktion `isSelectable(packageName, systemRoles)` in `:core:domain` (mit Test). Der Service prüft dieselbe Ausschlussliste zusätzlich (Schutz, falls ein Import solche Pakete enthält).

## Akzeptanzkriterien

- [ ] Mit 150 installierten Apps erscheint die Liste in < 500 ms (Pixel 6 oder vergleichbar), Scrollen ohne Ruckeln (keine Frames > 32 ms im Macrobenchmark). → manuell, `docs/testplan.md`
- [x] Bekannte ablenkende Apps stehen oben, keine ist vorausgewählt. *(Nachweis: `AppsTest.distractingFirstNothingPreselectedAndSearchFilters`)*
- [x] Suche »insta« findet Instagram; »tik« findet TikTok; »yöu« findet nichts, »you« findet YouTube. *(Nachweis: `AppSelectionTest.searchIgnoresCaseButNotUmlauts`)*
- [x] Ausgeschlossene Pakete erscheinen nie. *(Nachweis: `AppSelectionTest.excludedPackagesAreNeverSelectable`)*
- [x] Deinstallierte Apps verschwinden aus `locked_packages` beim nächsten Öffnen der Liste und beim App-Start. *(Nachweis: `AppsTest.toggleAppliesImmediatelyAndUninstalledAppsAreRemoved`, `LockedPackagesCleanupTest`, Aufruf in `TaeglichBrotApp`)*
- [x] TalkBack liest »Instagram, Kontrollkästchen, nicht aktiviert«. *(Nachweis: `AppsTest.rowIsCheckboxForTalkBackAndScreenshot` (Semantik); TalkBack selbst: Testplan)*
