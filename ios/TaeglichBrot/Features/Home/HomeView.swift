// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI
import TbShared

/// Startseite (F06): Status, Serie, »Weiter bei …« und »Jetzt lesen«.
struct HomeView: View {
    let openReader: () -> Void
    let openSettings: () -> Void

    @Environment(AppGraph.self) private var graph
    @Environment(\.scenePhase) private var scenePhase
    @State private var home: Watched<HomeSnapshot>?
    @State private var confirmPause = false

    var body: some View {
        ScrollView {
            if let snapshot = home?.value {
                content(snapshot)
            }
        }
        // Ab iOS 26 schwebt »Jetzt lesen« als Glas-Button unten (D92), vorher steht er im Inhalt.
        .tbFloatingBar {
            if let snapshot = home?.value {
                readButton(snapshot)
                    .padding(.horizontal, TbSpace.space4)
                    .padding(.bottom, TbSpace.space2)
            }
        }
        .background(TbColor.surface)
        .navigationTitle(L10n.homeTitle)
        // Großer Titel wie in iOS-Apps, in Bricolage Grotesque über `TbAppearance` (D85). Die feste Leistenfarbe
        // (`toolbarBackground`) hatte ihn unter iOS 26 verschluckt.
        .navigationBarTitleDisplayMode(.large)
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) {
                Button(action: openSettings) {
                    TbIcon.settings.symbol
                }
                .tint(TbColor.primary)
                .accessibilityLabel(L10n.cdSettings)
            }
        }
        .task {
            if home == nil { home = Watched(graph.shared, graph.shared.home.snapshots) }
            graph.refreshLockAvailability()
        }
        .onChange(of: scenePhase) { _, phase in
            if phase == .active {
                graph.shared.home.onForeground()
                graph.refreshLockAvailability()
            }
        }
    }

    private func content(_ snapshot: HomeSnapshot) -> some View {
        VStack(alignment: .leading, spacing: TbSpace.space6) {
            statusCard(snapshot)
            TbStreak(
                count: Int(snapshot.streak),
                label: snapshot.streak == 0 ? L10n.streakZero : L10n.streakLabel(count: Int(snapshot.streak)),
                detail: snapshot.jokerAvailable ? L10n.jokerReady : nil
            )
            TbVerseCard(
                text: snapshot.continueFirstVerse,
                reference: L10n.chapterTitle(snapshot.continueBook, Int(snapshot.continueChapter)),
                eyebrow: snapshot.continueTomorrow ? L10n.continueTomorrow : L10n.continueAt
            )
            if !TbGlass.isActive {
                readButton(snapshot)
            }
            if snapshot.status.name == "Locked" {
                pauseButton
            }
        }
        .padding(TbSpace.space4)
    }

    /// Gold nur, solange Apps warten; bei »Sperre aus« ist der Button in der Statuskarte die Hauptaktion (D33).
    private func readButton(_ snapshot: HomeSnapshot) -> some View {
        TbActionButton(
            title: L10n.iosShieldRead,
            prominent: snapshot.readButtonFilled,
            icon: .menuBook,
            fullWidth: true,
            fallback: snapshot.readButtonFilled ? .filled : (snapshot.status.isOff ? .tonal : .text),
            fallbackSize: snapshot.readButtonFilled ? .medium : .small,
            action: openReader
        )
        .accessibilityIdentifier("readNow")
    }

    /// F08: einmal am Tag 5 Minuten alles frei, mit Rückfrage (R13).
    private var pauseButton: some View {
        let used = graph.lock.decision?.pauseUsedToday == true
        return TbButton(
            title: used ? L10n.lockEmergencyUsed : L10n.lockEmergency, variant: .tinted, fullWidth: true
        ) {
            confirmPause = true
        }
        .disabled(used)
        // Alert statt confirmationDialog: Der erscheint unter iOS 26 als Glas-Popover über dem goldenen Button,
        // Text und »Starten« waren kaum lesbar.
        .alert(L10n.pauseDialogTitle, isPresented: $confirmPause) {
            Button(L10n.pauseDialogStart) { Task { _ = await graph.lock.startPause() } }
            Button(L10n.actionCancel, role: .cancel) {}
        } message: {
            Text(L10n.pauseDialogBody)
        }
    }

    @ViewBuilder
    private func statusCard(_ snapshot: HomeSnapshot) -> some View {
        let status = snapshot.status
        if status.name == "Free" {
            TbStatusCard(
                status: .free, title: L10n.statusFree, bodyText: L10n.statusFreeBody(Int(snapshot.readMinutes))
            )
        } else if status.name == "Pause" {
            TbStatusCard(
                status: .pause, title: L10n.statusPause, bodyText: L10n.statusPauseBody(Int(snapshot.pauseMinutesLeft))
            )
        } else if status.name == "Locked" {
            TbStatusCard(
                status: .locked,
                title: L10n.statusLocked(Int(snapshot.selectedCount)),
                bodyText: L10n.statusLockedBody(Int(snapshot.remainingMinutes))
            )
        } else if status.name == "OffSwitch" {
            TbStatusCard(
                status: .error, title: L10n.statusOff, bodyText: L10n.statusOffSwitch,
                action: TbStatusAction(title: L10n.statusTurnOn) { graph.shared.home.turnLockOn() }
            )
        } else if status.name == "OffNoApps" {
            TbStatusCard(
                status: .error, title: L10n.statusOff, bodyText: L10n.statusOffNoapps,
                action: TbStatusAction(title: L10n.statusChooseApps, action: openSettings)
            )
        } else {
            TbStatusCard(
                status: .error, title: L10n.statusOff, bodyText: L10n.iosStatusNoPermission,
                action: TbStatusAction(title: L10n.iosActionAllow) { graph.requestLockPermission() }
            )
        }
    }
}
