// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI
import UserNotifications

/// Einstieg der iOS-App (docs/10-ios.md). Der geteilte Kotlin-Code kommt über `AppGraph` aus `TbShared`.
@main
struct TaeglichBrotApp: App {
    @State private var graph = AppGraph.live()
    @State private var router = NotificationRouter()
    @Environment(\.scenePhase) private var scenePhase

    init() {
        TbAppearance.apply()
    }

    var body: some Scene {
        WindowGroup {
            RootView(router: router)
                .environment(graph)
                .task {
                    UNUserNotificationCenter.current().delegate = router
                    await graph.lock.refresh()
                }
        }
        .onChange(of: scenePhase) { _, phase in
            if phase == .active { graph.refreshLockAvailability() }
        }
    }
}
