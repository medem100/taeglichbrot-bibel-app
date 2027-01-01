# 03 · Datenmodell

## DataStore `settings` (Preferences)

| Schlüssel | Typ | Standard | Bedeutung |
| --- | --- | --- | --- |
| `onboarding_done` | Boolean | false | Onboarding abgeschlossen |
| `lock_enabled` | Boolean | true | Schalter »Sperre« (D26) |
| `locked_packages` | Set<String> | leer | Gesperrte Apps |
| `goal_minutes` | Int | 5 | Lesezeit, erlaubt: 1, 5, 10, 25 |
| `font_step` | Int | 1 | 0 Klein, 1 Normal, 2 Groß, 3 Sehr groß |
| `theme_mode` | String | `system` | `system`, `light`, `dark` |
| `limit_minutes` | Int | 0 | Tageslimit (F11), erlaubt: 0 (aus), 15, 30, 60, 120 |
| `limit_mode` | String | `read_again` | `read_again`, `stay_locked` |

Zugriff nur über `SettingsRepository` mit typisierter `Settings`-Datenklasse.

## DataStore `device_state` (Preferences, **nicht im Backup**, nicht im Export)

Werte, die nur für dieses eine Gerät gelten. Nach einem Gerätewechsel beginnen sie wieder beim Standard (L7).

| Schlüssel | Typ | Standard | Bedeutung |
| --- | --- | --- | --- |
| `disclosure_accepted_at` | Long | 0 | Zeitpunkt der Zustimmung zum Hinweis (F01). Auf einem neuen Gerät erscheint der Hinweis wieder |
| `service_was_enabled` | Boolean | false | Der Accessibility Service war schon einmal aktiv (F03, Hersteller-Hinweis). Wird bei `onServiceConnected` gesetzt und zurückgesetzt, wenn die Person die Sperre selbst ausschaltet |
| `pause_until_epoch_ms` | Long | 0 | Ende der laufenden Notfall-Pause |
| `pause_used_on` | String (ISO-Datum) | "" | Tag, an dem die Pause zuletzt genutzt wurde |
| `done_banner_dismissed_on` | String (ISO-Datum) | "" | Tag, an dem der »Geschafft«-Banner weggetippt wurde (F05: kommt an diesem Tag nicht wieder). Ergänzt am 28.11.2026 |
| `onboarding_step` | Int | 1 | Zuletzt offener Onboarding-Schritt 1–6 (F01: nach Abbruch geht es dort weiter). Ergänzt am 28.11.2026 (D-Eintrag in 01) |
| `limit_day` | String (ISO-Datum) | "" | Tag, für den die drei folgenden Werte gelten (R29) |
| `limit_used_seconds` | Int | 0 | Genutzte Zeit aller gewählten Apps zusammen, ohne App-Namen. iOS: zuletzt gemeldete Schwelle (RI08) |
| `limit_extra_rounds` | Int | 0 | Zusätzliche Runden (R30) |
| `limit_read_mark` | Int | -1 | Gelesene Sekunden beim Erreichen des Limits, -1 = nicht erreicht |
| `done_banner_dismissed_round` | Int | 0 | Leserunde, in der der Banner an diesem Tag weggetippt wurde; die nächste Runde zeigt ihn wieder (F11) |
| `disclosure_version` | Int | 1 | Zugestimmte Fassung des Hinweises; Fassung 2 nennt die Zeitmessung (F11) |

Zugriff über `DeviceStateRepository`.

## Room `app.db` (Version 1, Schema-Export nach `core/data/schemas/` einchecken)

```kotlin
@Entity(tableName = "day_record")
data class DayRecordEntity(
    @PrimaryKey val date: String,      // ISO yyyy-MM-dd
    val goalSeconds: Int,              // R01, beim ersten Zugriff festgeschrieben
    val readSeconds: Int,              // Summe
    val completedAtEpochMs: Long?,     // R02, null = nicht geschafft
)

@Entity(tableName = "reading_position")
data class ReadingPositionEntity(
    @PrimaryKey val id: Int = 0,       // genau eine Zeile
    val bookId: Int,                   // 1..66
    val chapter: Int,
    val verse: Int,
    val completedBibleRounds: Int,     // R25
    val updatedAtEpochMs: Long,
)

@Entity(tableName = "stats")
data class StatsEntity(
    @PrimaryKey val id: Int = 0,
    val bestStreak: Int,               // R12
)
```

Migrationen: Jede Schemaänderung braucht eine `Migration` und einen `MigrationTestHelper`-Test. Kein `fallbackToDestructiveMigration`.

## Bibel-Datenbank `luther1912.db` (schreibgeschützt)

