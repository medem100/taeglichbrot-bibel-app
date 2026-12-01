// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import Foundation

/// Gemeinsamer Teil von App und Erweiterungen (docs/10-ios.md, »Sperre«). Linkt `TbShared` nicht.
public enum LockShared {
    /// App Group aller Targets (D61).
    public static let appGroup = "group.dev.soltau.taeglichbrot"

    /// Name des `ManagedSettingsStore` (RI01).
    public static let storeName = "main"

    /// DeviceActivity-Namen: Tagesplan (RI02) und Notfall-Pause (RI03).
    public static let dayActivity = "day"
    public static let pauseActivity = "pause"

    /// Kennung der einen Benachrichtigung (RI04, D70).
    public static let notificationId = "read-now"

    /// Deep Link in die Lese-Ansicht (RI04).
    public static let readURL = URL(string: "taeglichbrot://read")!
}
