# F11 · Tageslimit (Android und iOS)

Freiwilliges Limit dafür, wie lange die gewählten Apps nach dem Lesen am Tag offen sein dürfen. Regeln: R27–R33 in `docs/05-geschaeftsregeln.md`, iOS zusätzlich RI08–RI10 in `docs/10-ios.md`.

## Einstellung

In den Einstellungen, Gruppe »Sperre«, unter »Lesezeit pro Tag«:

- »Limit pro Tag (Minuten)«: `TbSegmentedButton` Aus · 15 · 30 · 60 · 120. **Standard: Aus**, auch nach einem Update. Mit »Aus« verhält sich die App genau wie ohne dieses Feature, und es wird keine App-Zeit gemessen.
- Nur wenn ein Limit gewählt ist, darunter »Wenn das Limit erreicht ist«: »Nochmal lesen« (Standard) oder »Gesperrt bleiben«.
- Änderungen gelten sofort, auch Lockerungen (D94). Das Onboarding fragt nicht danach.

## Ablauf

1. Tagesziel gelesen → alle gewählten Apps zusammen sind für das Limit frei.
2. Limit aufgebraucht → Sperrbildschirm, auch wenn die App gerade offen ist.
3. »Nochmal lesen«: ab jetzt eine volle Lesezeit lesen → wieder ein volles Limit, beliebig oft. »Gesperrt bleiben«: gesperrt bis Mitternacht, Weiterlesen ist möglich, gibt aber keine Zeit.
4. Die Notfall-Pause bleibt in beiden Modi einmal am Tag möglich (R13).

Beispiel (Lesezeit 5, Limit 30): 10 Minuten am Stück lesen → 30 Minuten frei, nicht 60. Nach 30 Minuten gesperrt. Noch einmal 5 Minuten lesen → wieder 30 Minuten.

## Anzeige

| Ort | Android | iOS |
| --- | --- | --- |
| Startseite, frei | »Noch 18 von 30 Minuten« | »Limit: 30 Minuten am Tag« (die App erfährt die genutzte Zeit nicht) |
| Startseite, Limit erreicht | »Limit erreicht« mit Restlesezeit oder »Morgen geht es weiter« | ebenso |
| Sperrbildschirm / Shield | eigener Titel; »Jetzt lesen« nur bei »Nochmal lesen« | ebenso |
| Lese-Ansicht | Der Timer der neuen Runde beginnt erst nach dem Limit, bei 0. Banner nach jeder Runde | ebenso |

Bei »Gesperrt bleiben« ist auf Android »Zum Startbildschirm« der Filled-Button, auf iOS schließt der Hauptbutton des Shields. Gold steht nur, wenn die Apps frei sind.

## Android: Zeitmessung

- Der bestehende Accessibility Service misst selbst, ohne neue Berechtigung (kein `PACKAGE_USAGE_STATS`) und ohne Fensterinhalte.
- Gezählt wird, solange das zuletzt gesehene Paket gewählt ist und der Bildschirm an ist, mit `elapsedRealtime`. Ende bei App-Wechsel, Startbildschirm, Bildschirm aus und beim Wechsel zu Täglich Brot. Die eigene App muss dafür erfasst werden; bisher ignoriert der Service sie.
- Gespeichert alle 15 s und beim Ende des Abschnitts, außerhalb des Main-Threads. Um Mitternacht wird geteilt.
- Der geplante Check (R14) berücksichtigt auch das Ende des Limits.
- Split-Screen und Bild-in-Bild bleiben eine bekannte Grenze (D35).

## Datenschutz

- Gespeichert wird nur eine Summe für den heutigen Tag, ohne App-Namen, in `device_state` (nicht im Backup, nicht im Export).
- Der Hinweis zur Bedienungshilfe (F01) nennt die Messung. Wer ihm in der alten Fassung zugestimmt hat, sieht ihn beim ersten Einschalten des Limits erneut; ohne Zustimmung bleibt das Limit aus.
- Vor der Veröffentlichung anpassen: `site/datenschutz.md`, Store-Texte, Accessibility-Erklärung und Datensicherheit in `docs/08-play-store.md`.

## Akzeptanzkriterien

- [ ] Limit »Aus«: Alle bisherigen Tests bleiben unverändert grün, es wird keine Zeit gemessen (Android und iOS).
- [x] R27–R33 als Unit-Tests, inklusive des Beispiels oben. *(Nachweis: `LimitRulesTest`)*
- [ ] Android: Die offene App wird spätestens 5 s nach Erreichen des Limits gesperrt. → Gerät, `docs/testplan.md`
- [ ] Android: Lesen in Täglich Brot, Startbildschirm und ausgeschalteter Bildschirm zählen nicht als App-Zeit. → Gerät, `docs/testplan.md`
- [ ] Einstellungen, Startseite, Sperrbildschirm und Lese-Ansicht in beiden Modi als UI-Tests und Screenshots.
- [ ] iOS: RI08–RI10 als Swift-Tests gegen `FakeLockController`.
- [x] Ein Backup ohne Limit-Felder lässt sich importieren und ändert das Limit nicht. *(Nachweis: `BackupTest`)*
- [ ] Zeitmessung, Mitternacht und Pause auf echten Geräten. → manuell, `docs/testplan.md`
