# 06 · Texte

Quelle für `values/strings.xml` (Schlüssel = linke Spalte). Ton nach `design/README.md` → »Sprache und Ton«: Du-Form, kurz, konkret, kein Kanzelton, kein Jugendslang, keine Emojis, Zahlen genau. `%1$s` = Text, `%1$d` = Zahl. Plurals als `<plurals>`.

## Allgemein

| Schlüssel | Text |
| --- | --- |
| `app_name` | Täglich Brot |
| `slogan` | Was wirklich satt macht. |
| `translation_name` | Luther 1912 |
| `verse_reference` | %1$s %2$d,%3$d · Luther 1912 |
| `chapter_title` | %1$s %2$d |
| `action_back` | Zurück |
| `action_cancel` | Abbrechen |
| `action_continue` | Weiter |

## Onboarding (F01)

| Schlüssel | Text |
| --- | --- |
| `onb_step` | Schritt %1$d von %2$d |
| `onb_welcome_body` | Täglich Brot sperrt Apps wie Instagram, bis du heute in der Bibel gelesen hast. |
| `onb_welcome_cta` | Los geht's |
| `onb_apps_title` | Welche Apps sollen warten? |
| `onb_apps_hint` | Du kannst das jederzeit ändern. |
| `onb_apps_none` | Ohne gesperrte Apps ist die Sperre aus. |
| `onb_goal_title` | Wie lange willst du am Tag lesen? |
| `goal_label` | Lesezeit pro Tag (Minuten) |
| `onb_start_title` | Wo willst du anfangen? |
| `onb_start_beginning` | Am Anfang (1. Mose 1) |
| `onb_start_choose` | Selbst wählen |
| `onb_done_title` | Alles bereit. |
| `onb_done_body` | Ab jetzt wartet dein Brot für heute, bevor Instagram öffnet. |
| `onb_done_later` | Du kannst die Sperre später in den Einstellungen einschalten. |
| `onb_done_cta` | Zur Startseite |
| `a11y_howto` | Tippe auf »Installierte Apps« (oder »Heruntergeladene Apps«), dann auf »Täglich Brot« und schalte es ein. |
| `restricted_settings` | Android blockiert die Bedienungshilfe für Apps, die nicht aus dem Play Store kommen. Öffne die App-Info, tippe oben rechts auf ⋮ und dann auf »Eingeschränkte Einstellungen zulassen«. |
| `advanced_protection` | Die Sperre ist auf diesem Handy nicht möglich, weil der erweiterte Schutz von Android aktiv ist. |

Disclosure-Text: wörtlich aus `features/F01-onboarding.md` (`disclosure_title`, `disclosure_body_1` … `disclosure_body_4`, `disclosure_accept` »Zustimmen«, `disclosure_decline` »Nicht jetzt«).

## Sperre (F03, F04, F08)

| Schlüssel | Text |
| --- | --- |
| `lock_app_waiting` | %1$s wartet |
| `lock_title` | Dein Brot für heute wartet. |
| `lock_remaining` (plurals) | one: Noch %1$d Minute lesen, dann ist alles frei bis Mitternacht. · other: Noch %1$d Minuten lesen, dann ist alles frei bis Mitternacht. |
| `lock_progress` | Heute schon %1$d von %2$d Minuten gelesen. |

Regel: `lock_progress` erscheint statt `lock_remaining`, sobald heute mindestens 1 volle Minute gelesen wurde. Da das Ziel dann immer ≥ 5 Minuten ist (bei Ziel 1 gibt es keine volle Minute vor »geschafft«), ist keine Pluralform nötig.
| `lock_read_now` | Jetzt lesen |
| `lock_emergency` | Notfall-Pause |
| `lock_emergency_used` | Notfall-Pause morgen wieder |
| `lock_home` | Zum Startbildschirm |
| `pause_dialog_title` | Notfall-Pause starten? |
| `pause_dialog_body` | Alle Apps sind 5 Minuten frei. Das geht einmal am Tag. |
| `pause_dialog_start` | Starten |
| `a11y_service_summary` | Zeigt den Sperrbildschirm vor gesperrten Apps. |
| `a11y_service_description` | Erkennt, wenn du eine von dir gesperrte App öffnest, und zeigt dann zuerst den Sperrbildschirm. Täglich Brot liest keine Bildschirminhalte und sendet keine Daten. |

## Status (F06, F07)

| Schlüssel | Text |
| --- | --- |
| `status_locked` (plurals) | one: 1 App wartet · other: %1$d Apps warten |
| `status_locked_body` (plurals) | one: Noch %1$d Minute lesen · other: Noch %1$d Minuten lesen |
| `status_free` | Frei bis Mitternacht |
| `status_free_body` (plurals) | one: Heute %1$d Minute gelesen · other: Heute %1$d Minuten gelesen |
| `status_pause` | Notfall-Pause |
| `status_pause_body` (plurals) | one: Noch %1$d Minute frei · other: Noch %1$d Minuten frei |
| `status_active` | Sperre ist aktiv |
| `status_off` | Sperre ist aus |
| `status_off_service` | Die Bedienungshilfe ist nicht eingeschaltet. |
| `status_off_switch` | Du hast die Sperre ausgeschaltet. |
| `status_off_noapps` | Du hast noch keine Apps ausgewählt. |
| `status_turn_on` | Einschalten |
| `status_choose_apps` | Apps auswählen |
| `oem_killed` | Android hat die Sperre beendet. Schalte sie wieder ein und nimm Täglich Brot von der Akku-Optimierung aus. |

