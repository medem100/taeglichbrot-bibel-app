// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI
import UIKit

/// Farben des Shields aus den Tokens (D65): Waldgrün mit Gold wie das App-Icon, in hellem und dunklem Modus gleich.
/// Feste Farben, keine »hell/dunkel«-Farben: Das System übernimmt die Konfiguration in einen anderen Prozess und
/// löst dynamische Farben dort nicht auf (Grau statt Grün, dunkler Text auf dunklem Grund).
public struct ShieldColors {
    public let background = Self.fixed(TbTokens.ColorRole.brandForest)
    public let title = Self.fixed(TbTokens.ColorRole.brandGold)
    public let body = Self.fixed(TbTokens.ColorRole.inverseOnSurface)
    public let button = Self.fixed(TbTokens.ColorRole.brandGold)
    public let onButton = Self.fixed(TbTokens.ColorRole.brandForest)

    public init() {}

    /// Farbe im hellen Modus als feste RGB-Farbe (Waldgrün und Gold sind in beiden Modi gleich, Text hell).
    static func fixed(_ color: Color) -> UIColor {
        // `resolvedColor` liefert eine feste Farbe ohne Hell/Dunkel-Umschaltung.
        UIColor(color).resolvedColor(with: UITraitCollection(userInterfaceStyle: .light))
    }
}
