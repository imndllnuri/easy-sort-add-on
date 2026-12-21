#!/usr/bin/env bash
# Plays the real Fabric game in a virtual screen (Xvfb): the same checks as the NeoForge test.
set -euo pipefail
cd "$(dirname "$0")/.."
timeout 900 xvfb-run -a -s "-screen 0 1280x720x24" ./gradlew -PeasySortLocal="${EASY_SORT_LOCAL:-}" :fabric:runClientGameTest --console=plain "$@"
