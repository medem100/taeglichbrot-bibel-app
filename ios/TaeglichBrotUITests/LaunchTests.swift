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
        capture(app, "1-start")
        read.tap()
        XCTAssertTrue(app.staticTexts["1. Mose 1"].waitForExistence(timeout: 10))
        // D91: Leiste aus Glas über dem Text, einmal oben und einmal gescrollt, dazu die Kapitelwahl als Sheet.
        sleep(1)
        capture(app, "2-lesen")
        app.swipeUp()
        sleep(1)
        capture(app, "3-lesen-gescrollt")
        let chooser = app.buttons["chapterChooser"]
        if chooser.waitForExistence(timeout: 5) {
            chooser.tap()
            sleep(1)
            capture(app, "4-kapitelwahl")
        }
    }

    /// Bildschirmfoto als Anhang im Testergebnis; CI exportiert es nach `ios/build/screens` (Artefakt).
    private func capture(_ app: XCUIApplication, _ name: String) {
        let shot = XCTAttachment(screenshot: app.screenshot())
        shot.name = name
        shot.lifetime = .keepAlways
        add(shot)
    }
}
