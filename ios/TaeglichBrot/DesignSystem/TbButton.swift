// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI

/// Varianten nach design/components/Button.md. Höchstens ein `.filled` pro Screen (D33).
enum TbButtonVariant {
    case filled, tonal, outlined, text, quiet
}

/// `.small` (40 pt) ist der Standard, `.medium` (56 pt) nur für die eine Hauptaktion eines großen Moments.
enum TbButtonSize {
    case small, medium

    var height: CGFloat { self == .small ? 40 : 56 }
    var horizontalPadding: CGFloat { self == .small ? TbSpace.space6 : TbSpace.space6 }
}

/// Button von Täglich Brot. Text in `label-large`, Tippfläche mindestens 44 × 44 pt.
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
                    icon.image.resizable().frame(width: 18, height: 18)
                }
                Text(title).tbText(TbType.labelLarge)
            }
            .padding(.horizontal, size.horizontalPadding)
            .frame(minHeight: size.height)
            .frame(maxWidth: fullWidth ? .infinity : nil)
            .foregroundStyle(foreground)
            .background(background, in: Capsule())
            .overlay {
                if variant == .outlined {
                    Capsule().strokeBorder(isEnabled ? TbColor.outline : TbColor.outlineVariant, lineWidth: 1)
                }
            }
            .contentShape(Capsule())
            .frame(minWidth: 44, minHeight: 44)
        }
        .buttonStyle(TbPressStyle())
    }

    private var foreground: Color {
        switch variant {
        case .filled: return isEnabled ? TbColor.onPrimary : TbColor.onSurface.opacity(0.38)
        case .tonal: return isEnabled ? TbColor.onSecondaryContainer : TbColor.onSurface.opacity(0.38)
        // D49: deaktiviert bleibt der Text lesbar (on-surface-variant statt 38 %).
        case .outlined, .text: return isEnabled ? TbColor.primary : TbColor.onSurfaceVariant
        case .quiet: return TbColor.onSurfaceVariant
        }
    }

    private var background: Color {
        switch variant {
        case .filled: return isEnabled ? TbColor.primary : TbColor.onSurface.opacity(0.12)
        case .tonal: return isEnabled ? TbColor.secondaryContainer : TbColor.onSurface.opacity(0.12)
        case .outlined, .text, .quiet: return .clear
        }
    }
}

/// Leichtes Abdunkeln beim Drücken, ohne Bewegung (Reduce Motion bleibt unberührt).
struct TbPressStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label.opacity(configuration.isPressed ? 0.8 : 1)
    }
}
