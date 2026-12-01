// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import LockShared
import TbShared
import XCTest
@testable import TaeglichBrot

/// RI01, RI05, RI06 mit `FakeLockController`: Der Shield folgt den Entscheidungen des geteilten Codes.
@MainActor
final class LockCoordinatorTests: XCTestCase {
    func testRI01_RI06_shieldOnUntilDayCompleted() async throws {
        let directory = FileManager.default.temporaryDirectory.appendingPathComponent(UUID().uuidString)
        let shared = Self.graph(directory)
        defer { shared.close() }
        let fake = FakeLockController(authorized: true, selectionCount: 2)
        let store = LockStore(defaults: UserDefaults(suiteName: "test-\(UUID().uuidString)"))
        let graph = AppGraph(shared: shared, controller: fake, store: store)
        await graph.lock.refresh()
        try await waitUntil { fake.shieldOn }
        XCTAssertNotNil(store.snapshot)

        graph.shared.settingsPresenter.setGoal(minutes: 1)
        try await waitUntil { graph.lock.decision?.remainingSeconds == 60 }
        let today = try XCTUnwrap(graph.shared.lockState.currentDay.value as? Kotlinx_datetimeLocalDate)
        _ = try await graph.shared.progress.addReading(
            date: today,
            seconds: 60,
            now: graph.shared.clock.now(),
            goalMinutes: 1
        )
        try await waitUntil { !fake.shieldOn }
        XCTAssertEqual(store.snapshot?.todayCompleted, true)
    }

    func testRI05_switchOffStopsEverything() async throws {
        let directory = FileManager.default.temporaryDirectory.appendingPathComponent(UUID().uuidString)
        let shared = Self.graph(directory)
        defer { shared.close() }
        let fake = FakeLockController(authorized: true, selectionCount: 1)
        let graph = AppGraph(shared: shared, controller: fake, store: LockStore(defaults: UserDefaults(suiteName: "t")))
        await graph.lock.refresh()
        try await waitUntil { fake.shieldOn }
        graph.shared.settingsPresenter.setLockEnabled(enabled: false)
        try await waitUntil { !fake.shieldOn }
    }

    /// Graph mit eigenem Ordner und der mitgelieferten Bibel (der Shield zeigt den Vers des Tages).
    private static func graph(_ directory: URL) -> IosGraph {
        let bible = Bundle.main.path(forResource: "luther1912", ofType: "db", inDirectory: "Bundled/Bible") ?? ""
        return IosGraph(directory: directory.path, bundledBiblePath: bible, versesOfTheDay: "43:3:16")
    }

    private func waitUntil(timeout: TimeInterval = 10, _ condition: () -> Bool) async throws {
        let end = Date().addingTimeInterval(timeout)
        while !condition() {
            if Date() > end { return XCTFail("Bedingung nicht erreicht") }
            try await Task.sleep(nanoseconds: 100_000_000)
        }
    }
}
