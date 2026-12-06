// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI

#if DEBUG
/// Debug-Katalog aller Bausteine (wie der Komponenten-Katalog auf Android, T13). Auch Grundlage der Snapshot-Tests.
struct TbCatalogView: View {
    @State private var lockOn = true

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: TbSpace.space4) {
                TbStatusCard(status: .locked, title: L10n.statusLocked(3), bodyText: L10n.statusLockedBody(4))
                TbStatusCard(status: .free, title: L10n.statusFree, bodyText: L10n.statusFreeBody(12))
                TbStatusCard(
                    status: .error,
                    title: L10n.statusOff,
                    bodyText: L10n.iosStatusNoPermission,
                    action: TbStatusAction(title: L10n.iosActionAllow) {}
                )
                TbVerseCard(text: Self.verse, reference: Self.reference, variant: .standard)
                TbReadingTimer(
                    progress: 0.36, remainingText: L10n.statusLockedBody(3), done: false,
                    doneText: L10n.statusFree, accessibilityText: L10n.statusLockedBody(3)
                )
                TbDoneBanner(title: L10n.statusFree, bodyText: L10n.statusFreeBody(5))
                TbStreak(count: 7, label: L10n.appName, detail: L10n.slogan)
                VStack(spacing: TbSpace.space2) {
                    TbButton(title: L10n.iosShieldRead, icon: .menuBook) {}
                    TbButton(title: L10n.actionContinue, variant: .tonal) {}
                    TbButton(title: L10n.iosActionAllow, variant: .tinted) {}
                    TbButton(title: L10n.actionContinue, variant: .text) {}
                    TbButton(title: L10n.actionCancel, variant: .quiet) {}
                    TbButton(title: L10n.iosShieldRead, size: .medium, fullWidth: true) {}
                    TbButton(title: L10n.iosShieldRead) {}.disabled(true)
                }
                TbSegmentedButton(labels: ["1", "5", "10", "25"], selectedIndex: 1) { _ in }
                TbListHeader(text: L10n.appName)
                VStack(spacing: 0) {
                    TbSwitchListItem(headline: L10n.statusOff, isOn: $lockOn, supporting: L10n.slogan, icon: .lock)
                    TbListItem(
                        headline: L10n.appName, supporting: L10n.slogan, icon: .menuBook, trailing: "5",
                        showChevron: true
                    )
                }
                .tbGroupedRow()
                TbChapterEnd(nextText: L10n.actionContinue) {}
            }
            .padding(TbSpace.space4)
        }
        .background(TbColor.surface)
    }

    // Vorschau-Inhalt (wie preview_verse auf Android), kein UI-Text der App.
    static let verse = "Dein Wort ist meines Fußes Leuchte und ein Licht auf meinem Wege."
    static let reference = "Psalm 119,105 · Luther 1912"
}
#endif
