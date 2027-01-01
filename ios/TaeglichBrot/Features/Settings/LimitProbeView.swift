// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import DeviceActivity
import FamilyControls
import LockShared
import SwiftUI

/// Messtest L02 (nur Testbuild, kommt nicht nach `main`): startet die Schwellen und zeigt das Protokoll.
struct LimitProbeView: View {
    @Environment(AppGraph.self) private var graph
    @Environment(\.scenePhase) private var scenePhase
    @State private var report = ""
    private let log = LimitProbeLog()

    var body: some View {
        List {
            Section {
                button("Messung starten (ab jetzt)") { start(includesPast: false) }
                button("Messung starten (ganzer Tag)") { start(includesPast: true) }
                button("App benutzt: Beginn") { note("Beginn App-Nutzung") }
                button("App benutzt: Ende") { note("Ende App-Nutzung") }
                button("Messung stoppen") { stop() }
                button("Protokoll leeren") {
                    log.clear()
                    reload()
                }
            }
            Section {
                ShareLink(item: report) { Text(verbatim: "Protokoll teilen") }
                Text(verbatim: report.isEmpty ? "Noch keine Einträge" : report)
                    .tbText(TbType.bodySmall)
                    .textSelection(.enabled)
            }
        }
        .navigationTitle(Text(verbatim: "Limit-Messtest"))
        .task { reload() }
        .refreshable { reload() }
        .onChange(of: scenePhase) { _, phase in if phase == .active { reload() } }
    }

    private func button(_ title: String, action: @escaping () -> Void) -> some View {
        Button(action: action) { Text(verbatim: title) }
    }

    private func reload() {
        report = log.report
    }

    private func note(_ text: String) {
        log.append(text)
        reload()
    }

    private func stop() {
        DeviceActivityCenter().stopMonitoring([DeviceActivityName(LimitProbeLog.activity)])
        note("Messung gestoppt")
    }

    private func start(includesPast: Bool) {
        let selection = graph.lock.controller.selection
        guard graph.lock.isAuthorized, selection.itemCount > 0 else { return note("Keine Apps gewählt") }
        let pairs = LimitProbeLog.thresholds.map { minutes in
            (DeviceActivityEvent.Name("\(minutes)"), event(selection, minutes: minutes, includesPast: includesPast))
        }
        let plan = LockSchedules.day
        let schedule = DeviceActivitySchedule(intervalStart: plan.start, intervalEnd: plan.end, repeats: true)
        let system = ProcessInfo.processInfo.operatingSystemVersionString
        do {
            try DeviceActivityCenter().startMonitoring(
                DeviceActivityName(LimitProbeLog.activity), during: schedule,
                events: Dictionary(uniqueKeysWithValues: pairs)
            )
            note("Start, \(includesPast ? "ganzer Tag" : "ab jetzt"), iOS \(system)")
        } catch {
            note("Start fehlgeschlagen: \(error)")
        }
    }

    private func event(
        _ selection: FamilyActivitySelection, minutes: Int, includesPast: Bool
    ) -> DeviceActivityEvent {
        let threshold = DateComponents(minute: minutes)
        if #available(iOS 17.4, *) {
            return DeviceActivityEvent(
                applications: selection.applicationTokens, categories: selection.categoryTokens,
                webDomains: selection.webDomainTokens, threshold: threshold, includesPastActivity: includesPast
            )
        }
        return DeviceActivityEvent(
            applications: selection.applicationTokens, categories: selection.categoryTokens,
            webDomains: selection.webDomainTokens, threshold: threshold
        )
    }
}
