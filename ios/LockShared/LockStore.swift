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

    /// Nimmt alle Ereignisse heraus (die App ruft das beim Start und bei jeder Rückkehr auf), älteste zuerst.
    ///
    /// Jedes Ereignis liegt unter einem eigenen Schlüssel: App und Shield-Erweiterung sind getrennte Prozesse, und ein
    /// gemeinsames Array (lesen, ändern, schreiben) könnte ein Ereignis verlieren, wenn beide gleichzeitig schreiben.
    public func takeEvents() -> [LockEvent] {
        var all = read([LockEvent].self, Key.legacyEvents) ?? []
        defaults.removeObject(forKey: Key.legacyEvents)
        for key in defaults.dictionaryRepresentation().keys where key.hasPrefix(Key.eventPrefix) {
            if let event = read(LockEvent.self, key) { all.append(event) }
            defaults.removeObject(forKey: key)
        }
        return all.sorted { $0.at < $1.at }
    }

    public func append(_ event: LockEvent) {
        write(event, Key.eventPrefix + UUID().uuidString)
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
        /// Frühere Ablage als ein Array (bis Build I36); wird beim Lesen noch übernommen.
        static let legacyEvents = "events"
        static let eventPrefix = "event."
    }
}
