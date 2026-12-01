// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import ManagedSettings
import ManagedSettingsUI

/// Aussehen des Shields (docs/10-ios.md, »Sperrbildschirm«). Bis I44 das System-Aussehen.
final class ShieldConfigurationExtension: ShieldConfigurationDataSource {
    override func configuration(shielding application: Application) -> ShieldConfiguration {
        ShieldConfiguration()
    }
}
