// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import Observation
import TbShared

/// Macht einen Kotlin-`Flow` für SwiftUI beobachtbar (D62): `IosGraph.watch` ruft auf dem Main-Thread zurück.
@MainActor
@Observable
final class Watched<Value> {
    private(set) var value: Value?
    @ObservationIgnored private var watch: Watch?

    init(_ graph: IosGraph, _ flow: Kotlinx_coroutines_coreFlow) {
        watch = graph.watch(flow: flow) { [weak self] next in
            guard let value = next as? Value else { return }
            MainActor.assumeIsolated { self?.value = value }
        }
    }

    deinit {
        watch?.cancel()
    }
}
