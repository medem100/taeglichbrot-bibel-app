// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI

/// Auswahl aus 2–4 Werten (Lesezeit, Theme, Schriftgröße). Aussehen wie das Design System: aktive Fläche
/// `secondary-container`, Rand `outline`, ganze Breite.
struct TbSegmentedButton: View {
    let labels: [String]
    let selectedIndex: Int
    var accessibilityLabels: [String]?
    var labelStyle: (Int) -> TbTextStyle = { _ in TbType.labelLarge }
    let onSelect: (Int) -> Void

    var body: some View {
        HStack(spacing: 0) {
            ForEach(labels.indices, id: \.self) { index in
                let selected = index == selectedIndex
                Button {
                    onSelect(index)
                } label: {
                    HStack(spacing: TbSpace.space1) {
                        if selected {
                            TbIcon.check.image.resizable().frame(width: 18, height: 18)
                        }
                        Text(labels[index]).tbText(labelStyle(index))
                    }
                    .frame(maxWidth: .infinity, minHeight: 44)
                    .foregroundStyle(selected ? TbColor.onSecondaryContainer : TbColor.onSurface)
                    .background(selected ? TbColor.secondaryContainer : TbColor.surface)
                }
                .buttonStyle(TbPressStyle())
                .accessibilityLabel(accessibilityLabels?[index] ?? labels[index])
                .accessibilityAddTraits(selected ? [.isSelected] : [])
                if index < labels.count - 1 {
                    Rectangle().fill(TbColor.outline).frame(width: 1)
                }
            }
        }
        .clipShape(Capsule())
        .overlay(Capsule().strokeBorder(TbColor.outline, lineWidth: 1))
        .fixedSize(horizontal: false, vertical: true)
    }
}
