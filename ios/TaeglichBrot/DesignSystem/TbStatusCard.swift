// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI

/// Zustände der Statuskarte (F06, F07).
enum TbStatus {
    /// Apps warten. `surface-container-high`, Icon `lock`.
    case locked
    /// Frei bis Mitternacht. Das Gold (`primary-container`). Die eine Gold-Fläche des Screens.
    case free
    /// Sperre aktiv (Einstellungen). `surface-container-low`, Icon `check_circle` in `primary`.
    case ok
    /// Sperre aus. `error-container`, immer mit Text und Button.
    case error
    /// Notfall-Pause läuft. `surface-container-high`, Icon `pause_circle`.
    case pause
}

struct TbStatusAction {
    let title: String
    let action: () -> Void
}

/// Zeigt, ob Apps warten oder frei sind. Ecken `shape-large`, Innenabstand 16 pt, kein Schatten.
/// `compact`: Titel in `title-medium` statt Bricolage 600 (22), für die Einstellungen.
struct TbStatusCard: View {
    let status: TbStatus
    let title: String
    var bodyText: String?
    var compact = false
    var action: TbStatusAction?

    var body: some View {
        VStack(alignment: .leading, spacing: TbSpace.space3) {
            HStack(alignment: .top, spacing: TbSpace.space3) {
                icon.image
                    .resizable()
                    .frame(width: 24, height: 24)
                    .foregroundStyle(status == .ok ? TbColor.primary : content)
                    .accessibilityHidden(true)
                VStack(alignment: .leading, spacing: TbSpace.space1) {
                    Text(title)
                        .tbText(compact ? TbType.titleMedium : TbStatusCard.titleStyle)
                        .accessibilityAddTraits(.isHeader)
                    if let bodyText {
                        Text(bodyText).tbText(TbType.bodyMedium)
                    }
                }
                Spacer(minLength: 0)
            }
            if let action {
                TbButton(title: action.title, variant: .filled, action: action.action)
            }
        }
        .foregroundStyle(content)
        .padding(TbSpace.space4)
        .frame(maxWidth: .infinity, alignment: .leading)
        .tbSurface(container)
        .accessibilityElement(children: .contain)
        .animation(.easeInOut(duration: 0.2), value: status)
    }

    /// Wie Android: `title-large` in Bricolage Grotesque, Gewicht 600, 22 pt.
    static let titleStyle = TbTextStyle(
        family: "Bricolage Grotesque", size: 22, lineHeight: 28, weight: .semibold, tracking: 0, relativeTo: .title3
    )

    private var container: Color {
        switch status {
        case .locked, .pause: return TbColor.surfaceContainerHigh
        case .free: return TbColor.primaryContainer
        case .ok: return TbColor.surfaceContainerLow
        case .error: return TbColor.errorContainer
        }
    }

    private var content: Color {
        switch status {
        case .free: return TbColor.onPrimaryContainer
        case .error: return TbColor.onErrorContainer
        case .locked, .ok, .pause: return TbColor.onSurface
        }
    }

    private var icon: TbIcon {
        switch status {
        case .locked: return .lock
        case .free: return .lockOpen
        case .ok: return .checkCircle
        case .error: return .error
        case .pause: return .pauseCircle
        }
    }
}
