// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI

/// Gruppenüberschrift in Listen (`title-small` in `primary`).
struct TbListHeader: View {
    let text: String

    var body: some View {
        Text(text)
            .tbText(TbType.titleSmall)
            .foregroundStyle(TbColor.primary)
            .padding(.horizontal, TbSpace.space4)
            .padding(.top, TbSpace.space6)
            .padding(.bottom, TbSpace.space2)
            .frame(maxWidth: .infinity, alignment: .leading)
            .accessibilityAddTraits(.isHeader)
    }
}

/// Listenzeile. Bei großer Schrift wandert der Wert hinten unter die Überschrift.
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
        HStack(spacing: TbSpace.space4) {
            if let icon {
                icon.image.resizable().frame(width: 24, height: 24).foregroundStyle(TbColor.onSurfaceVariant)
            }
            VStack(alignment: .leading, spacing: 2) {
                Text(headline).tbText(TbType.bodyLarge).foregroundStyle(TbColor.onSurface)
                let below = [supporting, valueBelow ? trailing : nil].compactMap { $0 }
                if !below.isEmpty {
                    Text(below.joined(separator: "\n"))
                        .tbText(TbType.bodyMedium)
                        .foregroundStyle(TbColor.onSurfaceVariant)
                }
            }
            Spacer(minLength: 0)
            if let trailing, !valueBelow {
                Text(trailing).tbText(TbType.bodyMedium).foregroundStyle(TbColor.onSurfaceVariant)
            }
            if showChevron {
                TbIcon.chevronRight.image.resizable().frame(width: 24, height: 24)
                    .foregroundStyle(TbColor.onSurfaceVariant)
            }
        }
        .padding(.horizontal, TbSpace.space4)
        .padding(.vertical, TbSpace.space3)
        .frame(minHeight: 56)
        .contentShape(Rectangle())
        .accessibilityElement(children: .combine)
    }
}

/// Listenzeile mit Schalter. Der Schalter ist der iOS-`Toggle`, eingefärbt mit `primary` (D67).
struct TbSwitchListItem: View {
    let headline: String
    @Binding var isOn: Bool
    var supporting: String?
    var icon: TbIcon?

    var body: some View {
        Toggle(isOn: $isOn) {
            HStack(spacing: TbSpace.space4) {
                if let icon {
                    icon.image.resizable().frame(width: 24, height: 24).foregroundStyle(TbColor.onSurfaceVariant)
                }
                VStack(alignment: .leading, spacing: 2) {
                    Text(headline).tbText(TbType.bodyLarge).foregroundStyle(TbColor.onSurface)
                    if let supporting {
                        Text(supporting).tbText(TbType.bodyMedium).foregroundStyle(TbColor.onSurfaceVariant)
                    }
                }
            }
        }
        .tint(TbColor.primary)
        .padding(.horizontal, TbSpace.space4)
        .padding(.vertical, TbSpace.space3)
        .frame(minHeight: 56)
    }
}
