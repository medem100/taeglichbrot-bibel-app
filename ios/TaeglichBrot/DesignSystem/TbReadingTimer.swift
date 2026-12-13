// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI

/// Ring mit Restzeit (F05). Fertig: Häkchen und Text. VoiceOver liest nur den Satz, nicht den Ring.
struct TbReadingTimer: View {
    let progress: Double
    let remainingText: String
    let done: Bool
    let doneText: String
    let accessibilityText: String

    var body: some View {
        HStack(spacing: TbSpace.space2) {
            if done {
                TbIcon.checkCircle.symbol
                    .font(.title3)
                    .foregroundStyle(TbColor.primary)
                Text(doneText).tbText(TbType.labelLarge).foregroundStyle(TbColor.onSurface)
            } else {
                ZStack {
                    Circle().stroke(TbColor.surfaceContainerHighest, lineWidth: 3)
                    Circle()
                        .trim(from: 0, to: min(max(progress, 0), 1))
                        .stroke(TbColor.primary, style: StrokeStyle(lineWidth: 3, lineCap: .round))
                        .rotationEffect(.degrees(-90))
                }
                .frame(width: 24, height: 24)
                Text(remainingText).tbText(TbType.labelLarge).foregroundStyle(TbColor.onSurface)
            }
        }
        // Ab iOS 26 legt die Toolbar eine Glaskapsel mit eigenem Innenabstand um den Timer (D91).
        .padding(.horizontal, TbGlass.isActive ? TbSpace.space1 : TbSpace.space4)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(done ? doneText : accessibilityText)
        .accessibilityAddTraits(.updatesFrequently)
    }
}
