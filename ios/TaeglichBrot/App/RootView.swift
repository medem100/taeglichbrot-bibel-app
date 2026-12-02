// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI
import TbShared

/// Navigation der App (docs/10-ios.md): Startseite als Wurzel, Lesen und Einstellungen als Ziele. Der Deep Link
/// `taeglichbrot://read` öffnet die Lese-Ansicht (RI04).
struct RootView: View {
    let router: NotificationRouter

    @Environment(AppGraph.self) private var graph
    @State private var path: [Route] = []
    @State private var settings: Watched<SettingsSnapshot>?
    @State private var onboarding: Watched<OnboardingSnapshot>?

    enum Route: Hashable {
        case reader, settings
    }

    var body: some View {
        Group {
            if let state = onboarding?.value {
                if state.done {
                    main
                } else {
                    OnboardingView(snapshot: state)
                }
            }
        }
        .tint(TbColor.primary)
        .preferredColorScheme(colorScheme)
        .task {
            if settings == nil { settings = Watched(graph.shared, graph.shared.settingsPresenter.snapshots) }
            if onboarding == nil { onboarding = Watched(graph.shared, graph.shared.onboarding.snapshots) }
            router.open = { url in if url.host() == "read" { path = [.reader] } }
        }
        .onOpenURL { url in
            if url.host() == "read" { path = [.reader] }
        }
    }

    private var main: some View {
        NavigationStack(path: $path) {
            HomeView(openReader: { path.append(.reader) }, openSettings: { path.append(.settings) })
                .navigationDestination(for: Route.self) { route in
                    switch route {
                    case .reader: ReaderView()
                    case .settings: SettingsView()
                    }
                }
        }
    }

    /// Erscheinungsbild aus den Einstellungen (System, Hell, Dunkel).
    private var colorScheme: ColorScheme? {
        switch settings?.value?.themeKey {
        case "light": return .light
        case "dark": return .dark
        default: return nil
        }
    }
}

extension Bundle {
    /// »1.0.0 (1)« aus der Info.plist.
    var versionText: String { "\(marketingVersion) (\(buildNumber))" }
}
