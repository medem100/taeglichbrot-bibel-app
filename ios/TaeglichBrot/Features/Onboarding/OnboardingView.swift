// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI
import TbShared

/// Onboarding auf iOS (docs/10-ios.md): Willkommen, Lesezeit, Startpunkt, Bildschirmzeit, Apps, Fertig. Ohne
/// Erlaubnis geht es ohne Sperre weiter (`onb_done_later`).
struct OnboardingView: View {
    let snapshot: OnboardingSnapshot

    @Environment(AppGraph.self) private var graph
    @State private var welcomeVerse: [String] = ["", ""]
    @State private var books: [BookItem] = []
    @State private var showChooser = false

    private var presenter: OnboardingPresenter { graph.shared.onboarding }
    private var step: Int { Int(snapshot.step) }

    var body: some View {
        VStack(alignment: .leading, spacing: TbSpace.space6) {
            if (2...5).contains(step) {
                Text(L10n.onbStep(step - 1, 4))
                    .tbText(TbType.labelLarge)
                    .foregroundStyle(TbColor.onSurfaceVariant)
            }
            ScrollView {
                content.frame(maxWidth: .infinity, alignment: .leading)
            }
            actions
        }
        .padding(TbSpace.space6)
        .background(TbColor.surface)
        .task {
            welcomeVerse = (try? await presenter.welcomeVerse()) ?? ["", ""]
            books = (try? await graph.shared.reader().books()) ?? []
        }
        .sheet(isPresented: $showChooser) {
            ChapterChooser(books: books) { book, chapter in
                graph.shared.settingsPresenter.setPosition(bookId: Int32(book), chapter: Int32(chapter))
                go(4)
            }
        }
    }

    @ViewBuilder
    private var content: some View {
        switch step {
        case 1:
            VStack(alignment: .leading, spacing: TbSpace.space6) {
                Text(L10n.appName).tbText(TbType.displaySmall).foregroundStyle(TbColor.onSurface)
                Text(L10n.slogan).tbText(TbType.titleLarge).foregroundStyle(TbColor.onSurfaceVariant)
                TbVerseCard(
                    text: welcomeVerse[0], reference: L10n.verseReference(welcomeVerse[1], 4, 4), variant: .hero
                )
                Text(L10n.onbWelcomeBody).tbText(TbType.bodyLarge).foregroundStyle(TbColor.onSurface)
            }
        case 2:
            VStack(alignment: .leading, spacing: TbSpace.space4) {
                title(L10n.onbGoalTitle)
                TbSegmentedButton(
                    labels: Self.goals.map(String.init),
                    selectedIndex: Self.goals.firstIndex(of: Int(snapshot.goalMinutes)) ?? 1
                ) { graph.shared.settingsPresenter.setGoal(minutes: Int32(Self.goals[$0])) }
                Text(L10n.goalLabel).tbText(TbType.bodyMedium).foregroundStyle(TbColor.onSurfaceVariant)
            }
        case 3:
            VStack(alignment: .leading, spacing: TbSpace.space4) {
                title(L10n.onbStartTitle)
                TbButton(title: L10n.onbStartBeginning, variant: .tonal, fullWidth: true) {
                    graph.shared.settingsPresenter.setPosition(bookId: 1, chapter: 1)
                    go(4)
                }
                TbButton(title: L10n.onbStartChoose, variant: .tinted, fullWidth: true) { showChooser = true }
            }
        case 4:
            VStack(alignment: .leading, spacing: TbSpace.space4) {
                title(L10n.iosOnbScreentimeTitle)
                Text(L10n.iosOnbScreentimeBody).tbText(TbType.bodyLarge).foregroundStyle(TbColor.onSurface)
                Text(L10n.iosNotificationPermission).tbText(TbType.bodyMedium).foregroundStyle(TbColor.onSurfaceVariant)
            }
        case 5:
            VStack(alignment: .leading, spacing: TbSpace.space4) {
                title(L10n.onbAppsTitle)
                Text(L10n.onbAppsHint).tbText(TbType.bodyMedium).foregroundStyle(TbColor.onSurfaceVariant)
                AppPickerButton().tbGroupedRow()
            }
        default:
            VStack(alignment: .leading, spacing: TbSpace.space4) {
                let ready = graph.lock.isAuthorized && graph.lock.selectionCount > 0
                title(ready ? L10n.onbDoneTitle : L10n.onbDoneTitleOff)
                Text(ready ? L10n.onbDoneBody : L10n.onbDoneLater)
                    .tbText(TbType.bodyLarge)
                    .foregroundStyle(TbColor.onSurface)
            }
        }
    }

    @ViewBuilder
    private var actions: some View {
        if step == 4 {
            screenTimeActions
        } else {
            stepActions
        }
    }

    /// Schritt 4: drei Buttons passen nicht in eine Zeile (»Bild-schirmzeit erlauben« brach um). Der Haupt-Button
    /// steht allein über voller Breite, darunter Zurück und Nicht jetzt.
    private var screenTimeActions: some View {
        VStack(spacing: TbSpace.space2) {
            TbButton(title: L10n.iosOnbScreentimeCta, fullWidth: true) {
                Task {
                    await graph.lock.requestPermission()
                    go(graph.lock.isAuthorized ? 5 : 6)
                }
            }
            .accessibilityIdentifier("onbAllow")
            HStack(spacing: TbSpace.space2) {
                TbButton(title: L10n.actionBack, variant: .text) { go(step - 1) }
                Spacer()
                TbButton(title: L10n.iosActionNotNow, variant: .text) { go(6) }
            }
        }
    }

    private var stepActions: some View {
        HStack(spacing: TbSpace.space2) {
            if step > 1 && step < 6 {
                TbButton(title: L10n.actionBack, variant: .text) { go(step - 1) }
            }
            Spacer()
            switch step {
            case 1:
                TbButton(title: L10n.onbWelcomeCta, size: .medium) { go(2) }
                    .accessibilityIdentifier("onbNext")
            case 3:
                EmptyView()
            case 6:
                TbButton(title: L10n.onbDoneCta, size: .medium) { presenter.finish() }
                    .accessibilityIdentifier("onbDone")
            default:
                TbButton(title: L10n.actionContinue) { go(step + 1) }
                    .accessibilityIdentifier("onbNext")
            }
        }
    }

    private func title(_ text: String) -> some View {
        Text(text)
            .tbText(TbType.headlineMedium)
            .foregroundStyle(TbColor.onSurface)
            .accessibilityAddTraits(.isHeader)
    }

    private func go(_ next: Int) {
        presenter.setStep(step: Int32(next))
    }

    private static let goals = [1, 5, 10, 25]
}
