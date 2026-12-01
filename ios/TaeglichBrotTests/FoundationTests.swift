// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import TbShared
import UIKit
import XCTest
@testable import TaeglichBrot

/// I20/I22: Texte, Pluralformen, Schriften und der geteilte Kotlin-Code funktionieren in der App.
final class FoundationTests: XCTestCase {
    func testTextsComeFromStringCatalog() {
        XCTAssertEqual(L10n.appName, "Täglich Brot")
        XCTAssertEqual(L10n.onbWelcomeCta, "Los geht's")
    }

    func testPluralsAndPlaceholders() {
        XCTAssertEqual(L10n.statusLocked(1), "1 App wartet")
        XCTAssertEqual(L10n.statusLocked(3), "3 Apps warten")
        XCTAssertEqual(L10n.chapterTitle("1. Mose", 3), "1. Mose 3")
    }

    func testBrandFontsAreRegistered() {
        XCTAssertFalse(UIFont.fontNames(forFamilyName: "Bricolage Grotesque").isEmpty)
        XCTAssertFalse(UIFont.fontNames(forFamilyName: "Newsreader").isEmpty)
    }

    func testBibleIsBundled() {
        XCTAssertNotNil(Bundle.main.path(forResource: "luther1912", ofType: "db", inDirectory: "Bundled/Bible"))
    }

    @MainActor
    func testSharedKotlinCodeRuns() async throws {
        let directory = FileManager.default.temporaryDirectory.appendingPathComponent(UUID().uuidString)
        let graph = IosGraph(directory: directory.path, bundledBiblePath: "", versesOfTheDay: "")
        defer { graph.close() }
        let json = try await graph.backup.export()
        XCTAssertTrue(json.contains("\"platform\": \"ios\""))
    }

    @MainActor
    func testBibleOpensFromBundle() async throws {
        // Eigener Ordner: Die laufende App (Test-Host) hält die DataStores im echten Ordner offen.
        let directory = FileManager.default.temporaryDirectory.appendingPathComponent(UUID().uuidString)
        let path = Bundle.main.path(forResource: "luther1912", ofType: "db", inDirectory: "Bundled/Bible")
        let bible = try XCTUnwrap(path)
        let graph = IosGraph(directory: directory.path, bundledBiblePath: bible, versesOfTheDay: "1:1:1")
        defer { graph.close() }
        let verse = try await graph.bible.verseOfTheDay(epochDay: 0)
        XCTAssertEqual(verse.text, "Am Anfang schuf Gott Himmel und Erde.")
    }
}
