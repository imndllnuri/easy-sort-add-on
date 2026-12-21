#!/usr/bin/env bash
# Plays the real NeoForge game in a virtual screen (Xvfb): Survival world, Sparkle key, the pedestal block and its screen.
set -euo pipefail
cd "$(dirname "$0")/.."
rm -f neoforge/runs/clienttest/clienttest-result.txt
timeout 900 xvfb-run -a -s "-screen 0 1280x720x24" ./gradlew -PeasySortLocal="${EASY_SORT_LOCAL:-}" :neoforge:runClientTest --console=plain "$@" || true
cat neoforge/runs/clienttest/clienttest-result.txt
grep -q PASSED neoforge/runs/clienttest/clienttest-result.txt
