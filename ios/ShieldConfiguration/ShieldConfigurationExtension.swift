// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import Foundation
import LockShared
import ManagedSettings
import ManagedSettingsUI
import UIKit
import UserNotifications

/// Aussehen des Shields (docs/10-ios.md, »Sperrbildschirm«): Markenfarben, Bildmarke, Titel, Restzeit und Vers des
/// Tages aus dem Snapshot, Buttons »Jetzt lesen« und, solange heute frei, »Notfall-Pause« (RI03, RI04).
final class ShieldConfigurationExtension: ShieldConfigurationDataSource {
    private let store = LockStore()

    override func configuration(shielding application: Application) -> ShieldConfiguration {
        makeConfiguration()
    }

    override func configuration(
        shielding application: Application, in category: ActivityCategory
    ) -> ShieldConfiguration {
        makeConfiguration()
    }

    override func configuration(shielding webDomain: WebDomain) -> ShieldConfiguration {
        makeConfiguration()
    }

    override func configuration(shielding webDomain: WebDomain, in category: ActivityCategory) -> ShieldConfiguration {
        makeConfiguration()
    }

    private func makeConfiguration() -> ShieldConfiguration {
        guard let snapshot = store.snapshot?.effective(on: Date()) else { return ShieldConfiguration() }
        let texts = snapshot.texts
        let colors = ShieldColors()
        return ShieldConfiguration(
            backgroundBlurStyle: nil,
            backgroundColor: colors.background,
            icon: UIImage(named: "LaunchMark"),
            title: ShieldConfiguration.Label(text: texts.title, color: colors.title),
            subtitle: ShieldConfiguration.Label(
                text: texts.subtitle(notificationsAllowed: snapshot.notificationsAllowed), color: colors.body
            ),
            primaryButtonLabel: ShieldConfiguration.Label(text: texts.readNow, color: colors.onButton),
            primaryButtonBackgroundColor: colors.button,
            secondaryButtonLabel: snapshot.pauseUsedToday
                ? nil
                : ShieldConfiguration.Label(text: texts.pause, color: colors.title)
        )
    }
}
