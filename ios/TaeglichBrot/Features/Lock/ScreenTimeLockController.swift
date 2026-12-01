// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import DeviceActivity
import FamilyControls
import Foundation
import LockShared
import ManagedSettings

/// Echte Sperre über FamilyControls, ManagedSettings und DeviceActivity (D69).
@MainActor
final class ScreenTimeLockController: LockController {
    private let store: LockStore
    private let managed = ManagedSettingsStore(named: ManagedSettingsStore.Name(LockShared.storeName))
    private let center = DeviceActivityCenter()

    init(store: LockStore) {
        self.store = store
        if let data = store.selectionData,
           let saved = try? JSONDecoder().decode(FamilyActivitySelection.self, from: data) {
            selection = saved
        }
    }

    var isAuthorized: Bool { AuthorizationCenter.shared.authorizationStatus == .approved }

    var selection = FamilyActivitySelection() {
        didSet { store.selectionData = try? JSONEncoder().encode(selection) }
    }

    var selectionCount: Int { selection.itemCount }

    func requestAuthorization() async {
        try? await AuthorizationCenter.shared.requestAuthorization(for: .individual)
    }

    func applyShield(_ on: Bool) {
        guard on, isAuthorized else {
            managed.clearAllSettings()
            return
        }
        managed.shield.applications = selection.applicationTokens.isEmpty ? nil : selection.applicationTokens
        managed.shield.applicationCategories = selection.categoryTokens.isEmpty
            ? nil : .specific(selection.categoryTokens)
        managed.shield.webDomains = selection.webDomainTokens.isEmpty ? nil : selection.webDomainTokens
    }

    func startDailySchedule() {
        guard isAuthorized else { return }
        let plan = LockSchedules.day
        let schedule = DeviceActivitySchedule(intervalStart: plan.start, intervalEnd: plan.end, repeats: true)
        try? center.startMonitoring(DeviceActivityName(LockShared.dayActivity), during: schedule)
    }

    func schedulePauseEnd(until: Date) {
        guard isAuthorized else { return }
        let plan = LockSchedules.pause(until: until)
        let schedule = DeviceActivitySchedule(intervalStart: plan.start, intervalEnd: plan.end, repeats: false)
        try? center.startMonitoring(DeviceActivityName(LockShared.pauseActivity), during: schedule)
    }

    func stopAll() {
        center.stopMonitoring()
        managed.clearAllSettings()
    }
}
