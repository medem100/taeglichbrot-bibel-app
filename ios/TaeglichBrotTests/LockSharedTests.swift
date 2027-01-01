// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import LockShared
import XCTest

/// RI01, RI03, RI07: Entscheidungen der Erweiterungen aus dem Snapshot, ohne Gerät.
final class LockSharedTests: XCTestCase {
    private let calendar = Calendar(identifier: .gregorian)

    private func date(_ day: Int, _ hour: Int, _ minute: Int = 0) -> Date {
        calendar.date(from: DateComponents(year: 2026, month: 12, day: day, hour: hour, minute: minute))!
    }

    private func snapshot(
        today: String = "2026-12-01", completed: Bool = false, pauseUntil: Date? = nil, pauseUsed: Bool = false
    ) -> LockSnapshot {
        LockSnapshot(
            lockEnabled: true, hasSelection: true, today: today, todayCompleted: completed, pauseUntil: pauseUntil,
            pauseUsedToday: pauseUsed, remainingMinutes: 5, notificationsAllowed: true,
            texts: ShieldTexts(
                title: "t", remaining: "r", verse: "v", reference: "ref", readNow: "n", pause: "p", openApp: "o",
                notificationTitle: "nt", notificationBody: "nb"
            ),
            writtenAt: date(1, 8)
        )
    }

    func testRI01_shieldWhenNotCompleted() {
        XCTAssertTrue(snapshot().needsShield(at: date(1, 12), calendar: calendar))
        XCTAssertFalse(snapshot(completed: true).needsShield(at: date(1, 12), calendar: calendar))
    }

    func testRI03_noShieldDuringPauseButAfter() {
        let pause = snapshot(pauseUntil: date(1, 12, 5), pauseUsed: true)
        XCTAssertFalse(pause.needsShield(at: date(1, 12, 1), calendar: calendar))
        XCTAssertTrue(pause.needsShield(at: date(1, 12, 6), calendar: calendar))
    }

    func testRI07_staleSnapshotCountsAsNotCompletedWithPauseAvailable() {
        let stale = snapshot(today: "2026-11-30", completed: true, pauseUsed: true)
        let current = stale.effective(on: date(1, 0, 1), calendar: calendar)
        XCTAssertFalse(current.todayCompleted)
        XCTAssertFalse(current.pauseUsedToday)
        XCTAssertTrue(stale.needsShield(at: date(1, 0, 1), calendar: calendar))
    }

    func testRI03_pauseScheduleIsFifteenMinutesAndEndsAtPauseEnd() {
        let until = date(1, 23, 58)
        let plan = LockSchedules.pause(until: until, calendar: calendar)
        let start = calendar.date(from: plan.start)!
        let end = calendar.date(from: plan.end)!
        XCTAssertEqual(end, until)
        XCTAssertEqual(end.timeIntervalSince(start), LockSchedules.minimumLength)
    }

    func testRI02_dailyScheduleCoversTheWholeDay() {
        XCTAssertEqual(LockSchedules.day.start.hour, 0)
        XCTAssertEqual(LockSchedules.day.end.hour, 23)
        XCTAssertEqual(LockSchedules.day.end.minute, 59)
    }

    func testStoreKeepsEventsUntilTaken() {
        let defaults = UserDefaults(suiteName: "test-\(UUID().uuidString)")!
        let store = LockStore(defaults: defaults)
        store.append(LockEvent(kind: .pauseStarted, at: date(1, 9)))
        XCTAssertEqual(store.takeEvents().count, 1)
        XCTAssertTrue(store.takeEvents().isEmpty)
    }

    /// I1: Zwei Prozesse (App, Shield) schreiben unabhängig; nichts geht verloren, älteste zuerst.
    func testStoreKeepsEveryEventFromSeparateWriters() {
        let suite = "test-\(UUID().uuidString)"
        let app = LockStore(defaults: UserDefaults(suiteName: suite)!)
        let shield = LockStore(defaults: UserDefaults(suiteName: suite)!)
        shield.append(LockEvent(kind: .pauseStarted, at: date(1, 10)))
        app.append(LockEvent(kind: .pauseStarted, at: date(1, 9)))
        XCTAssertEqual(app.takeEvents().map(\.at), [date(1, 9), date(1, 10)])
        XCTAssertTrue(shield.takeEvents().isEmpty)
    }

    func testStoreTakesOverLegacyEventArray() throws {
        let defaults = UserDefaults(suiteName: "test-\(UUID().uuidString)")!
        let legacy = [LockEvent(kind: .pauseStarted, at: date(1, 8))]
        defaults.set(try JSONEncoder().encode(legacy), forKey: "events")
        XCTAssertEqual(LockStore(defaults: defaults).takeEvents(), legacy)
        XCTAssertNil(defaults.object(forKey: "events"))
    }

    func testL02_probeLogKeepsEntriesInOrderAndClears() {
        let log = LimitProbeLog(defaults: UserDefaults(suiteName: "test-\(UUID().uuidString)"))
        log.append("zwei", at: date(1, 10))
        log.append("eins", at: date(1, 9))
        XCTAssertEqual(log.entries.map(\.text), ["eins", "zwei"])
        log.clear()
        XCTAssertTrue(log.entries.isEmpty)
    }
}
