// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import Foundation

/// Ereignis aus dem Shield, das die App beim nächsten Start übernimmt (RI03).
public struct LockEvent: Codable, Equatable, Sendable {
    public enum Kind: String, Codable, Sendable { case pauseStarted }

    public let kind: Kind
    public let at: Date

    public init(kind: Kind, at: Date) {
        self.kind = kind
        self.at = at
    }
}

/// Speicher in der App Group (docs/10-ios.md, Tabelle »Daten in der App Group«). Ohne App Group (Simulator ohne
/// Signatur) fällt er auf die eigenen UserDefaults zurück.
public final class LockStore: @unchecked Sendable {
    private let defaults: UserDefaults
    private let encoder = JSONEncoder()
    private let decoder = JSONDecoder()

    public init(defaults: UserDefaults? = UserDefaults(suiteName: LockShared.appGroup)) {
        self.defaults = defaults ?? .standard
    }

    public var snapshot: LockSnapshot? {
        get { read(LockSnapshot.self, Key.snapshot) }
        set { write(newValue, Key.snapshot) }
    }

    /// `FamilyActivitySelection`, als Daten gespeichert (die App kodiert, die Erweiterungen dekodieren).
    public var selectionData: Data? {
        get { defaults.data(forKey: Key.selection) }
        set { defaults.set(newValue, forKey: Key.selection) }
    }

    public var events: [LockEvent] {
        get { read([LockEvent].self, Key.events) ?? [] }
        set { write(newValue, Key.events) }
    }

    /// Nimmt alle Ereignisse heraus (die App ruft das beim Start und bei jeder Rückkehr auf).
    public func takeEvents() -> [LockEvent] {
        let all = events
        events = []
        return all
    }

    public func append(_ event: LockEvent) {
        events = events + [event]
    }

    private func read<T: Decodable>(_ type: T.Type, _ key: String) -> T? {
        defaults.data(forKey: key).flatMap { try? decoder.decode(type, from: $0) }
    }

    private func write<T: Encodable>(_ value: T?, _ key: String) {
        if let value, let data = try? encoder.encode(value) {
            defaults.set(data, forKey: key)
        } else {
            defaults.removeObject(forKey: key)
        }
    }

    private enum Key {
        static let snapshot = "snapshot"
        static let selection = "selection"
        static let events = "events"
    }
}
