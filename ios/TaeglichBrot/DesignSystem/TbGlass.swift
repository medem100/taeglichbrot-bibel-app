// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI

/// Liquid Glass ab iOS 26 (D91). Alle Weichen zwischen iOS 26 und iOS 17–18 stehen hier, damit die Screens nur
/// eine Zeile brauchen. Glas gibt es nur auf der Funktionsebene (Leisten, Toolbar, Sheets); Marken-Flächen und
/// Bibeltext bleiben fest und farbig. Unter iOS 17–18 bleibt alles wie nach D85.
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
