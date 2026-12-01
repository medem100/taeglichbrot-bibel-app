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
    @ViewBuilder
    func tbText(_ style: TbTextStyle) -> some View {
        if style.size >= 22 {
            modifier(TbTextModifier(style: style)).dynamicTypeSize(...DynamicTypeSize.accessibility1)
        } else {
            modifier(TbTextModifier(style: style))
        }
    }

    /// Fläche mit Ecken aus den Tokens, ohne Schatten (M3 arbeitet mit Tonwerten).
    func tbSurface(_ color: Color, radius: CGFloat = TbRadius.shapeLarge) -> some View {
        background(color, in: RoundedRectangle(cornerRadius: radius, style: .continuous))
    }
}

/// Schrift aus den Tokens mit Dynamic Type (`TbTextStyle.font`); der Zeilenabstand wächst mit.
struct TbTextModifier: ViewModifier {
    let style: TbTextStyle
    @ScaledMetric private var lineSpacing: CGFloat

    init(style: TbTextStyle) {
        self.style = style
        _lineSpacing = ScaledMetric(wrappedValue: style.lineSpacing, relativeTo: style.relativeTo)
    }

    func body(content: Content) -> some View {
        content
            .font(style.font)
            .lineSpacing(lineSpacing)
            .tracking(style.tracking)
            // Text wächst mit der Schrift in die Höhe und wird nie abgeschnitten (I50).
            .fixedSize(horizontal: false, vertical: true)
    }
}
