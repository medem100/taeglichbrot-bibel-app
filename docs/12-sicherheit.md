# 12 · Sicherheit und Bedrohungsmodell

Stand 02.12.2026 (nach dem Security-Review, D86–D90). Ergänzt `docs/07-qualitaet.md` und `docs/09-release-ci.md`.

## Was geschützt wird

| Schutzziel | Wie |
| --- | --- |
| **Keine Daten verlassen das Gerät** | Android ohne `INTERNET` (`ManifestPermissionsTest`), iOS ohne Netzwerkcode (`nm`-Prüfung in `ios/scripts/ci.sh`, D74). Keine Analytics, keine proprietären SDKs (`VerifyDependenciesTask`, D16). |
| **Keine fremden Inhalte lesen** | Bedienungshilfe nur mit `typeWindowStateChanged`, `canRetrieveWindowContent=false`, kein `isAccessibilityTool` (geprüft). Der Paketname der offenen App lebt nur im Speicher. |
| **Keine fremde App steuert Täglich Brot** | Exportiert sind nur `MainActivity` (Launcher) und der Service (`BIND_ACCESSIBILITY_SERVICE`). Extras an `MainActivity` gelten nur für Apps, die die Person selbst gesperrt hat; das Label wird gekürzt (`ReaderViewModel`). Receiver nicht exportiert, `PendingIntent` immutable. |
| **Lesedaten bleiben privat** | Sie lassen auf die religiöse Überzeugung schließen (Art. 9 DSGVO). Cloud-Backup ab Android 12 nur Ende-zu-Ende-verschlüsselt (`disableIfNoEncryptionCapabilities="true"`). Für Android 8–11 bleibt `backup_rules.xml` unverändert: Ob `requireFlags` dort auch den Gerätewechsel abschaltet, ist nicht dokumentiert. |
| **Robust gegen kaputte oder feindliche Dateien** | Import liest höchstens 2 MB (`BackupCodec.MAX_CHARS`), höchstens 20 000 Tage, jedes Datum nur einmal, Sekunden je Tag ≤ 86 400. Alles wird geprüft, bevor etwas geändert wird. Beschädigte DataStore-Werte führen nicht zum Absturz. |
| **Nur André kann veröffentlichen** | Siehe »Lieferkette und Release«. |

## Was ausdrücklich **nicht** geschützt wird

- **Die Person gegen sich selbst.** Die Sperre lässt sich jederzeit ausschalten (D09). Uhr verstellen (R22), Bedienungshilfe ausschalten, App stoppen oder eine selbst bearbeitete Sicherung importieren (z. B. ein heute »geschaffter« Tag) umgehen die Sperre bzw. schönen die Serie. Das ist **kein Fehler**; bitte nicht »beheben«.
- Ein Gerät mit Root oder Jailbreak bzw. ein Angreifer mit entsperrtem Gerät in der Hand.

## Lieferkette und Release

| Maßnahme | Wo |
| --- | --- |
| Actions auf volle Commit-SHA gepinnt (Kommentar mit Version), Updates über Dependabot | `.github/workflows/*`, `.github/dependabot.yml` |
| Release-Secrets nur in den Environments `release-android` und `release-ios` (Freigabe durch André) | `release.yml`, `ios-release.yml` (D87) |
| Release-Job ohne Schreibrecht auf das Repo; nur der kleine Job `github-release` schreibt und sieht keine Secrets | `release.yml` |
| fastlane `match` in CI nur lesend; neue Zertifikate nur über die Eingabe `match_write` | `Fastfile`, `ios-release.yml` |
| Feste GitHub-Host-Schlüssel statt `ssh-keyscan`; Development-`.ipa` (enthält Geräte-UDIDs) nur 1 Tag aufbewahrt | `ios-release.yml` |
| OSV-Prüfung von App-Inhalt, Build-Werkzeug und fastlane: wöchentlich und bei Änderungen an Abhängigkeiten | `security.yml`, `.github/scripts/osv-check.py` (D86) |
| CodeQL für Kotlin/Java und die Workflows (Swift nicht, D58) | `codeql.yml` |
| Bekannte CVEs im Build-Klassenpfad per Constraint angehoben | `build.gradle.kts` (D90) |
| SwiftLint, XcodeGen und swift-snapshot-testing in festen Versionen, Werkzeuge mit SHA-256 | `ios/scripts/tools.sh`, `ios/project.yml` |
| Gradle-Wrapper mit `distributionSha256Sum`, Repository-Filter für `google()` | `gradle/wrapper`, `settings.gradle.kts` |

**Repo-Einstellungen (André, GitHub-UI):** Ruleset für `main` (PR Pflicht, Checks »Check und Debug-Build« und »iOS (KMP, Swift-App, Simulator-Tests)«, kein Force-Push, kein Löschen), Tag-Ruleset für `v*`/`ios-v*`, Environments mit Required Reviewer, Dependabot-Alerts und Private Vulnerability Reporting an, Secret Scanning mit Push Protection (an).

## Meldeweg

`SECURITY.md`: vertraulich über GitHub Private Vulnerability Reporting.
