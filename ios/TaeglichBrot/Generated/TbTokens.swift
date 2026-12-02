// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.
// Generiert von :tools:ios-resources aus design/tokens.json (D66). Nicht von Hand ändern.

import SwiftUI
import UIKit

// swiftlint:disable all
public enum TbTokens {
    /// Farbrollen (M3), hell und dunkel. Dynamic Color gibt es nicht.
    public enum ColorRole {
        public static let primary = Color(tbLight: 0x785900FF, dark: 0xF9BD14FF)
        public static let onPrimary = Color(tbLight: 0xFFFFFFFF, dark: 0x3F2E00FF)
        public static let primaryContainer = Color(tbLight: 0xF2B705FF, dark: 0xF2B705FF)
        public static let onPrimaryContainer = Color(tbLight: 0x251A00FF, dark: 0x251A00FF)
        public static let secondary = Color(tbLight: 0x3E6656FF, dark: 0xA4D0BCFF)
        public static let onSecondary = Color(tbLight: 0xFFFFFFFF, dark: 0x0C3729FF)
        public static let secondaryContainer = Color(tbLight: 0xC0ECD7FF, dark: 0x264E3FFF)
        public static let onSecondaryContainer = Color(tbLight: 0x002116FF, dark: 0xC0ECD7FF)
        public static let tertiary = Color(tbLight: 0x2A6953FF, dark: 0x94D4B8FF)
        public static let onTertiary = Color(tbLight: 0xFFFFFFFF, dark: 0x003828FF)
        public static let tertiaryContainer = Color(tbLight: 0xAFF0D4FF, dark: 0x09513CFF)
        public static let onTertiaryContainer = Color(tbLight: 0x002116FF, dark: 0xAFF0D4FF)
        public static let error = Color(tbLight: 0xBA1B17FF, dark: 0xFFB4AAFF)
        public static let onError = Color(tbLight: 0xFFFFFFFF, dark: 0x690003FF)
        public static let errorContainer = Color(tbLight: 0xFFDAD5FF, dark: 0x930005FF)
        public static let onErrorContainer = Color(tbLight: 0x410001FF, dark: 0xFFDAD5FF)
        public static let surface = Color(tbLight: 0xF8FAF6FF, dark: 0x00170FFF)
        public static let surfaceDim = Color(tbLight: 0xD8DBD7FF, dark: 0x00170FFF)
        public static let surfaceBright = Color(tbLight: 0xF8FAF6FF, dark: 0x243E34FF)
        public static let surfaceContainerLowest = Color(tbLight: 0xFFFFFFFF, dark: 0x00120AFF)
        public static let surfaceContainerLow = Color(tbLight: 0xF2F4F1FF, dark: 0x052017FF)
        public static let surfaceContainer = Color(tbLight: 0xECEEEBFF, dark: 0x09241BFF)
        public static let surfaceContainerHigh = Color(tbLight: 0xE6E9E5FF, dark: 0x142F25FF)
        public static let surfaceContainerHighest = Color(tbLight: 0xE1E3E0FF, dark: 0x1F3A2FFF)
        public static let onSurface = Color(tbLight: 0x191C1AFF, dark: 0xE1E3E0FF)
        public static let onSurfaceVariant = Color(tbLight: 0x404944FF, dark: 0xBFC9C2FF)
        public static let outline = Color(tbLight: 0x707974FF, dark: 0x89938DFF)
        public static let outlineVariant = Color(tbLight: 0xBFC9C2FF, dark: 0x404944FF)
        public static let inverseSurface = Color(tbLight: 0x2E312FFF, dark: 0xE1E3E0FF)
        public static let inverseOnSurface = Color(tbLight: 0xEFF1EEFF, dark: 0x2E312FFF)
        public static let inversePrimary = Color(tbLight: 0xF9BD14FF, dark: 0x785900FF)
        public static let surfaceTint = Color(tbLight: 0x785900FF, dark: 0xF9BD14FF)
        public static let surfaceVariant = Color(tbLight: 0xDBE5DEFF, dark: 0x404944FF)
        public static let primaryFixed = Color(tbLight: 0xFFDF9DFF, dark: 0xFFDF9DFF)
        public static let primaryFixedDim = Color(tbLight: 0xF9BD14FF, dark: 0xF9BD14FF)
        public static let onPrimaryFixed = Color(tbLight: 0x251A00FF, dark: 0x251A00FF)
        public static let onPrimaryFixedVariant = Color(tbLight: 0x5B4300FF, dark: 0x5B4300FF)
        public static let secondaryFixed = Color(tbLight: 0xC0ECD7FF, dark: 0xC0ECD7FF)
        public static let secondaryFixedDim = Color(tbLight: 0xA4D0BCFF, dark: 0xA4D0BCFF)
        public static let onSecondaryFixed = Color(tbLight: 0x002116FF, dark: 0x002116FF)
        public static let onSecondaryFixedVariant = Color(tbLight: 0x264E3FFF, dark: 0x264E3FFF)
        public static let tertiaryFixed = Color(tbLight: 0xAFF0D4FF, dark: 0xAFF0D4FF)
        public static let tertiaryFixedDim = Color(tbLight: 0x94D4B8FF, dark: 0x94D4B8FF)
        public static let onTertiaryFixed = Color(tbLight: 0x002116FF, dark: 0x002116FF)
        public static let onTertiaryFixedVariant = Color(tbLight: 0x09513CFF, dark: 0x09513CFF)
        public static let scrim = Color(tbLight: 0x000000FF, dark: 0x000000FF)
        public static let brandGold = Color(tbLight: 0xF2B705FF, dark: 0xF2B705FF)
        public static let brandForest = Color(tbLight: 0x12372AFF, dark: 0x12372AFF)
    }

