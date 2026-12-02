// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import FamilyControls
import Foundation
import LockShared
import Observation
import TbShared
import UserNotifications

/// Setzt die Entscheidungen des `LockPresenter` um (RI01–RI07): Shield an/aus, Snapshot für die Erweiterungen,
/// Zeitpläne. Übernimmt Pausen, die der Shield gestartet hat (RI03).
@MainActor
@Observable
final class LockCoordinator {
    let controller: LockController
    private let graph: IosGraph
    private let store: LockStore
    @ObservationIgnored private var watch: Watch?
    private(set) var decision: LockDecision?
    private(set) var notificationsAllowed = false
    /// Beobachtbare Kopien für die Oberfläche: `controller` ist kein `@Observable`, Ansichten lesen nur diese
    /// Werte. Sonst zeigen Startseite, Statuskarte und Liste unterschiedlich alte Zahlen.
    private(set) var isAuthorized = false
    private(set) var selectionCount = 0

    init(graph: IosGraph, controller: LockController, store: LockStore) {
        self.graph = graph
        self.controller = controller
        self.store = store
        publishAvailability()
    }

    /// Zahlen sofort an Oberfläche und Presenter geben, ohne vorher auf etwas zu warten.
    private func publishAvailability() {
        isAuthorized = controller.isAuthorized
        selectionCount = controller.selectionCount
        graph.lock.setSelectionCount(count: Int32(isAuthorized ? selectionCount : 0))
        graph.home.setLockAvailability(permitted: isAuthorized, selectedCount: Int32(selectionCount))
    }

    /// Beim Start und bei jeder Rückkehr in den Vordergrund.
    func refresh() async {
        for event in store.takeEvents() where event.kind == .pauseStarted {
            try? await graph.lock.recordPauseStarted(atEpochMs: Int64(event.at.timeIntervalSince1970 * 1000))
        }
        let settings = await UNUserNotificationCenter.current().notificationSettings()
        notificationsAllowed = settings.authorizationStatus == .authorized
        publishAvailability()
        if watch == nil {
            watch = graph.watch(flow: graph.lock.decisions) { [weak self] next in
                guard let decision = next as? LockDecision else { return }
                MainActor.assumeIsolated { self?.apply(decision) }
            }
        }
        if controller.isAuthorized { controller.startDailySchedule() }
    }

    /// RI05: Bildschirmzeit erlauben, danach Benachrichtigungen für »Jetzt lesen« (RI04).
    func requestPermission() async {
        await controller.requestAuthorization()
        // Nur mit echter Sperre: Der System-Dialog würde UI-Tests mit der Fake-Sperre blockieren.
        if controller is ScreenTimeLockController {
            _ = try? await UNUserNotificationCenter.current().requestAuthorization(options: [.alert, .sound])
        }
        await refresh()
    }

    /// Auswahl aus dem `FamilyActivityPicker` übernehmen.
    func setSelection(_ selection: FamilyActivitySelection) {
        controller.selection = selection
        publishAvailability()
        Task { await refresh() }
    }

    /// F08 in der App: Notfall-Pause starten (R13). `false`, wenn heute schon benutzt.
    func startPause() async -> Bool {
        let until = (try? await graph.lock.startPause()) ?? 0
        guard until.int64Value > 0 else { return false }
        controller.schedulePauseEnd(until: Self.date(until.int64Value))
        return true
    }

    private func apply(_ decision: LockDecision) {
        self.decision = decision
        store.snapshot = snapshot(decision)
        if decision.lockEnabled && decision.hasSelection {
            controller.applyShield(decision.shield)
        } else {
            controller.stopAll()
        }
        if decision.pauseUntilEpochMs > 0 {
            controller.schedulePauseEnd(until: Self.date(decision.pauseUntilEpochMs))
        }
    }

    private func snapshot(_ decision: LockDecision) -> LockSnapshot {
        let minutes = Int(decision.remainingMinutes)
        let pauseUntil = decision.pauseUntilEpochMs > 0 ? Self.date(decision.pauseUntilEpochMs) : nil
        return LockSnapshot(
            lockEnabled: decision.lockEnabled,
            hasSelection: decision.hasSelection,
            today: decision.today,
            todayCompleted: decision.todayCompleted,
            pauseUntil: pauseUntil,
            pauseUsedToday: decision.pauseUsedToday,
            remainingMinutes: minutes,
            notificationsAllowed: notificationsAllowed,
            texts: ShieldTexts(
                title: L10n.lockTitle,
                remaining: L10n.lockRemaining(minutes),
                verse: decision.verseText,
                reference: L10n.verseReference(
                    decision.verseBook, Int(decision.verseChapter), Int(decision.verseNumber)
                ),
                readNow: L10n.iosShieldRead,
                pause: L10n.iosShieldPause,
                openApp: L10n.iosShieldOpenApp,
                notificationTitle: L10n.appName,
                notificationBody: L10n.iosNotificationBody
            ),
            writtenAt: Date()
        )
    }

    private static func date(_ epochMs: Int64) -> Date {
        Date(timeIntervalSince1970: TimeInterval(epochMs) / 1000)
    }
}
