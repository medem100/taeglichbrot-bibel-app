# CLAUDE.md – Täglich Brot (Android)

Du baust **Täglich Brot**, eine produktionsreife Android-App für den Google Play Store. Sie sperrt Instagram, TikTok & Co., bis die Person heute ihre Lesezeit in der Bibel (Luther 1912, offline) geschafft hat. Danach sind alle Apps bis Mitternacht frei.

Diese Datei ist dein Einstieg. Die Spec ist verbindlich. Rangfolge: `docs/` gilt für Verhalten, Abläufe, Texte und Technik; `design/` gilt nur für das Aussehen (Details und veraltete Stellen in `docs/04-design-system.md`, D34). Wenn Code und Spec sich widersprechen, gilt die Spec. Wenn die Spec eine Lücke hat, triff die einfachste Entscheidung, die zu den Grundsätzen passt, und trag sie in `docs/01-entscheidungen.md` ein (neuer Eintrag, Status »vorläufig«).

## Lesereihenfolge

1. `docs/00-ueberblick.md` – Was, für wen, was nicht
2. `docs/01-entscheidungen.md` – Festgelegte Entscheidungen (nicht neu verhandeln)
3. `docs/05-geschaeftsregeln.md` – Tag, Timer, Serie, Joker, Mitternacht. **Das Herz der App.**
4. `docs/02-architektur.md` und `docs/03-datenmodell.md`
5. `docs/04-design-system.md` und `design/README.md` (Original-Leitfaden mit `design/tokens.json`)
6. `docs/features/F*.md` – je Feature Verhalten und Akzeptanzkriterien
7. `docs/06-texte.md` – alle UI-Texte (Quelle für `strings.xml`)
8. `docs/07-qualitaet.md`, `docs/08-play-store.md`, `docs/09-release-ci.md`
9. `TASKS.md` – **Arbeite die Aufgaben in dieser Reihenfolge ab.**

## Arbeitsweise

- Arbeite `TASKS.md` von oben nach unten ab. Hak erledigte Aufgaben ab (`- [x]`). Eine Aufgabe ist erst erledigt, wenn ihre Akzeptanzkriterien erfüllt sind und `./gradlew check` grün ist.
- Ein Commit pro Aufgabe (oder kleiner), Nachricht auf Englisch im Conventional-Commits-Stil: `feat(reader): pause timer when app leaves foreground`.
- Schreib Tests vor oder mit dem Code. Die Logik in `:core:domain` hat 100 % Abdeckung der Regeln aus `docs/05-geschaeftsregeln.md` (jede Regel-ID R-xx hat mindestens einen Test, der die ID im Namen trägt).
- Keine neuen Abhängigkeiten außerhalb von `docs/02-architektur.md` ohne Eintrag in `docs/01-entscheidungen.md`. Nie proprietäre SDKs (kein Firebase, keine Google Play Services, keine Analytics). Die App muss später auf F-Droid bauen können.
- Netzwerk: Die App hat **keine** `INTERNET`-Permission. Das ist ein Test (siehe `docs/07-qualitaet.md`).
- Lizenz MPL-2.0 (D10): Jede neue Quelldatei (Kotlin, Gradle-Skripte, XML-Ressourcen mit Logik) beginnt mit dem Kopfkommentar
  `This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.` (ktlint/Spotless-Regel, damit es geprüft wird).
- Alle Texte kommen aus `strings.xml` (Deutsch, `values/`). Keine hartcodierten Strings in Compose.
- Farben, Schriften, Formen, Abstände nur aus dem Theme (`:core:designsystem`). Kein `Color(0xFF…)` außerhalb von `Color.kt`.
- Icons nur aus der Icon-Liste in `docs/04-design-system.md` (Material Symbols Rounded als Vektor-Drawables). Auf iOS dieselbe Liste als SF Symbols (D85, `TbIcon.symbol`).

## Prüfen, was du nicht selbst prüfen kannst

In deiner Umgebung gibt es keinen Emulator und kein Gerät. Deshalb:

