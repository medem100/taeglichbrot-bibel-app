// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import FamilyControls
import Foundation

/// Alles, was die Sperre mit der Bildschirmzeit von iOS tut (D64). Hinter diesem Protokoll, weil Screen Time im
/// Simulator nicht zuverlässig läuft: Tests und UI-Tests nutzen `FakeLockController`.
@MainActor
protocol LockController: AnyObject {
    /// RI05: Bildschirmzeit erlaubt?
    var isAuthorized: Bool { get }
    /// Aktuelle Auswahl (Apps, Kategorien, Webseiten).
    var selection: FamilyActivitySelection { get set }
    /// Anzahl der gewählten Einträge für »3 Apps oder Kategorien ausgewählt«.
    var selectionCount: Int { get }

    func requestAuthorization() async
    /// RI01/RI06: Shield setzen oder aufheben.
    func applyShield(_ on: Bool)
    /// RI02: täglichen Zeitplan starten (Mitternacht).
    func startDailySchedule()
    /// RI03: Ende der Notfall-Pause planen.
    func schedulePauseEnd(until: Date)
    /// RI05/D09: Shield weg, alle Zeitpläne gestoppt.
    func stopAll()
}

extension FamilyActivitySelection {
    var itemCount: Int { applicationTokens.count + categoryTokens.count + webDomainTokens.count }
}
