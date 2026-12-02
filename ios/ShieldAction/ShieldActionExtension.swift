// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import DeviceActivity
import Foundation
import LockShared
import ManagedSettings
import UserNotifications

/// Buttons des Shields. »Jetzt lesen« schickt genau eine lokale Benachrichtigung (RI04, D70), »Notfall-Pause« hebt
/// den Shield für 5 Minuten auf und plant das Ende (RI03).
final class ShieldActionExtension: ShieldActionDelegate {
    private let store = LockStore()

    override func handle(
        action: ShieldAction, for application: ApplicationToken,
        completionHandler: @escaping (ShieldActionResponse) -> Void
    ) {
        handle(action, completionHandler)
    }

    override func handle(
        action: ShieldAction, for webDomain: WebDomainToken,
        completionHandler: @escaping (ShieldActionResponse) -> Void
    ) {
        handle(action, completionHandler)
    }

    override func handle(
        action: ShieldAction, for category: ActivityCategoryToken,
        completionHandler: @escaping (ShieldActionResponse) -> Void
    ) {
        handle(action, completionHandler)
    }

    private func handle(_ action: ShieldAction, _ completion: @escaping (ShieldActionResponse) -> Void) {
        switch action {
        case .primaryButtonPressed:
            notifyReadNow { completion(.close) }
        case .secondaryButtonPressed:
            startPause()
            completion(.none)
        @unknown default:
            completion(.close)
        }
    }

    /// RI04: eine Benachrichtigung, gleiche Kennung (ersetzt eine ältere), sofort.
    private func notifyReadNow(_ done: @escaping () -> Void) {
        guard let texts = store.snapshot?.texts else { return done() }
        let content = UNMutableNotificationContent()
        content.title = texts.notificationTitle
        content.body = texts.notificationBody
        content.userInfo = ["url": LockShared.readURL.absoluteString]
        let request = UNNotificationRequest(identifier: LockShared.notificationId, content: content, trigger: nil)
        UNUserNotificationCenter.current().add(request) { _ in done() }
    }

    /// RI03: nur, wenn heute noch keine Pause lief.
    private func startPause() {
        let now = Date()
        guard var snapshot = store.snapshot?.effective(on: now), !snapshot.pauseUsedToday else { return }
        let until = now.addingTimeInterval(5 * 60)
        ManagedSettingsStore(named: ManagedSettingsStore.Name(LockShared.storeName)).clearAllSettings()
        store.append(LockEvent(kind: .pauseStarted, at: now))
        snapshot.pauseUntil = until
        snapshot.pauseUsedToday = true
        store.snapshot = snapshot
        let plan = LockSchedules.pause(until: until)
        let schedule = DeviceActivitySchedule(intervalStart: plan.start, intervalEnd: plan.end, repeats: false)
        try? DeviceActivityCenter().startMonitoring(DeviceActivityName(LockShared.pauseActivity), during: schedule)
    }
}
