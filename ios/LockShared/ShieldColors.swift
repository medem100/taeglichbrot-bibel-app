// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import UIKit

/// Farben des Shields aus den Tokens (D65): Waldgrün mit Gold wie das App-Icon.
public struct ShieldColors {
    public let background = UIColor(TbTokens.ColorRole.brandForest)
    public let title = UIColor(TbTokens.ColorRole.brandGold)
    public let body = UIColor(TbTokens.ColorRole.inverseOnSurface)
    public let button = UIColor(TbTokens.ColorRole.brandGold)
    public let onButton = UIColor(TbTokens.ColorRole.brandForest)

    public init() {}
}
