// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

// TbTokens.swift ist Teil von LockShared, damit auch der Shield die Farben aus den Tokens nutzt (D65).
@_exported import LockShared
import SwiftUI

/// Kurzformen für die generierten Tokens (D66). Farben, Schriften und Abstände kommen nur von hier.
typealias TbColor = TbTokens.ColorRole
typealias TbType = TbTokens.Typography
typealias TbSpace = TbTokens.Spacing
typealias TbRadius = TbTokens.Radius

extension View {
    /// Setzt Schrift, Zeilenabstand und Laufweite eines Textstils aus den Tokens. Alle Stile wachsen mit Dynamic Type;
    /// Titel ab 22 pt höchstens bis AX1, damit sie nicht mitten im Wort umbrechen (I50).
    func tbText(_ style: TbTextStyle) -> some View {
        modifier(TbTextModifier(style: style))
            .dynamicTypeSize(...(style.size >= 22 ? DynamicTypeSize.accessibility1 : DynamicTypeSize.accessibility5))
    }

    /// Fläche mit Ecken aus den Tokens, ohne Schatten (M3 arbeitet mit Tonwerten).
    func tbSurface(_ color: Color, radius: CGFloat = TbRadius.shapeLarge) -> some View {
        background(color, in: RoundedRectangle(cornerRadius: radius, style: .continuous))
    }
}

/// Schrift aus den Tokens, skaliert mit Dynamic Type (`@ScaledMetric` relativ zum Textstil).
struct TbTextModifier: ViewModifier {
    let style: TbTextStyle
    @ScaledMetric private var size: CGFloat

    init(style: TbTextStyle) {
        self.style = style
        _size = ScaledMetric(wrappedValue: style.size, relativeTo: style.relativeTo)
    }

    func body(content: Content) -> some View {
        let font: Font
        if let family = style.family {
            font = Font.custom(family, fixedSize: size).weight(style.weight)
        } else {
            font = Font.system(size: size, weight: style.weight)
        }
        return content
            .font(font)
            .lineSpacing(style.lineSpacing * size / style.size)
            .tracking(style.tracking)
    }
}
