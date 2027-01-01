// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.

import SwiftUI
import TbShared

/// Einstellungen (F07) mit Export/Import (F09). Die Sperr-Teile (Apps, Erlaubnis) kommen mit I4.
struct SettingsView: View {
    @Environment(AppGraph.self) private var graph
    @State private var settings: Watched<SettingsSnapshot>?
    @State private var books: [BookItem] = []
    @State private var previewVerse = ""
    @State private var showChooser = false
    @State private var exportDocument: BackupDocument?
    @State private var showImporter = false
    @State private var importDays: Int?
    @State private var message: String?
    @State private var finishedImports = 0

    private var presenter: SettingsPresenter { graph.shared.settingsPresenter }

    var body: some View {
        List {
            if let snapshot = settings?.value {
                content(snapshot)
            }
        }
        .listStyle(.insetGrouped)
        .scrollContentBackground(.hidden)
        .background(TbColor.groupedBackground)
        .navigationTitle(L10n.settingsTitle)
        .navigationBarTitleDisplayMode(.large)
        .task {
            if settings == nil { settings = Watched(graph.shared, presenter.snapshots) }
            previewVerse = (try? await presenter.previewVerse()) ?? ""
            books = (try? await graph.shared.reader().books()) ?? []
        }
        .sheet(isPresented: $showChooser) {
            ChapterChooser(books: books) { book, chapter in
                presenter.setPosition(bookId: Int32(book), chapter: Int32(chapter))
            }
        }
        .fileExporter(
            isPresented: Binding(get: { exportDocument != nil }, set: { if !$0 { exportDocument = nil } }),
            document: exportDocument,
            contentType: .json,
            defaultFilename: presenter.exportFileName()
        ) { result in
            message = (try? result.get()) != nil ? L10n.exportDone : L10n.exportError
        }
        .sensoryFeedback(.success, trigger: finishedImports)
        .fileImporter(isPresented: $showImporter, allowedContentTypes: [.json]) { result in
            readImport(result)
        }
        .alert(
            L10n.importConfirmTitle,
            isPresented: Binding(get: { importDays != nil }, set: { if !$0 { importDays = nil } })
        ) {
            Button(L10n.importConfirmCta) { confirmImport() }
            Button(L10n.actionCancel, role: .cancel) {}
        } message: {
            Text(L10n.importConfirmBody)
        }
        .alert(
            message ?? "",
            isPresented: Binding(get: { message != nil }, set: { if !$0 { message = nil } })
        ) {
            Button(L10n.actionOk, role: .cancel) {}
        }
    }

    /// Gruppierte iOS-Liste wie in den iPhone-Einstellungen (D85).
    @ViewBuilder
    private func content(_ snapshot: SettingsSnapshot) -> some View {
        Section {
            lockStatus
                .listRowInsets(EdgeInsets())
                .listRowBackground(Color.clear)
        }
        Section {
            TbSwitchListItem(
                headline: L10n.setLockSwitch,
                isOn: Binding(get: { snapshot.lockEnabled }, set: { presenter.setLockEnabled(enabled: $0) }),
                supporting: L10n.setLockSwitchBody,
                icon: .lock
            )
            .tbListRow()
            AppPickerButton().tbListRow()
            // Messtest L02, nur in diesem Testbuild.
            NavigationLink {
                LimitProbeView()
            } label: {
                TbListItem(headline: "Limit-Messtest", icon: .timer)
            }
            .tbListRow()
        }
        readingSection(snapshot)
        dataSection
        aboutSection
    }

    @ViewBuilder
    private func readingSection(_ snapshot: SettingsSnapshot) -> some View {
        goalSection(snapshot)
        fontSection(snapshot)
        positionSection(snapshot)
        themeSection(snapshot)
    }

    private func goalSection(_ snapshot: SettingsSnapshot) -> some View {
        let goals = [1, 5, 10, 25]
        return Section {
            TbSegmentedButton(
                labels: goals.map(String.init),
                selectedIndex: goals.firstIndex(of: Int(snapshot.goalMinutes)) ?? 1
            ) { presenter.setGoal(minutes: Int32(goals[$0])) }
                .padding(.vertical, TbSpace.space1)
                .tbListRow()
        } header: {
            TbListHeader(text: L10n.goalLabel)
        } footer: {
            if snapshot.goalFromTomorrow {
                Text(L10n.setGoalTomorrow).tbText(TbType.bodySmall).foregroundStyle(TbColor.onSurfaceVariant)
            }
        }
    }

    private func fontSection(_ snapshot: SettingsSnapshot) -> some View {
        Section {
            TbStepSlider(
                value: Int(snapshot.fontStep),
                steps: 4,
                label: L10n.setFont,
                valueLabels: [L10n.font0, L10n.font1, L10n.font2, L10n.font3],
                smallStyle: ReaderView.verseStyle(step: 0),
                largeStyle: ReaderView.verseStyle(step: 3),
                letter: L10n.fontLetter
            ) { presenter.setFontStep(step: Int32($0)) }
                .tbListRow()
            FontPreview(verse: previewVerse, step: Int(snapshot.fontStep))
                .padding(.vertical, TbSpace.space1)
                .tbListRow()
        } header: {
            TbListHeader(text: L10n.setFont)
        }
    }

