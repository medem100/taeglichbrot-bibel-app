// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI

/// »Geschafft!«-Banner (F05) auf der Gold-Fläche. Die Aktion steht als Text-Button in der Textfarbe der Fläche.
struct TbDoneBanner: View {
    let title: String
    let bodyText: String
    var action: TbStatusAction?

    var body: some View {
        VStack(alignment: .leading, spacing: TbSpace.space2) {
            HStack(spacing: TbSpace.space3) {
                TbIcon.checkCircle.image.resizable().frame(width: 24, height: 24).accessibilityHidden(true)
                Text(title).tbText(TbType.headlineSmall).accessibilityAddTraits(.isHeader)
            }
            Text(bodyText).tbText(TbType.bodyMedium)
            if let action {
                Button(action: action.action) {
                    Text(action.title).tbText(TbType.labelLarge).frame(minHeight: 44)
                }
                .buttonStyle(TbPressStyle())
            }
        }
        .foregroundStyle(TbColor.onPrimaryContainer)
        .padding(TbSpace.space4)
        .frame(maxWidth: .infinity, alignment: .leading)
        .tbSurface(TbColor.primaryContainer)
    }
}

/// Ende eines Kapitels: Abstand und tonaler Button »Weiter zu …« (R24).
struct TbChapterEnd: View {
    let nextText: String
    let onNext: () -> Void

    var body: some View {
        VStack(spacing: 0) {
            Spacer().frame(height: TbSpace.space12)
            TbButton(title: nextText, variant: .tonal, fullWidth: true, action: onNext)
        }
    }
}

/// Große Zahl der Serie mit Beschriftung und Joker-Hinweis (F06).
struct TbStreak: View {
    let count: Int
    let label: String
    var detail: String?

    var body: some View {
        VStack(alignment: .leading, spacing: TbSpace.space1) {
            Text(String(count))
                .tbText(TbType.displayLarge)
                .foregroundStyle(TbColor.onSurface)
                .contentTransition(.numericText())
            Text(label).tbText(TbType.bodyLarge).foregroundStyle(TbColor.onSurface)
            if let detail {
                Text(detail).tbText(TbType.labelMedium).foregroundStyle(TbColor.onSurfaceVariant)
            }
        }
        .accessibilityElement(children: .combine)
    }
}
