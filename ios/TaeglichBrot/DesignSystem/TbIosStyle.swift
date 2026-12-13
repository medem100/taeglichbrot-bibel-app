// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI
import UIKit

/// iOS-eigene Bedienelemente in Markenfarben (D85, ersetzt D67 in diesem Punkt): Schriften der Bedientexte ohne
/// die Laufweite von Material 3, Listenfarben wie die gruppierten iOS-Listen, Symbole aus SF Symbols.
enum TbIosType {
    /// Text in Buttons und Listenzeilen: iOS »Body«, ohne Material-Laufweite.
    static let body = TbTextStyle(
        family: nil, size: 17, lineHeight: 22, weight: .regular, tracking: 0, relativeTo: .body
    )
    static let button = TbTextStyle(
        family: nil, size: 17, lineHeight: 22, weight: .semibold, tracking: 0, relativeTo: .body
    )
    static let buttonSmall = TbTextStyle(
        family: nil, size: 15, lineHeight: 20, weight: .semibold, tracking: 0, relativeTo: .subheadline
    )
    static let secondary = TbTextStyle(
        family: nil, size: 15, lineHeight: 20, weight: .regular, tracking: 0, relativeTo: .subheadline
    )
    static let headline = TbTextStyle(
        family: nil, size: 17, lineHeight: 22, weight: .semibold, tracking: 0, relativeTo: .headline
    )
}

extension TbTokens.ColorRole {
    /// Hintergrund gruppierter Listen: hell ein Grauton unter weißen Zeilen, dunkel die Fläche unter helleren Zeilen.
    static let groupedBackground = Color.tbAdaptive(light: surfaceContainer, dark: surface)
    /// Zeilen in gruppierten Listen.
    static let groupedRow = Color.tbAdaptive(light: surfaceContainerLowest, dark: surfaceContainerHigh)
}

extension Color {
    /// Hell/Dunkel aus zwei Token-Farben (keine eigenen Farbwerte, D65).
    static func tbAdaptive(light: Color, dark: Color) -> Color {
        Color(uiColor: UIColor { traits in
            UIColor(traits.userInterfaceStyle == .dark ? dark : light).resolvedColor(with: traits)
        })
    }
}

extension TbIcon {
    /// Das SF Symbol zum Icon aus der Icon-Liste (D85). Wächst mit der Schrift und passt zur Systemschrift.
    var symbol: Image { Image(systemName: symbolName) }

    var symbolName: String {
        switch self {
        case .accessibilityNew: return "accessibility"
        case .arrowBack: return "chevron.backward"
        case .autoStories: return "book.pages"
        case .block: return "nosign"
        case .bookmark: return "bookmark"
        case .check: return "checkmark"
        case .checkCircle: return "checkmark.circle.fill"
        case .chevronRight: return "chevron.forward"
        case .close: return "xmark"
        case .code: return "chevron.left.forwardslash.chevron.right"
        case .darkMode: return "moon"
        case .description: return "doc.text"
        case .download: return "square.and.arrow.down"
        case .error: return "exclamationmark.circle.fill"
        case .formatSize: return "textformat.size"
        case .home: return "house"
        case .lock: return "lock.fill"
        case .lockOpen: return "lock.open.fill"
        case .menuBook: return "book"
        case .pauseCircle: return "pause.circle.fill"
        case .policy: return "hand.raised"
        case .search: return "magnifyingglass"
        case .settings: return "gearshape"
        case .timer: return "timer"
        case .upload: return "square.and.arrow.up"
        }
    }
}

/// Navigationsleiste systemweit in Markenfarben; große Titel in Bricolage Grotesque (D85). Ab iOS 26 nur noch die
/// Schriften (D91).
enum TbAppearance {
    @MainActor
    static func apply() {
        let title = UIColor(TbColor.onSurface)
        let large = UIFontMetrics(forTextStyle: .largeTitle).scaledFont(for: brandFont(size: 34, weight: .bold))
        let inline = UIFont.preferredFont(forTextStyle: .headline)

        let standard = UINavigationBarAppearance()
        standard.configureWithDefaultBackground()
        standard.largeTitleTextAttributes = [.font: large, .foregroundColor: title]
        standard.titleTextAttributes = [.font: inline, .foregroundColor: title]
        UINavigationBar.appearance().standardAppearance = standard
        // Ab iOS 26 nur die Schriften, keine eigenen Hintergründe: Ohne `compact`/`scrollEdge` nimmt UIKit die
        // Standard-Darstellung (an der Scroll-Kante durchsichtig), und Glas und Scroll-Kanten-Effekt wirken (D91).
        if !TbGlass.isActive {
            let scrollEdge = UINavigationBarAppearance()
            scrollEdge.configureWithTransparentBackground()
            scrollEdge.largeTitleTextAttributes = standard.largeTitleTextAttributes
            scrollEdge.titleTextAttributes = standard.titleTextAttributes
            UINavigationBar.appearance().compactAppearance = standard
            UINavigationBar.appearance().scrollEdgeAppearance = scrollEdge
        }
        // Segmentsteuerelemente bleiben im iOS-Standard: iOS 26 ignoriert eine eigene Segmentfarbe, eigener
        // Text wäre dann auf hellem Segment unsichtbar.
    }

    private static func brandFont(size: CGFloat, weight: UIFont.Weight) -> UIFont {
        let descriptor = UIFontDescriptor(fontAttributes: [
            .family: TbType.headlineLarge.family ?? "",
            .traits: [UIFontDescriptor.TraitKey.weight: weight]
        ])
        return UIFont(descriptor: descriptor, size: size)
    }
}
