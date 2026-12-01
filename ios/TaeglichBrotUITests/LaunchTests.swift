// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import XCTest

/// I30/I46: Onboarding mit der Fake-Sperre, danach Startseite und Lese-Ansicht.
final class LaunchTests: XCTestCase {
    func testOnboardingThenHomeOpensReader() {
        let app = XCUIApplication()
        app.launchArguments = ["-uiTestFakeLock", "-uiTestReset"]
        app.launch()
        if app.buttons["onbNext"].waitForExistence(timeout: 15) {
            app.buttons["onbNext"].tap()
            XCTAssertTrue(app.buttons["onbNext"].waitForExistence(timeout: 5))
            app.buttons["onbNext"].tap()
            let beginning = app.buttons["Am Anfang (1. Mose 1)"]
            XCTAssertTrue(beginning.waitForExistence(timeout: 5))
            beginning.tap()
            XCTAssertTrue(app.buttons["onbAllow"].waitForExistence(timeout: 5))
            app.buttons["onbAllow"].tap()
            XCTAssertTrue(app.buttons["onbNext"].waitForExistence(timeout: 5))
            app.buttons["onbNext"].tap()
            XCTAssertTrue(app.buttons["onbDone"].waitForExistence(timeout: 5))
            app.buttons["onbDone"].tap()
        }
        let read = app.buttons["readNow"]
        XCTAssertTrue(read.waitForExistence(timeout: 15))
        read.tap()
        XCTAssertTrue(app.staticTexts["1. Mose 1"].waitForExistence(timeout: 10))
    }
}
