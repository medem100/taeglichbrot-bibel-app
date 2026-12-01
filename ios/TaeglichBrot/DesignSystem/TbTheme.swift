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
    /// Setzt Schrift, Zeilenabstand und Laufweite eines Textstils aus den Tokens.
    func tbText(_ style: TbTextStyle) -> some View {
        font(style.font)
            .lineSpacing(style.lineSpacing)
            .tracking(style.tracking)
    }

    /// Fläche mit Ecken aus den Tokens, ohne Schatten (M3 arbeitet mit Tonwerten).
    func tbSurface(_ color: Color, radius: CGFloat = TbRadius.shapeLarge) -> some View {
        background(color, in: RoundedRectangle(cornerRadius: radius, style: .continuous))
    }
}