## Serie (F06)

| Schlüssel | Text |
| --- | --- |
| `streak_label` (plurals) | one: Tag am Stück gelesen · other: Tage am Stück gelesen |
| `streak_zero` | Lies heute und starte deine Serie. |
| `joker_ready` | Joker bereit: Ein verpasster Tag unterbricht die Serie nicht. |
| `joker_used` | Joker genutzt · wieder bereit ab %1$s |
| `streak_record` (plurals) | one: Rekord: %1$d Tag · other: Rekord: %1$d Tage |
| `continue_at` | Weiter bei |
| `continue_tomorrow` | Morgen weiter bei |
| `read_now` | Jetzt lesen |
| `read_more` | Weiterlesen |

Datum im Joker-Text: kurzer Wochentag + Tag.Monat, `DateTimeFormatter.ofPattern("EEE, d.M.", Locale.GERMAN)` → »Mo., 7.12.« (mit Punkt nach dem Wochentag, Android-/CLDR-Standard, D39). UI-Tests prüfen genau diese Form.

## Lesen (F05)

| Schlüssel | Text |
| --- | --- |
| `reader_next` | Weiter zu %1$s |
| `reader_done_title` | Geschafft! |
| `reader_done_body` | Frei bis Mitternacht. |
| `reader_back_to_app` | Weiter zu %1$s |
| `reader_timer_done` | Geschafft |
| `reader_timer_a11y` (plurals) | one: Noch %1$d Minute · other: Noch %1$d Minuten |
| `reader_choose_title` | Buch und Kapitel |
| `testament_ot` | Altes Testament |
| `testament_nt` | Neues Testament |

## Einstellungen (F07, F09)

| Schlüssel | Text |
| --- | --- |
| `settings_title` | Einstellungen |
| `group_lock` | Sperre |
| `group_reading` | Lesen |
| `group_data` | Daten |
| `group_about` | Über die App |
| `set_lock_switch` | Sperre |
| `set_lock_switch_body` | Gesperrte Apps warten, bis du gelesen hast. |
| `set_apps` | Gesperrte Apps |
| `set_apps_selected` | %1$d ausgewählt |
| `set_goal_tomorrow` | Gilt ab morgen. |
| `set_a11y` | Bedienungshilfe |
| `on` / `off` | An / Aus |
| `set_position` | Leseposition |
| `set_font` | Schriftgröße |
| `font_0` … `font_3` | Klein · Normal · Groß · Sehr groß |
| `set_theme` | Erscheinungsbild |
| `theme_system` / `theme_light` / `theme_dark` | System · Hell · Dunkel |
| `set_export` | Daten exportieren |
| `set_export_body` | Leseposition, Serie und Einstellungen als Datei sichern. |
| `set_import` | Daten importieren |
| `import_confirm_title` | Daten importieren? |
| `import_confirm_body` | Deine Leseposition und Einstellungen werden ersetzt, gelesene Tage werden zusammengeführt. |
| `import_confirm_cta` | Importieren |
| `import_done` | Importiert: %1$d Tage, Serie %2$d. |
| `import_error` | Diese Datei kann nicht importiert werden. |
| `export_done` | Gesichert. |
| `set_bible` | Bibeltext |
| `set_bible_info` | Lutherbibel 1912, gemeinfrei. Textquelle: Zefania XML über das Projekt »open-bibles« auf GitHub. Fußnoten der Vorlage wurden entfernt, Anführungszeichen vereinheitlicht. |
| `set_privacy` | Datenschutz |
| `set_source` | Quellcode (MPL-2.0) |
| `set_licenses` | Open-Source-Lizenzen |
| `set_version` | Version %1$s (%2$d) |

## App-Auswahl (F02)

| Schlüssel | Text |
| --- | --- |
| `apps_title` | Gesperrte Apps |
| `apps_search` | Apps suchen |
| `apps_distracting` | Oft ablenkend |
| `apps_all` | Alle Apps |
| `apps_empty_search` | Keine App gefunden. |
| `cd_apps_loading` | Apps werden geladen |

## Ergänzungen (L12)

Texte, die in den Feature-Specs vorkommen, aber noch keinen Schlüssel hatten. Gleicher Ton, gleiche Regeln.

### Allgemein und Bildschirmleser

| Schlüssel | Text |
| --- | --- |
| `app_name` (Debug-Source-Set) | Täglich Brot (Debug) |
| `action_ok` | OK |
| `action_close` | Schließen |
| `cd_settings` | Einstellungen |
| `cd_clear_search` | Suche leeren |
| `cd_choose_chapter` | Buch und Kapitel wählen |
| `cd_dismiss_banner` | Hinweis schließen |

