// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SnapshotTesting
import SwiftUI
import XCTest
@testable import TaeglichBrot

/// I24: Snapshots des Komponenten-Katalogs hell, dunkel und mit der größten Schrift (AX5).
/// Fehlende Referenzen werden beim ersten Lauf aufgenommen (der Test schlägt dann einmal fehl) und als CI-Artefakt
/// zum Ansehen hochgeladen, bevor sie eingecheckt werden.
@MainActor
final class DesignSystemSnapshotTests: XCTestCase {
    override func invokeTest() {
        withSnapshotTesting(record: .missing) {
            super.invokeTest()
        }
    }

    func testCatalogLight() {
        assertSnapshot(of: host(.light, .large), as: .image(precision: 0.99, perceptualPrecision: 0.98))
    }

    func testCatalogDark() {
        assertSnapshot(of: host(.dark, .large), as: .image(precision: 0.99, perceptualPrecision: 0.98))
    }

    func testCatalogLargestText() {
        assertSnapshot(of: host(.light, .accessibility5), as: .image(precision: 0.99, perceptualPrecision: 0.98))
    }

    /// D91/I75: »Kontrast erhöhen« hell und dunkel (System-Bedienelemente und Glas reagieren darauf).
    func testCatalogIncreasedContrastLight() {
        assertSnapshot(of: host(.light, .large), as: .image(
            precision: 0.99, perceptualPrecision: 0.98, traits: highContrast
        ))
    }

    func testCatalogIncreasedContrastDark() {
        assertSnapshot(of: host(.dark, .large), as: .image(
            precision: 0.99, perceptualPrecision: 0.98, traits: highContrast
        ))
    }

    private let highContrast = UITraitCollection(accessibilityContrast: .high)

    private func host(_ scheme: ColorScheme, _ size: DynamicTypeSize) -> UIViewController {
        let view = TbCatalogView()
            .environment(\.colorScheme, scheme)
            .environment(\.dynamicTypeSize, size)
        let controller = UIHostingController(rootView: view)
        controller.overrideUserInterfaceStyle = scheme == .dark ? .dark : .light
        controller.view.frame = CGRect(x: 0, y: 0, width: 393, height: size.isAccessibilitySize ? 6000 : 1800)
        return controller
    }
}
