// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI

/// Liquid Glass ab iOS 26 (D91). Alle Weichen zwischen iOS 26 und iOS 17–18 stehen hier, damit die Screens nur
/// eine Zeile brauchen. Glas gibt es nur auf der Funktionsebene (Leisten, Toolbar, Sheets, schwebende
/// Aktionsleisten); Marken-Flächen und Bibeltext bleiben fest und farbig. Unter iOS 17–18 bleibt alles wie nach D85.
enum TbGlass {
    /// Läuft die App mit Liquid Glass (iOS 26 oder neuer)?
    static var isActive: Bool {
        if #available(iOS 26, *) { return true }
        return false
    }

    /// Ecken für einzelne Zeilen und Kacheln außerhalb einer `List`: ab iOS 26 so rund wie die Abschnitte der
    /// gruppierten Listen, vorher wie bisher. Nur Werte aus den Tokens.
    static var groupedRadius: CGFloat {
        isActive ? TbRadius.shapeExtraLarge : TbRadius.shapeMedium
    }

    /// Kleine Kacheln (Kapitelraster): ab iOS 26 runder, damit sie zu Sheets und Buttons passen.
    static var tileRadius: CGFloat {
        isActive ? TbRadius.shapeLarge : TbRadius.shapeMedium
    }
}

extension View {
    /// Navigationsleiste eines Screens mit eigenem Hintergrund (bis iOS 18). Ab iOS 26 kein eigener Hintergrund:
    /// Die Leiste ist Glas, und der Scroll-Kanten-Effekt hält Titel und Timer über dem Text lesbar (D91).
    @ViewBuilder
    func tbNavigationBarBackground(_ color: Color) -> some View {
        if TbGlass.isActive {
            self
        } else {
            toolbarBackground(color, for: .navigationBar)
                .toolbarBackground(.visible, for: .navigationBar)
        }
    }

    /// Hintergrund einer gruppierten Liste in einem Sheet. Ab iOS 26 zeigt das Sheet sein Glas (halbe Höhe) bzw.
    /// seine System-Fläche (volle Höhe); die Zeilen behalten die Markenfarbe. Vorher wie in den Einstellungen.
    @ViewBuilder
    func tbSheetListBackground() -> some View {
        if TbGlass.isActive {
            scrollContentBackground(.hidden)
        } else {
            scrollContentBackground(.hidden).background(TbColor.groupedBackground)
        }
    }

    /// Abschnittstitel: ab iOS 26 so geschrieben, wie der Text ist (Apple: keine Großbuchstaben mehr), vorher in
    /// Großbuchstaben wie die gruppierten Listen bis iOS 18.
    @ViewBuilder
    func tbSectionHeaderCase() -> some View {
        if TbGlass.isActive {
            textCase(nil)
        } else {
            textCase(.uppercase)
        }
    }
}

/// »Abbrechen« oder »Schließen« in der Toolbar eines Sheets. Ab iOS 26 das System-× (`ButtonRole.close` ohne
/// eigenes Label; mit Text zeigt iOS den Text), der Text bleibt Bedienungshilfe-Label; vorher als Text-Button.
struct TbCloseButton: View {
    let title: String
    let action: () -> Void

    var body: some View {
        if #available(iOS 26, *) {
            Button(role: .close, action: action)
                .accessibilityLabel(title)
        } else {
            Button(title, action: action)
        }
    }
}

extension View {
    /// Schwebende Aktionsleiste am unteren Rand (D92). Der Inhalt scrollt darunter durch. Bis iOS 18 ohne Wirkung,
    /// dort stehen die Buttons wie bisher im Inhalt.
    @ViewBuilder
    func tbFloatingBar<Bar: View>(@ViewBuilder _ bar: () -> Bar) -> some View {
        if #available(iOS 26, *) {
            let content = bar()
            safeAreaBar(edge: .bottom) {
                GlassEffectContainer(spacing: TbSpace.space2) { content }
            }
        } else {
            self
        }
    }

    /// Gleiche Kennung = dieselbe Glasform: Buttons gehen zwischen zwei Schritten ineinander über.
    @ViewBuilder
    func tbGlassID(_ id: String, in namespace: Namespace.ID) -> some View {
        if #available(iOS 26, *) {
            glassEffectID(id, in: namespace)
        } else {
            self
        }
    }
}

/// Button für die schwebende Aktionsleiste (D92): ab iOS 26 aus Glas mit der Druck-Animation des Systems, `prominent`
/// in Gold für die eine Hauptaktion (D33). Bis iOS 18 der bisherige `TbButton` (`fallback`).
struct TbActionButton: View {
    let title: String
    var prominent = false
    var icon: TbIcon?
    var fullWidth = false
    var fallback: TbButtonVariant = .text
    var fallbackSize: TbButtonSize = .small
    let action: () -> Void

    var body: some View {
        if #available(iOS 26, *) {
            if prominent {
                button(TbColor.onPrimary).buttonStyle(.glassProminent).tint(TbColor.primary)
            } else {
                button(TbColor.onSurface).buttonStyle(.glass)
            }
        } else {
            TbButton(
                title: title, variant: fallback, size: fallbackSize, icon: icon, fullWidth: fullWidth, action: action
            )
        }
    }

    private func button(_ foreground: Color) -> some View {
        Button(action: action) {
            HStack(spacing: TbSpace.space2) {
                if let icon {
                    icon.symbol.accessibilityHidden(true)
                }
                Text(title).tbText(TbIosType.button)
            }
            .foregroundStyle(foreground)
            .frame(maxWidth: fullWidth ? .infinity : nil)
        }
        .buttonBorderShape(.capsule)
        .controlSize(.large)
    }
}
