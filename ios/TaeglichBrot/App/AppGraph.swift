// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import Foundation
import LockShared
import Observation
import TbShared
import UserNotifications

/// Hält den geteilten Objekt-Graphen (`IosGraph`) und die Sperre für die ganze App. Wird einmal beim Start angelegt.
@MainActor
@Observable
final class AppGraph {
    let shared: IosGraph
    let lock: LockCoordinator

    init(shared: IosGraph, controller: LockController, store: LockStore) {
        self.shared = shared
        lock = LockCoordinator(graph: shared, controller: controller, store: store)
    }

    /// Echte Speicherorte: Application Support der App, Bibel aus dem App-Bundle. Mit `-uiTestFakeLock` (UI-Tests)
    /// läuft die Sperre über `FakeLockController`, `-uiTestReset` löscht vorher alle Daten.
    static func live(bundle: Bundle = .main, arguments: [String] = ProcessInfo.processInfo.arguments) -> AppGraph {
        let support = FileManager.default.urls(for: .applicationSupportDirectory, in: .userDomainMask)[0]
        let directory = support.appendingPathComponent("TaeglichBrot", isDirectory: true)
        if arguments.contains("-uiTestReset") {
            // UI-Tests beginnen mit einer frischen Installation (Onboarding, Ziel, Serie).
            try? FileManager.default.removeItem(at: directory)
            LockStore().snapshot = nil
        }
        try? FileManager.default.createDirectory(at: directory, withIntermediateDirectories: true)
        let bible = bundle.path(forResource: "luther1912", ofType: "db", inDirectory: "Bundled/Bible") ?? ""
        let versesPath = bundle.path(forResource: "verses_of_the_day", ofType: "txt", inDirectory: "Bundled/Bible")
        let verses = versesPath.flatMap { try? String(contentsOfFile: $0, encoding: .utf8) } ?? ""
        let store = LockStore()
        let controller: LockController = arguments.contains("-uiTestFakeLock")
            ? FakeLockController() : ScreenTimeLockController(store: store)
        let shared = IosGraph(directory: directory.path, bundledBiblePath: bible, versesOfTheDay: verses)
        return AppGraph(shared: shared, controller: controller, store: store)
    }

    /// RI05: Erlaubnis und Auswahl der Bildschirmzeit neu lesen und weitergeben.
    func refreshLockAvailability() {
        Task { await lock.refresh() }
    }

    /// RI05: Bildschirmzeit-Erlaubnis anfragen.
    func requestLockPermission() {
        Task { await lock.requestPermission() }
    }
}

/// Tippen auf die Benachrichtigung »Tippe, um zu lesen.« öffnet die Lese-Ansicht (RI04).
final class NotificationRouter: NSObject, UNUserNotificationCenterDelegate {
    var open: (URL) -> Void = { _ in }

    func userNotificationCenter(
        _ center: UNUserNotificationCenter, didReceive response: UNNotificationResponse,
        withCompletionHandler completionHandler: @escaping () -> Void
    ) {
        if let text = response.notification.request.content.userInfo["url"] as? String, let url = URL(string: text) {
            DispatchQueue.main.async { self.open(url) }
        }
        completionHandler()
    }
}
