# 08 · Google Play Store

Stand der Vorgaben: November 2026. Vor dem Einreichen gegen die aktuellen Richtlinien in der Play Console prüfen.

## Pflichten im Überblick

| Thema | Was zu tun ist | Wer |
| --- | --- | --- |
| Entwicklerkonto | Privates Konto anlegen (25 USD einmalig), Identität bestätigen | André |
| Target API | Neue Apps und Updates müssen seit 31.08.2026 mindestens API 36 targeten | Code (D14) |
| Geschlossener Test | Privates Konto nach 13.11.2023: ≥ 12 Tester, **14 Tage ununterbrochen** eingetragen, dann Produktionszugang beantragen. Tester sollen die App wirklich nutzen | André |
| Accessibility-Erklärung | Formular »Accessibility API« in der Play Console (App ist **kein** Accessibility Tool) | André, Texte unten |
| Prominent Disclosure | In der App vor dem Einschalten (F01), Video davon für die Erklärung | Code + André |
| Datensicherheit | Formular ausfüllen (unten) | André |
| Datenschutzerklärung | Öffentliche URL `https://medem100.github.io/taeglichbrot-bibel-app/datenschutz/` (GitHub Pages aus `site/datenschutz.md`, D76) | Code + André |
| Inhaltsbewertung | IARC-Fragebogen: keine Gewalt, kein Glücksspiel, keine Nutzerinteraktion → USK 0 / PEGI 3 erwartet | André |
| Zielgruppe | **13 Jahre und älter** (13–15, 16–17, 18+). Nicht »unter 13« wählen, sonst gilt die Familien-Richtlinie mit zusätzlichen Auflagen | André (D38, fest) |
| Länder | Nur **Deutschland, Österreich, Schweiz** (D37). Keine USA (dort Altersgesetze für App Stores, die eine Google-Play-Bibliothek erfordern würden, siehe D16) | André |
| Händlerstatus (EU) | In der Play Console erklären: »kein Händler« (Privatperson, keine Einnahmen). Ändert sich bei Premium-Verkäufen | André |
| Datensicherheit + Backup | Vor dem Ausfüllen in der Formular-Hilfe prüfen, wie Android Auto Backup eingeordnet wird | André |
| App-Kategorie | Bücher & Nachschlagewerke (Alternative: Lifestyle) | André |
| Werbung | »Enthält keine Werbung« | André |

## Accessibility-Erklärung (Textvorschlag für die Play Console)

**Kernfunktion, die die API braucht:**
> Täglich Brot ist eine Bildschirmzeit-App für das tägliche Bibellesen. Nutzer wählen selbst Apps aus (z. B. Instagram, TikTok), die gesperrt werden, bis sie ihre selbst gewählte tägliche Lesezeit in der Bibel erreicht haben. Die AccessibilityService-API wird ausschließlich genutzt, um zu erkennen, welche App in den Vordergrund kommt (Event TYPE_WINDOW_STATE_CHANGED, Feld packageName). Ist es eine vom Nutzer gesperrte App, zeigt Täglich Brot einen eigenen Sperrbildschirm. Stellt der Nutzer freiwillig ein Tageslimit ein (standardmäßig aus), misst die App mit denselben Ereignissen, wie lange die gesperrten Apps heute zusammen im Vordergrund waren, und sperrt sie nach Ablauf des Limits.

**Warum keine andere API:**
> UsageStatsManager liefert den Vordergrundwechsel nur verzögert und per Abfrage; damit würde die gesperrte App sichtbar starten, bevor der Sperrbildschirm erscheint. Ein Overlay (SYSTEM_ALERT_WINDOW) wäre eine weitere sensible Berechtigung. Die AccessibilityService-API ist die einzige Schnittstelle, die den App-Wechsel sofort meldet, ohne Bildschirminhalte zu lesen.

**Welche Daten:**
> Nur der Paketname der App im Vordergrund, nur im Arbeitsspeicher, nicht gespeichert, nicht übertragen. Nur bei eingeschaltetem Tageslimit speichert die App auf dem Gerät eine einzige Summe für den heutigen Tag, ohne App-Namen; sie wird nicht übertragen und nicht gesichert. canRetrieveWindowContent ist false. Die App hat keine INTERNET-Berechtigung.

**Video (Pflicht, P1):** Bildschirmaufnahme (≤ 2 min), mit deutschen Untertiteln, auf YouTube »nicht gelistet« hochladen und Link eintragen. Google verlangt Zustimmungs- **und** Ablehnungsweg:

