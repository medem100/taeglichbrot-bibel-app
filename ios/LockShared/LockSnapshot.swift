// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import Foundation

/// Was die Erweiterungen über den Stand wissen (RI07). Schreibt nur die App; Texte sind schon fertig formuliert, weil
/// die Erweiterungen den String Catalog der App nicht lesen können.
public struct LockSnapshot: Codable, Equatable, Sendable {
    public var lockEnabled: Bool
    public var hasSelection: Bool
    /// `YYYY-MM-DD` im Kalender des Geräts.
    public var today: String
    public var todayCompleted: Bool
    public var pauseUntil: Date?
    public var pauseUsedToday: Bool
    public var remainingMinutes: Int
    /// RI04: Ohne Erlaubnis für Benachrichtigungen sagt der Shield »Öffne Täglich Brot, um zu lesen.«
    public var notificationsAllowed: Bool
    public var texts: ShieldTexts
    public var writtenAt: Date

    public init(
        lockEnabled: Bool, hasSelection: Bool, today: String, todayCompleted: Bool, pauseUntil: Date?,
        pauseUsedToday: Bool, remainingMinutes: Int, notificationsAllowed: Bool, texts: ShieldTexts, writtenAt: Date
    ) {
        self.lockEnabled = lockEnabled
        self.hasSelection = hasSelection
        self.today = today
        self.todayCompleted = todayCompleted
        self.pauseUntil = pauseUntil
        self.pauseUsedToday = pauseUsedToday
        self.remainingMinutes = remainingMinutes
        self.notificationsAllowed = notificationsAllowed
        self.texts = texts
        self.writtenAt = writtenAt
    }

    /// RI07: Ist der Snapshot von einem anderen Tag, gilt »heute nicht geschafft, Pause verfügbar«.
    public func effective(on date: Date, calendar: Calendar = .current) -> LockSnapshot {
        guard today != Self.dayString(date, calendar: calendar) else { return self }
        var copy = self
        copy.today = Self.dayString(date, calendar: calendar)
        copy.todayCompleted = false
        copy.pauseUsedToday = false
        copy.pauseUntil = nil
        return copy
    }

    /// Muss der Shield jetzt stehen? (R16–R18, RI01)
    public func needsShield(at date: Date, calendar: Calendar = .current) -> Bool {
        let current = effective(on: date, calendar: calendar)
        guard current.lockEnabled, current.hasSelection, !current.todayCompleted else { return false }
        if let until = current.pauseUntil, date < until { return false }
        return true
    }

    public static func dayString(_ date: Date, calendar: Calendar = .current) -> String {
        let parts = calendar.dateComponents([.year, .month, .day], from: date)
        return String(format: "%04d-%02d-%02d", parts.year ?? 0, parts.month ?? 0, parts.day ?? 0)
    }
}

/// Fertige Texte für den Shield (docs/10-ios.md, »Sperrbildschirm«), von der App aus `L10n` gesetzt.
public struct ShieldTexts: Codable, Equatable, Sendable {
    public var title: String
    public var remaining: String
    public var verse: String
    public var reference: String
    public var readNow: String
    public var pause: String
    public var openApp: String
    public var notificationTitle: String
    public var notificationBody: String

    public init(
        title: String, remaining: String, verse: String, reference: String, readNow: String, pause: String,
        openApp: String, notificationTitle: String, notificationBody: String
    ) {
        self.title = title
        self.remaining = remaining
        self.verse = verse
        self.reference = reference
        self.readNow = readNow
        self.pause = pause
        self.openApp = openApp
        self.notificationTitle = notificationTitle
        self.notificationBody = notificationBody
    }

    /// Untertitel des Shields: Restzeit hat Vorrang, der Vers folgt, wenn Platz ist (docs/10-ios.md).
    public func subtitle(notificationsAllowed: Bool) -> String {
        let hint = notificationsAllowed ? remaining : "\(remaining)\n\(openApp)"
        return verse.isEmpty ? hint : "\(hint)\n\n\(verse)\n\(reference)"
    }
}
