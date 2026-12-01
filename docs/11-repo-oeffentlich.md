# 11 · Repo öffentlich machen (I01, D76)

Prüfung vom 29.11.2026 über die ganze Git-Historie (72 Commits, alle Branches), bevor André das Repo öffentlich schaltet.

## Geprüft, ohne Befund

- **Schlüssel und Passwörter:** Suche in jedem Commit nach privaten Schlüsseln (PEM, OpenSSH), GitHub-, Google-, AWS-, Slack- und API-Tokens, `storePassword`/`keyPassword`/`password` mit festen Werten, langen Base64-Blöcken in YAML, Properties, Gradle, JSON, Markdown und Fastlane-Dateien. Kein Treffer.
- **Dateien:** Nie eingecheckt wurden Keystores (`*.jks`, `*.keystore`), `keystore.properties`, `local.properties`, `.env`, Zertifikate oder Provisioning-Profile, `google-services.json`, ZIP-Archive (Spec- und Design-System-ZIP liegen nur lokal).
- **Workflows:** Signierung und Play-Zugang laufen nur über GitHub-Secrets (`UPLOAD_KEYSTORE_*`, `UPLOAD_KEY_*`, `PLAY_SERVICE_ACCOUNT_JSON`, `IMPRESSUM_DEPLOY_KEY`). Secrets bleiben auch im öffentlichen Repo geheim; Workflows aus Forks bekommen sie nicht.
- **Persönliche Daten im Inhalt:** Einzige E-Mail-Adresse im Inhalt ist die öffentliche Kontaktadresse aus dem Impressum. Keine Telefonnummern, keine Bankdaten. Name und Ort im Impressum sind gewollt (Impressumspflicht).
- **Große Dateien:** Bibelquelle (5,5 MB), `luther1912.db` (5,1 MB), Baseline Profile (2,9 MB). Alle gewollt und gemeinfrei bzw. eigener Code.

## Entscheidung nötig (André)

1. **Private E-Mail-Adresse in 24 Commits.** Commits vom 28.11.2026 bis 29.11.2026 tragen als Autor und Committer eine private Adresse (nicht die `noreply`-Adresse von GitHub). Im öffentlichen Repo ist sie für alle sichtbar.
   - *Hinnehmen:* nichts tun. Künftig in Git `user.email` auf die `noreply`-Adresse stellen.
   - *Entfernen:* Historie mit `git filter-repo --mailmap` umschreiben und alle Branches mit Force-Push ersetzen. Ändert alle Commit-IDs; offene PRs und lokale Klone müssen neu aufgesetzt werden. Nur auf ausdrücklichen Wunsch, danach auch in GitHub unter Settings → Emails »Keep my email addresses private« und »Block command line pushes that expose my email« einschalten.
   - Eine `.mailmap` allein hilft nicht: Sie ändert nur die Anzeige in Git, die Adresse bleibt in den Commits.
2. **`design-system/` ist in `brand/LICENSE` nicht genannt.** Die Lizenz schützt `brand/` und `design/`, nicht aber die Kopie des Design Systems unter `design-system/` (Komponenten, Screens, Logo, Icons, Schriften). Schriften (OFL) und Material Symbols (Apache 2.0) sind frei; Logo, Screens und Markenauftritt sollten wie `design/` geschützt sein. Vorschlag: `design-system/` in `brand/LICENSE` und `TRADEMARK.md` aufnehmen. `brand/` ändert Claude nicht (CLAUDE.md), deshalb macht das André oder gibt es frei.

## Ergänzt

- `.gitignore`: Dateien für die iOS-Signierung (`*.p8`, `*.p12`, `*.cer`, `*.mobileprovision`, `fastlane/report.xml`) und `.claude/settings.local.json`, damit sie nach dem Öffentlichschalten nicht versehentlich eingecheckt werden.

## Danach (André)

1. Punkte 1 und 2 entscheiden.
2. Repo öffentlich schalten: Settings → General → Danger Zone → Change visibility.
3. Pages auf »GitHub Actions« stellen; dann setzt Claude I02 um (im Branch `ios` geplant, PR nach `main`).
