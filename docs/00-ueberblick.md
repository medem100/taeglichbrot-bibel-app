# 00 · Überblick

## Produkt in einem Satz

Täglich Brot sperrt ablenkende Apps, bis man heute eine selbst gewählte Zeit in der Bibel gelesen hat. Danach ist bis Mitternacht alles frei.

> »Der Mensch lebt nicht vom Brot allein, sondern von einem jeglichen Wort, das durch den Mund Gottes geht.« – Matthäus 4,4 · Luther 1912

**Slogan:** »Was wirklich satt macht.«
**Sperrbildschirm:** »Dein Brot für heute wartet.«

## Zielgruppe

Gen Z und Gen Alpha (ca. 13–28 Jahre, Play-Zielgruppe siehe `08-play-store.md`), die mehr in der Bibel lesen und weniger scrollen wollen. Christlich geprägt, oft in Jugendgruppen. Nutzt Android, viel Instagram und TikTok.

## Kernablauf (aus den Werbefolien)

1. **Instagram öffnen** – man tippt wie immer auf eine gesperrte App.
2. **Kurz warten** – statt des Feeds erscheint der Sperrbildschirm.
3. **Lesezeit schaffen** – ein Kapitel lesen, bis der Timer voll ist.
4. **Frei bis Mitternacht** – alle Apps sind offen. Morgen geht's weiter.

## Umfang Version 1.0 (Android)

Alle Features aus den Werbefolien v5, jeweils mit eigener Feature-Spec:

| ID | Feature | Folie |
| --- | --- | --- |
| F01 | Onboarding: Apps auswählen, Lesezeit, Startpunkt, Sperre einschalten | 8 |
| F02 | App-Auswahl mit Suche, ablenkende Apps oben | 8 |
| F03 | Sperre über Bedienungshilfe (Accessibility Service) | 3, 8 |
| F04 | Sperrbildschirm mit »Jetzt lesen«, »Zum Startbildschirm«, Notfall-Pause | 5 |
| F05 | Lese-Ansicht: ganze Bibel offline, der Reihe nach, Timer läuft nur beim Lesen | 6 |
| F06 | Startseite: Status gesperrt/frei, Serie »Tage am Stück«, Joker, weiter bei … | 7 |
| F07 | Einstellungen: Apps, Lesezeit, Schriftgröße (4 Stufen), Hell/Dunkel/System, Lizenzen | 9 |
| F08 | Notfall-Pause: 5 Minuten, einmal am Tag | 5 |
| F09 | Backup: Android-Auto-Backup + Export/Import als Datei | – (Entscheidung) |
| F11 | Tageslimit (freiwillig, nach 1.0, D93) | – |
| F10 | App-Icon (adaptiv, themed ab Android 13), Splash mit Ring-Animation | 4 |

Querschnitt: Barrierefreiheit, Datenschutz (kein Konto, kein Server, keine Werbung), Hoch- und Querformat am Handy.

## Grundsätze

- **Freundlich, aber bestimmt.** Wer gehen will, darf gehen (»Zum Startbildschirm« ist immer da). Keine Schuldgefühle, keine Drohungen mit dem Verlust der Serie.
- **Kein Druck, keine Hürden beim Ausschalten.** Sperre, Apps und Lesezeit sind jederzeit änderbar. Die App lässt sich normal deinstallieren.
- **Alles bleibt auf dem Handy.** Kein Konto, kein Server, keine Werbung, kein Tracking, keine `INTERNET`-Permission.
- **Gold heißt »geschafft«.** Höchstens eine Gold-Fläche pro Screen (Design System).
- **Nur Gottes Wort steht in Serifenschrift** (Newsreader).

## Nicht in Version 1.0

- iOS (Schritt 2, siehe `10-ios.md`)
- Andere Übersetzungen als Luther 1912, andere Sprachen als Deutsch (Code ist i18n-fähig)
- Erinnerungs-Benachrichtigungen (bewusst nicht)
- Lesepläne, Notizen, Markierungen, Verse merken/teilen, Suche im Bibeltext
- Konto, Cloud-Sync, Statistiken über die Serie hinaus
- Tablet-Layouts (Tablets laufen, aber mit Handy-Layout)
- Atem-Ring / Pausen-Screen aus dem frühen Design-Konzept (`design/README.md`, Abschnitt »Offen«)
- Erkennung, ob wirklich gelesen wird (Inaktivität). Der Timer läuft, solange die Lese-Ansicht sichtbar ist.
- Zuverlässige Sperre in Split-Screen und Bild-in-Bild (D35).
