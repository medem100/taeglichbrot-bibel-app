// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import LockShared
import XCTest

/// I44/RI04: Untertitel des Shields. Die Restzeit hat Vorrang; ohne Benachrichtigungen steht der Hinweis darunter.
final class ShieldTextsTests: XCTestCase {
    private let texts = ShieldTexts(
        title: "Dein Brot für heute wartet.", remaining: "Noch 3 Minuten lesen", verse: "Vers", reference: "Stelle",
        readNow: "Jetzt lesen", pause: "Notfall-Pause", openApp: "Öffne Täglich Brot, um zu lesen.",
        notificationTitle: "Täglich Brot", notificationBody: "Tippe, um zu lesen."
    )

    func testRI04_remainingComesFirstThenVerse() {
        XCTAssertEqual(texts.subtitle(notificationsAllowed: true), "Noch 3 Minuten lesen\n\nVers\nStelle")
    }

    func testRI04_withoutNotificationsTheShieldSaysToOpenTheApp() {
        XCTAssertTrue(texts.subtitle(notificationsAllowed: false).hasPrefix(
            "Noch 3 Minuten lesen\nÖffne Täglich Brot, um zu lesen."
        ))
    }
}