```sql
CREATE TABLE book (
  id INTEGER PRIMARY KEY,        -- 1..66, kanonische Reihenfolge
  name TEXT NOT NULL,            -- "1. Mose"
  short_name TEXT NOT NULL,      -- "1Mo"
  testament TEXT NOT NULL,       -- "AT" | "NT"
  chapter_count INTEGER NOT NULL
);
CREATE TABLE verse (
  book_id INTEGER NOT NULL REFERENCES book(id),
  chapter INTEGER NOT NULL,
  verse INTEGER NOT NULL,
  text TEXT NOT NULL,
  PRIMARY KEY (book_id, chapter, verse)
) WITHOUT ROWID;
CREATE TABLE meta (key TEXT PRIMARY KEY, value TEXT NOT NULL);
-- meta: source_url, source_sha256, source_format="OSIS 2.1.1", source_origin="Zefania XML / seven1m/open-bibles", imported_at, translation="Luther 1912", license="Public Domain"
```

### Import (`:tools:bible-import`)

- **Quelle (D24):** OSIS-Datei `deu-luther1912.osis.xml` (»Luther 1912«, Public Domain, ursprünglich Zefania XML der FREE BIBLE SOFTWARE GROUP, OSIS 2.1.1) aus dem GitHub-Repository `seven1m/open-bibles`, Datei `https://raw.githubusercontent.com/seven1m/open-bibles/master/deu-luther1912.osis.xml`. Stand 28.11.2026: 5.461.565 Byte, SHA-256 `5df33f4bf3e086b6490b467cf8ddbf4cf95126b2826efaddf17b223ddd07f92b`. Enthält genau die 66 Bücher des Kanons in Luther-Zählung.
- **Die Quelldatei wird eingecheckt** unter `tools/bible-import/source/deu-luther1912.osis.xml` (gemeinfrei, ~5,5 MB). Das Tool lädt nichts herunter. Es prüft beim Start die SHA-256 und bricht bei Abweichung ab. Herkunft, URL, Datum und Hash stehen in `tools/bible-import/SOURCE.md` und in der Tabelle `meta`. Ablauf: Tool ausführen → DB nach `core/bible/src/main/assets/bible/luther1912.db`. Die DB wird ebenfalls eingecheckt.
- **Schema aus Room (L8):** Das Tool legt die Tabellen nicht mit eigenem SQL an, sondern mit den `createSql`-Anweisungen aus dem von Room exportierten Schema `shared/bible/schemas/<Database-Klasse>/1.json` (bis zum KMP-Umbau `core/bible/schemas/`, D79) (Room-Entities sind die Quelle; das SQL oben ist nur die Beschreibung). Danach `PRAGMA user_version = 1`. Kein `WITHOUT ROWID`, wenn Room es nicht erzeugt. Pflicht-Test in `:core:bible`: Die eingecheckte `luther1912.db` lässt sich mit `Room.databaseBuilder(...).createFromAsset(...)` öffnen (Robolectric), und 1. Mose 1,1 ist lesbar.
- **OSIS-Regeln (L9):** Parser mit einem Streaming-XML-Parser (StAX oder `javax.xml`), keine neue Abhängigkeit nötig.
  - `<div type="book" osisID="Gen">` → Buch über die OSIS-Kürzel (`Gen` … `Rev`) auf `id` 1–66 abgebildet (Tabelle im Tool, Test: alle 66 Kürzel vorhanden, keines doppelt). Buchnamen kommen aus der Liste unten, nicht aus der Datei.
  - `<chapter osisID="Gen.1">`, `<verse osisID="Gen.1.1">` → Kapitel und Vers aus der `osisID`.
  - `<note>…</note>` (81 Verse, z. B. 1. Mose 2,14 »Hiddekel<note>Tigris</note>«): Inhalt der Notiz **verwerfen**, Text davor und danach behalten. Notizen sind spätere Erklärungen, kein Bibeltext.
  - Header (`<header>`, `<work>` …) → verwerfen; daraus nur `<rights>` und `<description>` zur Kontrolle ins Log.
  - Jedes andere Element in einem Vers → Import bricht ab und nennt `osisID` und Element.
  - Psalm-Überschriften stehen in Luther-Zählung bereits als Teil von Vers 1 (»Ein Psalm Davids. Der HERR ist mein Hirte; …«). Sie bleiben dort. Keine eigene Tabelle.
- **Bereinigung:**
  - Geschütztes Leerzeichen (U+00A0) und jeder Whitespace-Lauf → ein Leerzeichen; Anfang/Ende trimmen; Leerzeichen vor `, . ; : ! ?` entfernen (entsteht beim Entfernen von Notizen).
  - Gerade Anführungszeichen `"` → deutsche: nach Textanfang, Leerzeichen, `(` oder `:` wird `„`, sonst `“`. Apostroph `'` (»ist's«, »Juda's«) → `’`. Sonst wird am Text nichts verändert (Rechtschreibung von 1912 wie »daß« bleibt).
  - Die Quelle hat in 6 Büchern unpaarige Anführungszeichen (Jer, Mk, Apg, 1Kor, Gal, Eph). Das Tool meldet je Buch die Bilanz `„` gegen `“` und die betroffenen Verse. Korrekturen stehen in `tools/bible-import/quote_fixes.tsv` (`osisID` → korrigierter Text, mit Kommentar). Es wird nur ein fehlendes oder überzähliges Zeichen korrigiert, kein Wort. Danach muss jedes Buch ausgeglichen sein, sonst bricht das Tool ab.
