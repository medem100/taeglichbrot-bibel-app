// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI

/// Auswahl aus 2–4 Werten (Lesezeit, Erscheinungsbild): das iOS-Segmentsteuerelement, ausgewähltes Segment in Gold
/// (`TbAppearance`, D85). Kein Häkchen wie bei Material 3.
struct TbSegmentedButton: View {
    let labels: [String]
    let selectedIndex: Int
    var accessibilityLabels: [String]?
    let onSelect: (Int) -> Void

    var body: some View {
        Picker(selection: Binding(get: { selectedIndex }, set: { onSelect($0) })) {
            ForEach(labels.indices, id: \.self) { index in
                Text(labels[index])
                    .accessibilityLabel(accessibilityLabels?[index] ?? labels[index])
                    .tag(index)
            }
        } label: {
            EmptyView()
        }
        .pickerStyle(.segmented)
        .labelsHidden()
    }
}

/// Schriftgröße wie in den iOS-Einstellungen: Schieberegler zwischen kleinem und großem »A«, in festen Stufen.
struct TbStepSlider: View {
    let value: Int
    let steps: Int
    let label: String
    let valueLabels: [String]
    let smallStyle: TbTextStyle
    let largeStyle: TbTextStyle
    let letter: String
    let onChange: (Int) -> Void

    var body: some View {
        HStack(spacing: TbSpace.space3) {
            Text(letter).tbText(smallStyle).accessibilityHidden(true)
            Slider(
                value: Binding(get: { Double(value) }, set: { onChange(Int($0.rounded())) }),
                in: 0...Double(steps - 1),
                step: 1
            )
            .accessibilityLabel(label)
            .accessibilityValue(valueLabels[min(max(value, 0), valueLabels.count - 1)])
            Text(letter).tbText(largeStyle).accessibilityHidden(true)
        }
        .foregroundStyle(TbColor.onSurface)
        .tint(TbColor.primary)
    }
}