    private func positionSection(_ snapshot: SettingsSnapshot) -> some View {
        Section {
            TbListItem(
                headline: L10n.setPosition,
                icon: .bookmark,
                trailing: L10n.chapterTitle(snapshot.positionBookName, Int(snapshot.positionChapter)),
                showChevron: true
            ) { showChooser = true }
                .tbListRow()
        }
    }

    private func themeSection(_ snapshot: SettingsSnapshot) -> some View {
        let themes = ["system", "light", "dark"]
        return Section {
            TbSegmentedButton(
                labels: [L10n.themeSystem, L10n.themeLight, L10n.themeDark],
                selectedIndex: themes.firstIndex(of: snapshot.themeKey) ?? 0
            ) { presenter.setTheme(key: themes[$0]) }
                .padding(.vertical, TbSpace.space1)
                .tbListRow()
        } header: {
            TbListHeader(text: L10n.setTheme)
        }
    }

    /// Statuskarte oben (F07): aktiv oder der Grund, warum die Sperre aus ist (RI05).
    @ViewBuilder
    private var lockStatus: some View {
        let lock = graph.lock
        if !lock.isAuthorized {
            TbStatusCard(
                status: .error, title: L10n.statusOff, bodyText: L10n.iosStatusNoPermission, compact: true,
                action: TbStatusAction(title: L10n.iosActionAllow) { graph.requestLockPermission() }
            )
        } else if lock.selectionCount == 0 {
            TbStatusCard(status: .error, title: L10n.statusOff, bodyText: L10n.statusOffNoapps, compact: true)
        } else if lock.decision?.lockEnabled == false {
            TbStatusCard(status: .error, title: L10n.statusOff, bodyText: L10n.statusOffSwitch, compact: true)
        } else {
            TbStatusCard(status: .ok, title: L10n.statusActive, compact: true)
        }
    }

    private var dataSection: some View {
        Section {
            TbListItem(headline: L10n.setExport, supporting: L10n.setExportBody, icon: .upload) {
                Task {
                    if let text = try? await presenter.exportText() { exportDocument = BackupDocument(text: text) }
                }
            }
            .tbListRow()
            TbListItem(headline: L10n.setImport, icon: .download) { showImporter = true }
                .tbListRow()
        } header: {
            TbListHeader(text: L10n.setExport)
        }
    }

    private var aboutSection: some View {
        Section {
            TbListItem(headline: L10n.setBible, supporting: L10n.setBibleInfo, icon: .menuBook).tbListRow()
            if let url = URL(string: L10n.sourceUrl) {
                Link(destination: url) {
                    TbListItem(headline: L10n.setSource, supporting: L10n.setSourceBody, icon: .code, showChevron: true)
                }
                .tbListRow()
            }
            // NavigationLink zeigt den Pfeil selbst (iOS), daher ohne `showChevron`.
            NavigationLink {
                PrivacyView()
            } label: {
                TbListItem(headline: L10n.setPrivacy, icon: .policy)
            }
            .tbListRow()
            NavigationLink {
                LicensesView()
            } label: {
                TbListItem(headline: L10n.setLicenses, icon: .description)
            }
            .tbListRow()
            TbListItem(headline: L10n.setVersion(Bundle.main.marketingVersion, Bundle.main.buildNumber)).tbListRow()
        } header: {
            TbListHeader(text: L10n.setBible)
        }
    }

    /// Schutz vor sehr großen Dateien (docs/12-sicherheit.md): Sie werden gar nicht erst geladen. Die genaue Grenze
    /// (2 Mio. Zeichen) prüft der geteilte Code.
    private static let maxImportBytes = 8 * 1024 * 1024

    private func readImport(_ result: Result<URL, Error>) {
        var text: String?
        if case let .success(url) = result {
            let access = url.startAccessingSecurityScopedResource()
            let size = (try? url.resourceValues(forKeys: [.fileSizeKey]).fileSize) ?? 0
            if size <= Self.maxImportBytes {
                text = try? String(contentsOf: url, encoding: .utf8)
            }
            if access { url.stopAccessingSecurityScopedResource() }
        }
        let check = presenter.checkImport(text: text)
        if let error = check.error {
            message = Self.importMessage(error)
        } else {
            importDays = Int(check.days)
        }
    }

    private func confirmImport() {
        Task {
            let result = (try? await presenter.confirmImport()) ?? []
            if result.count == 2 {
                message = L10n.importDone(Int(truncating: result[0]), Int(truncating: result[1]))
                finishedImports += 1
            }
        }
    }

    static func importMessage(_ error: String) -> String {
        switch error {
        case "Format": return L10n.importErrorFormat
        case "Version": return L10n.importErrorVersion
        case "Read": return L10n.importErrorRead
        default: return L10n.importErrorBroken
        }
    }
}

extension Bundle {
    var marketingVersion: String { object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String ?? "?" }
    var buildNumber: Int { Int(object(forInfoDictionaryKey: "CFBundleVersion") as? String ?? "") ?? 0 }
}
