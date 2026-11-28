# Mitmachen bei Täglich Brot

Danke, dass du helfen willst. Ein paar Regeln, damit Beiträge sauber ins Projekt passen:

## Lizenz und Sign-off (DCO)

- Alle Beiträge stehen unter der **Mozilla Public License 2.0** ([`LICENSE`](LICENSE)), genau wie der Rest des Codes.
- Jeder Commit braucht ein Sign-off nach dem [Developer Certificate of Origin](https://developercertificate.org/). Damit bestätigst du, dass du den Beitrag unter dieser Lizenz einbringen darfst:
  ```bash
  git commit -s -m "fix(reader): keep scroll position after rotation"
  ```
- Neue Quelldateien beginnen mit dem MPL-Kopfkommentar (wird von `./gradlew spotlessCheck` geprüft, `./gradlew spotlessApply` setzt ihn).

## Commit-Stil

Englisch, [Conventional Commits](https://www.conventionalcommits.org/): `feat(scope): …`, `fix(scope): …`, `chore: …`, `docs: …`, `test: …`, `refactor: …`.

## Vor dem Pull Request

- `./gradlew check` muss grün sein (Tests, Lint, Detekt, ktlint, Lizenzkopf).
- Die Spezifikation in [`docs/`](docs/) ist verbindlich. Verhalten, das davon abweicht, bitte zuerst in einem Issue besprechen.
- Keine neuen Abhängigkeiten ohne Eintrag in [`docs/01-entscheidungen.md`](docs/01-entscheidungen.md), nie proprietäre SDKs (Firebase, Google Play Services, Analytics).

## Marke

Der Name »Täglich Brot«, das Logo, das App-Icon und das Design System sind **nicht** Teil der MPL-Lizenz. Forks brauchen einen eigenen Namen und eigene Logos. Details: [`TRADEMARK.md`](TRADEMARK.md).
