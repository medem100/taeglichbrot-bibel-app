// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import Foundation

/// Zeitpläne für DeviceActivity (RI02, RI03) als reine Berechnung, damit sie ohne Gerät testbar sind.
public enum LockSchedules {
    /// DeviceActivity-Zeitpläne müssen mindestens 15 Minuten lang sein.
    public static let minimumLength: TimeInterval = 15 * 60

    /// RI02: täglich 00:00:00 bis 23:59:59, wiederholt.
    public static var day: (start: DateComponents, end: DateComponents) {
        (DateComponents(hour: 0, minute: 0, second: 0), DateComponents(hour: 23, minute: 59, second: 59))
    }

    /// RI03: Die Pause endet um `until`. Der Plan beginnt rückdatiert, damit er 15 Minuten lang ist; iOS meldet dann
    /// `intervalDidEnd` zum Pausenende. Über Mitternacht hinweg bleibt das Ende gleich (R15).
    public static func pause(
        until: Date, calendar: Calendar = .current
    ) -> (start: DateComponents, end: DateComponents) {
        let start = until.addingTimeInterval(-minimumLength)
        let fields: Set<Calendar.Component> = [.year, .month, .day, .hour, .minute, .second]
        return (calendar.dateComponents(fields, from: start), calendar.dateComponents(fields, from: until))
    }
}
