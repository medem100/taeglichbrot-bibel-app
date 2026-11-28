# Quelle des Bibeltexts

| Feld | Wert |
| --- | --- |
| Übersetzung | Lutherbibel 1912 (Public Domain) |
| Datei | `source/deu-luther1912.osis.xml` |
| Format | OSIS 2.1.1 (ursprünglich Zefania XML, »FREE BIBLE SOFTWARE GROUP«, encoder ZefToOsis 1.0.0) |
| Herkunft | GitHub `seven1m/open-bibles`, `https://raw.githubusercontent.com/seven1m/open-bibles/master/deu-luther1912.osis.xml` |
| Abgerufen | 28.11.2026 |
| Größe | 5.461.565 Byte |
| SHA-256 | `5df33f4bf3e086b6490b467cf8ddbf4cf95126b2826efaddf17b223ddd07f92b` |
| Inhalt | 66 Bücher, 1189 Kapitel, 31.171 Verse, Luther-Zählung (Joel 4, Maleachi 3 Kapitel) |
| Bekannte Eigenheiten | 81 Verse mit `<note>` (werden entfernt); gerade Anführungszeichen; 41 geschützte Leerzeichen; unpaarige Anführungszeichen in Jer, Mk, Apg, 1Kor, Gal, Eph |

Die Datei wird nicht verändert. Alle Anpassungen macht das Import-Tool (Regeln in `docs/03-datenmodell.md`).

## Korrekturen

Die 6 unpaarigen Anführungszeichen (Jer 4,13 · Mk 7,7 · Apg 7,49 · 1Kor 14,21 · Gal 4,30 · Eph 5,31) korrigiert `quote_fixes.tsv`, je mit Begründung. Das Tool prüft, dass dabei nur Anführungszeichen verändert werden.
