#!/usr/bin/env bash
# This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.
#
# iOS-Teil des CI-Jobs ios (docs/10-ios.md, D58). Vorher: ./gradlew :tools:ios-resources:run
# :shared:ios:assembleTbSharedReleaseXCFramework. Aufruf aus dem Wurzelordner: ios/scripts/ci.sh
set -euo pipefail

cd "$(dirname "$0")/.."

echo "== Werkzeuge (feste Versionen, geprüft)"
source scripts/tools.sh
command -v rsvg-convert >/dev/null || brew install librsvg

echo "== App-Icon aus der Bildmarke (D68, nur gerendert, nicht nachgezeichnet)"
rsvg-convert -w 1024 -h 1024 --background-color=#12372A ../brand/3-Bildmarke/app-icon.svg \
  -o TaeglichBrot/Generated/Brand.xcassets/AppIcon.appiconset/AppIcon-1024.png

echo "== SwiftLint"
swiftlint lint --config .swiftlint.yml

echo "== Xcode-Projekt"
xcodegen generate --spec project.yml

# Erstes verfügbares iPhone mit der neuesten iOS-Version im Simulator.
DEVICE_ID=$(xcrun simctl list devices available --json | python3 -c '
import json, sys
data = json.load(sys.stdin)["devices"]
runtimes = sorted((r for r in data if "iOS" in r), key=lambda r: [int(x) for x in r.rsplit("iOS-", 1)[1].split("-")])
for device in data[runtimes[-1]]:
    if device["name"].startswith("iPhone"):
        print(device["udid"]); break
')
echo "Simulator: $DEVICE_ID"

echo "== Bauen und testen"
mkdir -p build
# Den Exit-Code von xcodebuild festhalten: Mit `|| true` hinter der Pipeline ginge er verloren und ein
# fehlgeschlagener Test liefe grün durch.
set +e
xcodebuild test   -project TaeglichBrot.xcodeproj   -scheme TaeglichBrot   -destination "id=$DEVICE_ID"   -derivedDataPath build/DerivedData   -resultBundlePath build/TaeglichBrot.xcresult   CODE_SIGNING_ALLOWED=NO   > build/xcodebuild.log 2>&1
status=$?
set -e
grep -E "(error|warning:|Test Case|Executed|AUDIT:|\*\* )" build/xcodebuild.log || true

# Auch bei fehlgeschlagenen Tests, damit die Bilder im Artefakt landen.
echo "== Bildschirmfotos aus den UI-Tests (D91, zum Ansehen im Artefakt)"
xcrun xcresulttool export attachments --path build/TaeglichBrot.xcresult --output-path build/screens \
  || echo "::warning::Bildschirmfotos konnten nicht exportiert werden"

if [ "$status" -ne 0 ]; then
  echo "::error::xcodebuild test ist fehlgeschlagen (Exit-Code $status)"
  exit "$status"
fi

echo "== Kein Netzwerkcode (D74)"
APP=build/DerivedData/Build/Products/Debug-iphonesimulator/TaeglichBrot.app
for binary in "$APP/TaeglichBrot" "$APP"/PlugIns/*.appex/*; do
  [ -f "$binary" ] && [ -x "$binary" ] || continue
  if nm -u "$binary" 2>/dev/null | grep -E "NSURLSession|NSURLConnection|_nw_|CFNetwork|CFHTTP|CFStream.*Socket"; then
    echo "::error::Netzwerk-Symbole in $binary (D74)"; exit 1
  fi
done
if /usr/libexec/PlistBuddy -c "Print :NSAppTransportSecurity" "$APP/Info.plist" >/dev/null 2>&1; then
  echo "::error::NSAppTransportSecurity in Info.plist (D74)"; exit 1
fi
echo "Keine Netzwerk-Symbole gefunden."
