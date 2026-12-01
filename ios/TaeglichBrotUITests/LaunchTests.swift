// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import XCTest

/// I20: Die App startet im Simulator und zeigt Name und Version.
final class LaunchTests: XCTestCase {
    func testAppLaunches() {
        let app = XCUIApplication()
        app.launch()
        XCTAssertTrue(app.staticTexts["Täglich Brot"].waitForExistence(timeout: 10))
        XCTAssertTrue(app.staticTexts["version"].exists)
    }
}
