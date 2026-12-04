# 09 · Build, CI und Release

## Versionen

- `versionName` = Git-Tag ohne `v` (SemVer, `1.0.0`). `versionCode` = `major*10000 + minor*100 + patch` (1.0.0 → 10000; bei Bedarf Build-Suffix über Gradle-Property `-PversionCodeOffset`).
- Debug-Build: `applicationIdSuffix ".debug"`, Name »Täglich Brot (Debug)«, damit beides parallel installiert werden kann.

## Signierung

- Play App Signing (Google hält den App-Schlüssel). Wir signieren mit einem **Upload-Key**.
- Upload-Keystore nie ins Repo. In CI aus Secrets: `UPLOAD_KEYSTORE_BASE64`, `UPLOAD_KEYSTORE_PASSWORD`, `UPLOAD_KEY_ALIAS`, `UPLOAD_KEY_PASSWORD`. Lokal aus `~/.gradle/gradle.properties` oder `keystore.properties` (in `.gitignore`).
- Fehlen die Werte, baut `bundleRelease` unsigniert (für F-Droid/Reproduzierbarkeit).

## GitHub Actions

`.github/workflows/ci.yml` – bei Pull Request und Push auf `main`:
1. Checkout, JDK 17 (Temurin), Gradle-Cache (`gradle/actions/setup-gradle`).
2. `./gradlew check assembleDebug`
3. Instrumentierte Tests auf Emulator (`reactivecircus/android-emulator-runner`, API 26 und 34, `x86_64`, KVM aktivieren), `connectedDebugAndroidTest` – nur bei Pull Requests, nicht nach dem Merge auf `main` (D56).
4. Testberichte als Artefakt.

`.github/workflows/release.yml` – bei Tag `v*` (D87):
1. Job `release` im Environment `release-android` (Freigabe durch André, Secrets nur dort), nur Leserechte: wie oben, dann `./gradlew bundleRelease` signiert.
2. `bundle exec fastlane internal` → Upload ins **interne Test-Track**, mit `changelogs/<versionCode>.txt`.
   Erster Release: Play nimmt API-Uploads erst nach einem manuellen Upload an. Solange die Environment-Variable `PLAY_FIRST_UPLOAD_DONE` nicht `true` ist, überspringt der Job den Upload mit Warnung; das AAB liegt dann im Artefakt `release-v<version>` (es wird vor dem Upload hochgeladen) und kommt von Hand in den internen Test.
3. Job `github-release` (Schreibrecht, keine Secrets): AAB und `mapping.txt` als Release-Artefakt an das GitHub-Release hängen.
4. Hochstufen in geschlossenen Test/Produktion erfolgt **manuell** in der Play Console.

`.github/workflows/security.yml` und `codeql.yml` – Abhängigkeiten gegen OSV und statische Analyse (D86, `docs/12-sicherheit.md`). Alle Actions sind auf Commit-SHAs gepinnt; Dependabot hält sie aktuell.

`.github/workflows/pages.yml` – veröffentlicht `site/` über GitHub Pages (Jekyll, Standard-Theme oder minimal eigenes CSS in den Markenfarben). Das Repo ist öffentlich; Pages liefert `site/` direkt aus diesem Repo aus, Adresse `https://medem100.github.io/taeglichbrot-bibel-app/` (D76, ersetzt D54).

Secrets zusätzlich: `PLAY_SERVICE_ACCOUNT_JSON`. Alle Release-Secrets liegen im Environment `release-android`, nicht auf Repo-Ebene (D87).

## Fastlane

`fastlane/Fastfile`:

```ruby
default_platform(:android)
platform :android do
  lane :internal do
    upload_to_play_store(
      track: "internal",
      aab: "app/build/outputs/bundle/release/app-release.aab",
      json_key_data: ENV["PLAY_SERVICE_ACCOUNT_JSON"],
      skip_upload_metadata: false,
      skip_upload_images: true,
      skip_upload_screenshots: true,
      release_status: "completed"
    )
  end
end
```

`Gemfile` mit `fastlane`, `Gemfile.lock` einchecken. `fastlane/Appfile`: `package_name("dev.soltau.taeglichbrot")`.

## F-Droid-Fähigkeit (D16)

- Keine proprietären Abhängigkeiten (CI-Check: `./gradlew :app:dependencies` gegen eine Sperrliste `com.google.android.gms`, `com.google.firebase`, `com.google.android.play`).
- Reproduzierbar: keine Zeitstempel im Build (`BuildConfig` ohne Build-Zeit), feste Gradle-Wrapper-Version mit `distributionSha256Sum`, `dependencyLocking` oder Gradle-Verification-Metadata (`gradle/verification-metadata.xml`).
- Fastlane-Metadaten-Struktur ist dieselbe, die F-Droid liest.
- Hinweis: Logos unter `brand/` sind nicht frei lizenziert. F-Droid würde das als »NonFreeAssets« kennzeichnen; das ist akzeptiert.