### Onboarding und Sonderfälle (F01, F03)

| Schlüssel | Text |
| --- | --- |
| `onb_done_title_off` | Fast fertig. |
| `a11y_howto_cta` | Zu den Einstellungen |
| `restricted_settings_cta` | App-Info öffnen |
| `oem_killed_cta` | Akku-Einstellungen öffnen |
| `advanced_protection_revoked` | Android hat die Sperre ausgeschaltet, weil der erweiterte Schutz aktiv ist. Täglich Brot funktioniert weiter zum Lesen. |

### Über die App (F07)

| Schlüssel | Text |
| --- | --- |
| `set_source_body` | Der Quellcode ist frei verfügbar. |
| `source_copy` | Link kopieren |
| `source_copied` | Link kopiert. |
| `source_open` | Im Browser öffnen |
| `privacy_title` | Datenschutz |
| `licenses_title` | Open-Source-Lizenzen |

### Export und Import (F09)

`import_error` ist der Titel des Fehlerdialogs, darunter steht einer dieser Gründe:

| Schlüssel | Text |
| --- | --- |
| `import_error_format` | Das ist keine Sicherung von Täglich Brot. |
| `import_error_broken` | Die Datei ist beschädigt und kann nicht gelesen werden. |
| `import_error_version` | Die Sicherung stammt aus einer neueren Version. Aktualisiere zuerst Täglich Brot. |
| `import_error_read` | Die Datei konnte nicht geöffnet werden. |
| `export_error` | Die Datei konnte nicht gespeichert werden. |

Fehlt trotzdem ein Text, darf Claude Code ihn im gleichen Ton ergänzen und muss ihn hier nachtragen (neue Zeile, Kommentar »ergänzt«).

## Tageslimit (F11)

| Schlüssel | Text |
| --- | --- |
| `set_limit` | Limit pro Tag (Minuten) |
| `set_limit_off` | Aus |
| `set_limit_body` | So lange sind deine Apps nach dem Lesen zusammen frei. |
| `set_limit_mode` | Wenn das Limit erreicht ist |
| `limit_mode_read` | Nochmal lesen |
| `limit_mode_stay` | Gesperrt bleiben |
| `status_limit_left` | Noch %1$d von %2$d Minuten |
| `status_limit_reached` | Limit erreicht |
| `status_limit_tomorrow` | Morgen geht es weiter. |
| `lock_limit_title` | Dein Limit für heute ist erreicht. |
| `lock_limit_read` (plurals) | one: Noch %1$d Minute lesen, dann sind deine Apps wieder %2$d Minuten frei. · other: Noch %1$d Minuten lesen, dann sind deine Apps wieder %2$d Minuten frei. |
| `lock_limit_stay` | Morgen nach dem Lesen sind deine Apps wieder frei. |
| `lock_remaining_limit` (plurals) | one: Noch %1$d Minute lesen, dann sind deine Apps %2$d Minuten frei. · other: Noch %1$d Minuten lesen, dann sind deine Apps %2$d Minuten frei. |
| `reader_done_limit` (plurals) | one: Deine Apps sind %1$d Minute frei. · other: Deine Apps sind %1$d Minuten frei. |
| `ios_status_limit` | Limit: %1$d Minuten am Tag |

## iOS (docs/10-ios.md)

Nur auf iOS. Quelle für die App ist `ios/strings-ios.xml` (gleiches Format wie `strings.xml`), :tools:ios-resources übernimmt sie in `Localizable.xcstrings` (D66). Alle anderen Texte gelten auf iOS unverändert.

| Schlüssel | Text |
| --- | --- |
| `ios_onb_screentime_title` | Täglich Brot braucht die Bildschirmzeit |
| `ios_onb_screentime_body` | Damit Täglich Brot Apps sperren kann, nutzt die App die Bildschirmzeit von iOS. Du wählst die Apps selbst aus. Täglich Brot sieht nicht, welche Apps du wann nutzt, und nichts verlässt dein iPhone. |
| `ios_onb_screentime_cta` | Bildschirmzeit erlauben |
| `ios_onb_apps_pick` | Apps auswählen |
| `ios_action_not_now` | Nicht jetzt |
| `ios_status_no_permission` | Bildschirmzeit ist nicht erlaubt. |
| `ios_action_allow` | Erlauben |
| `ios_shield_read` | Jetzt lesen |
| `ios_shield_pause` | Notfall-Pause (5 Min.) |
| `ios_shield_open_app` | Öffne Täglich Brot, um zu lesen. |
| `ios_notification_body` | Tippe, um zu lesen. |
| `ios_notification_permission` | Damit »Jetzt lesen« auf dem Sperrbildschirm die App öffnen kann, darf Täglich Brot dir genau dann eine Mitteilung schicken. Sonst nie. |
| `ios_search_books` | Buch suchen |
| `ios_apps_selected (one)` | %1$d App oder Kategorie ausgewählt |
| `ios_apps_selected (other)` | %1$d Apps oder Kategorien ausgewählt |
