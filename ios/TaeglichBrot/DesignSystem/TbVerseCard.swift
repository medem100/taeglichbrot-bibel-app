// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI

enum TbVerseCardVariant {
    /// Gold-Fläche. Höchstens einmal pro Screen.
    case today
    /// Ruhige Karte (`surface-container-low`).
    case standard
    /// Großer Vers ohne Fläche (`verse-hero`), z. B. Onboarding.
    case hero
}

/// Vers mit Stellenangabe. Nur Gottes Wort steht in Serifenschrift (Newsreader).
struct TbVerseCard: View {
    let text: String
    let reference: String
    var variant: TbVerseCardVariant = .standard
    var eyebrow: String?
    var title: String?

    var body: some View {
        VStack(alignment: .leading, spacing: TbSpace.space3) {
            if let eyebrow {
                Text(eyebrow).tbText(TbType.labelMedium).foregroundStyle(secondary)
            }
            if let title {
                Text(title).tbText(TbType.verseTitle).accessibilityAddTraits(.isHeader)
            }
            Text(text).tbText(variant == .hero ? TbType.verseHero : TbType.verse)
            Text(reference).tbText(TbType.bodySmall).foregroundStyle(secondary)
        }
        .foregroundStyle(content)
        .padding(TbSpace.space6)
        .frame(maxWidth: .infinity, alignment: .leading)
        .tbSurface(container)
        .accessibilityElement(children: .combine)
    }

    private var container: Color {
        switch variant {
        case .today: return TbColor.primaryContainer
        case .standard: return TbColor.surfaceContainerLow
        case .hero: return .clear
        }
    }

    private var content: Color { variant == .today ? TbColor.onPrimaryContainer : TbColor.onSurface }

    private var secondary: Color { variant == .today ? TbColor.onPrimaryContainer : TbColor.onSurfaceVariant }
}