1. App frisch installiert starten → Onboarding bis zum Hinweis.
2. Hinweistext vollständig und langsam zeigen (falls er scrollt, langsam scrollen).
3. **Ablehnung:** »Nicht jetzt« → Fertig-Screen mit Hinweis → Startseite mit Fehler-Karte »Sperre ist aus«.
4. **Hinweis erneut erreichen:** »Einschalten« auf der Fehler-Karte → derselbe Hinweis erscheint wieder.
5. **Zustimmung:** »Zustimmen« → Anleitung → Android-Einstellung → Täglich Brot einschalten → zurück.
6. **Kernfunktion:** Gesperrte App öffnen → Sperrbildschirm → »Jetzt lesen« → Timer läuft (Ziel 1 Minute) → »Geschafft« → gesperrte App öffnet direkt.
7. Untertitel an der Stelle: »Täglich Brot erfährt nur, welche App geöffnet wird. Es liest keine Inhalte.«

Für das Video eine echte Social-Media-App verwenden ist erlaubt (es ist kein Store-Bild); alternativ Testapp A.

**Store-Beschreibung** muss die Nutzung erwähnen (steht in `fastlane/metadata/android/de-DE/full_description.txt`).

## Datensicherheit (Data Safety)

- Erhebt die App Nutzerdaten? **Nein.** (Paketnamen, Lesedaten und die Tagessumme für das Tageslimit bleiben nur auf dem Gerät; laut Google gilt Verarbeitung ausschließlich auf dem Gerät nicht als »Erhebung«.)
- Teilt die App Daten? **Nein.**
- Verschlüsselung bei Übertragung: nicht zutreffend (keine Übertragung).
- Löschung: Nutzer können alle Daten löschen, indem sie die App-Daten löschen oder die App deinstallieren.

## Store-Eintrag

Texte liegen in `fastlane/metadata/android/de-DE/` (F-Droid-kompatibel):

- `title.txt` (≤ 30 Zeichen): Täglich Brot – Bibel jeden Tag
- `short_description.txt` (≤ 80 Zeichen)
- `full_description.txt` (≤ 4000 Zeichen)
- `images/icon.png` 512 × 512, `images/featureGraphic.png` 1024 × 500 (Gold auf Waldgrün, Sekundärlogo + Slogan), `images/phoneScreenshots/` 4–8 Bilder (echte Screens aus der App, echte Verse, echte Zahlen; Reihenfolge wie die Folien: Sperrbildschirm, Lesen, Startseite, Einrichten, Einstellungen)

Screenshots automatisiert erzeugen mit Roborazzi und Demo-Daten (Serie 8, Johannes 3): `StoreScreenshotTest` je Feature, neu aufnehmen mit `./gradlew recordRoborazziDebug --tests "*StoreScreenshotTest*"`. Feature-Grafik: `tools/store/feature-graphic.sh` (ffmpeg). **Keine fremden Marken (P3):** Auf dem Sperrbildschirm und in der App-Auswahl stehen in Store-Bildern nur Fantasie-Apps mit neutralen Icons (z. B. »Feed«, »Clips«, »Chat« aus `:testapps:blocked`), nie Instagram, TikTok oder deren Logos. In der Beschreibung bleiben Markennamen nur beschreibend (»Apps wie Instagram«).

## Ablauf bis zur Veröffentlichung

1. Konto anlegen, App »Täglich Brot« mit Paket `dev.soltau.taeglichbrot` anlegen, Play App Signing aktivieren.
2. Erstes AAB manuell in den **internen Test** hochladen (nötig, damit Fastlane später hochladen darf). Service-Account für Fastlane anlegen (Google Cloud → Play Console API) und JSON als GitHub-Secret hinterlegen.
3. Datenschutz-URL, Datensicherheit, Inhaltsbewertung, Zielgruppe, Accessibility-Erklärung + Video ausfüllen.
4. **Geschlossener Test** mit 15–20 Testern (Puffer) starten, 14 Tage. Tester über Google-Gruppe einladen; um echte Nutzung bitten.
5. Produktionszugang beantragen (Fragen zu Test, Feedback, Bereitschaft beantworten).
6. Produktion: gestaffelter Rollout 20 % → 100 %.

Zeitbedarf ab fertigem Build: realistisch 3–4 Wochen.

## Zielgruppe (entschieden, D38)

Play-Zielgruppe **13 Jahre und älter** (13–15, 16–17, 18+). Das Design System nennt 10–28 Jahre; für Unter-13-Jährige würden die Familien-Richtlinien gelten, die mit einer Bedienungshilfe-Sperre riskant sind. Store-Texte und Screenshots richten sich deshalb nicht an Kinder.
