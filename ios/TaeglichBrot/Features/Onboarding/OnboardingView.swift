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
    @Namespace private var glass
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    private var presenter: OnboardingPresenter { graph.shared.onboarding }
    private var step: Int { Int(snapshot.step) }

    var body: some View {
        VStack(alignment: .leading, spacing: TbSpace.space6) {
            if (2...5).contains(step) {
                Text(L10n.onbStep(step - 1, 4))
                    .tbText(TbType.labelLarge)
                    .foregroundStyle(TbColor.onSurfaceVariant)
                    .padding(.horizontal, TbSpace.space6)
            }
            ScrollView {
                content
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(.horizontal, TbSpace.space6)
            }
            .tbFloatingBar { actionBar }
            if !TbGlass.isActive {
                actionBar
            }
        }
        .padding(.vertical, TbSpace.space6)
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

    private var actionBar: some View {
        actions
            .padding(.horizontal, TbSpace.space6)
            .animation(TbGlass.isActive && !reduceMotion ? .smooth(duration: 0.3) : nil, value: step)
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
                if !TbGlass.isActive {
                    startChoices
                }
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
        switch step {
        case 3 where TbGlass.isActive:
            VStack(spacing: TbSpace.space2) {
                startChoices
                HStack {
                    backButton
                    Spacer()
                }
            }
        case 4:
            screenTimeActions
        default:
            stepActions
        }
    }

    /// Schritt 3: Startpunkt. Ab iOS 26 in der Aktionsleiste (D92), vorher im Inhalt.
    @ViewBuilder
    private var startChoices: some View {
        TbActionButton(title: L10n.onbStartBeginning, fullWidth: true, fallback: .tonal) {
            graph.shared.settingsPresenter.setPosition(bookId: 1, chapter: 1)
            go(4)
        }
        .tbGlassID("next", in: glass)
        TbActionButton(title: L10n.onbStartChoose, fullWidth: true, fallback: .tinted) { showChooser = true }
            .tbGlassID("choose", in: glass)
    }

    /// Schritt 4: drei Buttons passen nicht in eine Zeile (»Bild-schirmzeit erlauben« brach um). Der Haupt-Button
    /// steht allein über voller Breite, darunter Zurück und Nicht jetzt.
    private var screenTimeActions: some View {
        VStack(spacing: TbSpace.space2) {
            TbActionButton(title: L10n.iosOnbScreentimeCta, prominent: true, fullWidth: true, fallback: .filled) {
                Task {
                    await graph.lock.requestPermission()
                    go(graph.lock.isAuthorized ? 5 : 6)
                }
            }
            .tbGlassID("next", in: glass)
            .accessibilityIdentifier("onbAllow")
            HStack(spacing: TbSpace.space2) {
                backButton
                Spacer()
                TbActionButton(title: L10n.iosActionNotNow) { go(6) }
                    .tbGlassID("notNow", in: glass)
            }
        }
    }

    private var stepActions: some View {
        HStack(spacing: TbSpace.space2) {
            if step > 1 && step < 6 {
                backButton
            }
            Spacer()
            if step != 3 {
                nextButton
            }
        }
    }

    private var backButton: some View {
        TbActionButton(title: L10n.actionBack) { go(step - 1) }
            .tbGlassID("back", in: glass)
    }

    private var nextButton: some View {
        let edge = step == 1 || step == 6
        let text = step == 1 ? L10n.onbWelcomeCta : (step == 6 ? L10n.onbDoneCta : L10n.actionContinue)
        return TbActionButton(
            title: text, prominent: true, fallback: .filled, fallbackSize: edge ? .medium : .small
        ) {
            if step == 6 { presenter.finish() } else { go(step + 1) }
        }
        .tbGlassID("next", in: glass)
        .accessibilityIdentifier(step == 6 ? "onbDone" : "onbNext")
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
