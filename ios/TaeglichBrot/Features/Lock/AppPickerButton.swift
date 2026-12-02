// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import FamilyControls
import SwiftUI

/// App-Auswahl (statt F02): nur der `FamilyActivityPicker`, keine Liste »Oft ablenkend« (docs/10-ios.md).
struct AppPickerButton: View {
    @Environment(AppGraph.self) private var graph
    @State private var showPicker = false
    @State private var selection = FamilyActivitySelection()

    var body: some View {
        TbListItem(
            headline: L10n.setApps,
            supporting: graph.lock.controller.selectionCount > 0
                ? L10n.iosAppsSelected(graph.lock.controller.selectionCount) : L10n.statusOffNoapps,
            icon: .block,
            showChevron: true
        ) {
            selection = graph.lock.controller.selection
            showPicker = true
        }
        .familyActivityPicker(isPresented: $showPicker, selection: $selection)
        .onChange(of: selection) { _, newValue in
            graph.lock.controller.selection = newValue
            Task { await graph.lock.selectionChanged() }
        }
        .accessibilityIdentifier("pickApps")
    }
}
