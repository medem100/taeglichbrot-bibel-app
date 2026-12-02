#!/usr/bin/env bash
# This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.
#
# Feste Versionen von SwiftLint und XcodeGen mit SHA-256-Prüfung (docs/12-sicherheit.md, S12), statt `brew install`
# in der jeweils neuesten Version. Aufruf mit `source ios/scripts/tools.sh`; legt die Werkzeuge unter ios/build/tools
# ab und setzt PATH. Zum Aktualisieren Version und Prüfsumme (GitHub-Release, Feld »digest«) gemeinsam ändern.
# Ändert keine Shell-Optionen des Aufrufers; jeder Fehler bricht mit `exit 1` ab.

SWIFTLINT_VERSION=0.65.1
SWIFTLINT_SHA256=c1e429b0599cf1b516f369a2d9ec04eaf0e436f3c12b637df8851fa52ff694d0
XCODEGEN_VERSION=2.49.0
XCODEGEN_SHA256=ae5598b33a19ad1e23e775d6648f97375c3529c970905f489358a21055b65e53

TOOLS_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)/build/tools"
mkdir -p "$TOOLS_DIR" || exit 1

fetch() { # name url sha256 ziel
  local zip="$TOOLS_DIR/$1.zip"
  if [ ! -f "$zip" ] || ! echo "$3  $zip" | shasum -a 256 -c - >/dev/null 2>&1; then
    curl -fsSL --retry 3 -o "$zip" "$2" || { echo "::error::Download von $1 fehlgeschlagen"; exit 1; }
  fi
  echo "$3  $zip" | shasum -a 256 -c - || { echo "::error::Prüfsumme von $1 stimmt nicht"; rm -f "$zip"; exit 1; }
  rm -rf "$4" && mkdir -p "$4" && unzip -q -o "$zip" -d "$4" || { echo "::error::Entpacken von $1"; exit 1; }
}

fetch swiftlint \
  "https://github.com/realm/SwiftLint/releases/download/$SWIFTLINT_VERSION/portable_swiftlint.zip" \
  "$SWIFTLINT_SHA256" "$TOOLS_DIR/swiftlint"
fetch xcodegen \
  "https://github.com/yonaskolb/XcodeGen/releases/download/$XCODEGEN_VERSION/xcodegen.zip" \
  "$XCODEGEN_SHA256" "$TOOLS_DIR/xcodegen-dist"

export PATH="$TOOLS_DIR/swiftlint:$TOOLS_DIR/xcodegen-dist/xcodegen/bin:$PATH"
swiftlint version || exit 1
xcodegen --version || exit 1
