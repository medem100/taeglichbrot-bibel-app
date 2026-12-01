// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import Foundation
import Observation
import TbShared

/// Hält den geteilten Objekt-Graphen (`IosGraph`) für die ganze App. Wird einmal beim Start angelegt.
@Observable
final class AppGraph {
    let shared: IosGraph

    init(shared: IosGraph) {
        self.shared = shared
    }

    /// RI05: Erlaubnis und Auswahl der Bildschirmzeit an die Startseite melden. Bis I4 gibt es keine Sperre.
    func refreshLockAvailability() {
        shared.home.setLockAvailability(permitted: false, selectedCount: 0)
    }

    /// RI05: Bildschirmzeit-Erlaubnis anfragen. Kommt mit I41.
    func requestLockPermission() {}

    /// Echte Speicherorte: Application Support der App, Bibel aus dem App-Bundle.
    static func live(bundle: Bundle = .main) -> AppGraph {
        let support = FileManager.default.urls(for: .applicationSupportDirectory, in: .userDomainMask)[0]
        let directory = support.appendingPathComponent("TaeglichBrot", isDirectory: true)
        try? FileManager.default.createDirectory(at: directory, withIntermediateDirectories: true)
        let bible = bundle.path(forResource: "luther1912", ofType: "db", inDirectory: "Bundled/Bible") ?? ""
        let versesPath = bundle.path(forResource: "verses_of_the_day", ofType: "txt", inDirectory: "Bundled/Bible")
        let verses = versesPath.flatMap { try? String(contentsOfFile: $0, encoding: .utf8) } ?? ""
        return AppGraph(shared: IosGraph(directory: directory.path, bundledBiblePath: bible, versesOfTheDay: verses))
    }
}
