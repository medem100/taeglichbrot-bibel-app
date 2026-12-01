// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI

/// Datenschutzerklärung in der App (F07, D46): `site/datenschutz.md` mit einem kleinen Markdown-Leser
/// (Überschriften, Absätze, Aufzählungen, Fett/Links im Text).
struct PrivacyView: View {
    private let blocks = MarkdownBlocks.parse(
        Bundle.main.path(forResource: "datenschutz", ofType: "md", inDirectory: "Bundled/Legal")
            .flatMap { try? String(contentsOfFile: $0, encoding: .utf8) } ?? ""
    )

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: TbSpace.space3) {
                ForEach(blocks.indices, id: \.self) { index in
                    block(blocks[index])
                }
            }
            .padding(TbSpace.space4)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .background(TbColor.surface)
        .navigationTitle(L10n.setPrivacy)
        .navigationBarTitleDisplayMode(.inline)
    }

    @ViewBuilder
    private func block(_ block: MarkdownBlocks.Block) -> some View {
        switch block {
        case let .heading(level, text):
            Text(Self.inline(text))
                .tbText(level == 1 ? TbType.headlineSmall : TbType.titleMedium)
                .foregroundStyle(TbColor.onSurface)
                .accessibilityAddTraits(.isHeader)
                .padding(.top, TbSpace.space2)
        case let .bullet(text):
            HStack(alignment: .firstTextBaseline, spacing: TbSpace.space2) {
                Text(verbatim: "•")
                Text(Self.inline(text))
            }
            .tbText(TbType.bodyMedium)
            .foregroundStyle(TbColor.onSurface)
        case let .paragraph(text):
            Text(Self.inline(text)).tbText(TbType.bodyMedium).foregroundStyle(TbColor.onSurface)
        }
    }

    private static func inline(_ text: String) -> AttributedString {
        (try? AttributedString(markdown: text)) ?? AttributedString(text)
    }
}

/// Zerlegt einfaches Markdown in Blöcke. Front Matter (`---`) wird übersprungen.
enum MarkdownBlocks {
    enum Block: Equatable {
        case heading(Int, String)
        case bullet(String)
        case paragraph(String)
    }

    static func parse(_ text: String) -> [Block] {
        var lines = text.components(separatedBy: .newlines)
        if lines.first == "---", let end = lines.dropFirst().firstIndex(of: "---") {
            lines = Array(lines[(end + 1)...])
        }
        var blocks: [Block] = []
        var paragraph: [String] = []
        func flush() {
            if !paragraph.isEmpty { blocks.append(.paragraph(paragraph.joined(separator: " "))) }
            paragraph = []
        }
        for raw in lines {
            let line = raw.trimmingCharacters(in: .whitespaces)
            if line.isEmpty {
                flush()
            } else if line.hasPrefix("#") {
                flush()
                let level = line.prefix { $0 == "#" }.count
                blocks.append(.heading(level, line.dropFirst(level).trimmingCharacters(in: .whitespaces)))
            } else if line.hasPrefix("- ") {
                flush()
                blocks.append(.bullet(String(line.dropFirst(2))))
            } else {
                paragraph.append(line)
            }
        }
        flush()
        return blocks
    }
}

/// Eine Bibliothek oder Schrift mit Lizenz (I53, aus dem generierten `licenses.json`).
struct LicenseEntry: Decodable, Hashable {
    let name: String
    let developer: String
    let license: String
    let text: String

    static func load(bundle: Bundle = .main) -> [LicenseEntry] {
        guard let url = bundle.url(forResource: "licenses", withExtension: "json"),
              let data = try? Data(contentsOf: url) else { return [] }
        return (try? JSONDecoder().decode([LicenseEntry].self, from: data)) ?? []
    }
}

/// Open-Source-Lizenzen (F07): Liste, Tippen zeigt den vollen Text.
struct LicensesView: View {
    private let entries = LicenseEntry.load()

    var body: some View {
        List(entries, id: \.self) { entry in
            NavigationLink {
                ScrollView {
                    Text(entry.text)
                        .font(.system(.footnote, design: .monospaced))
                        .foregroundStyle(TbColor.onSurface)
                        .padding(TbSpace.space4)
                }
                .navigationTitle(entry.name)
                .navigationBarTitleDisplayMode(.inline)
            } label: {
                VStack(alignment: .leading, spacing: 2) {
                    Text(entry.name).tbText(TbType.bodyLarge).foregroundStyle(TbColor.onSurface)
                    Text(entry.developer.isEmpty ? entry.license : "\(entry.developer) · \(entry.license)")
                        .tbText(TbType.bodySmall)
                        .foregroundStyle(TbColor.onSurfaceVariant)
                }
            }
        }
        .listStyle(.plain)
        .navigationTitle(L10n.setLicenses)
        .navigationBarTitleDisplayMode(.inline)
    }
}