1. **Fertig heißt:** `./gradlew check` lokal grün **und** der CI-Lauf auf GitHub grün. Push auf einen Branch `task/Txx`, dann `gh run watch` und bei Fehlern `gh run view --log-failed`. Erst danach abhaken und nach `main` mergen (Pull Request, kein direkter Push auf `main`).
2. Instrumentierte Tests (`connectedDebugAndroidTest`) laufen nur in CI. Schreib sie trotzdem vollständig.
3. Optik prüfst du mit Roborazzi-Screenshots (JVM). Die Bilder liegen unter `*/src/test/snapshots/`; schau sie dir an, bevor du eine UI-Aufgabe abhakst.
4. Kriterien, die ein echtes Gerät brauchen (Zeiten in ms auf Pixel 6, Macrobenchmark-Werte, Hersteller-Geräte, TalkBack-Durchlauf, Accessibility Scanner, Mitternacht real), hakst du **nicht** ab. Trag sie in `docs/testplan.md` unter »Manuell offen« ein, mit Verweis auf das Kriterium.
5. **Halt nach jedem Meilenstein** (M0 … M6): Schreib André eine kurze Zusammenfassung (was fertig ist, was manuell zu prüfen ist, welche Debug-APK aus CI er installieren soll) und warte auf sein Okay, bevor du den nächsten Meilenstein beginnst.
6. Fehlt eine Eingabe (Bibel-ZIP, Logos, Fonts, Repo-URL), mach mit Platzhaltern nach den Regeln in `TASKS.md` weiter und liste die fehlenden Dinge in der Meilenstein-Zusammenfassung.

## Befehle

```bash
./gradlew assembleDebug            # Debug-Build
./gradlew check                    # Unit-Tests, Lint, Detekt, ktlint
./gradlew connectedDebugAndroidTest # UI-Tests auf Emulator/Gerät
./gradlew :tools:bible-import:run  # Bibel-Datenbank neu erzeugen (nur bei Bedarf)
bundle exec fastlane internal      # Release in den internen Test-Track (nur CI)
```

## iOS (ab Meilenstein I0)

Spec: `docs/10-ios.md`, Aufgaben I00 … I64 in `TASKS.md`. Zusätzlich zu den Regeln oben:

- **Ein Branch `main` (D78):** Seit I64 (02.12.2026) ist `ios` in `main` gemergt. Aufgaben-Branches zweigen von `main` ab, PRs gehen nach `main` (Merges nach `main` nur mit Andrés Freigabe, außer er erlaubt es für einen Meilenstein). Android-Tags `v*` und iOS-Tags `ios-v*` werden von `main` gesetzt.
- Es gibt keinen Mac (D58). Alles mit Xcode läuft im CI-Job `ios` auf macOS-Runnern. Fertig heißt dort zusätzlich: Job `ios` grün, Snapshot-PNGs aus dem Artefakt (`gh run download`) angesehen.
- CI-Ablauf (D56): als Entwurf pushen (keine CI), zum Prüfen »ready for review«. Am Meilensteinende `gh workflow run CI --ref ios` und `gh workflow run iOS --ref ios` und beide abwarten, bevor die Zusammenfassung an André geht.
- Geteilte Logik nur in `commonMain` der KMP-Module, ohne Android- und iOS-Typen (D59). Android darf durch den Umbau nicht schlechter werden: alle bestehenden Tests bleiben grün.
- Swift-Dateien beginnen mit dem MPL-Kopf als `//`-Kommentar (SwiftLint `file_header`). Texte nur aus `Localizable.xcstrings`, Farben, Schriften und Abstände nur aus `TbTokens.swift`; beide sind generiert (D66) und werden nie von Hand bearbeitet.
- Die Shield- und Monitor-Erweiterungen linken `TbShared` nicht und lesen nur die App-Group-Daten.
- Statt einer Debug-APK nennt die Meilenstein-Zusammenfassung den TestFlight-Build.
- Nicht erlaubt auf iOS: Netzwerkcode (D74), weitere Entitlements als Family Controls und App Groups, Benachrichtigungen außer der einen aus RI04, Analytics/Crash-SDKs, Swift-Pakete außer `swift-snapshot-testing` ohne Eintrag in `docs/01-entscheidungen.md`.

## Dinge, die du nicht tun darfst

- `QUERY_ALL_PACKAGES`, `SYSTEM_ALERT_WINDOW`, `PACKAGE_USAGE_STATS`, `INTERNET` oder Device-Admin anfordern.
- Im Accessibility Service Fensterinhalte lesen (`canRetrieveWindowContent` bleibt `false`).
- `isAccessibilityTool="true"` setzen. Die App ist kein Bedienungshilfe-Werkzeug.
- Dynamic Color einschalten.
- Emojis, Stockfotos oder Brot-Wortspiele in die Oberfläche bringen.
- Den Namen »Unser tägliches Brot« verwenden (fremde Marke, siehe `TRADEMARK.md`).
- Dateien unter `brand/` verändern oder neu zeichnen. Logos werden nur übernommen.
