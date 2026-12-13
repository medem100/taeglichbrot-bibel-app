// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI
import TbShared
import UIKit

/// Lese-Ansicht (F05). Der Timer zählt nur, solange die Ansicht aktiv ist (R05); die Logik steckt im
/// `ReaderPresenter` aus dem geteilten Code.
struct ReaderView: View {
    @Environment(AppGraph.self) private var graph
    @Environment(\.scenePhase) private var scenePhase
    @State private var presenter: ReaderPresenter?
    @State private var reader: Watched<ReaderSnapshot>?
    @State private var books: [BookItem] = []
    @State private var showChooser = false
    @State private var visible = Set<Int>()
    @State private var scrolledTo: String?

    var body: some View {
        Group {
            if let snapshot = reader?.value {
                chapter(snapshot)
            } else {
                ProgressView()
            }
        }
        .background(TbColor.surface)
        .navigationBarTitleDisplayMode(.inline)
        // Bis iOS 18 feste Leiste in `surface`; ab iOS 26 Glas mit Scroll-Kanten-Effekt über dem Text (D91).
        .tbNavigationBarBackground(TbColor.surface)
        .toolbar { toolbar }
        .sheet(isPresented: $showChooser) {
            ChapterChooser(books: books) { book, chapter in
                presenter?.chooseChapter(bookId: Int32(book), chapter: Int32(chapter))
            }
        }
        .task {
            if presenter == nil {
                let created = graph.shared.reader()
                created.onGoalReached = {
                    DispatchQueue.main.async { UINotificationFeedbackGenerator().notificationOccurred(.success) }
                }
                presenter = created
                reader = Watched(graph.shared, created.snapshots)
                if scenePhase == .active { created.onActive() }
                books = (try? await created.books()) ?? []
            }
        }
        .onChange(of: scenePhase) { _, phase in
            if phase == .active { presenter?.onActive() } else { presenter?.onInactive() }
        }
        .onDisappear { presenter?.onInactive() }
    }

    @ToolbarContentBuilder
    private var toolbar: some ToolbarContent {
        ToolbarItem(placement: .principal) {
            if let snapshot = reader?.value {
                Button {
                    showChooser = true
                } label: {
                    Text(L10n.chapterTitle(snapshot.bookName, Int(snapshot.chapter)))
                        .tbText(TbType.titleMedium)
                        .foregroundStyle(TbColor.onSurface)
                        .frame(minWidth: 44, minHeight: 44)
                        .contentShape(Rectangle())
                }
                .accessibilityLabel(
                    "\(L10n.readerChooseTitle): \(L10n.chapterTitle(snapshot.bookName, Int(snapshot.chapter)))"
                )
                .accessibilityIdentifier("chapterChooser")
            }
        }
        ToolbarItem(placement: .topBarTrailing) {
            if let snapshot = reader?.value {
                TbReadingTimer(
                    progress: snapshot.progress,
                    remainingText: L10n.readerTimerA11y(Int(snapshot.remainingMinutes)),
                    done: snapshot.done,
                    doneText: L10n.readerTimerDone,
                    accessibilityText: L10n.readerTimerA11y(Int(snapshot.remainingMinutes))
                )
            }
        }
    }

    private func chapter(_ snapshot: ReaderSnapshot) -> some View {
        let style = Self.verseStyle(step: Int(snapshot.fontStep))
        let key = "\(snapshot.bookId)-\(snapshot.chapter)"
        return ScrollViewReader { proxy in
            ScrollView {
                LazyVStack(alignment: .leading, spacing: TbSpace.space3) {
                    if snapshot.showBanner {
                        TbDoneBanner(
                            title: L10n.readerDoneTitle,
                            bodyText: L10n.readerDoneBody,
                            action: TbStatusAction(title: L10n.actionClose) { presenter?.dismissBanner() }
                        )
                    }
                    Text(L10n.chapterTitle(snapshot.bookName, Int(snapshot.chapter)))
                        .tbText(TbType.verseTitle)
                        .foregroundStyle(TbColor.onSurface)
                        .accessibilityAddTraits(.isHeader)
                        .accessibilityIdentifier("chapterHeading")
                    ForEach(snapshot.verses, id: \.number) { verse in
                        verseRow(verse, style: style)
                            .id(Int(verse.number))
                            .onAppear { show(Int(verse.number)) }
                            .onDisappear { visible.remove(Int(verse.number)) }
                    }
                    TbChapterEnd(
                        nextText: L10n.readerNext(L10n.chapterTitle(snapshot.nextBookName, Int(snapshot.nextChapter)))
                    ) {
                        visible.removeAll()
                        presenter?.nextChapter()
                    }
                }
                .padding(TbSpace.space4)
                .padding(.bottom, TbSpace.space12)
            }
            .onAppear { scroll(proxy, snapshot, key) }
            .onChange(of: key) { _, _ in scroll(proxy, snapshot, key) }
        }
    }

    private func verseRow(_ verse: VerseItem, style: TbTextStyle) -> some View {
        (Text(String(verse.number))
            .font(TbType.labelSmall.font)
            .foregroundColor(TbColor.primary)
            .baselineOffset(style.size * 0.3)
            + Text(verbatim: " ")
            + Text(verse.text))
            .tbText(style)
            .foregroundStyle(TbColor.onSurface)
            .frame(maxWidth: .infinity, alignment: .leading)
    }

    private func show(_ verse: Int) {
        visible.insert(verse)
        if let top = visible.min() { presenter?.onVisibleVerse(verse: Int32(top)) }
    }

    /// R23: Beim Öffnen und nach einem Kapitelwechsel zum gespeicherten Vers.
    private func scroll(_ proxy: ScrollViewProxy, _ snapshot: ReaderSnapshot, _ key: String) {
        guard scrolledTo != key else { return }
        scrolledTo = key
        let verse = Int(snapshot.initialVerse)
        // Bei Vers 1 oben bleiben, damit die Kapitelüberschrift sichtbar ist (nicht unter der Leiste).
        guard verse > 1 else { return }
        DispatchQueue.main.async { proxy.scrollTo(verse, anchor: .top) }
    }

    /// Vier Schriftgrößen der Lese-Ansicht (docs/04, wie Android `ReadingFontStep`). Wirkt nur auf Bibeltext.
    static func verseStyle(step: Int) -> TbTextStyle {
        let sizes: [(CGFloat, CGFloat)] = [(17, 28), (20, 32), (23, 36), (27, 42)]
        let (size, line) = sizes[min(max(step, 0), sizes.count - 1)]
        let base = TbType.verse
        return TbTextStyle(
            family: base.family, size: size, lineHeight: line, weight: base.weight,
            tracking: base.tracking, relativeTo: base.relativeTo
        )
    }
}
