// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import Foundation

/// Messtest L02 (nur Testbuild, kommt nicht nach `main`): Wann meldet iOS die Schwellen von DeviceActivity?
/// Speichert nur Zeitpunkt und Schwelle, keine App-Namen.
public final class LimitProbeLog: @unchecked Sendable {
    public struct Entry: Codable, Equatable, Sendable {
        public let at: Date
        public let text: String
    }

    public static let activity = "limit-probe"
    /// Schwellen in Minuten, jeweils für alle gewählten Apps zusammen.
    public static let thresholds = [1, 2, 5, 10, 15, 30, 60]
    private static let prefix = "probe."

    private let defaults: UserDefaults

    public init(defaults: UserDefaults? = UserDefaults(suiteName: LockShared.appGroup)) {
        self.defaults = defaults ?? .standard
    }

    /// Ein Schlüssel je Eintrag: App und Monitor sind getrennte Prozesse (wie `LockStore.append`).
    public func append(_ text: String, at date: Date = Date()) {
        guard let data = try? JSONEncoder().encode(Entry(at: date, text: text)) else { return }
        defaults.set(data, forKey: Self.prefix + UUID().uuidString)
    }

    public var entries: [Entry] {
        defaults.dictionaryRepresentation()
            .filter { $0.key.hasPrefix(Self.prefix) }
            .compactMap { ($0.value as? Data).flatMap { try? JSONDecoder().decode(Entry.self, from: $0) } }
            .sorted { $0.at < $1.at }
    }

    public func clear() {
        for key in defaults.dictionaryRepresentation().keys where key.hasPrefix(Self.prefix) {
            defaults.removeObject(forKey: key)
        }
    }

    /// Protokoll als Text, eine Zeile je Eintrag.
    public var report: String {
        let format = DateFormatter()
        format.locale = Locale(identifier: "de_DE")
        format.dateFormat = "dd.MM. HH:mm:ss"
        return entries.map { "\(format.string(from: $0.at))  \($0.text)" }.joined(separator: "\n")
    }
}
