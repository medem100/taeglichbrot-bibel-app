// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI

/// Einstieg der iOS-App (docs/10-ios.md). Der geteilte Kotlin-Code kommt über `AppGraph` aus `TbShared`.
@main
struct TaeglichBrotApp: App {
    @State private var graph = AppGraph.live()

    var body: some Scene {
        WindowGroup {
            RootView()
                .environment(graph)
        }
    }
}
