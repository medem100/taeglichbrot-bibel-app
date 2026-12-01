// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import XCTest
@testable import TaeglichBrot

/// I33/I53: Datenschutzerklärung und Lizenzliste sind in der App vollständig.
final class LegalTests: XCTestCase {
    func testPrivacyIsBundledAndParsed() throws {
        let path = Bundle.main.path(forResource: "datenschutz", ofType: "md", inDirectory: "Bundled/Legal")
        let text = try String(contentsOfFile: XCTUnwrap(path), encoding: .utf8)
        let blocks = MarkdownBlocks.parse(text)
        XCTAssertTrue(blocks.contains { if case .heading(1, _) = $0 { return true } else { return false } })
        XCTAssertFalse(blocks.contains(.paragraph("---")))
    }

    func testLicensesCoverSharedLibrariesFontsAndBible() {
        let names = Set(LicenseEntry.load().map(\.name))
        for expected in ["kotlinx.coroutines", "AndroidX Room", "SQLite", "Bricolage Grotesque", "Newsreader"] {
            XCTAssertTrue(names.contains(expected), expected)
        }
        XCTAssertFalse(names.contains("Roboto"))
        XCTAssertTrue(LicenseEntry.load().allSatisfy { !$0.text.isEmpty })
    }

    func testMarkdownSkipsFrontMatter() {
        let blocks = MarkdownBlocks.parse("---\ntitle: x\n---\n# Titel\n\nText **fett**\n- Punkt")
        XCTAssertEqual(blocks, [.heading(1, "Titel"), .paragraph("Text **fett**"), .bullet("Punkt")])
    }
}
