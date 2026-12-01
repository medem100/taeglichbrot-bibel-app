// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import XCTest

/// I20/I30: Die App startet im Simulator, zeigt die Startseite und öffnet die Lese-Ansicht.
final class LaunchTests: XCTestCase {
    func testHomeOpensReader() {
        let app = XCUIApplication()
        app.launch()
        let read = app.buttons["readNow"]
        XCTAssertTrue(read.waitForExistence(timeout: 15))
        read.tap()
        XCTAssertTrue(app.staticTexts["1. Mose 1"].waitForExistence(timeout: 10))
    }
}
