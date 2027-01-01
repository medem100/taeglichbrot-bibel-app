// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.
// Generiert von :tools:ios-resources aus den Android-strings.xml (D66). Nicht von Hand ändern.

import Foundation

// swiftlint:disable all
public enum L10n {
    /// Tippe auf »Installierte Apps« (oder »Heruntergeladene Apps«), dann auf »Täglich Brot« und schalte es ein.
    public static var a11yHowto: String { text("a11y_howto") }
    /// Zu den Einstellungen
    public static var a11yHowtoCta: String { text("a11y_howto_cta") }
    /// Erkennt, wenn du eine von dir gesperrte App öffnest, und zeigt dann zuerst den Sperrbildschirm. Täglich Brot liest keine Bildschirminhalte und sendet keine Daten.
    public static var a11yServiceDescription: String { text("a11y_service_description") }
    /// Täglich Brot
    public static var a11yServiceLabel: String { text("a11y_service_label") }
    /// Zeigt den Sperrbildschirm vor gesperrten Apps.
    public static var a11yServiceSummary: String { text("a11y_service_summary") }
    /// Zurück
    public static var actionBack: String { text("action_back") }
    /// Abbrechen
    public static var actionCancel: String { text("action_cancel") }
    /// Schließen
    public static var actionClose: String { text("action_close") }
    /// Weiter
    public static var actionContinue: String { text("action_continue") }
    /// OK
    public static var actionOk: String { text("action_ok") }
    /// Die Sperre ist auf diesem Handy nicht möglich, weil der erweiterte Schutz von Android aktiv ist.
    public static var advancedProtection: String { text("advanced_protection") }
    /// Android hat die Sperre ausgeschaltet, weil der erweiterte Schutz aktiv ist. Täglich Brot funktioniert weiter zum Lesen.
    public static var advancedProtectionRevoked: String { text("advanced_protection_revoked") }
    /// Täglich Brot
    public static var appName: String { text("app_name") }
    /// Alle Apps
    public static var appsAll: String { text("apps_all") }
    /// Oft ablenkend
    public static var appsDistracting: String { text("apps_distracting") }
    /// Keine App gefunden.
    public static var appsEmptySearch: String { text("apps_empty_search") }
    /// Apps suchen
    public static var appsSearch: String { text("apps_search") }
    /// Gesperrte Apps
    public static var appsTitle: String { text("apps_title") }
    /// Apps werden geladen
    public static var cdAppsLoading: String { text("cd_apps_loading") }
    /// Buch und Kapitel wählen
    public static var cdChooseChapter: String { text("cd_choose_chapter") }
    /// Suche leeren
    public static var cdClearSearch: String { text("cd_clear_search") }
    /// Hinweis schließen
    public static var cdDismissBanner: String { text("cd_dismiss_banner") }
    /// Täglich Brot
    public static var cdLogo: String { text("cd_logo") }
    /// Einstellungen
    public static var cdSettings: String { text("cd_settings") }
    /// %1$s %2$d
    public static func chapterTitle(_ p1: String, _ p2: Int) -> String { format("chapter_title", p1, p2) }
    /// Weiter bei
    public static var continueAt: String { text("continue_at") }
    /// Morgen weiter bei
    public static var continueTomorrow: String { text("continue_tomorrow") }
    /// Zustimmen
    public static var disclosureAccept: String { text("disclosure_accept") }
    /// Damit Täglich Brot gesperrte Apps erkennen kann, nutzt die App die Bedienungshilfe-Schnittstelle (AccessibilityService) von Android.
    public static var disclosureBody1: String { text("disclosure_body_1") }
    /// Was die App damit tut: Sie erfährt, welche App gerade geöffnet wird. Ist es eine App, die du gesperrt hast, und hast du heute noch nicht gelesen, zeigt Täglich Brot den Sperrbildschirm. Nur wenn du ein Tageslimit einstellst, misst sie auch, wie lange deine gesperrten Apps heute zusammen offen waren.
    public static var disclosureBody2: String { text("disclosure_body_2") }
    /// Was die App nicht tut: Sie liest keine Inhalte von Bildschirmen, keine Eingaben, keine Nachrichten und keine Passwörter. Sie speichert nicht, welche Apps du wann benutzt. Für ein Tageslimit merkt sie sich nur eine Summe für heute, ohne App-Namen. Es werden keine Daten an irgendjemanden gesendet – die App hat keinen Internetzugang.
    public static var disclosureBody3: String { text("disclosure_body_3") }
    /// Du kannst die Bedienungshilfe jederzeit in den Android-Einstellungen wieder ausschalten.
    public static var disclosureBody4: String { text("disclosure_body_4") }
    /// Nicht jetzt
    public static var disclosureDecline: String { text("disclosure_decline") }
    /// Täglich Brot braucht die Bedienungshilfe
    public static var disclosureTitle: String { text("disclosure_title") }
    /// Gesichert.
    public static var exportDone: String { text("export_done") }
    /// Die Datei konnte nicht gespeichert werden.
    public static var exportError: String { text("export_error") }
    /// Klein
    public static var font0: String { text("font_0") }
    /// Normal
    public static var font1: String { text("font_1") }
    /// Groß
    public static var font2: String { text("font_2") }
    /// Sehr groß
    public static var font3: String { text("font_3") }
    /// A
    public static var fontLetter: String { text("font_letter") }
    /// Lesezeit pro Tag (Minuten)
    public static var goalLabel: String { text("goal_label") }
    /// Über die App
    public static var groupAbout: String { text("group_about") }
    /// Daten
    public static var groupData: String { text("group_data") }
    /// Sperre
    public static var groupLock: String { text("group_lock") }
    /// Lesen
    public static var groupReading: String { text("group_reading") }
    /// Täglich Brot
    public static var homeTitle: String { text("home_title") }
    /// Deine Leseposition und Einstellungen werden ersetzt, gelesene Tage werden zusammengeführt.
    public static var importConfirmBody: String { text("import_confirm_body") }
    /// Importieren
    public static var importConfirmCta: String { text("import_confirm_cta") }
    /// Daten importieren?
    public static var importConfirmTitle: String { text("import_confirm_title") }
    /// Importiert: %1$d Tage, Serie %2$d.
    public static func importDone(_ p1: Int, _ p2: Int) -> String { format("import_done", p1, p2) }
    /// Diese Datei kann nicht importiert werden.
    public static var importError: String { text("import_error") }
    /// Die Datei ist beschädigt und kann nicht gelesen werden.
    public static var importErrorBroken: String { text("import_error_broken") }
    /// Das ist keine Sicherung von Täglich Brot.
    public static var importErrorFormat: String { text("import_error_format") }
    /// Die Datei konnte nicht geöffnet werden.
    public static var importErrorRead: String { text("import_error_read") }
    /// Die Sicherung stammt aus einer neueren Version. Aktualisiere zuerst Täglich Brot.
    public static var importErrorVersion: String { text("import_error_version") }
    /// Erlauben
    public static var iosActionAllow: String { text("ios_action_allow") }
    /// Nicht jetzt
    public static var iosActionNotNow: String { text("ios_action_not_now") }
    /// %1$d Apps oder Kategorien ausgewählt
    public static func iosAppsSelected(_ p1: Int) -> String { format(p1 == 1 ? "ios_apps_selected.one" : "ios_apps_selected.other", p1) }
    /// Tippe, um zu lesen.
    public static var iosNotificationBody: String { text("ios_notification_body") }
    /// Damit »Jetzt lesen« auf dem Sperrbildschirm die App öffnen kann, darf Täglich Brot dir genau dann eine Mitteilung schicken. Sonst nie.
    public static var iosNotificationPermission: String { text("ios_notification_permission") }
    /// Apps auswählen
    public static var iosOnbAppsPick: String { text("ios_onb_apps_pick") }
    /// Damit Täglich Brot Apps sperren kann, nutzt die App die Bildschirmzeit von iOS. Du wählst die Apps selbst aus. Täglich Brot sieht nicht, welche Apps du wann nutzt, und nichts verlässt dein iPhone.
    public static var iosOnbScreentimeBody: String { text("ios_onb_screentime_body") }
    /// Bildschirmzeit erlauben
    public static var iosOnbScreentimeCta: String { text("ios_onb_screentime_cta") }
    /// Täglich Brot braucht die Bildschirmzeit
    public static var iosOnbScreentimeTitle: String { text("ios_onb_screentime_title") }
    /// Buch suchen
    public static var iosSearchBooks: String { text("ios_search_books") }
    /// Öffne Täglich Brot, um zu lesen.
    public static var iosShieldOpenApp: String { text("ios_shield_open_app") }
    /// Notfall-Pause (5 Min.)
    public static var iosShieldPause: String { text("ios_shield_pause") }
    /// Jetzt lesen
    public static var iosShieldRead: String { text("ios_shield_read") }
    /// Bildschirmzeit ist nicht erlaubt.
    public static var iosStatusNoPermission: String { text("ios_status_no_permission") }
    /// Joker bereit: Ein verpasster Tag unterbricht die Serie nicht.
    public static var jokerReady: String { text("joker_ready") }
    /// Joker genutzt · wieder bereit ab %1$s
    public static func jokerUsed(_ p1: String) -> String { format("joker_used", p1) }
    /// Open-Source-Lizenzen
    public static var licensesTitle: String { text("licenses_title") }
    /// Nochmal lesen
    public static var limitModeRead: String { text("limit_mode_read") }
    /// Gesperrt bleiben
    public static var limitModeStay: String { text("limit_mode_stay") }
    /// %1$s wartet
    public static func lockAppWaiting(_ p1: String) -> String { format("lock_app_waiting", p1) }
    /// Notfall-Pause
    public static var lockEmergency: String { text("lock_emergency") }
    /// Notfall-Pause morgen wieder
    public static var lockEmergencyUsed: String { text("lock_emergency_used") }
    /// Zum Startbildschirm
    public static var lockHome: String { text("lock_home") }
    /// Noch %1$d Minuten lesen, dann sind deine Apps wieder %2$d Minuten frei.
    public static func lockLimitRead(_ p1: Int, _ p2: Int) -> String { format(p1 == 1 ? "lock_limit_read.one" : "lock_limit_read.other", p1, p2) }
    /// Morgen nach dem Lesen sind deine Apps wieder frei.
    public static var lockLimitStay: String { text("lock_limit_stay") }
    /// Dein Limit für heute ist erreicht.
    public static var lockLimitTitle: String { text("lock_limit_title") }
    /// Heute schon %1$d von %2$d Minuten gelesen.
    public static func lockProgress(_ p1: Int, _ p2: Int) -> String { format("lock_progress", p1, p2) }
    /// Jetzt lesen
    public static var lockReadNow: String { text("lock_read_now") }
    /// Noch %1$d Minuten lesen, dann ist alles frei bis Mitternacht.
    public static func lockRemaining(_ p1: Int) -> String { format(p1 == 1 ? "lock_remaining.one" : "lock_remaining.other", p1) }
    /// Noch %1$d Minuten lesen, dann sind deine Apps %2$d Minuten frei.
    public static func lockRemainingLimit(_ p1: Int, _ p2: Int) -> String { format(p1 == 1 ? "lock_remaining_limit.one" : "lock_remaining_limit.other", p1, p2) }
    /// Dein Brot für heute wartet.
    public static var lockTitle: String { text("lock_title") }
    /// Android hat die Sperre beendet. Schalte sie wieder ein und nimm Täglich Brot von der Akku-Optimierung aus.
    public static var oemKilled: String { text("oem_killed") }
    /// Akku-Einstellungen öffnen
    public static var oemKilledCta: String { text("oem_killed_cta") }
    /// Aus
    public static var off: String { text("off") }
    /// An
    public static var on: String { text("on") }
    /// Du kannst das jederzeit ändern.
    public static var onbAppsHint: String { text("onb_apps_hint") }
    /// Ohne gesperrte Apps ist die Sperre aus.
    public static var onbAppsNone: String { text("onb_apps_none") }
    /// Welche Apps sollen warten?
    public static var onbAppsTitle: String { text("onb_apps_title") }
    /// Ab jetzt wartet dein Brot für heute, bevor Instagram öffnet.
    public static var onbDoneBody: String { text("onb_done_body") }
    /// Zur Startseite
    public static var onbDoneCta: String { text("onb_done_cta") }
    /// Du kannst die Sperre später in den Einstellungen einschalten.
    public static var onbDoneLater: String { text("onb_done_later") }
    /// Alles bereit.
    public static var onbDoneTitle: String { text("onb_done_title") }
    /// Fast fertig.
    public static var onbDoneTitleOff: String { text("onb_done_title_off") }
    /// Wie lange willst du am Tag lesen?
    public static var onbGoalTitle: String { text("onb_goal_title") }
    /// Am Anfang (1. Mose 1)
    public static var onbStartBeginning: String { text("onb_start_beginning") }
    /// Selbst wählen
    public static var onbStartChoose: String { text("onb_start_choose") }
    /// Wo willst du anfangen?
    public static var onbStartTitle: String { text("onb_start_title") }
    /// Schritt %1$d von %2$d
    public static func onbStep(_ p1: Int, _ p2: Int) -> String { format("onb_step", p1, p2) }
    /// Täglich Brot sperrt Apps wie Instagram, bis du heute in der Bibel gelesen hast.
    public static var onbWelcomeBody: String { text("onb_welcome_body") }
    /// Los geht's
    public static var onbWelcomeCta: String { text("onb_welcome_cta") }
    /// Alle Apps sind 5 Minuten frei. Das geht einmal am Tag.
    public static var pauseDialogBody: String { text("pause_dialog_body") }
    /// Starten
    public static var pauseDialogStart: String { text("pause_dialog_start") }
    /// Notfall-Pause starten?
    public static var pauseDialogTitle: String { text("pause_dialog_title") }
    /// Datenschutz
    public static var privacyTitle: String { text("privacy_title") }
    /// Weiterlesen
    public static var readMore: String { text("read_more") }
    /// Jetzt lesen
    public static var readNow: String { text("read_now") }
    /// Weiter zu %1$s
    public static func readerBackToApp(_ p1: String) -> String { format("reader_back_to_app", p1) }
    /// Buch und Kapitel
    public static var readerChooseTitle: String { text("reader_choose_title") }
    /// Frei bis Mitternacht.
    public static var readerDoneBody: String { text("reader_done_body") }
    /// Deine Apps sind %1$d Minuten frei.
    public static func readerDoneLimit(_ p1: Int) -> String { format(p1 == 1 ? "reader_done_limit.one" : "reader_done_limit.other", p1) }
    /// Geschafft!
    public static var readerDoneTitle: String { text("reader_done_title") }
    /// Weiter zu %1$s
    public static func readerNext(_ p1: String) -> String { format("reader_next", p1) }
    /// Noch %1$d Minuten
    public static func readerTimerA11y(_ p1: Int) -> String { format(p1 == 1 ? "reader_timer_a11y.one" : "reader_timer_a11y.other", p1) }
    /// Geschafft
    public static var readerTimerDone: String { text("reader_timer_done") }
    /// Android blockiert die Bedienungshilfe für Apps, die nicht aus dem Play Store kommen. Öffne die App-Info, tippe oben rechts auf ⋮ und dann auf »Eingeschränkte Einstellungen zulassen«.
    public static var restrictedSettings: String { text("restricted_settings") }
    /// App-Info öffnen
    public static var restrictedSettingsCta: String { text("restricted_settings_cta") }
    /// Bedienungshilfe
    public static var setA11y: String { text("set_a11y") }
    /// Gesperrte Apps
    public static var setApps: String { text("set_apps") }
    /// %1$d ausgewählt
    public static func setAppsSelected(_ p1: Int) -> String { format(p1 == 1 ? "set_apps_selected.one" : "set_apps_selected.other", p1) }
    /// Bibeltext
    public static var setBible: String { text("set_bible") }
    /// Lutherbibel 1912, gemeinfrei. Textquelle: Zefania XML über das Projekt »open-bibles« auf GitHub. Fußnoten der Vorlage wurden entfernt, Anführungszeichen vereinheitlicht.
    public static var setBibleInfo: String { text("set_bible_info") }
    /// Daten exportieren
    public static var setExport: String { text("set_export") }
    /// Leseposition, Serie und Einstellungen als Datei sichern.
    public static var setExportBody: String { text("set_export_body") }
    /// Schriftgröße
    public static var setFont: String { text("set_font") }
    /// Gilt ab morgen.
    public static var setGoalTomorrow: String { text("set_goal_tomorrow") }
    /// Daten importieren
    public static var setImport: String { text("set_import") }
    /// Open-Source-Lizenzen
    public static var setLicenses: String { text("set_licenses") }
    /// Limit pro Tag (Minuten)
    public static var setLimit: String { text("set_limit") }
    /// So lange sind deine Apps nach dem Lesen zusammen frei.
    public static var setLimitBody: String { text("set_limit_body") }
    /// Wenn das Limit erreicht ist
    public static var setLimitMode: String { text("set_limit_mode") }
    /// Aus
    public static var setLimitOff: String { text("set_limit_off") }
    /// Sperre
    public static var setLockSwitch: String { text("set_lock_switch") }
    /// Gesperrte Apps warten, bis du gelesen hast.
    public static var setLockSwitchBody: String { text("set_lock_switch_body") }
    /// Leseposition
    public static var setPosition: String { text("set_position") }
    /// Datenschutz
    public static var setPrivacy: String { text("set_privacy") }
    /// Quellcode (MPL-2.0)
    public static var setSource: String { text("set_source") }
    /// Der Quellcode ist frei verfügbar.
    public static var setSourceBody: String { text("set_source_body") }
    /// Erscheinungsbild
    public static var setTheme: String { text("set_theme") }
    /// Version %1$s (%2$d)
    public static func setVersion(_ p1: String, _ p2: Int) -> String { format("set_version", p1, p2) }
    /// Einstellungen
    public static var settingsTitle: String { text("settings_title") }
    /// Was wirklich satt macht.
    public static var slogan: String { text("slogan") }
    /// Link kopiert.
    public static var sourceCopied: String { text("source_copied") }
    /// Link kopieren
    public static var sourceCopy: String { text("source_copy") }
    /// Im Browser öffnen
    public static var sourceOpen: String { text("source_open") }
    /// https://github.com/medem100/taeglichbrot-bibel-app
    public static var sourceUrl: String { text("source_url") }
    /// Sperre ist aktiv
    public static var statusActive: String { text("status_active") }
    /// Apps auswählen
    public static var statusChooseApps: String { text("status_choose_apps") }
    /// Frei bis Mitternacht
    public static var statusFree: String { text("status_free") }
    /// Heute %1$d Minuten gelesen
    public static func statusFreeBody(_ p1: Int) -> String { format(p1 == 1 ? "status_free_body.one" : "status_free_body.other", p1) }
    /// Noch %1$d von %2$d Minuten
    public static func statusLimitLeft(_ p1: Int, _ p2: Int) -> String { format("status_limit_left", p1, p2) }
    /// Limit erreicht
    public static var statusLimitReached: String { text("status_limit_reached") }
    /// Morgen geht es weiter.
    public static var statusLimitTomorrow: String { text("status_limit_tomorrow") }
    /// %1$d Apps warten
    public static func statusLocked(_ p1: Int) -> String { format(p1 == 1 ? "status_locked.one" : "status_locked.other", p1) }
    /// Noch %1$d Minuten lesen
    public static func statusLockedBody(_ p1: Int) -> String { format(p1 == 1 ? "status_locked_body.one" : "status_locked_body.other", p1) }
    /// Sperre ist aus
    public static var statusOff: String { text("status_off") }
    /// Du hast noch keine Apps ausgewählt.
    public static var statusOffNoapps: String { text("status_off_noapps") }
    /// Die Bedienungshilfe ist nicht eingeschaltet.
    public static var statusOffService: String { text("status_off_service") }
    /// Du hast die Sperre ausgeschaltet.
    public static var statusOffSwitch: String { text("status_off_switch") }
    /// Notfall-Pause
    public static var statusPause: String { text("status_pause") }
    /// Noch %1$d Minuten frei
    public static func statusPauseBody(_ p1: Int) -> String { format(p1 == 1 ? "status_pause_body.one" : "status_pause_body.other", p1) }
    /// Einschalten
    public static var statusTurnOn: String { text("status_turn_on") }
    /// Tage am Stück gelesen
    public static func streakLabel(count: Int) -> String { format(count == 1 ? "streak_label.one" : "streak_label.other") }
    /// Rekord: %1$d Tage
    public static func streakRecord(_ p1: Int) -> String { format(p1 == 1 ? "streak_record.one" : "streak_record.other", p1) }
    /// Lies heute und starte deine Serie.
    public static var streakZero: String { text("streak_zero") }
    /// Neues Testament
    public static var testamentNt: String { text("testament_nt") }
    /// Altes Testament
    public static var testamentOt: String { text("testament_ot") }
    /// Dunkel
    public static var themeDark: String { text("theme_dark") }
    /// Hell
    public static var themeLight: String { text("theme_light") }
    /// System
    public static var themeSystem: String { text("theme_system") }
    /// Luther 1912
    public static var translationName: String { text("translation_name") }
    /// %1$s %2$d,%3$d · Luther 1912
    public static func verseReference(_ p1: String, _ p2: Int, _ p3: Int) -> String { format("verse_reference", p1, p2, p3) }

    /// Bundle mit `Localizable.xcstrings`; Erweiterungen setzen hier ihr eigenes Bundle.
    public static var bundle: Bundle = .main

    private static func text(_ key: String) -> String {
        NSLocalizedString(key, bundle: bundle, comment: "")
    }

    private static func format(_ key: String, _ args: CVarArg...) -> String {
        String(format: text(key), locale: Locale(identifier: "de_DE"), arguments: args)
    }
}
// swiftlint:enable all
