#!/usr/bin/env bash
# This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.
#
# T61: Feature-Grafik 1024 x 500 für Google Play (docs/08, Store-Eintrag): Sekundärlogo (negativ, unverändert aus
# brand/) und Slogan in Gold auf Waldgrün. Braucht ffmpeg mit drawtext. Aufruf aus dem Repo-Wurzelordner:
#   tools/store/feature-graphic.sh
set -euo pipefail

FOREST="0x12372A"   # Waldgrün, wie Adaptive-Icon-Hintergrund und Splash (docs/04)
GOLD="0xF2B705"     # design/tokens.json, primary-container
LOGO="brand/2-Sekundaerlogo/taeglich-brot-sekundaer-negativ.png"
FONT="core/designsystem/src/main/res/font/bricolage_grotesque.ttf"
OUT="fastlane/metadata/android/de-DE/images/featureGraphic.png"
SLOGAN="Was wirklich satt macht."

# Logo auf 720 px Breite (über der Mindestgröße 120 px), mittig; Slogan darunter mit Abstand größer als die Schutzzone.
ffmpeg -v error -y \
  -f lavfi -i "color=c=${FOREST}:s=1024x500:d=1" \
  -i "$LOGO" \
  -filter_complex "[1]scale=720:-1[logo];[0][logo]overlay=(W-w)/2:135[bg];\
[bg]drawtext=fontfile='${FONT}':text='${SLOGAN}':fontcolor=${GOLD}:fontsize=52:x=(w-text_w)/2:y=315" \
  -frames:v 1 "$OUT"
echo "geschrieben: $OUT"
