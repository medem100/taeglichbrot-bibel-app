// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI

/// Vorschau der Schriftgröße (F07). Reserviert immer die Höhe der höchsten Stufe und blendet zwischen den Stufen
/// über, damit die Liste darunter beim Schieben ruhig steht (D92).
struct FontPreview: View {
    let verse: String
    let step: Int

    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    var body: some View {
        ZStack(alignment: .topLeading) {
            ForEach(0..<4, id: \.self) { other in
                text(step: other).hidden().accessibilityHidden(true)
            }
            text(step: step).id(step).transition(.opacity)
        }
        .animation(reduceMotion ? nil : .easeInOut(duration: 0.2), value: step)
    }

    private func text(step: Int) -> some View {
        Text(verse)
            .tbText(ReaderView.verseStyle(step: step))
            .foregroundStyle(TbColor.onSurface)
            .frame(maxWidth: .infinity, alignment: .leading)
    }
}
