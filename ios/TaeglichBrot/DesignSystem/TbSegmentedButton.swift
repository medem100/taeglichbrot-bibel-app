// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI

/// Zeigt eine Auswahl sofort, während sie noch gespeichert wird (D92). Der gespeicherte Wert kommt erst über den
/// Kotlin-`Flow` zurück; ohne diesen Zwischenstand meldet die Bindung kurz den alten Wert, und das Bedienelement
/// springt mitten in seiner Glas-Animation. Nach einer Sekunde gilt wieder allein der gespeicherte Wert.
struct TbInstantValue<Value: Equatable, Content: View>: View {
    let value: Value
    let onChange: (Value) -> Void
    @ViewBuilder let content: (Binding<Value>) -> Content

    @State private var pending: Value?

    var body: some View {
        content(Binding(get: { pending ?? value }, set: { select($0) }))
            .task(id: pending) {
                guard pending != nil, (try? await Task.sleep(for: .seconds(1))) != nil else { return }
                pending = nil
            }
    }

    private func select(_ next: Value) {
        guard next != pending ?? value else { return }
        pending = next
        onChange(next)
    }
}

/// Auswahl aus 2–4 Werten (Lesezeit, Erscheinungsbild): das iOS-Segmentsteuerelement im Standard-Look (D85).
/// Kein Häkchen wie bei Material 3.
struct TbSegmentedButton: View {
    let labels: [String]
    let selectedIndex: Int
    var accessibilityLabels: [String]?
    let onSelect: (Int) -> Void

    /// Zählt nur Auswahlen durch Tippen: Haptik als Antwort auf den Finger, nicht auf geladene Werte.
    @State private var taps = 0

    var body: some View {
        TbInstantValue(value: selectedIndex) { index in
            taps += 1
            onSelect(index)
        } content: { selection in
            Picker(selection: selection) {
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
        // Schalter und Schieberegler bringen ihre Haptik selbst mit (D92). Hier ergänzt, auf dem Gerät prüfen.
        .sensoryFeedback(.selection, trigger: taps)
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
            TbInstantValue(value: value, onChange: onChange) { selection in
                Slider(
                    value: Binding(
                        get: { Double(selection.wrappedValue) },
                        set: { selection.wrappedValue = Int($0.rounded()) }
                    ),
                    in: 0...Double(steps - 1),
                    step: 1
                )
            }
            .accessibilityLabel(label)
            .accessibilityValue(valueLabels[min(max(value, 0), valueLabels.count - 1)])
            Text(letter).tbText(largeStyle).accessibilityHidden(true)
        }
        .foregroundStyle(TbColor.onSurface)
        .tint(TbColor.primary)
    }
}