- Validierung (Tool bricht sonst ab): 66 Bücher, **1189 Kapitel**, **31.171 Verse**, jedes Kapitel ≥ 1 Vers, keine leeren Verse, kein `"`, kein `'`, kein `<` im Ergebnis, Stichproben:
  - 1. Mose 1,1 = »Am Anfang schuf Gott Himmel und Erde.«
  - 1. Mose 2,14 enthält »Hiddekel, das fließt« (Notiz entfernt, kein Leerzeichen vor dem Komma)
  - Johannes 3,16 beginnt mit »Also hat Gott die Welt geliebt«
  - Matthäus 4,4 enthält »„Der Mensch lebt nicht vom Brot allein«
  - Psalm 23,1 beginnt mit »Ein Psalm Davids.«
  - Luther-Zählung: Joel hat 4 Kapitel, Maleachi 3 Kapitel.
- Unit-Tests für Parser und Bereinigung mit kleinen OSIS-Fixture-Dateien (Notiz, Anführungszeichen über Versgrenzen, Apostroph, NBSP, unbekanntes Element).

### Buchnamen (Reihenfolge = `id`)

AT: 1. Mose, 2. Mose, 3. Mose, 4. Mose, 5. Mose, Josua, Richter, Rut, 1. Samuel, 2. Samuel, 1. Könige, 2. Könige, 1. Chronik, 2. Chronik, Esra, Nehemia, Ester, Hiob, Psalm, Sprüche, Prediger, Hoheslied, Jesaja, Jeremia, Klagelieder, Hesekiel, Daniel, Hosea, Joel, Amos, Obadja, Jona, Micha, Nahum, Habakuk, Zefanja, Haggai, Sacharja, Maleachi.

NT: Matthäus, Markus, Lukas, Johannes, Apostelgeschichte, Römer, 1. Korinther, 2. Korinther, Galater, Epheser, Philipper, Kolosser, 1. Thessalonicher, 2. Thessalonicher, 1. Timotheus, 2. Timotheus, Titus, Philemon, Hebräer, Jakobus, 1. Petrus, 2. Petrus, 1. Johannes, 2. Johannes, 3. Johannes, Judas, Offenbarung.

Anzeige im Kapiteltitel: »Psalm 23«, sonst »Johannes 3«. Stellenangabe: »Matthäus 4,4 · Luther 1912«.

## Export-Format (F09)

Datei `taeglich-brot-backup-YYYY-MM-DD.json`, UTF-8:

```json
{
  "format": "dev.soltau.taeglichbrot.backup",
  "version": 1,
  "platform": "android",
  "exportedAt": "2026-11-28T12:00:00+01:00",
  "settings": { "lockEnabled": true, "lockedPackages": ["com.instagram.android"], "goalMinutes": 5, "fontStep": 1, "themeMode": "system" },
  "position": { "bookId": 43, "chapter": 3, "verse": 1, "completedBibleRounds": 0 },
  "days": [ { "date": "2026-11-27", "goalSeconds": 300, "readSeconds": 312, "completedAt": "2026-11-27T07:41:10+01:00" } ],
  "bestStreak": 8
}
```

Plattformen: `lockedPackages` gilt nur für Android. Ein Export von iOS (später) lässt das Feld weg; der Import behandelt ein fehlendes Feld als »gesperrte Apps unverändert lassen«. Feld `platform` (`"android"`) wird mitgeschrieben.

Das Tageslimit steht als optionale Felder `limitMinutes` und `limitMode` in `settings` (`version` bleibt 1). Fehlen sie, bleibt das Limit beim Import unverändert.

Import-Regeln: `format` und `version` prüfen; unbekannte Felder ignorieren; Tage nach Datum zusammenführen (vorhandener geschaffter Tag bleibt geschafft, `readSeconds` = Maximum); Tage mit Datum > heute übernehmen, sie zählen aber erst, wenn ihr Datum erreicht ist (R20); `lockedPackages` auf installierte Apps filtern; Rekord = Maximum. Vor dem Import Bestätigungsdialog. Grenzen (docs/12-sicherheit.md): Datei höchstens 2 MB, höchstens 20 000 Tage, jedes Datum nur einmal, `goalSeconds` 1–86 400, `readSeconds` 0–86 400; sonst `import_error_broken`.
