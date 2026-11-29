# F09 · Backup, Export und Import

Kein Konto, kein Server (Folie 9). Damit der Fortschritt einen Handywechsel übersteht, gibt es zwei Wege (D19).

## 1. Android Auto Backup

- `res/xml/data_extraction_rules.xml` (API 31+) und `res/xml/backup_rules.xml` (API 26–30).
- **Einschließen:** `databases/app.db*`, `datastore/settings.preferences_pb`.
- **Ausschließen:** `datastore/device_state.preferences_pb` (gerätebezogen, siehe `03-datenmodell.md`), `databases/luther1912.db*` (kommt aus den Assets), Caches.
- Test (Robolectric oder Unit): Die XML-Regeln enthalten genau diese Pfade.
- `cloud-backup` und `device-transfer` beide erlaubt; `disableIfNoEncryptionCapabilities="false"` (es sind keine sensiblen Daten).
- Nach Wiederherstellung: Beim ersten Start `locked_packages` auf installierte Apps filtern und `onboarding_done` beibehalten. Ist die Bedienungshilfe aus (nach Gerätewechsel immer), zeigt die Startseite die Fehler-Karte mit »Einschalten«.
- Test: `adb shell bmgr backupnow` / `bmgr restore` im manuellen Testplan.

## 2. Export / Import als Datei

- Export: `ActivityResultContracts.CreateDocument("application/json")`, Dateiname `taeglich-brot-backup-YYYY-MM-DD.json`, Format aus `03-datenmodell.md`. Snackbar »Gesichert.«
- Import: `ActivityResultContracts.OpenDocument(arrayOf("application/json", "text/plain", "*/*"))`. Danach Dialog »Daten importieren? Deine Leseposition und Einstellungen werden ersetzt, gelesene Tage werden zusammengeführt.« – »Importieren« / »Abbrechen«. Ergebnis-Snackbar »Importiert: 23 Tage, Serie 8.«
- Keine Speicher-Permission (Storage Access Framework).
- Fehler (falsches Format, kaputtes JSON, neuere `version`): Dialog »Diese Datei kann nicht importiert werden.« mit kurzem Grund; nichts wird verändert (alles in einer Transaktion).

## Akzeptanzkriterien

- [ ] Export → App-Daten löschen → Import ergibt dieselbe Serie, Position und Einstellungen (instrumentierter Test). → manuell, `docs/testplan.md`
- [x] Import-Regeln aus `03-datenmodell.md` als Unit-Tests (Zusammenführen, Zukunftstage übernehmen, aber erst ab Erreichen zählen, Pakete filtern, Rekord-Maximum). *(Nachweis: `BackupTest`, `ProgressRepositoryTest.importMerges…`)*
- [x] Kaputte Datei verändert nichts. *(Nachweis: `BackupTest.brokenFilesAreRejectedBeforeAnythingChanges`)*
