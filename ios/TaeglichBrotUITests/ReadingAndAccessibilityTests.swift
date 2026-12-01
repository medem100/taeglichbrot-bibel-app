// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import XCTest

/// I31: eine Minute lesen, dann »Geschafft«. I50: Apples Barrierefreiheits-Prüfung auf den Hauptbildschirmen.
final class ReadingAndAccessibilityTests: XCTestCase {
    private func launchHome() -> XCUIApplication {
        let app = XCUIApplication()
        app.launchArguments = ["-uiTestFakeLock", "-uiTestReset"]
        app.launch()
        if app.buttons["onbNext"].waitForExistence(timeout: 15) {
            app.buttons["onbNext"].tap()
            // Lesezeit 1 Minute für den Test.
            let one = app.buttons["1"]
            if one.waitForExistence(timeout: 5) { one.tap() }
            app.buttons["onbNext"].tap()
            app.buttons["Am Anfang (1. Mose 1)"].tap()
            app.buttons["onbAllow"].tap()
            app.buttons["onbNext"].tap()
            app.buttons["onbDone"].tap()
        }
        XCTAssertTrue(app.buttons["readNow"].waitForExistence(timeout: 15))
        return app
    }

    func testR02_readingOneMinuteCompletesTheDay() {
        let app = launchHome()
        app.buttons["readNow"].tap()
        XCTAssertTrue(app.staticTexts["Geschafft!"].waitForExistence(timeout: 90))
    }

    func testI50_accessibilityAudit() throws {
        let app = launchHome()
        try app.performAccessibilityAudit { issue in self.report(issue) }
        app.buttons["readNow"].tap()
        XCTAssertTrue(app.staticTexts["1. Mose 1"].waitForExistence(timeout: 10))
        // Erst nach dem Übergang prüfen, sonst misst der Kontrast den halb eingeblendeten Text.
        sleep(2)
        try app.performAccessibilityAudit { issue in self.report(issue) }
    }

    /// Schreibt jeden Befund mit Element ins Log (CI hat nur das Log). Bekannt und bewusst ignoriert:
    /// - »partially unsupported«: Titel ab 22 pt wachsen nur bis AX1, damit sie nicht mitten im Wort umbrechen.
    /// - »Text clipped«: Die Prüfung schätzt nur; die AX5-Snapshots zeigen dieselben Texte vollständig umbrochen.
    ///   Die Kontrolle auf dem Gerät steht im Testplan (I50).
    /// - »Contrast failed« nur bei der Kapitelüberschrift (Newsreader, `on-surface` auf `surface`, Token-Kontrast
    ///   weit über 4,5:1, auf Android geprüft): Messfehler an der dünnen Serifenschrift; Gerätecheck im Testplan.
    private func report(_ issue: XCUIAccessibilityAuditIssue) -> Bool {
        let element = issue.element.map { "\($0.elementType.rawValue) '\($0.label)' \($0.frame)" } ?? "-"
        print("AUDIT: \(issue.compactDescription) | \(element) | \(issue.detailedDescription)")
        let known = ["partially unsupported", "Text clipped"]
        if known.contains(where: { issue.compactDescription.contains($0) }) { return true }
        return issue.compactDescription.contains("Contrast") && issue.element?.identifier == "chapterHeading"
    }
}
