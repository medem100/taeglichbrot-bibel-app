// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI
import TbShared

/// Buch und Kapitel wählen (F05 Kapitelwahl, F07 Leseposition, R26). Erst das Buch, dann das Kapitel.
struct ChapterChooser: View {
    let books: [BookItem]
    let onSelect: (Int, Int) -> Void

    @Environment(\.dismiss) private var dismiss
    @State private var book: BookItem?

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
                    Button(book == nil ? L10n.actionCancel : L10n.actionBack) {
                        if book == nil { dismiss() } else { book = nil }
                    }
                }
            }
        }
        .tint(TbColor.primary)
    }

    private var bookList: some View {
        List(books, id: \.id) { item in
            Button {
                book = item
            } label: {
                Text(item.name).tbText(TbType.bodyLarge).foregroundStyle(TbColor.onSurface)
            }
        }
        .listStyle(.plain)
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
                            .tbText(TbType.labelLarge)
                            .frame(maxWidth: .infinity, minHeight: 48)
                            .foregroundStyle(TbColor.onSurface)
                            .tbSurface(TbColor.surfaceContainerHigh, radius: TbRadius.shapeMedium)
                    }
                    .buttonStyle(TbPressStyle())
                    .accessibilityLabel(L10n.chapterTitle(item.name, chapter))
                }
            }
            .padding(TbSpace.space4)
        }
    }
}