    /// Typo-Skala. Größen in pt; `lineHeight` als Zeilenhöhe, `tracking` als Laufweite.
    public enum Typography {
        public static let displayLarge = TbTextStyle(family: "Bricolage Grotesque", size: 57, lineHeight: 60, weight: .bold, tracking: -1.5, relativeTo: .largeTitle)
        public static let displayMedium = TbTextStyle(family: "Bricolage Grotesque", size: 45, lineHeight: 48, weight: .bold, tracking: -1, relativeTo: .largeTitle)
        public static let displaySmall = TbTextStyle(family: "Bricolage Grotesque", size: 36, lineHeight: 40, weight: .bold, tracking: -0.5, relativeTo: .largeTitle)
        public static let headlineLarge = TbTextStyle(family: "Bricolage Grotesque", size: 32, lineHeight: 38, weight: .semibold, tracking: -0.5, relativeTo: .title)
        public static let headlineMedium = TbTextStyle(family: "Bricolage Grotesque", size: 28, lineHeight: 34, weight: .semibold, tracking: -0.25, relativeTo: .title)
        public static let headlineSmall = TbTextStyle(family: "Bricolage Grotesque", size: 24, lineHeight: 30, weight: .semibold, tracking: 0, relativeTo: .title2)
        public static let verseHero = TbTextStyle(family: "Newsreader", size: 32, lineHeight: 42, weight: .regular, tracking: -0.25, relativeTo: .body)
        public static let verseTitle = TbTextStyle(family: "Newsreader", size: 24, lineHeight: 32, weight: .medium, tracking: 0, relativeTo: .body)
        public static let verse = TbTextStyle(family: "Newsreader", size: 20, lineHeight: 32, weight: .regular, tracking: 0, relativeTo: .body)
        public static let titleLarge = TbTextStyle(family: nil, size: 22, lineHeight: 28, weight: .regular, tracking: 0, relativeTo: .title2)
        public static let titleMedium = TbTextStyle(family: nil, size: 16, lineHeight: 24, weight: .medium, tracking: 0.15, relativeTo: .callout)
        public static let titleSmall = TbTextStyle(family: nil, size: 14, lineHeight: 20, weight: .medium, tracking: 0.1, relativeTo: .subheadline)
        public static let bodyLarge = TbTextStyle(family: nil, size: 16, lineHeight: 24, weight: .regular, tracking: 0.5, relativeTo: .callout)
        public static let bodyMedium = TbTextStyle(family: nil, size: 14, lineHeight: 20, weight: .regular, tracking: 0.25, relativeTo: .subheadline)
        public static let bodySmall = TbTextStyle(family: nil, size: 12, lineHeight: 16, weight: .regular, tracking: 0.4, relativeTo: .caption)
        public static let labelLarge = TbTextStyle(family: nil, size: 14, lineHeight: 20, weight: .medium, tracking: 0.1, relativeTo: .subheadline)
        public static let labelMedium = TbTextStyle(family: nil, size: 12, lineHeight: 16, weight: .medium, tracking: 0.5, relativeTo: .caption)
        public static let labelSmall = TbTextStyle(family: nil, size: 11, lineHeight: 16, weight: .medium, tracking: 0.5, relativeTo: .caption2)
    }

