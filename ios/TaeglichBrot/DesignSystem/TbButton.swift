// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI

/// Varianten wie auf iOS üblich (D85): gefüllt in Gold, grau hinterlegt (`.tonal`, wie `.bordered`), golden getönt
/// (`.tinted`) und reiner Text. Höchstens ein `.filled` pro Screen (D33).
enum TbButtonVariant {
    case filled, tonal, tinted, text, quiet
}

/// `.small` (44 pt) ist der Standard, `.medium` (50 pt) nur für die eine Hauptaktion eines großen Moments.
enum TbButtonSize {
    case small, medium

    var height: CGFloat { self == .small ? 44 : 50 }
    var textStyle: TbTextStyle { self == .small ? TbIosType.buttonSmall : TbIosType.button }
}

/// Button von Täglich Brot. Kapselform wie iOS-Buttons, Text in der Systemschrift, Tippfläche mindestens 44 × 44 pt.
struct TbButton: View {
    let title: String
    var variant: TbButtonVariant = .filled
    var size: TbButtonSize = .small
    var icon: TbIcon?
    var fullWidth = false
    let action: () -> Void

    @Environment(\.isEnabled) private var isEnabled

    var body: some View {
        Button(action: action) {
            HStack(spacing: TbSpace.space2) {
                if let icon {
                    icon.symbol.accessibilityHidden(true)
                }
                Text(title).tbText(size.textStyle)
            }
            .padding(.horizontal, variant == .text || variant == .quiet ? TbSpace.space3 : TbSpace.space6)
            .frame(minHeight: size.height)
            .frame(maxWidth: fullWidth ? .infinity : nil)
            .foregroundStyle(foreground)
            .background(background, in: Capsule())
            .contentShape(Capsule())
            .frame(minWidth: 44, minHeight: 44)
        }
        .buttonStyle(TbPressStyle())
    }

    private var foreground: Color {
        switch variant {
        case .filled: return isEnabled ? TbColor.onPrimary : TbColor.onSurfaceVariant
        // D49: deaktiviert bleibt der Text lesbar (on-surface-variant statt 38 %).
        case .tonal, .tinted, .text: return isEnabled ? TbColor.primary : TbColor.onSurfaceVariant
        case .quiet: return TbColor.onSurfaceVariant
        }
    }

    private var background: Color {
        switch variant {
        case .filled: return isEnabled ? TbColor.primary : TbColor.onSurface.opacity(0.12)
        case .tonal: return TbColor.surfaceContainerHigh
        case .tinted: return TbColor.primary.opacity(isEnabled ? 0.15 : 0.06)
        case .text, .quiet: return .clear
        }
    }
}

/// Leichtes Abdunkeln beim Drücken, ohne Bewegung (Reduce Motion bleibt unberührt).
struct TbPressStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label.opacity(configuration.isPressed ? 0.7 : 1)
    }
}
