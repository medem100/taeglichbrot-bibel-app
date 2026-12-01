// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import DeviceActivity
import FamilyControls
import Foundation
import LockShared
import ManagedSettings

/// Mitternacht (RI02) und Ende der Notfall-Pause (RI03). Entscheidet nur aus dem Snapshot (RI07), ohne `TbShared`.
final class DeviceActivityMonitorExtension: DeviceActivityMonitor {
    private let store = LockStore()

    override func intervalDidStart(for activity: DeviceActivityName) {
        super.intervalDidStart(for: activity)
        if activity.rawValue == LockShared.dayActivity { applyIfNeeded() }
    }

    override func intervalDidEnd(for activity: DeviceActivityName) {
        super.intervalDidEnd(for: activity)
        if activity.rawValue == LockShared.pauseActivity { applyIfNeeded() }
    }

    private func applyIfNeeded() {
        guard let snapshot = store.snapshot, snapshot.needsShield(at: Date()) else { return }
        guard let data = store.selectionData,
              let selection = try? JSONDecoder().decode(FamilyActivitySelection.self, from: data) else { return }
        let managed = ManagedSettingsStore(named: ManagedSettingsStore.Name(LockShared.storeName))
        managed.shield.applications = selection.applicationTokens.isEmpty ? nil : selection.applicationTokens
        managed.shield.applicationCategories = selection.categoryTokens.isEmpty
            ? nil : .specific(selection.categoryTokens)
        managed.shield.webDomains = selection.webDomainTokens.isEmpty ? nil : selection.webDomainTokens
    }
}
