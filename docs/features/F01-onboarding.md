# F01 · Onboarding (»Schnell eingerichtet«)

Folie 8: »Apps auswählen, Lesezeit festlegen, Sperre einschalten. Fertig.«

## Ablauf

Erscheint beim ersten Start (`onboarding_done == false`) nach dem Splash. Schritte mit Shared Axis X, Zurück-Pfeil ab Schritt 2, Fortschritt auf den Schritten 2–5 als »Schritt 1 von 4« … »Schritt 4 von 4« in `label-medium` (Willkommen und Fertig ohne Zähler).

| # | Screen | Inhalt | Weiter |
| --- | --- | --- | --- |
| 1 | Willkommen | Sekundärlogo (aus `brand/`) auf `surface`, darunter `display-small` »Was wirklich satt macht.«, Vers Mt 4,4 als `TbVerseCard` hero, Text »Täglich Brot sperrt Apps wie Instagram, bis du heute in der Bibel gelesen hast.« | filled »Los geht's« |
| 2 | Apps auswählen | F02 eingebettet. Hinweis »Du kannst das jederzeit ändern.« | filled »Weiter« (auch mit 0 Apps erlaubt; dann Hinweis »Ohne gesperrte Apps ist die Sperre aus.«) |
| 3 | Lesezeit | `headline-medium` »Wie lange willst du am Tag lesen?«, `TbSegmentedButton` 1/5/10/25 (Standard 5), Überschrift »Lesezeit pro Tag (Minuten)« | filled »Weiter« |
| 4 | Startpunkt | »Wo willst du anfangen?« Zwei Optionen als Liste: »Am Anfang (1. Mose 1)« (Standard, gewählt), »Selbst wählen« → Buch- und Kapitelauswahl (gleiche Komponente wie in F07) | filled »Weiter« |
| 5 | Sperre einschalten | Prominent Disclosure (`TbDisclosure`, Text siehe unten). »Zustimmen« öffnet die Systemeinstellung der Bedienungshilfe. »Nicht jetzt« überspringt | – |
| 6 | Fertig | Wenn Bedienungshilfe an: `check_circle`, »Alles bereit.«, »Ab jetzt wartet dein Brot für heute, bevor Instagram öffnet.« Sonst: `TbStatusCard` Fehler + Text »Du kannst die Sperre später in den Einstellungen einschalten.« | filled »Zur Startseite« → `onboarding_done = true` |

Bei Rückkehr aus der Systemeinstellung (`onResume`) prüft Schritt 5, ob der Service aktiv ist, und geht automatisch zu Schritt 6.

## Prominent Disclosure (Pflichttext, Google-Play-Vorgabe)

Muss **in der App**, **vor** dem Öffnen der Systemeinstellung, **getrennt** von anderen Hinweisen erscheinen und eine aktive Zustimmung verlangen. Wortlaut (nicht kürzen):

> **Täglich Brot braucht die Bedienungshilfe**
>
> Damit Täglich Brot gesperrte Apps erkennen kann, nutzt die App die Bedienungshilfe-Schnittstelle (AccessibilityService) von Android.
>
> **Was die App damit tut:** Sie erfährt, welche App gerade geöffnet wird. Ist es eine App, die du gesperrt hast, und hast du heute noch nicht gelesen, zeigt Täglich Brot den Sperrbildschirm. Nur wenn du ein Tageslimit einstellst, misst sie auch, wie lange deine gesperrten Apps heute zusammen offen waren.
>
> **Was die App nicht tut:** Sie liest keine Inhalte von Bildschirmen, keine Eingaben, keine Nachrichten und keine Passwörter. Sie speichert nicht, welche Apps du wann benutzt. Für ein Tageslimit merkt sie sich nur eine Summe für heute, ohne App-Namen. Es werden keine Daten an irgendjemanden gesendet – die App hat keinen Internetzugang.
>
> Du kannst die Bedienungshilfe jederzeit in den Android-Einstellungen wieder ausschalten.
>
> Buttons: **Zustimmen** · Nicht jetzt

Nach »Zustimmen« wird `disclosure_accepted_at` gesetzt und `Settings.ACTION_ACCESSIBILITY_SETTINGS` geöffnet. Vorher ein kurzer Hinweis-Screen (Bottom-Sheet) mit Anleitung: »Tippe auf ›Installierte Apps‹ (oder ›Heruntergeladene Apps‹) → ›Täglich Brot‹ → einschalten.«

## Sonderfälle

- **Eingeschränkte Einstellungen (Android 13+):** Bei Installation außerhalb des Play Store (F-Droid, APK) sperrt Android die Bedienungshilfe als »eingeschränkte Einstellung«. Erkennen über `PackageManager.getInstallSourceInfo` (API 30+) bzw. fehlgeschlagene Aktivierung; dann Anleitung zeigen: »Öffne App-Info → ⋮ → ›Eingeschränkte Einstellungen zulassen‹« mit Button zu `ACTION_APPLICATION_DETAILS_SETTINGS`.
- **Erweiterter Schutz (Advanced Protection, ab Android 17):** Ist er aktiv, lässt Android Bedienungshilfen, die keine Accessibility-Tools sind, nicht zu und **entzieht** sie bereits eingeschalteten Apps. Erkennen über `AdvancedProtectionManager.isAdvancedProtectionEnabled()` (nur auf API-Stufen, die es haben; Berechtigung `QUERY_ADVANCED_PROTECTION_MODE` laut aktueller Doku prüfen und, falls nötig, in die Manifest-Allowlist aufnehmen). Die App zeigt dann `advanced_protection` (vor der Einrichtung) bzw. `advanced_protection_revoked` (Sperre war an) statt der Hersteller-Meldung `oem_killed`, und funktioniert als Lese-App weiter. `isAccessibilityTool` wird dafür **nicht** gesetzt.
- Onboarding abbrechen (App schließen): Beim nächsten Start geht es beim zuletzt offenen Schritt weiter; bereits gesetzte Werte bleiben.

## Akzeptanzkriterien

- [x] Erster Start zeigt Schritt 1; nach Abschluss nie wieder (außer nach Löschen der App-Daten). *(Nachweis: `OnboardingTest.completeRunWithSimulatedService`, Start in `TbNavHost`)*
- [x] Der Disclosure-Text erscheint wörtlich wie oben und vor jedem Öffnen der Bedienungshilfe-Einstellung, auch wenn sie später aus den Einstellungen oder der Startseite angestoßen wird, solange `disclosure_accepted_at == 0`. *(Nachweis: `OnboardingTest`, Startseite führt immer über den Hinweis)*
- [x] »Nicht jetzt« führt ohne Systemeinstellung weiter; die App ist voll als Lese-App nutzbar. *(Nachweis: `OnboardingTest.notNowSkipsSystemSettingsAndShowsLaterHint`)*
- [ ] Nach Aktivierung in der Systemeinstellung und Zurück erkennt Schritt 5 den aktiven Service innerhalb von 1 s. → manuell, `docs/testplan.md`
- [ ] Alle Schritte funktionieren im Querformat und mit TalkBack (Reihenfolge: Titel, Inhalt, Button). → manuell, `docs/testplan.md`
- [x] UI-Test: kompletter Durchlauf mit simuliertem Service-Status. *(Nachweis: `OnboardingTest.completeRunWithSimulatedService`)*
