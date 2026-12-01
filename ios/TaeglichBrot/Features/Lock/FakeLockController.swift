// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import FamilyControls
import Foundation

/// Sperre ohne Screen Time für Tests, UI-Tests (Launch-Argument `-uiTestFakeLock`) und den Simulator (D64).
@MainActor
final class FakeLockController: LockController {
    var isAuthorized: Bool
    var selection = FamilyActivitySelection()
    var fakeSelectionCount: Int
    private(set) var shieldOn = false
    private(set) var dailyScheduled = false
    private(set) var pauseEnd: Date?

    init(authorized: Bool = true, selectionCount: Int = 2) {
        isAuthorized = authorized
        fakeSelectionCount = selectionCount
    }

    var selectionCount: Int { fakeSelectionCount }

    func requestAuthorization() async {
        isAuthorized = true
    }

    func applyShield(_ on: Bool) {
        shieldOn = on && isAuthorized
    }

    func startDailySchedule() {
        dailyScheduled = isAuthorized
    }

    func schedulePauseEnd(until: Date) {
        pauseEnd = until
    }

    func stopAll() {
        shieldOn = false
        dailyScheduled = false
        pauseEnd = nil
    }
}