    public enum Spacing {
        public static let space1: CGFloat = 4
        public static let space2: CGFloat = 8
        public static let space3: CGFloat = 12
        public static let space4: CGFloat = 16
        public static let space6: CGFloat = 24
        public static let space8: CGFloat = 32
        public static let space12: CGFloat = 48
    }

    public enum Radius {
        public static let shapeNone: CGFloat = 0
        public static let shapeExtraSmall: CGFloat = 4
        public static let shapeSmall: CGFloat = 8
        public static let shapeMedium: CGFloat = 12
        public static let shapeLarge: CGFloat = 16
        public static let shapeExtraLarge: CGFloat = 28
        public static let shapeFull: CGFloat = 9999
    }

}

/// Ein Textstil aus den Tokens. `family == nil` heißt Systemschrift (SF Pro, D67).
public struct TbTextStyle: Sendable {
    public let family: String?
    public let size: CGFloat
    public let lineHeight: CGFloat
    public let weight: Font.Weight
    public let tracking: CGFloat
    public let relativeTo: Font.TextStyle

    public init(
        family: String?, size: CGFloat, lineHeight: CGFloat, weight: Font.Weight, tracking: CGFloat,
        relativeTo: Font.TextStyle
    ) {
        self.family = family
        self.size = size
        self.lineHeight = lineHeight
        self.weight = weight
        self.tracking = tracking
        self.relativeTo = relativeTo
    }

    /// Schrift, die mit Dynamic Type skaliert: Markenschriften relativ zum Textstil, UI-Text als iOS-Textstil
    /// (die Größen entsprechen den Tokens bis auf 1 pt, D67).
    public var font: Font {
        if let family {
            return Font.custom(family, size: size, relativeTo: relativeTo).weight(weight)
        }
        return Font.system(relativeTo, weight: weight)
    }

    /// Zusätzlicher Zeilenabstand, damit die Zeilenhöhe aus den Tokens erreicht wird.
    public var lineSpacing: CGFloat { max(0, lineHeight - size * 1.2) }
}

extension Color {
    /// Farbe, die sich mit dem Erscheinungsbild (hell/dunkel) ändert. Werte als 0xRRGGBBAA.
    init(tbLight light: UInt32, dark: UInt32) {
        self.init(uiColor: UIColor { traits in
            let value = traits.userInterfaceStyle == .dark ? dark : light
            return UIColor(
                red: CGFloat((value >> 24) & 0xFF) / 255,
                green: CGFloat((value >> 16) & 0xFF) / 255,
                blue: CGFloat((value >> 8) & 0xFF) / 255,
                alpha: CGFloat(value & 0xFF) / 255
            )
        })
    }
}
// swiftlint:enable all
