// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI

/// Platzhalter bis I3: zeigt Name, Slogan und Version. Beweist, dass Texte, Schriften, Farben und `TbShared` laden.
struct RootView: View {
    var body: some View {
        VStack(spacing: TbTokens.Spacing.space4) {
            Text(L10n.appName)
                .font(TbTokens.Typography.displaySmall.font)
                .foregroundStyle(TbTokens.ColorRole.onSurface)
            Text(L10n.slogan)
                .font(TbTokens.Typography.verseTitle.font)
                .foregroundStyle(TbTokens.ColorRole.onSurfaceVariant)
            Text(Bundle.main.versionText)
                .font(TbTokens.Typography.labelMedium.font)
                .foregroundStyle(TbTokens.ColorRole.onSurfaceVariant)
                .accessibilityIdentifier("version")
        }
        .padding(TbTokens.Spacing.space6)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(TbTokens.ColorRole.surface)
    }
}

extension Bundle {
    /// »1.0.0 (1)« aus der Info.plist.
    var versionText: String {
        let version = object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String ?? "?"
        let build = object(forInfoDictionaryKey: "CFBundleVersion") as? String ?? "?"
        return "\(version) (\(build))"
    }
}
