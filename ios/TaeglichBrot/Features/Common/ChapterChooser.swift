// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI
import TbShared

/// Buch und Kapitel wählen (F05 Kapitelwahl, F07 Leseposition, R26). Erst das Buch, dann das Kapitel.
struct ChapterChooser: View {
    let books: [BookItem]
    let onSelect: (Int, Int) -> Void

    @Environment(\.dismiss) private var dismiss
    @State private var book: BookItem?
    @State private var query = ""

    var body: some View {
        NavigationStack {
            Group {
                if let book {
                    chapters(of: book)
                } else {
                    bookList
                }
            }
            .navigationTitle(book?.name ?? L10n.readerChooseTitle)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    if book == nil {
                        TbCloseButton(title: L10n.actionCancel) { dismiss() }
                    } else {
                        Button(L10n.actionBack) { book = nil }
                    }
                }
            }
        }
        .tint(TbColor.primary)
        // Ab iOS 26 schwebt das Sheet in halber Höhe als Glas über der Lese-Ansicht (D91); Suche und Kapitel
        // ziehen es auf volle Höhe.
        .presentationDetents([.medium, .large])
    }

    /// iOS-Liste mit Suchfeld (D85): 66 Bücher, Tippen auf den Namen öffnet die Kapitel.
    private var bookList: some View {
        let shown = query.isEmpty ? books : books.filter { $0.name.localizedCaseInsensitiveContains(query) }
        return List(shown, id: \.id) { item in
            Button {
                book = item
            } label: {
                HStack {
                    Text(item.name).tbText(TbIosType.body).foregroundStyle(TbColor.onSurface)
                    Spacer(minLength: 0)
                    TbIcon.chevronRight.symbol
                        .font(.footnote.weight(.semibold))
                        .foregroundStyle(TbColor.outline)
                        .accessibilityHidden(true)
                }
                .contentShape(Rectangle())
            }
            .buttonStyle(TbPressStyle())
            .tbListRow()
        }
        .listStyle(.insetGrouped)
        .tbSheetListBackground()
        .searchable(text: $query, placement: .navigationBarDrawer(displayMode: .always), prompt: L10n.iosSearchBooks)
    }

    private func chapters(of item: BookItem) -> some View {
        ScrollView {
            LazyVGrid(columns: [GridItem(.adaptive(minimum: 56), spacing: TbSpace.space2)], spacing: TbSpace.space2) {
                ForEach(1...Int(item.chapterCount), id: \.self) { chapter in
                    Button {
                        onSelect(Int(item.id), chapter)
                        dismiss()
                    } label: {
                        Text(String(chapter))
                            .tbText(TbIosType.body)
                            .frame(maxWidth: .infinity, minHeight: 48)
                            .foregroundStyle(TbColor.onSurface)
                            .tbSurface(TbColor.groupedRow, radius: TbGlass.tileRadius)
                    }
                    .buttonStyle(TbPressStyle())
                    .accessibilityLabel(L10n.chapterTitle(item.name, chapter))
                }
            }
            .padding(TbSpace.space4)
        }
    }
}
