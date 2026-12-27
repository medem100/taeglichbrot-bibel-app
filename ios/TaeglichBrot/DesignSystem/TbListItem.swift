// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI

/// Abschnittstitel einer gruppierten Liste: kleine Systemschrift in `on-surface-variant`, wie auf iOS (D85); ab
/// iOS 26 nicht mehr in Großbuchstaben (D91).
struct TbListHeader: View {
    let text: String

    var body: some View {
        Text(text)
            .tbText(TbType.bodySmall)
            .tbSectionHeaderCase()
            .foregroundStyle(TbColor.onSurfaceVariant)
            .accessibilityAddTraits(.isHeader)
    }
}

/// Zeile einer gruppierten iOS-Liste: Symbol in Gold, Titel, darunter eine Zeile Erklärung, rechts Wert und Pfeil.
/// Abstände nach außen setzt die `List`; außerhalb einer Liste mit `.tbGroupedRow()` einbetten.
/// Bei großer Schrift wandert der Wert hinten unter die Überschrift.
struct TbListItem: View {
    let headline: String
    var supporting: String?
    var icon: TbIcon?
    var trailing: String?
    var showChevron = false
    var action: (() -> Void)?

    @Environment(\.dynamicTypeSize) private var typeSize

    var body: some View {
        if let action {
            Button(action: action) { row }.buttonStyle(TbPressStyle())
        } else {
            row
        }
    }

    private var valueBelow: Bool { trailing != nil && typeSize.isAccessibilitySize }

    private var row: some View {
        HStack(spacing: TbSpace.space3) {
            if let icon {
                icon.symbol
                    .foregroundStyle(TbColor.primary)
                    .frame(minWidth: 28)
                    .accessibilityHidden(true)
            }
            VStack(alignment: .leading, spacing: 2) {
                Text(headline).tbText(TbIosType.body).foregroundStyle(TbColor.onSurface)
                let below = [supporting, valueBelow ? trailing : nil].compactMap { $0 }
                if !below.isEmpty {
                    Text(below.joined(separator: "\n"))
                        .tbText(TbIosType.secondary)
                        .foregroundStyle(TbColor.onSurfaceVariant)
                }
            }
            Spacer(minLength: 0)
            if let trailing, !valueBelow {
                Text(trailing).tbText(TbIosType.body).foregroundStyle(TbColor.onSurfaceVariant)
            }
            if showChevron {
                TbIcon.chevronRight.symbol
                    .font(.footnote.weight(.semibold))
                    .foregroundStyle(TbColor.outline)
                    .accessibilityHidden(true)
            }
        }
        .padding(.vertical, TbSpace.space1)
        .frame(minHeight: 44)
        .contentShape(Rectangle())
        .accessibilityElement(children: .combine)
    }
}

/// Zeile mit Schalter: der iOS-`Toggle` in Gold.
struct TbSwitchListItem: View {
    let headline: String
    @Binding var isOn: Bool
    var supporting: String?
    var icon: TbIcon?

    var body: some View {
        TbInstantValue(value: isOn) { isOn = $0 } content: { selection in
            Toggle(isOn: selection) { label }
        }
        .tint(TbColor.primary)
        .padding(.vertical, TbSpace.space1)
        .frame(minHeight: 44)
    }

    private var label: some View {
        HStack(spacing: TbSpace.space3) {
            if let icon {
                icon.symbol
                    .foregroundStyle(TbColor.primary)
                    .frame(minWidth: 28)
                    .accessibilityHidden(true)
            }
            VStack(alignment: .leading, spacing: 2) {
                Text(headline).tbText(TbIosType.body).foregroundStyle(TbColor.onSurface)
                if let supporting {
                    Text(supporting).tbText(TbIosType.secondary).foregroundStyle(TbColor.onSurfaceVariant)
                }
            }
        }
    }
}

extension View {
    /// Einzelne Zeile außerhalb einer `List` wie eine gruppierte Zeile darstellen (z. B. im Onboarding).
    func tbGroupedRow() -> some View {
        padding(.horizontal, TbSpace.space4)
            .padding(.vertical, TbSpace.space2)
            .tbSurface(TbColor.groupedRow, radius: TbGlass.groupedRadius)
    }

    /// Zeile in einer gruppierten `List` in Markenfarben.
    func tbListRow() -> some View {
        listRowBackground(TbColor.groupedRow)
    }
}
