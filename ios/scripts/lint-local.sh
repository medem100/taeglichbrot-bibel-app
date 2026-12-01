#!/usr/bin/env bash
# This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.
#
# Schnelle Vorprüfung ohne Mac (Windows/Linux), bevor ein macOS-Lauf startet: Zeilenlänge, MPL-Kopf und
# Farb-/Text-Literale wie in .swiftlint.yml. Ersetzt SwiftLint nicht, fängt aber die häufigsten Befunde ab.
set -euo pipefail
cd "$(dirname "$0")/.."
status=0
header='// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0.'
while IFS= read -r file; do
  head -1 "$file" | grep -qF "$header" || { echo "$file: MPL-Kopf fehlt"; status=1; }
  awk -v f="$file" 'length > 120 && !/^\s*\/\// { print f ":" FNR ": Zeile länger als 120"; s=1 } END { exit s }' "$file" || status=1
  grep -nE 'Color\(\s*(red|\.sRGB|white|hex)|UIColor\(\s*(red|white|hue)|#colorLiteral' "$file" && status=1
  grep -nE 'as! |try! ' "$file" && { echo "$file: force cast/try"; status=1; }
  grep -nE '(\w+) =  [+*/-] ' "$file" && { echo "$file: shorthand operator"; status=1; }
  case "$file" in *Tests/*) ;; *) grep -nE 'Text\(\s*"[^"]+"' "$file" && { echo "$file: Text-Literal"; status=1; } ;; esac
done < <(find TaeglichBrot LockShared ShieldConfiguration ShieldAction DeviceActivityMonitor TaeglichBrotTests TaeglichBrotUITests \
  -name '*.swift' -not -path '*/Generated/*')
exit $status
